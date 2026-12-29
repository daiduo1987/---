package cn.digi;

import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/posts")
public class PostController {
    private final JdbcTemplate db;

    private final AccountService accounts;

    public PostController(JdbcTemplate db, AccountService accounts) {
        this.accounts = accounts;
        this.db = db;
    }

    public record Post(long id, String category, String title, String body, String author, Long authorId) {}

    public record Draft(String category, String title, String body) {}

    @PostMapping(consumes = "application/json")
    @ResponseStatus(HttpStatus.CREATED)
    public void publish(@RequestBody Draft draft, @AuthenticationPrincipal Jwt jwt) {
        if (draft.category() == null || !List.of("手机","平板","电脑","耳机").contains(draft.category())
                || draft.title() == null || draft.title().isBlank() || draft.title().length() > 100
                || draft.body() == null || draft.body().isBlank() || draft.body().length() > 2000) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        var user = accounts.current(jwt);
        db.update("""
                INSERT INTO posts(category,title,body,author,author_id,published_at)
                VALUES(?,?,?,?,?,CURRENT_TIMESTAMP)
                """, draft.category(), draft.title().strip(), draft.body().strip(), user.nickname(), user.id());
    }

    @GetMapping
    public List<Post> latest(@RequestParam(defaultValue = "") String category) {
        return list(category, null);
    }

    @GetMapping("/mine")
    public List<Post> mine(@RequestParam(defaultValue = "") String category, @AuthenticationPrincipal Jwt jwt) {
        return list(category, Long.parseLong(jwt.getSubject()));
    }

    private List<Post> list(String category, Long userId) {
        if (category.length() > 30) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        // 参数单独传给数据库，排序相同时用主键保证顺序稳定。
        return db.query("""
                SELECT id, category, title, body, author, author_id
                FROM posts
                WHERE (? = '' OR category = ?) AND (? IS NULL OR author_id = ?)
                ORDER BY published_at DESC, id DESC LIMIT 20
                """, (rs, row) -> new Post(rs.getLong("id"), rs.getString("category"),
                rs.getString("title"), rs.getString("body"), rs.getString("author"), rs.getObject("author_id", Long.class)),
                category, category, userId, userId);
    }
}
