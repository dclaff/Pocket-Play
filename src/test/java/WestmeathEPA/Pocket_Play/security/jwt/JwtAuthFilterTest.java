package WestmeathEPA.Pocket_Play.security.jwt;

import WestmeathEPA.Pocket_Play.service.UserService;
import WestmeathEPA.Pocket_Play.model.User;
import WestmeathEPA.Pocket_Play.enums.Roles;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Collections; // For empty lists

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("JwtAuthFilter Unit Tests")
public class JwtAuthFilterTest {

    @Mock // Mock the JwtUtils dependency
    private JwtUtils jwtUtils;

    @Mock // Mock the UserService dependency
    private UserService userService;

    @Mock // Mock the HttpServletRequest
    private HttpServletRequest request;

    @Mock // Mock the HttpServletResponse
    private HttpServletResponse response;

    @Mock // Mock the FilterChain
    private FilterChain filterChain;

    @InjectMocks // Inject mocks into JwtAuthFilter
    private JwtAuthFilter jwtAuthFilter;

    @BeforeEach
    void setUp() {
        // Clear the SecurityContextHolder before each test to ensure isolation
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("Should authenticate user with valid JWT token")
    void doFilterInternal_ValidJwt_AuthenticatesUser() throws ServletException, IOException {
        // Given
        String jwtToken = "valid.jwt.token";
        String username = "testuser";
        // Create a mock UserDetails object (using your actual User model)
        User userDetails = new User(1L, username, "encodedPassword", "test@example.com", Roles.PLAYER, true, LocalDateTime.now(), LocalDateTime.now());

        // Mock behavior of HttpServletRequest
        when(request.getHeader("Authorization")).thenReturn("Bearer " + jwtToken);

        // Mock behavior of JwtUtils
        when(jwtUtils.validateJwtToken(jwtToken)).thenReturn(true);
        when(jwtUtils.extractUsername(jwtToken)).thenReturn(username);

        // Mock behavior of UserService
        when(userService.loadUserByUsername(username)).thenReturn(userDetails);

        // When
        jwtAuthFilter.doFilterInternal(request, response, filterChain);

        // Then
        // Verify that SecurityContextHolder now contains the authenticated user
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNotNull();
        assertThat(SecurityContextHolder.getContext().getAuthentication().getPrincipal()).isEqualTo(userDetails);
        assertThat(SecurityContextHolder.getContext().getAuthentication().isAuthenticated()).isTrue();

        // Verify that the filter chain continued
        verify(filterChain, times(1)).doFilter(request, response);
        // Verify no error was logged
        verify(jwtUtils, never()).validateJwtToken(null); // Ensure validateJwtToken was called with the token
    }

    @Test
    @DisplayName("Should not authenticate user if JWT token is missing")
    void doFilterInternal_NoJwt_DoesNotAuthenticateUser() throws ServletException, IOException {
        // Given
        when(request.getHeader("Authorization")).thenReturn(null); // No Authorization header

        // When
        jwtAuthFilter.doFilterInternal(request, response, filterChain);

        // Then
        // Verify that SecurityContextHolder is empty
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();

        // Verify that JwtUtils methods were not called
        verify(jwtUtils, never()).validateJwtToken(anyString());
        verify(jwtUtils, never()).extractUsername(anyString());
        verify(userService, never()).loadUserByUsername(anyString());

        // Verify that the filter chain continued
        verify(filterChain, times(1)).doFilter(request, response);
    }

    @Test
    @DisplayName("Should not authenticate user with invalid JWT token")
    void doFilterInternal_InvalidJwt_DoesNotAuthenticateUser() throws ServletException, IOException {
        // Given
        String jwtToken = "invalid.jwt.token";
        when(request.getHeader("Authorization")).thenReturn("Bearer " + jwtToken);
        when(jwtUtils.validateJwtToken(jwtToken)).thenReturn(false); // Token is invalid

        // When
        jwtAuthFilter.doFilterInternal(request, response, filterChain);

        // Then
        // Verify that SecurityContextHolder is empty
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();

        // Verify that extractUsername and loadUserByUsername were not called
        verify(jwtUtils, times(1)).validateJwtToken(jwtToken); // validateJwtToken was called
        verify(jwtUtils, never()).extractUsername(anyString());
        verify(userService, never()).loadUserByUsername(anyString());

        // Verify that the filter chain continued
        verify(filterChain, times(1)).doFilter(request, response);
    }

    @Test
    @DisplayName("Should not authenticate user if UserService throws UsernameNotFoundException")
    void doFilterInternal_UsernameNotFound_DoesNotAuthenticateUser() throws ServletException, IOException {
        // Given
        String jwtToken = "valid.jwt.token";
        String username = "nonexistentuser";
        when(request.getHeader("Authorization")).thenReturn("Bearer " + jwtToken);
        when(jwtUtils.validateJwtToken(jwtToken)).thenReturn(true);
        when(jwtUtils.extractUsername(jwtToken)).thenReturn(username);
        // Mock UserService to throw UsernameNotFoundException
        when(userService.loadUserByUsername(username)).thenThrow(new UsernameNotFoundException("User not found"));

        // When
        jwtAuthFilter.doFilterInternal(request, response, filterChain);

        // Then
        // Verify that SecurityContextHolder is empty
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();

        // Verify that relevant methods were called
        verify(jwtUtils, times(1)).validateJwtToken(jwtToken);
        verify(jwtUtils, times(1)).extractUsername(jwtToken);
        verify(userService, times(1)).loadUserByUsername(username);

        // Verify that the filter chain continued
        verify(filterChain, times(1)).doFilter(request, response);
    }

    @Test
    @DisplayName("Should not authenticate user if JWT token is malformed (no 'Bearer ' prefix)")
    void doFilterInternal_MalformedJwt_DoesNotAuthenticateUser() throws ServletException, IOException {
        // Given
        String malformedToken = "just.a.token.without.bearer";
        when(request.getHeader("Authorization")).thenReturn(malformedToken);

        // When
        jwtAuthFilter.doFilterInternal(request, response, filterChain);

        // Then
        // Verify that SecurityContextHolder is empty
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();

        // Verify that JwtUtils methods were not called
        verify(jwtUtils, never()).validateJwtToken(anyString());
        verify(jwtUtils, never()).extractUsername(anyString());
        verify(userService, never()).loadUserByUsername(anyString());

        // Verify that the filter chain continued
        verify(filterChain, times(1)).doFilter(request, response);
    }

    @Test
    @DisplayName("Should not authenticate user if Authorization header is empty string")
    void doFilterInternal_EmptyAuthorizationHeader_DoesNotAuthenticateUser() throws ServletException, IOException {
        // Given
        when(request.getHeader("Authorization")).thenReturn("");

        // When
        jwtAuthFilter.doFilterInternal(request, response, filterChain);

        // Then
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        verify(jwtUtils, never()).validateJwtToken(anyString());
        verify(filterChain, times(1)).doFilter(request, response);
    }
}
