package cn.digi;

import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/posts")
public class PostController {
    private final JdbcTemplate db;

    public PostController(JdbcTemplate db) {
        this.db = db;
    }

    public record Post(long id, String category, String title, String body, String author) {}

    public record Draft(String category, String title, String body) {}

    @PostMapping(consumes = "application/json")
    @ResponseStatus(HttpStatus.CREATED)
    public void publish(@RequestBody Draft draft) {
        if (draft.category() == null || !List.of("手机","平板","电脑","耳机").contains(draft.category())
                || draft.title() == null || draft.title().isBlank() || draft.title().length() > 100
                || draft.body() == null || draft.body().isBlank() || draft.body().length() > 2000) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        db.update("""
                INSERT INTO posts(category,title,body,author,published_at)
                VALUES(?,?,?,'本地体验者',CURRENT_TIMESTAMP)
                """, draft.category(), draft.title().strip(), draft.body().strip());
    }

    @GetMapping
    public List<Post> latest(@RequestParam(defaultValue = "") String category) {
        if (category.length() > 30) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        // 参数单独传给数据库，排序相同时用主键保证顺序稳定。
        return db.query("""
                SELECT id, category, title, body, author
                FROM posts
                WHERE (? = '' OR category = ?)
                ORDER BY published_at DESC, id DESC LIMIT 20
                """, (rs, row) -> new Post(rs.getLong("id"), rs.getString("category"),
                rs.getString("title"), rs.getString("body"), rs.getString("author")),
                category, category);
    }
}
