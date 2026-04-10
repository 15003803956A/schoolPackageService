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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Sql(scripts = {"/test-reset.sql", "/data.sql"}, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
class TaskApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void listTasksReturnsSeededTasksSortedByCreatedAtDesc() throws Exception {
        mockMvc.perform(get("/api/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data", hasSize(3)))
                .andExpect(jsonPath("$.data[0].id").value("task_open_library"))
                .andExpect(jsonPath("$.data[1].id").value("task_claimed_dorm"))
                .andExpect(jsonPath("$.data[2].id").value("task_completed_lab"));
    }

    @Test
    void getTaskReturnsDetail() throws Exception {
        mockMvc.perform(get("/api/tasks/task_open_library"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.id").value("task_open_library"))
                .andExpect(jsonPath("$.data.pickupCode").value("XM3286"));
    }

    @Test
    void createTaskRequiresAuthentication() throws Exception {
        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"南门代取\",\"pickupLocation\":\"东区站点\",\"pickupCode\":\"A1286\",\"deliveryLocation\":\"5号宿舍\",\"contact\":\"微信：test\",\"deadline\":\"2026-04-09T18:00:00\",\"reward\":6,\"description\":\"顺路带一下\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value(401))
                .andExpect(jsonPath("$.message").value("请先登录后再操作"));
    }

    @Test
    void createTaskPublishesOpenTaskForCurrentUser() throws Exception {
        String token = loginAndGetToken("xiaoming", "campus123");

        mockMvc.perform(post("/api/tasks")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"南门代取\",\"pickupLocation\":\"东区站点\",\"pickupCode\":\"A1286\",\"deliveryLocation\":\"5号宿舍\",\"contact\":\"微信：test\",\"deadline\":\"2026-04-09T18:00:00\",\"reward\":6,\"description\":\"顺路带一下\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.message").value("任务发布成功"))
                .andExpect(jsonPath("$.data.status").value("open"))
                .andExpect(jsonPath("$.data.publisherId").value("user_demo_xiaoming"))
                .andExpect(jsonPath("$.data.publisherName").value("xiaoming"));
    }

    @Test
    void claimRejectsOwnTask() throws Exception {
        String token = loginAndGetToken("xiaoming", "campus123");

        mockMvc.perform(post("/api/tasks/task_open_library/claim")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value("不能接取自己发布的任务"));
    }

    @Test
    void claimAllowsAnotherUserOnOpenTask() throws Exception {
        String token = loginAndGetToken("xiaohong", "campus123");

        mockMvc.perform(post("/api/tasks/task_open_library/claim")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.status").value("claimed"))
                .andExpect(jsonPath("$.data.assigneeId").value("user_demo_xiaohong"))
                .andExpect(jsonPath("$.data.assigneeName").value("xiaohong"));
    }

    @Test
    void completeRejectsNonAssignee() throws Exception {
        String token = loginAndGetToken("xiaohong", "campus123");

        mockMvc.perform(post("/api/tasks/task_claimed_dorm/complete")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value(403))
                .andExpect(jsonPath("$.message").value("只有接单人可以标记完成"));
    }

    @Test
    void deleteRejectsClaimedTaskForNormalPublisher() throws Exception {
        String token = loginAndGetToken("xiaohong", "campus123");

        mockMvc.perform(delete("/api/tasks/task_claimed_dorm")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value("任务已被接取，当前不能删除"));
    }

    @Test
    void adminCanUpdateDeleteAndForceCompleteTasks() throws Exception {
        String token = loginAndGetToken("admin", "campusadmin123");

        mockMvc.perform(put("/api/tasks/task_open_library")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"更新后的标题\",\"reward\":8}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.title").value("更新后的标题"))
                .andExpect(jsonPath("$.data.reward").value(8));

        mockMvc.perform(post("/api/tasks/task_open_library/force-complete")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.status").value("completed"))
                .andExpect(jsonPath("$.data.assigneeName").value("admin"));

        mockMvc.perform(delete("/api/tasks/task_claimed_dorm")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data").value(true));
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
