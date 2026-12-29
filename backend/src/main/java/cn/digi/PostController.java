package cn.digi;

import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.*;

@RestController
@RequestMapping("/api")
public class PostController {
    private final JdbcTemplate db;
    private final AccountService accounts;
    private final CommunityService community;
    public PostController(JdbcTemplate db,AccountService accounts,CommunityService community) {
        this.db=db;
        this.accounts=accounts;
        this.community=community;
    }

    public record Draft(String category,String title,String body) {}
    public record Toggle(Boolean enabled) {
        boolean desired() {
            if(enabled==null) throw new ResponseStatusException(BAD_REQUEST);
            return enabled;
        }
    }
    public record Reply(String body,Long parentId) {}
    private long viewer(Jwt jwt) { return jwt==null ? 0 : Long.parseLong(jwt.getSubject()); }

    @PostMapping(value="/posts",consumes="application/json")
    @ResponseStatus(CREATED)
    @Transactional
    public void publish(@RequestBody Draft draft,@AuthenticationPrincipal Jwt jwt) {
        insert(draft,jwt,null);
    }

    @PostMapping(value="/posts",consumes="multipart/form-data")
    @ResponseStatus(CREATED)
    @Transactional
    public void upload(@RequestParam String category,@RequestParam String title,@RequestParam String body,
        @RequestParam MultipartFile image,@AuthenticationPrincipal Jwt jwt) {
        insert(new Draft(category,title,body),jwt,Photo.read(image));
    }

    private void insert(Draft draft,Jwt jwt,byte[] image) {
        if(draft.category()==null || !List.of("手机","平板","电脑","耳机").contains(draft.category())
            || draft.title()==null || draft.title().isBlank() || draft.title().length()>100
            || draft.body()==null || draft.body().isBlank() || draft.body().length()>2000)
            throw new ResponseStatusException(BAD_REQUEST);
        var user=accounts.current(jwt);
        var keys=new GeneratedKeyHolder();
        db.update(connection -> {
            var stmt=connection.prepareStatement("""
                INSERT INTO posts(category,title,body,author,author_id,published_at)
                VALUES(?,?,?,?,?,CURRENT_TIMESTAMP)
                """,new String[]{"id"});
            stmt.setString(1,draft.category());
            stmt.setString(2,draft.title().strip());
            stmt.setString(3,draft.body().strip());
            stmt.setString(4,user.nickname());
            stmt.setLong(5,user.id());
            return stmt;
        },keys);
        if(image!=null) db.update("INSERT INTO post_images(post_id,jpeg) VALUES(?,?)",keys.getKey().longValue(),image);
    }

    @GetMapping(value="/images/{id}",produces="image/jpeg")
    public byte[] photo(@PathVariable long id) {
        return db.query("SELECT jpeg FROM post_images WHERE post_id=?",(r,n)->r.getBytes(1),id)
            .stream().findFirst().orElseThrow(()->new ResponseStatusException(NOT_FOUND));
    }

    @GetMapping("/posts")
    public List<CommunityService.Post> latest(@AuthenticationPrincipal Jwt jwt,
            @RequestParam(defaultValue="") String category,@RequestParam(defaultValue="all") String scope,
            @RequestParam(defaultValue="0") long author,@RequestParam(defaultValue="0") int offset) {
        return community.list(viewer(jwt),category,scope,author,0,offset);
    }

    @GetMapping("/posts/mine")
    public List<CommunityService.Post> mine(@AuthenticationPrincipal Jwt jwt,@RequestParam(defaultValue="") String category) {
        return community.list(viewer(jwt),category,"mine",0,0,0);
    }

    @GetMapping("/discussion/{id}")
    public CommunityService.Post detail(@AuthenticationPrincipal Jwt jwt,@PathVariable long id) {
        if(id<1) throw new ResponseStatusException(NOT_FOUND);
        return community.list(viewer(jwt),"","all",0,id,0).stream().findFirst()
            .orElseThrow(()->new ResponseStatusException(NOT_FOUND));
    }

    @GetMapping("/members/{id}")
    public CommunityService.Member profile(@AuthenticationPrincipal Jwt jwt,@PathVariable long id) {
        return community.member(viewer(jwt),id);
    }

    @GetMapping("/discussion/{id}/comments")
    public List<CommunityService.Comment> comments(@PathVariable long id) { return community.comments(id); }

    @PostMapping("/posts/{id}/marks/{kind}")
    @ResponseStatus(NO_CONTENT)
    public void mark(@AuthenticationPrincipal Jwt jwt,@PathVariable long id,@PathVariable String kind,@RequestBody Toggle t) {
        community.mark(viewer(jwt),id,kind,t.desired());
    }

    @PostMapping("/members/{id}/follow")
    @ResponseStatus(NO_CONTENT)
    public void follow(@AuthenticationPrincipal Jwt jwt,@PathVariable long id,@RequestBody Toggle t) {
        community.follow(viewer(jwt),id,t.desired());
    }

    @PostMapping("/posts/{id}/comments")
    @ResponseStatus(NO_CONTENT)
    public void comment(@AuthenticationPrincipal Jwt jwt,@PathVariable long id,@RequestBody Reply reply) {
        community.addComment(viewer(jwt),id,reply.body(),reply.parentId());
    }

    @PostMapping("/posts/{id}/view")
    @ResponseStatus(NO_CONTENT)
    public void view(@AuthenticationPrincipal Jwt jwt,@PathVariable long id) {
        community.view(viewer(jwt),id);
    }
}
