package cn.digi;

import java.util.List;
import java.util.Set;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.*;

@Service
public class CommunityService {
    private final JdbcTemplate db;
    public CommunityService(JdbcTemplate db) { this.db = db; }

    public record Post(long id, String category, String title, String body, String author, Long authorId,
        String image, boolean sample, long likes, long saves, long comments, boolean liked, boolean saved,
        boolean following, String publishedAt) {}
    public record Comment(long id, long userId, String nickname, String body, Long parentId, String replyTo) {}
    public record Member(long id, String nickname, boolean sample, long posts, long fans, long following, boolean followed) {}

    // 只取当前页的摘要和图片地址，独立图片接口按需读取二进制。
    public List<Post> list(long viewer, String category, String scope, long author, long post, int offset) {
        if (category.length() > 30 || offset < 0 || offset > 1000000 || author < 0 || post < 0)
            throw new ResponseStatusException(BAD_REQUEST);
        String condition = switch (scope) {
            case "all" -> "1=1";
            case "mine" -> "p.author_id=v.uid";
            case "saved" -> "s.user_id IS NOT NULL";
            case "following" -> "f.fan IS NOT NULL";
            default -> throw new ResponseStatusException(BAD_REQUEST);
        };
        if (viewer == 0 && !scope.equals("all")) throw new ResponseStatusException(UNAUTHORIZED);
        String sql = """
            SELECT p.*, i.post_id AS uploaded, l.user_id AS liked, s.user_id AS saved, f.fan,
              (SELECT COUNT(*) FROM post_marks m WHERE m.post_id=p.id AND m.kind='like') AS likes,
              (SELECT COUNT(*) FROM post_marks m WHERE m.post_id=p.id AND m.kind='save') AS saves,
              (SELECT COUNT(*) FROM comments c WHERE c.post_id=p.id) AS replies
            FROM posts p CROSS JOIN (SELECT CAST(? AS DECIMAL(20,0)) AS uid) v
            LEFT JOIN post_images i ON i.post_id=p.id
            LEFT JOIN post_marks l ON l.post_id=p.id AND l.user_id=v.uid AND l.kind='like'
            LEFT JOIN post_marks s ON s.post_id=p.id AND s.user_id=v.uid AND s.kind='save'
            LEFT JOIN follows f ON f.creator=p.author_id AND f.fan=v.uid
            WHERE (?='' OR p.category=?) AND (?=0 OR p.author_id=?) AND (?=0 OR p.id=?) AND
            """ + condition + " ORDER BY " + (scope.equals("saved") ? "s.created_at DESC, " : "")
            + "p.published_at DESC,p.id DESC LIMIT 12 OFFSET ?";
        return db.query(sql, (r,n) -> {
            long id = r.getLong("id");
            String picture = r.getString("showcase");
            String image = picture == null ? null : "/showcase/" + picture + ".png";
            if (r.getObject("uploaded") != null) image = "/api/images/" + id;
            return new Post(id, r.getString("category"),r.getString("title"),r.getString("body"),
                r.getString("author"),r.getObject("author_id",Long.class),image,r.getBoolean("sample_post"),
                r.getLong("likes"),r.getLong("saves"),r.getLong("replies"),r.getObject("liked")!=null,
                r.getObject("saved")!=null,r.getObject("fan")!=null,r.getTimestamp("published_at").toLocalDateTime().toString());
        },viewer,category,category,author,author,post,post,offset);
    }

    public Member member(long viewer, long id) {
        return db.query("""
            SELECT a.id,a.nickname,a.username,
              (SELECT COUNT(*) FROM posts WHERE author_id=a.id) AS posts,
              (SELECT COUNT(*) FROM follows WHERE creator=a.id) AS fans,
              (SELECT COUNT(*) FROM follows WHERE fan=a.id) AS following,
              (SELECT COUNT(*) FROM follows WHERE fan=? AND creator=a.id) AS followed
            FROM accounts a WHERE a.id=?
            """,(r,n)->new Member(id,r.getString("nickname"),r.getString("username").startsWith("sample."),
                r.getLong("posts"),r.getLong("fans"),r.getLong("following"),r.getInt("followed")>0),
            viewer,id).stream().findFirst().orElseThrow(()->new ResponseStatusException(NOT_FOUND));
    }

    public List<Comment> comments(long id) {
        return db.query("""
            SELECT c.*, a.nickname, b.nickname AS reply_to FROM comments c
            JOIN accounts a ON a.id=c.user_id
            LEFT JOIN comments parent ON parent.id=c.parent_id
            LEFT JOIN accounts b ON b.id=parent.user_id
            WHERE c.post_id=? ORDER BY c.id
            """,(r,n)->new Comment(r.getLong("id"),r.getLong("user_id"),r.getString("nickname"),
              r.getString("body"),r.getObject("parent_id",Long.class),r.getString("reply_to")),id);
    }

    private void lockPost(long id) {
        if(db.queryForList("SELECT id FROM posts WHERE id=? FOR UPDATE",Long.class,id).isEmpty())
            throw new ResponseStatusException(NOT_FOUND);
    }
    private void record(long uid,String event,Long post,Long creator) {
        db.update("INSERT INTO user_behaviors(user_id,action_type,post_id,creator_id) VALUES(?,?,?,?)",
            uid,event,post,creator);
    }

    @Transactional
    public void mark(long uid,long id,String kind,boolean enabled) {
        if (!Set.of("like","save").contains(kind)) throw new ResponseStatusException(BAD_REQUEST);
        lockPost(id);
        boolean exists = db.queryForObject("SELECT COUNT(*) FROM post_marks WHERE post_id=? AND user_id=? AND kind=?",
            Integer.class,id,uid,kind)>0;
        if (exists==enabled) return;
        if(enabled) db.update("INSERT INTO post_marks(post_id,user_id,kind) VALUES(?,?,?)",id,uid,kind);
        else db.update("DELETE FROM post_marks WHERE post_id=? AND user_id=? AND kind=?",id,uid,kind);
        record(uid,enabled ? kind : "un"+kind,id,null);
    }

    @Transactional
    public void follow(long uid,long creator,boolean enabled) {
        if(uid==creator) throw new ResponseStatusException(BAD_REQUEST);
        if(db.queryForList("SELECT id FROM accounts WHERE id=? FOR UPDATE",Long.class,creator).isEmpty())
            throw new ResponseStatusException(NOT_FOUND);
        boolean exists=db.queryForObject("SELECT COUNT(*) FROM follows WHERE fan=? AND creator=?",Integer.class,uid,creator)>0;
        if(enabled==exists) return;
        if(enabled) db.update("INSERT INTO follows(fan,creator) VALUES(?,?)",uid,creator);
        else db.update("DELETE FROM follows WHERE fan=? AND creator=?",uid,creator);
        record(uid,enabled ? "follow" : "unfollow",null,creator);
    }

    @Transactional
    public void addComment(long uid,long id,String body,Long parent) {
        if(body==null || body.isBlank() || body.length()>500) throw new ResponseStatusException(BAD_REQUEST);
        lockPost(id);
        if(parent!=null && db.queryForObject("SELECT COUNT(*) FROM comments WHERE id=? AND post_id=?",
            Integer.class,parent,id)==0) throw new ResponseStatusException(BAD_REQUEST);
        db.update("INSERT INTO comments(user_id,post_id,body,parent_id) VALUES(?,?,?,?)",uid,id,body.strip(),parent);
        record(uid,parent==null?"comment":"reply",id,null);
    }

    @Transactional
    public void view(long uid,long id) {
        lockPost(id);
        record(uid,"view",id,null);
    }
}
