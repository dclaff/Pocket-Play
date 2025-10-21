package WestmeathEPA.Pocket_Play.payload.response;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

@DisplayName("JwtResponse Unit Tests")
class JwtResponseTest {

    @Test
    @DisplayName("Should create JwtResponse with all fields correctly set by constructor")
    void shouldCreateJwtResponse_WithConstructor() {
        String token = "sampleAccessToken";
        Long id = 1L;
        String username = "testuser";
        String email = "test@example.com";
        List<String> roles = Arrays.asList("ROLE_PLAYER", "ROLE_ADMIN");

        JwtResponse jwtResponse = new JwtResponse(token, id, username, email, roles);

        assertEquals(token, jwtResponse.getToken());
        assertEquals("Bearer", jwtResponse.getType()); // Verify default type
        assertEquals(id, jwtResponse.getId());
        assertEquals(username, jwtResponse.getUsername());
        assertEquals(email, jwtResponse.getEmail());
        assertEquals(roles, jwtResponse.getRoles());
    }

    @Test
    @DisplayName("Should allow setting fields using setters")
    void shouldAllowSettingFields_WithSetters() {
        JwtResponse jwtResponse = new JwtResponse(null, null, null, null, null);

        String newToken = "anotherAccessToken";
        Long newId = 2L;
        String newUsername = "anotheruser";
        String newEmail = "another@example.com";
        List<String> newRoles = Arrays.asList("ROLE_MODERATOR");

        jwtResponse.setToken(newToken);
        jwtResponse.setId(newId);
        jwtResponse.setUsername(newUsername);
        jwtResponse.setEmail(newEmail);
        jwtResponse.setRoles(newRoles);

        assertEquals(newToken, jwtResponse.getToken());
        assertEquals("Bearer", jwtResponse.getType()); // Type should remain default
        assertEquals(newId, jwtResponse.getId());
        assertEquals(newUsername, jwtResponse.getUsername());
        assertEquals(newEmail, jwtResponse.getEmail());
        assertEquals(newRoles, jwtResponse.getRoles());
    }

    @Test
    @DisplayName("Default type should always be 'Bearer'")
    void defaultType_ShouldBeBearer() {
        JwtResponse jwtResponse = new JwtResponse("token", 1L, "user", "email", Arrays.asList("ROLE_USER"));
        assertEquals("Bearer", jwtResponse.getType());

        // Even if explicitly set, it's typically overridden by the default.
        // If your Lombok @Data allows setting type, ensure it's not inadvertently changed.
        // Given `private String type = "Bearer";`, it's a default initializer.
        // If a setter for 'type' exists, you might test its behavior.
        // For standard DTO, often no setter for 'type' is provided if it's a fixed value.
    }

    @Test
    @DisplayName("Should handle null roles list gracefully")
    void shouldHandleNullRolesList() {
        JwtResponse jwtResponse = new JwtResponse("token", 1L, "user", "email", null);
        assertThat(jwtResponse.getRoles()).isNull();
    }
}