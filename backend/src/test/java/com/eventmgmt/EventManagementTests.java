package com.eventmgmt;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.json.JsonMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class EventManagementTests {

    private static final JsonMapper JSON = JsonMapper.builder().build();

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void resetDatabase() {
        jdbcTemplate.execute("DELETE FROM registrations");
        jdbcTemplate.execute("DELETE FROM students");
        jdbcTemplate.execute("DELETE FROM events");
    }

    @Test
    void contextAndKubernetesHealthProbesWork() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("UP")));

        mockMvc.perform(get("/actuator/health/liveness"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("UP")));

        mockMvc.perform(get("/actuator/health/readiness"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("UP")));
    }

    @Test
    void createListCapacityDefaultsAndDeleteEventFlow() throws Exception {
        // Missing name fails validation with 400
        mockMvc.perform(post("/api/events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"venue\":\"Hall A\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error", is("'name' is required")));

        // Create event with defaults for date/venue/capacity
        MvcResult defaultRes = mockMvc.perform(post("/api/events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Tech Fest\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success", is(true)))
                .andReturn();

        int eventId = JSON.readTree(defaultRes.getResponse().getContentAsString()).get("id").asInt();

        // List events includes registeredCount = 0 and applied defaults
        mockMvc.perform(get("/api/events"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name", is("Tech Fest")))
                .andExpect(jsonPath("$[0].venue", is("Main Auditorium")))
                .andExpect(jsonPath("$[0].capacity", is(100)))
                .andExpect(jsonPath("$[0].registeredCount", is(0)));

        // Capacity endpoint
        mockMvc.perform(get("/api/events/" + eventId + "/capacity"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total", is(100)))
                .andExpect(jsonPath("$.registered", is(0)))
                .andExpect(jsonPath("$.remaining", is(100)));

        // Delete event
        mockMvc.perform(delete("/api/events/" + eventId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)));

        mockMvc.perform(get("/api/events/" + eventId))
                .andExpect(status().isNotFound());
    }

    @Test
    void registrationFilteringDuplicatePreventionCapacityAndCancelFlow() throws Exception {
        // Create two events: event 1 with capacity 1, event 2 with capacity 50
        MvcResult e1Res = mockMvc.perform(post("/api/events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"AI Summit\",\"capacity\":1}"))
                .andExpect(status().isCreated())
                .andReturn();
        int event1Id = JSON.readTree(e1Res.getResponse().getContentAsString()).get("id").asInt();

        MvcResult e2Res = mockMvc.perform(post("/api/events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Robotics\",\"capacity\":50}"))
                .andExpect(status().isCreated())
                .andReturn();
        int event2Id = JSON.readTree(e2Res.getResponse().getContentAsString()).get("id").asInt();

        // Register first student in Event 1
        MvcResult regRes = mockMvc.perform(post("/api/registrations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"eventId\":" + event1Id + ",\"studentName\":\"Varun\",\"email\":\"Varun@College.edu\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success", is(true)))
                .andReturn();
        int regId = JSON.readTree(regRes.getResponse().getContentAsString()).get("registrationId").asInt();

        // Capacity endpoint reflects 1 registered, 0 remaining
        mockMvc.perform(get("/api/events/" + event1Id + "/capacity"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.registered", is(1)))
                .andExpect(jsonPath("$.remaining", is(0)));

        // Filter registrations by eventId=event1Id vs event2Id
        mockMvc.perform(get("/api/registrations?eventId=" + event1Id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].studentName", is("Varun")))
                .andExpect(jsonPath("$[0].email", is("varun@college.edu")))
                .andExpect(jsonPath("$[0].eventName", is("AI Summit")));

        mockMvc.perform(get("/api/registrations?eventId=" + event2Id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        // Invalid non-numeric eventId returns 400
        mockMvc.perform(get("/api/registrations?eventId=abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error", is("'eventId' must be a number")));

        // Duplicate registration returns 409
        mockMvc.perform(post("/api/registrations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"eventId\":" + event1Id + ",\"studentName\":\"Varun\",\"email\":\"varun@college.edu\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error", containsString("already registered")));

        // Another student hits capacity limit (409)
        mockMvc.perform(post("/api/registrations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"eventId\":" + event1Id + ",\"studentName\":\"Priya\",\"email\":\"priya@college.edu\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error", containsString("full capacity")));

        // Cancel registration restores capacity and drops registeredCount to 0
        mockMvc.perform(delete("/api/registrations/" + regId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)));

        mockMvc.perform(get("/api/events/" + event1Id + "/capacity"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.registered", is(0)))
                .andExpect(jsonPath("$.remaining", is(1)));

        // Dashboard stats reflect updates
        mockMvc.perform(get("/api/dashboard"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalEvents", is(2)))
                .andExpect(jsonPath("$.totalStudents", is(1)))
                .andExpect(jsonPath("$.totalRegistrations", is(0)))
                .andExpect(jsonPath("$.recentEvents", hasSize(2)));
    }

    @Test
    void studentCreationAndDuplicateEmailHandling() throws Exception {
        mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Alice\",\"email\":\"alice@college.edu\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success", is(true)));

        mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Alice Duplicate\",\"email\":\"ALICE@college.edu\"}"))
                .andExpect(status().isConflict());

        mockMvc.perform(get("/api/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].email", is("alice@college.edu")));
    }
}
