package com.example.campusexpress;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Map;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Sql(scripts = {"/test-reset.sql", "/data.sql"}, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
class AdminAndHelpApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void adminCanReadStatsAndUsers() throws Exception {
        String adminToken = loginAndGetToken("admin", "campusadmin123");

        mockMvc.perform(get("/api/stats")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.totalTasks").value(3))
                .andExpect(jsonPath("$.data.openTasks").value(1))
                .andExpect(jsonPath("$.data.claimedTasks").value(1))
                .andExpect(jsonPath("$.data.completedTasks").value(1))
                .andExpect(jsonPath("$.data.totalUsers").value(3));

        mockMvc.perform(get("/api/users")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data", hasSize(3)))
                .andExpect(jsonPath("$.data[0].password").doesNotExist());
    }

    @Test
    void adminCannotBeDisabled() throws Exception {
        String adminToken = loginAndGetToken("admin", "campusadmin123");

        mockMvc.perform(patch("/api/users/user_system_admin/status")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"disabled\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value("管理员账号不能被停用"));
    }

    @Test
    void updateProfilePropagatesTaskNames() throws Exception {
        String userToken = loginAndGetToken("xiaoming", "campus123");

        mockMvc.perform(put("/api/users/user_demo_xiaoming/profile")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"xiaoming_new\",\"email\":\"xiaoming_new@campus.test\",\"password\":\"\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.message").value("个人信息和任务关联昵称已更新"))
                .andExpect(jsonPath("$.data.username").value("xiaoming_new"));

        mockMvc.perform(get("/api/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].publisherName").value("xiaoming_new"))
                .andExpect(jsonPath("$.data[1].assigneeName").value("xiaoming_new"))
                .andExpect(jsonPath("$.data[2].assigneeName").value("xiaoming_new"));
    }

    @Test
    void notificationsArePublicAndOnlyAdminCanManageThem() throws Exception {
        String adminToken = loginAndGetToken("admin", "campusadmin123");
        String userToken = loginAndGetToken("xiaoming", "campus123");

        mockMvc.perform(get("/api/notifications"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data", hasSize(2)));

        mockMvc.perform(post("/api/notifications")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"content\":\"测试通知\",\"publishAt\":\"2026-04-09T20:30:00\"}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value(403));

        MvcResult createResult = mockMvc.perform(post("/api/notifications")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"content\":\"测试通知\",\"publishAt\":\"2026-04-09T20:30:00\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.content").value("测试通知"))
                .andReturn();

        Map<?, ?> response = objectMapper.readValue(createResult.getResponse().getContentAsByteArray(), Map.class);
        Map<?, ?> data = (Map<?, ?>) response.get("data");
        String notificationId = (String) data.get("id");

        mockMvc.perform(delete("/api/notifications/" + notificationId)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data").value(true));
    }

    @Test
    void faqsArePublicAndFeedbackListIsRoleScoped() throws Exception {
        String adminToken = loginAndGetToken("admin", "campusadmin123");
        String userToken = loginAndGetToken("xiaoming", "campus123");

        mockMvc.perform(get("/api/faqs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data", hasSize(4)));

        mockMvc.perform(get("/api/feedback-issues")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data", hasSize(1)))
                .andExpect(jsonPath("$.data[0].createdById").value("user_demo_xiaoming"));

        mockMvc.perform(get("/api/feedback-issues")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data", hasSize(2)));
    }

    @Test
    void activeUserCanSubmitFeedbackAndAdminCanResolveIntoFaq() throws Exception {
        String adminToken = loginAndGetToken("admin", "campusadmin123");
        String userToken = loginAndGetToken("xiaoming", "campus123");

        MvcResult issueResult = mockMvc.perform(post("/api/feedback-issues")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"content\":\"希望增加筛选方式\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.status").value("pending"))
                .andReturn();

        Map<?, ?> issueResponse = objectMapper.readValue(issueResult.getResponse().getContentAsByteArray(), Map.class);
        Map<?, ?> issueData = (Map<?, ?>) issueResponse.get("data");
        String issueId = (String) issueData.get("id");

        mockMvc.perform(post("/api/feedback-issues/" + issueId + "/resolve")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"reply\":\"已收到，我们会在后续版本评估该需求。\",\"addToFaq\":true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.issue.status").value("resolved"))
                .andExpect(jsonPath("$.data.issue.addedToFaq").value(true))
                .andExpect(jsonPath("$.data.faqEntry.question").value("希望增加筛选方式"))
                .andExpect(jsonPath("$.data.faqEntry.answer").value("已收到，我们会在后续版本评估该需求。"));
    }

    private String loginAndGetToken(String username, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk())
                .andReturn();

        Map<?, ?> response = objectMapper.readValue(result.getResponse().getContentAsByteArray(), Map.class);
        Map<?, ?> data = (Map<?, ?>) response.get("data");
        return (String) data.get("token");
    }
}
