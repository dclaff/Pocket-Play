package WestmeathEPA.Pocket_Play.service;

import WestmeathEPA.Pocket_Play.model.User;
import WestmeathEPA.Pocket_Play.repository.UserRepository;
import WestmeathEPA.Pocket_Play.enums.Roles;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("UserService Tests")
public class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    private User playerUser;
    private User anotherPlayer;
    private User adminUser;

    @BeforeEach
    void setUp() {
        playerUser = new User(1L, "player1", "pass", "player1@example.com", Roles.PLAYER, true, LocalDateTime.now(), LocalDateTime.now());
        anotherPlayer = new User(2L, "player2", "pass", "player2@example.com", Roles.PLAYER, true, LocalDateTime.now(), LocalDateTime.now());
        adminUser = new User(3L, "admin", "adminpass", "admin@example.com", Roles.ADMIN, true, LocalDateTime.now(), LocalDateTime.now());
    }

    // This is a helper method to create a mock Authentication object for our tests
    private Authentication createMockAuthentication(User user) {
        Authentication auth = mock(Authentication.class);
        when(auth.getName()).thenReturn(user.getUsername());
        when(userRepository.findByUsername(user.getUsername())).thenReturn(Optional.of(user));
        return auth;
    }

    @Test
    @DisplayName("Should allow user to update their own profile")
    void updateUser_Success_WhenUpdatingOwnProfile() {
        // Arrange
        Authentication auth = createMockAuthentication(playerUser);
        User updatedDetails = new User();
        updatedDetails.setEmail("new.email@example.com");
        updatedDetails.setUsername(playerUser.getUsername()); // Username cannot be empty

        when(userRepository.findById(playerUser.getId())).thenReturn(Optional.of(playerUser));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act: Call the method with the mock authentication
        User result = userService.updateUser(playerUser.getId(), updatedDetails, auth);

        // Assert
        assertNotNull(result);
        assertEquals("new.email@example.com", result.getEmail());
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    @DisplayName("Should allow ADMIN to update another user's profile")
    void updateUser_Success_ByAdmin() {
        // Arrange
        Authentication auth = createMockAuthentication(adminUser);
        User updatedDetails = new User();
        updatedDetails.setEmail("updated.by.admin@example.com");
        updatedDetails.setUsername(playerUser.getUsername()); // Username cannot be empty
        updatedDetails.setRole(Roles.ORGANIZER); // Admin changes the role

        when(userRepository.findById(playerUser.getId())).thenReturn(Optional.of(playerUser));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        User result = userService.updateUser(playerUser.getId(), updatedDetails, auth);

        // Assert
        assertNotNull(result);
        assertEquals("updated.by.admin@example.com", result.getEmail());
        assertEquals(Roles.ORGANIZER, result.getRole()); // Verify role was changed
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    @DisplayName("Should deny user from updating another user's profile")
    void updateUser_ThrowsAccessDeniedException_ForUnauthorizedUser() {
        // Arrange
        Authentication auth = createMockAuthentication(playerUser); // playerUser is logged in
        User updatedDetails = new User();
        updatedDetails.setEmail("hacker@example.com");

        // Mock finding the user who is about to be updated
        when(userRepository.findById(anotherPlayer.getId())).thenReturn(Optional.of(anotherPlayer));

        // Act & Assert
        // Verify that trying to update anotherPlayer's profile throws an exception
        assertThrows(AccessDeniedException.class, () -> {
            userService.updateUser(anotherPlayer.getId(), updatedDetails, auth);
        });

        // Ensure save was never called
        verify(userRepository, never()).save(any(User.class));
    }
}