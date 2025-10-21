package WestmeathEPA.Pocket_Play.controller;

import WestmeathEPA.Pocket_Play.model.User;
import WestmeathEPA.Pocket_Play.service.UserService;
import WestmeathEPA.Pocket_Play.enums.Roles;
import WestmeathEPA.Pocket_Play.exception.ResourceNotFoundException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("UserController Integration Tests with MockMVC")
public class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private UserService userService;

    private User user1;
    private User user2;

    @BeforeEach
    void setUp() {
        objectMapper.findAndRegisterModules();
        user1 = new User(1L, "testuser1", "User1Pass!", "user1@example.com", Roles.PLAYER, true, LocalDateTime.now(), LocalDateTime.now());
        user2 = new User(2L, "testuser2", "User2Pass!", "user2@example.com", Roles.ORGANIZER, true, LocalDateTime.now(), LocalDateTime.now());
    }

    // --- Test Cases for createUser (POST /api/users) ---
    @Test
    @DisplayName("Should create a new user successfully (public registration)")
    void createUser_Success() throws Exception {
        when(userService.createUser(any(User.class))).thenReturn(user1);

        String validUserJson = "{\"username\":\"testuser1\",\"passwordHash\":\"User1Pass!\",\"email\":\"user1@example.com\",\"role\":\"PLAYER\"}";

        mockMvc.perform(post("/api/users")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validUserJson))
                .andExpect(status().isCreated());
    }

    // --- Test Cases for updateUser (PUT /api/users/{id}) ---
    @Test
    @DisplayName("Should update an existing user successfully by ADMIN role")
    @WithMockUser(roles = "ADMIN")
    void updateUser_Success_ByAdmin() throws Exception {
        when(userService.updateUser(eq(1L), any(User.class), any(Authentication.class))).thenReturn(user1);

        String validUserJson = "{\"username\":\"testuser1\",\"passwordHash\":\"User1Pass!\",\"email\":\"user1@example.com\",\"role\":\"PLAYER\"}";

        mockMvc.perform(put("/api/users/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validUserJson))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Should update own user profile successfully by PLAYER role")
    @WithMockUser(username = "testuser1", roles = "PLAYER")
    void updateUser_Success_ByPlayer_OwnProfile() throws Exception {
        when(userService.updateUser(eq(1L), any(User.class), any(Authentication.class))).thenReturn(user1);

        String validUserJson = "{\"username\":\"testuser1\",\"passwordHash\":\"User1Pass!\",\"email\":\"user1@example.com\",\"role\":\"PLAYER\"}";

        mockMvc.perform(put("/api/users/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validUserJson))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Should return 403 Forbidden for PLAYER trying to update another user's profile")
    @WithMockUser(username = "testuser1", roles = "PLAYER")
    void updateUser_Forbidden_AnotherUser_ByPlayer() throws Exception {
        when(userService.updateUser(eq(2L), any(User.class), any(Authentication.class)))
                .thenThrow(new AccessDeniedException("Access Denied"));

        String validUserJson = "{\"username\":\"testuser2\",\"passwordHash\":\"User2Pass!\",\"email\":\"user2@example.com\",\"role\":\"ORGANIZER\"}";

        mockMvc.perform(put("/api/users/2")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validUserJson))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Should return 404 if user not found during update")
    @WithMockUser(roles = "ADMIN")
    void updateUser_NotFound_ReturnsNotFound() throws Exception {
        when(userService.updateUser(eq(99L), any(User.class), any(Authentication.class)))
                .thenThrow(new ResourceNotFoundException("Not Found"));

        String validUserJson = "{\"username\":\"testuser1\",\"passwordHash\":\"User1Pass!\",\"email\":\"user1@example.com\",\"role\":\"PLAYER\"}";

        mockMvc.perform(put("/api/users/99")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validUserJson))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Should return 400 if user creation fails due to duplicate username")
    void createUser_DuplicateUsername_ReturnsBadRequest() throws Exception {
        when(userService.createUser(any(User.class))).thenThrow(new IllegalArgumentException("Username 'testuser1' already exists."));
        String validUserJson = "{\"username\":\"testuser1\",\"passwordHash\":\"User1Pass!\",\"email\":\"user1@example.com\",\"role\":\"PLAYER\"}";
        mockMvc.perform(post("/api/users")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validUserJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should return a list of all users for ADMIN role")
    @WithMockUser(roles = "ADMIN")
    void getAllUsers_ReturnsListOfUsers_ByAdmin() throws Exception {
        when(userService.findAllUsers()).thenReturn(Arrays.asList(user1, user2));
        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(2));
    }

    @Test
    @DisplayName("Should return 403 Forbidden for non-ADMIN trying to get all users")
    @WithMockUser(roles = "PLAYER")
    void getAllUsers_Forbidden_ByPlayer() throws Exception {
        mockMvc.perform(get("/api/users"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Should return empty list if no users exist (for ADMIN role)")
    @WithMockUser(roles = "ADMIN")
    void getAllUsers_NoUsers_ReturnsEmptyList() throws Exception {
        when(userService.findAllUsers()).thenReturn(Collections.emptyList());
        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(0));
    }

    @Test
    @DisplayName("Should return a user by ID for ADMIN role")
    @WithMockUser(roles = "ADMIN")
    void getUserById_Found_ReturnsUser_ByAdmin() throws Exception {
        when(userService.findUserById(1L)).thenReturn(user1);
        mockMvc.perform(get("/api/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("testuser1"));
    }

    @Test
    @DisplayName("Should return own user profile for PLAYER role")
    @WithMockUser(username = "testuser1", roles = "PLAYER")
    void getUserById_Found_ReturnsOwnUser_ByPlayer() throws Exception {
        when(userService.findUserById(1L)).thenReturn(user1);
        mockMvc.perform(get("/api/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("testuser1"));
    }

    @Test
    @DisplayName("Should SUCCEED for PLAYER trying to get another user's profile")
    @WithMockUser(username = "testuser1", roles = "PLAYER")
    void getUserById_Success_ForAnotherUser_ByPlayer() throws Exception {
        when(userService.findUserById(2L)).thenReturn(user2);
        mockMvc.perform(get("/api/users/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("testuser2"));
    }

    @Test
    @DisplayName("Should return 404 if user not found by ID")
    @WithMockUser(roles = "ADMIN")
    void getUserById_NotFound_ReturnsNotFound() throws Exception {
        when(userService.findUserById(99L)).thenThrow(new ResourceNotFoundException("Not Found"));
        mockMvc.perform(get("/api/users/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Should return 400 if update input is invalid")
    @WithMockUser(roles = "ADMIN")
    void updateUser_InvalidInput_ReturnsBadRequest() throws Exception {
        when(userService.updateUser(eq(1L), any(User.class), any(Authentication.class)))
                .thenThrow(new IllegalArgumentException("Invalid data"));
        mockMvc.perform(put("/api/users/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new User())))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should delete a user successfully by ADMIN role")
    @WithMockUser(roles = "ADMIN")
    void deleteUser_Success_ByAdmin() throws Exception {
        doNothing().when(userService).deleteUser(1L);
        mockMvc.perform(delete("/api/users/1")
                        .with(csrf()))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("Should return 403 Forbidden for non-ADMIN trying to delete user")
    @WithMockUser(roles = "PLAYER")
    void deleteUser_Forbidden_ByPlayer() throws Exception {
        doThrow(new AccessDeniedException("Access Denied")).when(userService).deleteUser(1L);
        mockMvc.perform(delete("/api/users/1")
                        .with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Should return 404 if user not found during deletion")
    @WithMockUser(roles = "ADMIN")
    void deleteUser_NotFound_ReturnsNotFound() throws Exception {
        doThrow(new ResourceNotFoundException("Not Found")).when(userService).deleteUser(99L);
        mockMvc.perform(delete("/api/users/99")
                        .with(csrf()))
                .andExpect(status().isNotFound());
    }
}