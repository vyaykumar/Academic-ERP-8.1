package edu.iiitb.esd.orgreg;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
class OrganisationControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String loginAs(String email) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/dev-login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("email", email))))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
        return root.get("accessToken").asText();
    }

    @Test
    void unauthenticatedRequestsReceive401ApiError() throws Exception {
        mockMvc.perform(get("/api/organisations"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status", is(401)));
    }

    @Test
    void adminCrudSearchAndCascadeDeleteWorkflow() throws Exception {
        String adminToken = loginAs("outreach.admin@iiitb.ac.in");

        Map<String, Object> createPayload = Map.of(
                "name", "Polaris Quantum Labs",
                "address", "Indiranagar 100 Feet Road, Bengaluru 560038",
                "hrContacts", List.of(
                        Map.of(
                                "firstName", "Asha",
                                "lastName", "Bhat",
                                "email", "asha.bhat@polaris.example",
                                "contactNumber", "+91-98450-99111"
                        ),
                        Map.of(
                                "firstName", "Vikram",
                                "lastName", "Iyer",
                                "email", "vikram.iyer@polaris.example",
                                "contactNumber", "+91-98450-99222"
                        )
                )
        );

        MvcResult created = mockMvc.perform(post("/api/organisations")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createPayload)))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.name", is("Polaris Quantum Labs")))
                .andExpect(jsonPath("$.hrContacts", hasSize(2)))
                .andReturn();

        long createdId = objectMapper.readTree(created.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(get("/api/organisations")
                        .param("q", "asha.bhat@polaris.example")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id", is((int) createdId)));

        Map<String, Object> updatePayload = Map.of(
                "name", "Polaris Quantum Systems",
                "address", "Koramangala 4th Block, Bengaluru 560034",
                "hrContacts", List.of(
                        Map.of(
                                "firstName", "Asha",
                                "lastName", "Bhat",
                                "email", "asha.bhat@polaris.example",
                                "contactNumber", "+91-98450-99333"
                        )
                )
        );

        mockMvc.perform(put("/api/organisations/{id}", createdId)
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatePayload)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("Polaris Quantum Systems")))
                .andExpect(jsonPath("$.hrContacts", hasSize(1)))
                .andExpect(jsonPath("$.hrContacts[0].contactNumber", is("+91-98450-99333")));

        mockMvc.perform(delete("/api/organisations/{id}", createdId)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/organisations/{id}", createdId)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)));
    }

    @Test
    void regularUserCanViewButReceives403OnMutations() throws Exception {
        String userToken = loginAs("user.viewer@iiitb.ac.in");

        mockMvc.perform(get("/api/organisations")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(3))));

        Map<String, Object> payload = Map.of(
                "name", "Blocked Org",
                "address", "MG Road, Bengaluru",
                "hrContacts", List.of(Map.of(
                        "firstName", "Neha",
                        "lastName", "Jain",
                        "email", "neha@blocked.example",
                        "contactNumber", "+91-90000-00001"
                ))
        );

        mockMvc.perform(post("/api/organisations")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status", is(403)));

        mockMvc.perform(delete("/api/organisations/1")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status", is(403)));
    }

    @Test
    void validationDuplicateOrgAndDuplicateHrEmailsReturnStructuredErrors() throws Exception {
        String adminToken = loginAs("outreach.admin@iiitb.ac.in");

        Map<String, Object> invalidPayload = Map.of(
                "name", "",
                "address", "",
                "hrContacts", List.of()
        );

        mockMvc.perform(post("/api/organisations")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidPayload)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.fieldErrors.name", notNullValue()))
                .andExpect(jsonPath("$.fieldErrors.address", notNullValue()));

        Map<String, Object> duplicateOrgPayload = Map.of(
                "name", "vertex analytics pvt ltd",
                "address", "Bengaluru",
                "hrContacts", List.of(Map.of(
                        "firstName", "Test",
                        "lastName", "Hr",
                        "email", "test@vertex.example",
                        "contactNumber", "+91-91111-11111"
                ))
        );

        mockMvc.perform(post("/api/organisations")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(duplicateOrgPayload)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status", is(409)));

        Map<String, Object> duplicateHrPayload = Map.of(
                "name", "Unique Org Name For Dup HR Test",
                "address", "Bengaluru",
                "hrContacts", List.of(
                        Map.of("firstName", "A", "lastName", "One", "email", "same@org.example"),
                        Map.of("firstName", "B", "lastName", "Two", "email", "SAME@org.example")
                )
        );

        mockMvc.perform(post("/api/organisations")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(duplicateHrPayload)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)));
    }
}
