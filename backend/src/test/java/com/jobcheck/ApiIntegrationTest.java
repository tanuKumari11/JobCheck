package com.jobcheck;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Starts the whole application with an in-memory database and calls the real API. */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:test;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "app.moderator-password=only-for-this-test"})
@AutoConfigureMockMvc
class ApiIntegrationTest {

    private static final String AUTH = "Authorization";
    private static final String SCAM = "You are selected without interview. Please pay the registration fee of Rs 1,500 today.";

    @Autowired
    private MockMvc mvc;
    @Autowired
    private ObjectMapper json;

    @Test
    void anyoneCanCheckAMessage() throws Exception {
        mvc.perform(post("/api/checks").contentType(MediaType.APPLICATION_JSON).content(body("text", SCAM)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result.level").value("HIGH"))
                .andExpect(jsonPath("$.result.warnings[0].type").value("ASKS_MONEY"));
        mvc.perform(post("/api/checks").contentType(MediaType.APPLICATION_JSON).content(body("text", "hi")))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/checks/contact").contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("company", "TCS", "contact", "hr@tcs-jobs.com"))))
                .andExpect(jsonPath("$.verdict").value("NOT_OFFICIAL"));
        mvc.perform(multipart("/api/checks/pdf").file(new MockMultipartFile("file", "a.pdf", "application/pdf", "hello".getBytes())))
                .andExpect(status().isBadRequest());
    }

    @Test
    void examplesAndStatsAreReady() throws Exception {
        mvc.perform(get("/api/reports")).andExpect(status().isOk())
                .andExpect(jsonPath("$.reports[0].example").exists());
        mvc.perform(get("/api/stats")).andExpect(status().isOk())
                .andExpect(jsonPath("$.tricks[0].total").exists());
        mvc.perform(get("/api/reports").param("search", "LAPTOP deposit").param("trick", "ASKS_MONEY"))
                .andExpect(jsonPath("$.reports.length()").value(1));
        mvc.perform(get("/api/reports").param("search", "%")).andExpect(jsonPath("$.reports.length()").value(0));
    }

    @Test
    void reportIsPublicOnlyAfterTheRealModeratorApprovesIt() throws Exception {
        String user = register("asha_1");
        String text = "Special packing work at home for asha only. First pay 777 rupees kit charges to the agent.";
        mvc.perform(post("/api/reports").contentType(MediaType.APPLICATION_JSON).content(body("text", text)))
                .andExpect(status().isUnauthorized());
        mvc.perform(post("/api/reports").header(AUTH, user).contentType(MediaType.APPLICATION_JSON).content(body("text", text)))
                .andExpect(status().isCreated());
        mvc.perform(get("/api/moderation/reports").header(AUTH, user)).andExpect(status().isForbidden());

        int before = json.readTree(mvc.perform(get("/api/stats")).andReturn().getResponse().getContentAsString())
                .get("reports").asInt();
        String moderator = token("/api/auth/login",
                json.writeValueAsString(Map.of("username", "moderator", "password", "only-for-this-test")));
        JsonNode waiting = json.readTree(mvc.perform(get("/api/moderation/reports").header(AUTH, moderator))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString());
        assertEquals(1, waiting.size());
        String path = "/api/moderation/reports/" + waiting.get(0).get("id").asLong();

        String demo = token("/api/auth/demo-moderator", "{}");
        mvc.perform(patch(path).header(AUTH, demo).contentType(MediaType.APPLICATION_JSON).content("{\"approve\":true}"))
                .andExpect(status().isNotFound());
        mvc.perform(patch(path).header(AUTH, moderator).contentType(MediaType.APPLICATION_JSON).content("{\"approve\":true}"))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/reports")).andExpect(jsonPath("$.reports[0].text").value(text));

        waitForAuditLog(moderator);
        // Without clearing the cache this would still be the old number
        mvc.perform(get("/api/stats")).andExpect(jsonPath("$.reports").value(before + 1));

        String votes = "/api/reports/" + waiting.get(0).get("id").asLong() + "/votes";
        mvc.perform(post(votes)).andExpect(status().isUnauthorized());
        mvc.perform(post(votes).header(AUTH, user)).andExpect(status().isOk()).andExpect(jsonPath("$.votes").value(1));
        mvc.perform(post(votes).header(AUTH, user)).andExpect(status().isConflict());
    }

    @Test
    void usersSeeAndDeleteOnlyTheirOwnChecks() throws Exception {
        String owner = register("owner_1");
        String other = register("other_1");
        JsonNode saved = json.readTree(mvc.perform(post("/api/my/checks").header(AUTH, owner)
                        .contentType(MediaType.APPLICATION_JSON).content(body("text", SCAM)))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString());
        String path = "/api/my/checks/" + saved.get("id").asLong();

        mvc.perform(get("/api/my/checks").header(AUTH, other)).andExpect(jsonPath("$.length()").value(0));
        mvc.perform(delete(path).header(AUTH, other)).andExpect(status().isNotFound());
        mvc.perform(delete(path).header(AUTH, owner)).andExpect(status().isNoContent());
    }

    /** The log is written on another thread, so it may need a moment. */
    private void waitForAuditLog(String moderator) throws Exception {
        for (int i = 0; i < 50; i++) {
            String logs = mvc.perform(get("/api/moderation/log").header(AUTH, moderator))
                    .andReturn().getResponse().getContentAsString();
            if (logs.contains("Approved report")) {
                return;
            }
            Thread.sleep(100);
        }
        throw new AssertionError("The audit log was not written");
    }

    private String register(String username) throws Exception {
        return token("/api/auth/register",
                json.writeValueAsString(Map.of("username", username, "password", "a-long-password")));
    }

    private String token(String path, String content) throws Exception {
        String response = mvc.perform(post(path).contentType(MediaType.APPLICATION_JSON).content(content))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return "Bearer " + json.readTree(response).get("token").asText();
    }

    private String body(String key, String value) throws Exception {
        return json.writeValueAsString(Map.of(key, value));
    }
}
