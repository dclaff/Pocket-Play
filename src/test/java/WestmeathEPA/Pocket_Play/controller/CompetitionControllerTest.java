package WestmeathEPA.Pocket_Play.controller;

import WestmeathEPA.Pocket_Play.model.Competition;
import WestmeathEPA.Pocket_Play.service.CompetitionService;
import WestmeathEPA.Pocket_Play.enums.CompetitionStatus;
import WestmeathEPA.Pocket_Play.enums.CompetitionType;
import WestmeathEPA.Pocket_Play.exception.ResourceNotFoundException;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


// 1. Use @SpringBootTest to load the full application context.
@SpringBootTest
// 2. Auto-configure MockMvc to send requests to the application.
@AutoConfigureMockMvc
@DisplayName("CompetitionController Integration Tests")
public class CompetitionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    // 3. Use @MockBean to replace the real service with a mock for this test.
    @MockBean
    private CompetitionService competitionService;

    private Competition competition1;
    private Competition competition2;

    @BeforeEach
    void setUp() {
        objectMapper.findAndRegisterModules();
        competition1 = new Competition(1L, "Spring Tournament", CompetitionType.KNOCKOUT, CompetitionStatus.PLANNED,
                LocalDateTime.now().plusDays(1), LocalDateTime.now().plusMonths(1),
                LocalDateTime.now(), LocalDateTime.now());
        competition2 = new Competition(2L, "Autumn League", CompetitionType.ROUND_ROBIN, CompetitionStatus.ACTIVE,
                LocalDateTime.now().plusDays(1), LocalDateTime.now().plusMonths(1),
                LocalDateTime.now(), LocalDateTime.now());
    }

    // --- Create Competition (POST /api/competitions) ---

    @Test
    @DisplayName("Should create competition for ORGANIZER")
    @WithMockUser(roles = "ORGANIZER")
    void createCompetition_Success_ByOrganizer() throws Exception {
        when(competitionService.createCompetition(any(Competition.class))).thenReturn(competition1);
        mockMvc.perform(post("/api/competitions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(competition1))
                        .with(csrf()))
                .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("Should create competition for ADMIN")
    @WithMockUser(roles = "ADMIN")
    void createCompetition_Success_ByAdmin() throws Exception {
        when(competitionService.createCompetition(any(Competition.class))).thenReturn(competition1);
        mockMvc.perform(post("/api/competitions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(competition1))
                        .with(csrf()))
                .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("Should forbid PLAYER from creating competition")
    @WithMockUser(roles = "PLAYER")
    void createCompetition_Forbidden_ByPlayer() throws Exception {
        mockMvc.perform(post("/api/competitions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(competition1))
                        .with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Should return 401 for unauthenticated POST")
    void createCompetition_Unauthenticated_ReturnsUnauthorized() throws Exception {
        mockMvc.perform(post("/api/competitions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(competition1)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Should return 400 on create for bad request")
    @WithMockUser(roles = "ORGANIZER")
    void createCompetition_BadRequest_ValidationFails() throws Exception {
        when(competitionService.createCompetition(any(Competition.class)))
                .thenThrow(new IllegalArgumentException("Invalid data"));
        mockMvc.perform(post("/api/competitions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(competition1))
                        .with(csrf()))
                .andExpect(status().isBadRequest());
    }

    // --- Get All Competitions (GET /api/competitions) ---

    @Test
    @DisplayName("Should return a list for any authenticated user")
    @WithMockUser(roles = "PLAYER")
    void getAllCompetitions_Success_ReturnsListOfCompetitions() throws Exception {
        List<Competition> competitions = Arrays.asList(competition1, competition2);
        when(competitionService.findAllCompetitions()).thenReturn(competitions);
        mockMvc.perform(get("/api/competitions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    @DisplayName("Should return 401 for unauthenticated GET")
    void getAllCompetitions_Unauthenticated_ReturnsUnauthorized() throws Exception {
        mockMvc.perform(get("/api/competitions"))
                .andExpect(status().isUnauthorized());
    }

    // --- Get Competition by ID (GET /api/competitions/{id}) ---

    @Test
    @DisplayName("Should retrieve a competition by ID")
    @WithMockUser(roles = "PLAYER")
    void getCompetitionById_Success_ReturnsCompetition() throws Exception {
        when(competitionService.findCompetitionById(1L)).thenReturn(competition1);
        mockMvc.perform(get("/api/competitions/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L));
    }

    @Test
    @DisplayName("Should return 404 if competition not found by ID")
    @WithMockUser(roles = "PLAYER")
    void getCompetitionById_NotFound_ReturnsNotFound() throws Exception {
        when(competitionService.findCompetitionById(999L))
                .thenThrow(new ResourceNotFoundException("Not Found"));
        mockMvc.perform(get("/api/competitions/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Should return 401 for unauthenticated get by ID")
    void getCompetitionById_Unauthenticated_ReturnsUnauthorized() throws Exception {
        mockMvc.perform(get("/api/competitions/1"))
                .andExpect(status().isUnauthorized());
    }

    // --- Update Competition (PUT /api/competitions/{id}) ---

    @Test
    @DisplayName("Should update competition for ADMIN")
    @WithMockUser(roles = "ADMIN")
    void updateCompetition_Success_ByAdmin() throws Exception {
        when(competitionService.updateCompetition(eq(1L), any(Competition.class))).thenReturn(competition1);
        mockMvc.perform(put("/api/competitions/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(competition1))
                        .with(csrf()))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Should update competition for ORGANIZER")
    @WithMockUser(roles = "ORGANIZER")
    void updateCompetition_Success_ByOrganizer() throws Exception {
        when(competitionService.updateCompetition(eq(1L), any(Competition.class))).thenReturn(competition1);
        mockMvc.perform(put("/api/competitions/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(competition1))
                        .with(csrf()))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Should forbid PLAYER from updating competition")
    @WithMockUser(roles = "PLAYER")
    void updateCompetition_Forbidden_ByPlayer() throws Exception {
        mockMvc.perform(put("/api/competitions/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(competition1))
                        .with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Should return 401 for unauthenticated PUT")
    void updateCompetition_Unauthenticated_ReturnsUnauthorized() throws Exception {
        mockMvc.perform(put("/api/competitions/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(competition1)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Should return 404 on update if competition not found")
    @WithMockUser(roles = "ADMIN")
    void updateCompetition_NotFound_ReturnsNotFound() throws Exception {
        when(competitionService.updateCompetition(eq(999L), any(Competition.class)))
                .thenThrow(new ResourceNotFoundException("Not Found"));
        mockMvc.perform(put("/api/competitions/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(competition1))
                        .with(csrf()))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Should return 400 on update for bad request")
    @WithMockUser(roles = "ORGANIZER")
    void updateCompetition_BadRequest_ValidationFails() throws Exception {
        when(competitionService.updateCompetition(eq(1L), any(Competition.class)))
                .thenThrow(new IllegalArgumentException("Invalid Data"));
        mockMvc.perform(put("/api/competitions/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(competition1))
                        .with(csrf()))
                .andExpect(status().isBadRequest());
    }

    // --- Delete Competition (DELETE /api/competitions/{id}) ---

    @Test
    @DisplayName("Should delete competition for ADMIN")
    @WithMockUser(roles = "ADMIN")
    void deleteCompetition_Success_ByAdmin() throws Exception {
        doNothing().when(competitionService).deleteCompetition(1L);
        mockMvc.perform(delete("/api/competitions/1").with(csrf()))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("Should return 404 on delete if competition not found")
    @WithMockUser(roles = "ADMIN")
    void deleteCompetition_NotFound_ReturnsNotFound() throws Exception {
        doThrow(new ResourceNotFoundException("Not Found")).when(competitionService).deleteCompetition(999L);
        mockMvc.perform(delete("/api/competitions/999").with(csrf()))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Should forbid ORGANIZER from deleting competition")
    @WithMockUser(roles = "ORGANIZER")
    void deleteCompetition_Forbidden_ByOrganizer() throws Exception {
        mockMvc.perform(delete("/api/competitions/1").with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Should return 401 for unauthenticated DELETE")
    void deleteCompetition_Unauthenticated_ReturnsUnauthorized() throws Exception {
        mockMvc.perform(delete("/api/competitions/1"))
                .andExpect(status().isUnauthorized());
    }
}