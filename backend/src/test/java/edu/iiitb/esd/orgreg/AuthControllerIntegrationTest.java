package edu.iiitb.esd.orgreg;

import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import edu.iiitb.esd.orgreg.exception.UnauthorizedException;
import edu.iiitb.esd.orgreg.security.GoogleTokenVerifier;
import edu.iiitb.esd.orgreg.security.GoogleTokenVerifier.GoogleUserClaims;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
@Import(AuthControllerIntegrationTest.StubGoogleVerifierConfig.class)
class AuthControllerIntegrationTest {

    @TestConfiguration
    static class StubGoogleVerifierConfig {

        @Bean
        @Primary
        GoogleTokenVerifier stubGoogleTokenVerifier() {
            return idToken -> switch (idToken) {
                case "valid-admin-token" ->
                        new GoogleUserClaims("outreach.admin@iiitb.ac.in", "Ananya Rao", true, "sub-1");
                case "valid-guest-token" ->
                        new GoogleUserClaims("guest.reader@example.com", "Guest Reader", true, "sub-2");
                default -> throw new UnauthorizedException("Invalid Google ID token");
            };
        }
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void authConfigExposesDevLoginAndGoogleStatus() throws Exception {
        mockMvc.perform(get("/api/auth/config"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.googleEnabled", is(false)))
                .andExpect(jsonPath("$.devLoginEnabled", is(true)));
    }

    @Test
    void devLoginIssuesAdminAndUserTokensAndFetchesProfile() throws Exception {
        MvcResult adminLogin = mockMvc.perform(post("/api/auth/dev-login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("email", "outreach.admin@iiitb.ac.in"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken", notNullValue()))
                .andExpect(jsonPath("$.user.role", is("ADMIN")))
                .andExpect(jsonPath("$.user.department", is("Outreach")))
                .andReturn();

        JsonNode adminJson = objectMapper.readTree(adminLogin.getResponse().getContentAsString());
        String adminToken = adminJson.get("accessToken").asText();

        mockMvc.perform(get("/api/users/me")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email", is("outreach.admin@iiitb.ac.in")))
                .andExpect(jsonPath("$.role", is("ADMIN")));

        mockMvc.perform(post("/api/auth/dev-login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("email", "user.viewer@iiitb.ac.in"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user.role", is("USER")))
                .andExpect(jsonPath("$.user.department", is("Academics")));
    }

    @Test
    void devLoginRejectsUnknownAccountWith401() throws Exception {
        mockMvc.perform(post("/api/auth/dev-login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("email", "intruder@iiitb.ac.in"))))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status", is(401)));
    }

    @Test
    void googleLoginMapsOutreachAdminAndStandardGuestUserAndHandlesInvalidToken() throws Exception {
        mockMvc.perform(post("/api/auth/google")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("idToken", "valid-admin-token"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user.role", is("ADMIN")));

        mockMvc.perform(post("/api/auth/google")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("idToken", "valid-guest-token"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user.email", is("guest.reader@example.com")))
                .andExpect(jsonPath("$.user.role", is("USER")));

        mockMvc.perform(post("/api/auth/google")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("idToken", "bad-token"))))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status", is(401)));
    }
}
