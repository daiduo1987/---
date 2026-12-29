package cn.digi;

import org.junit.jupiter.api.Test;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@Transactional
@SpringBootTest
@AutoConfigureMockMvc
class PostTest {
    @Autowired MockMvc mvc;

    @Test void latestFirst() throws Exception {
        mvc.perform(get("/api/posts")).andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(12)).andExpect(jsonPath("$[0].id").value(28));
    }

    @Test void categoryFilter() throws Exception {
        mvc.perform(get("/api/posts").param("category","手机"))
            .andExpect(jsonPath("$.length()").value(8))
            .andExpect(jsonPath("$[1].category").value("手机"));
    }

    @Test void emptyCategoryResult() throws Exception {
        mvc.perform(get("/api/posts").param("category","手表"))
            .andExpect(status().isOk()).andExpect(content().json("[]"));
    }

    @Test void oversizedCategory() throws Exception {
        mvc.perform(get("/api/posts").param("category","a".repeat(31)))
            .andExpect(status().isBadRequest());
    }
    @Test

    void publishAndRead() throws Exception {
        mvc.perform(post("/api/posts").header("Authorization",register("student"))
            .contentType("application/json").content("""
            {"category":"平板","title":"手写体验","body":"记录课堂笔记"}
            """)).andExpect(status().isCreated());
        mvc.perform(get("/api/posts").param("category","平板"))
            .andExpect(jsonPath("$[0].title").value("手写体验"));
    }

    @Test void rejectEmpty() throws Exception {
        mvc.perform(post("/api/posts").header("Authorization",register("student"))
            .contentType("application/json").content("""
            {"category":"平板","title":"  ","body":"内容"}
            """)).andExpect(status().isBadRequest());
    }

    @Autowired ObjectMapper json;
    private static final String BODY = """
            {"username":"%s","nickname":"同名用户","password":"example-study-pass"}
            """;

    private String register(String name) throws Exception {
        String result = mvc.perform(post("/api/auth/register").contentType("application/json")
            .content(BODY.formatted(name))).andExpect(status().isCreated())
            .andExpect(jsonPath("$.user.passwordHash").doesNotExist())
            .andReturn().getResponse().getContentAsString();
        return "Bearer " + json.readTree(result).get("token").asText();
    }

    @Test void guestsReadOnly() throws Exception {
        mvc.perform(post("/api/posts").contentType("application/json").content("{}"))
            .andExpect(status().isUnauthorized());
        mvc.perform(get("/api/posts/mine")).andExpect(status().isUnauthorized());
    }

    @Test void registrationRules() throws Exception {
        register("Student");
        mvc.perform(post("/api/auth/register").contentType("application/json").content(BODY.formatted("student")))
            .andExpect(status().isConflict());
        mvc.perform(post("/api/auth/register").contentType("application/json").content(BODY.formatted("x")))
            .andExpect(status().isBadRequest());
        mvc.perform(post("/api/auth/register").contentType("application/json")
            .content(BODY.formatted("valid").replace("example-study-pass","short")))
            .andExpect(status().isBadRequest());
    }

    @Test void loginAndLogout() throws Exception {
        String first = register("student");
        mvc.perform(post("/api/auth/login").contentType("application/json")
            .content(BODY.formatted("student").replace("example-study-pass","other-value")))
            .andExpect(status().isUnauthorized());
        var response = mvc.perform(post("/api/auth/login").contentType("application/json")
            .content(BODY.formatted("student"))).andExpect(status().isOk()).andReturn().getResponse();
        String current = "Bearer " + json.readTree(response.getContentAsString()).get("token").asText();
        mvc.perform(get("/api/auth/me").header("Authorization",first)).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/auth/me").header("Authorization",current)).andExpect(jsonPath("$.username").value("student"));
        mvc.perform(post("/api/auth/logout").header("Authorization",current)).andExpect(status().isNoContent());
        mvc.perform(get("/api/auth/me").header("Authorization",current)).andExpect(status().isUnauthorized());
    }

    @Test void mineUsesIdEvenWhenNicknamesMatch() throws Exception {
        var a = register("member_a");
        var b = register("member_b");
        mvc.perform(post("/api/posts").header("Authorization",a).contentType("application/json").content("""
            {"category":"平板","title":"课堂","body":"记录","author":"其他人"}
            """)).andExpect(status().isCreated());
        mvc.perform(get("/api/posts/mine").header("Authorization",a))
            .andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].author").value("同名用户"));
        mvc.perform(get("/api/posts/mine").header("Authorization",b)).andExpect(content().json("[]"));
    }

    @Autowired org.springframework.jdbc.core.JdbcTemplate db;

    @Test void marksAndUndoAreIdempotent() throws Exception {
        String token=register("reader");
        for (String kind : java.util.List.of("like","save")) {
            for(boolean on : new boolean[]{true,true,false,false}) {
                mvc.perform(post("/api/posts/28/marks/"+kind).header("Authorization",token)
                    .contentType("application/json").content("{\"enabled\":"+on+"}"))
                    .andExpect(status().isNoContent());
                mvc.perform(get("/api/discussion/28").header("Authorization",token))
                    .andExpect(jsonPath("$."+kind+"s").value(on?1:0));
            }
        }
        org.junit.jupiter.api.Assertions.assertEquals(4,db.queryForObject("SELECT COUNT(*) FROM user_behaviors",Integer.class));
    }

    @Test void followAndFilter() throws Exception {
        String token=register("follower");
        long creator=db.queryForObject("SELECT author_id FROM posts WHERE id=28",Long.class);
        mvc.perform(post("/api/members/"+creator+"/follow").header("Authorization",token)
            .contentType("application/json").content("{\"enabled\":true}")).andExpect(status().isNoContent());
        mvc.perform(get("/api/posts?scope=following").header("Authorization",token))
            .andExpect(jsonPath("$[0].authorId").value(creator));
        mvc.perform(get("/api/posts?scope=saved")).andExpect(status().isUnauthorized());
    }

    @Test void replyMustBelongToSamePost() throws Exception {
        String t=register("speaker");
        mvc.perform(post("/api/posts/28/comments").header("Authorization",t)
            .contentType("application/json").content("{\"body\":\"hello\"}")).andExpect(status().isNoContent());
        long parent=db.queryForObject("SELECT MAX(id) FROM comments",Long.class);
        String reply="{\"body\":\"reply\",\"parentId\":"+parent+"}";
        mvc.perform(post("/api/posts/27/comments").header("Authorization",t)
            .contentType("application/json").content(reply)).andExpect(status().isBadRequest());
        mvc.perform(post("/api/posts/28/comments").header("Authorization",t)
            .contentType("application/json").content(reply)).andExpect(status().isNoContent());
        mvc.perform(get("/api/discussion/28/comments")).andExpect(jsonPath("$[1].parentId").value(parent));
    }

    @Test void paging() throws Exception {
        mvc.perform(get("/api/posts?offset=24")).andExpect(jsonPath("$.length()").value(4));
        mvc.perform(get("/api/posts?offset=-1")).andExpect(status().isBadRequest());
    }

    @Test void photoRoundTrip() throws Exception {
        String t=register("pic_author");
        var out=new java.io.ByteArrayOutputStream();
        javax.imageio.ImageIO.write(new java.awt.image.BufferedImage(60,40,1),"png",out);
        mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart("/api/posts")
            .file("image",out.toByteArray()).param("category","电脑").param("title","图文").param("body","附件")
            .header("Authorization",t)).andExpect(status().isCreated());
        long id=db.queryForObject("SELECT MAX(post_id) FROM post_images",Long.class);
        mvc.perform(get("/api/images/"+id)).andExpect(status().isOk())
            .andExpect(content().contentType("image/jpeg"));
        mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart("/api/posts")
            .file("image",new byte[]{1,2,3}).param("category","电脑").param("title","无效图片").param("body","错误格式")
            .header("Authorization",t)).andExpect(status().isBadRequest());
    }
}
