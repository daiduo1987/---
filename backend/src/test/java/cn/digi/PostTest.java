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
            .andExpect(jsonPath("$.length()").value(4)).andExpect(jsonPath("$[0].id").value(4));
    }

    @Test void categoryFilter() throws Exception {
        mvc.perform(get("/api/posts").param("category","手机"))
            .andExpect(jsonPath("$.length()").value(2))
            .andExpect(jsonPath("$[1].category").value("手机"));
    }

    @Test void emptyCategoryResult() throws Exception {
        mvc.perform(get("/api/posts").param("category","平板"))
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
}
