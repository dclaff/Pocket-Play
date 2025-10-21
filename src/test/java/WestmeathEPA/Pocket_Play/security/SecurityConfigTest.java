package WestmeathEPA.Pocket_Play.security;

import WestmeathEPA.Pocket_Play.model.Competition;
import WestmeathEPA.Pocket_Play.model.User;
import WestmeathEPA.Pocket_Play.enums.*;
import WestmeathEPA.Pocket_Play.service.CompetitionService;
import WestmeathEPA.Pocket_Play.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class SecurityConfigTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private UserService userService;

    @MockBean
    private CompetitionService competitionService;

    private Competition validCompetition;

    @BeforeEach
    void setUp() {
        objectMapper.findAndRegisterModules();
        validCompetition = new Competition(1L, "Valid Comp", CompetitionType.KNOCKOUT, CompetitionStatus.PLANNED,
                LocalDateTime.now().plusDays(1), LocalDateTime.now().plusMonths(1), null, null);
    }

    @Test
    @DisplayName("Public POST endpoints should be permitted when unauthenticated")
    void publicEndpoints_ShouldBePermitted_WhenUnauthenticated() throws Exception {
        when(userService.createUser(any(User.class))).thenThrow(new IllegalArgumentException("Validation failed"));

        mockMvc.perform(post("/api/users").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"newuser\",\"passwordHash\":\"password\",\"email\":\"new@user.com\",\"role\":\"PLAYER\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Secured GET endpoints should be unauthorized when unauthenticated")
    void securedEndpoints_ShouldBeUnauthorized_WhenUnauthenticated() throws Exception {
        mockMvc.perform(get("/api/competitions"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Secured GET endpoint should be accessible when authenticated with a valid role")
    @WithMockUser(roles = "PLAYER")
    void securedGetEndpoint_ShouldBeAccessible_WhenAuthenticated() throws Exception {
        mockMvc.perform(get("/api/competitions"))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Secured POST endpoint should be forbidden when authenticated without proper role")
    @WithMockUser(roles = "PLAYER")
    void securedPostEndpoint_ShouldBeForbidden_WhenAuthenticatedWithoutProperRole() throws Exception {
        mockMvc.perform(post("/api/competitions").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validCompetition))) // FIX: Send a valid body
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Secured POST endpoint should be accessible when authenticated with proper role")
    @WithMockUser(roles = "ADMIN")
    void securedPostEndpoint_ShouldBeAccessible_WhenAuthenticatedWithProperRole() throws Exception {
        when(competitionService.createCompetition(any(Competition.class))).thenReturn(validCompetition);

        mockMvc.perform(post("/api/competitions").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validCompetition))) // FIX: Send a valid body
                .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("Should return correct CORS headers for a preflight request from an allowed origin")
    void whenPreflightRequestFromAllowedOrigin_thenReturnsCorsHeaders() throws Exception {
        mockMvc.perform(options("/api/competitions") // FIX: Use the OPTIONS method
                        .header("Origin", "http://localhost:5173")
                        .header("Access-Control-Request-Method", "PUT")) // Simulate a PUT request
                .andExpect(status().isOk()) // Preflight requests should return 200 OK
                .andExpect(header().exists("Access-Control-Allow-Origin"))
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5173"))
                .andExpect(header().string("Access-Control-Allow-Methods", "GET,POST,PUT,PATCH,DELETE,OPTIONS"));
    }
}