package WestmeathEPA.Pocket_Play.controller.auth;

import WestmeathEPA.Pocket_Play.model.User;
import WestmeathEPA.Pocket_Play.enums.Roles;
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
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    // We mock the AuthenticationManager to control the outcome of the authentication attempt
    @MockBean
    private AuthenticationManager authenticationManager;

    // We also need the UserService mock to resolve the UserDetailsService conflict
    @MockBean
    private UserService userService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User(1L, "testuser", "encodedPassword", "test@example.com", Roles.PLAYER, true, LocalDateTime.now(), LocalDateTime.now());
    }

    @Test
    @DisplayName("Should return JWT on successful authentication")
    void authenticateUser_Success() throws Exception {
        // Arrange
        String loginRequestJson = "{\"username\":\"testuser\",\"password\":\"password\"}";

        // When authenticationManager.authenticate is called, return a valid Authentication object
        Authentication successfulAuth = new UsernamePasswordAuthenticationToken(testUser, null, testUser.getAuthorities());
        when(authenticationManager.authenticate(any())).thenReturn(successfulAuth);

        // Act & Assert
        mockMvc.perform(post("/api/auth/login")
                        .with(csrf()) // CSRF is often required even for auth endpoints in tests
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginRequestJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.username").value("testuser"))
                .andExpect(jsonPath("$.roles[0]").value("ROLE_PLAYER"));
    }

    @Test
    @DisplayName("Should return 401 Unauthorized on failed authentication")
    void authenticateUser_Failure_BadCredentials() throws Exception {
        // Arrange
        String loginRequestJson = "{\"username\":\"testuser\",\"password\":\"wrongpassword\"}";

        // When authenticationManager.authenticate is called, simulate a failure
        when(authenticationManager.authenticate(any()))
                .thenThrow(new BadCredentialsException("Invalid credentials"));

        // Act & Assert
        mockMvc.perform(post("/api/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginRequestJson))
                .andExpect(status().isUnauthorized());
    }
}