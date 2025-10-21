package WestmeathEPA.Pocket_Play.payload.request;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("LoginRequest Unit Tests")
class LoginRequestTest {

    private Validator validator;

    @BeforeEach
    void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    @DisplayName("Should create LoginRequest with valid username and password")
    void shouldCreateLoginRequest_WithValidUsernameAndPassword() {
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername("testuser");
        loginRequest.setPassword("password123");

        Set<ConstraintViolation<LoginRequest>> violations = validator.validate(loginRequest);
        assertTrue(violations.isEmpty(), "LoginRequest should be valid");

        assertEquals("testuser", loginRequest.getUsername());
        assertEquals("password123", loginRequest.getPassword());
    }

    @Test
    @DisplayName("Should fail validation when username is blank")
    void shouldFailValidation_WhenUsernameIsBlank() {
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername(""); // Blank username
        loginRequest.setPassword("password123");

        Set<ConstraintViolation<LoginRequest>> violations = validator.validate(loginRequest);
        assertFalse(violations.isEmpty(), "LoginRequest should not be valid with blank username");
        assertEquals(1, violations.size());
        assertThat(violations).anyMatch(v -> v.getPropertyPath().toString().equals("username") &&
                v.getMessage().equals("must not be blank"));
    }

    @Test
    @DisplayName("Should fail validation when password is blank")
    void shouldFailValidation_WhenPasswordIsBlank() {
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername("testuser");
        loginRequest.setPassword(" "); // Whitespace password

        Set<ConstraintViolation<LoginRequest>> violations = validator.validate(loginRequest);
        assertFalse(violations.isEmpty(), "LoginRequest should not be valid with blank password");
        assertEquals(1, violations.size());
        assertThat(violations).anyMatch(v -> v.getPropertyPath().toString().equals("password") &&
                v.getMessage().equals("must not be blank"));
    }

    @Test
    @DisplayName("Should fail validation when both username and password are blank")
    void shouldFailValidation_WhenBothUsernameAndPasswordAreBlank() {
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername("");
        loginRequest.setPassword("");

        Set<ConstraintViolation<LoginRequest>> violations = validator.validate(loginRequest);
        assertFalse(violations.isEmpty(), "LoginRequest should not be valid with both blank");
        assertEquals(2, violations.size()); // Expecting two violations
    }

    @Test
    @DisplayName("Should handle null username and password gracefully (as blank)")
    void shouldHandleNullUsernameAndPassword() {
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername(null);
        loginRequest.setPassword(null);

        Set<ConstraintViolation<LoginRequest>> violations = validator.validate(loginRequest);
        assertFalse(violations.isEmpty(), "LoginRequest should not be valid with null fields");
        assertEquals(2, violations.size());
        assertThat(violations).anyMatch(v -> v.getPropertyPath().toString().equals("username") &&
                v.getMessage().equals("must not be blank"));
        assertThat(violations).anyMatch(v -> v.getPropertyPath().toString().equals("password") &&
                v.getMessage().equals("must not be blank"));
    }
}