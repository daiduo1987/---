package cn.digi;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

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
    @org.springframework.transaction.annotation.Transactional
    void publishAndRead() throws Exception {
        mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/api/posts")
            .contentType("application/json").content("""
            {"category":"平板","title":"手写体验","body":"记录课堂笔记"}
            """)).andExpect(status().isCreated());
        mvc.perform(get("/api/posts").param("category","平板"))
            .andExpect(jsonPath("$[0].title").value("手写体验"));
    }

    @Test void rejectEmpty() throws Exception {
        mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/api/posts")
            .contentType("application/json").content("""
            {"category":"平板","title":"  ","body":"内容"}
            """)).andExpect(status().isBadRequest());
    }
}
