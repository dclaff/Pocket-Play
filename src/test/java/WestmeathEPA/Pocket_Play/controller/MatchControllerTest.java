package WestmeathEPA.Pocket_Play.controller;

import WestmeathEPA.Pocket_Play.model.Match;
import WestmeathEPA.Pocket_Play.model.Competition;
import WestmeathEPA.Pocket_Play.model.User;
import WestmeathEPA.Pocket_Play.payload.request.UpdateMatchScoreRequest;
import WestmeathEPA.Pocket_Play.payload.request.UpdateMatchStatusRequest;
import WestmeathEPA.Pocket_Play.service.MatchService;
import WestmeathEPA.Pocket_Play.service.UserService;
import WestmeathEPA.Pocket_Play.enums.*;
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

// Use @SpringBootTest and @AutoConfigureMockMvc to create a full integration test environment
@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("MatchController Integration Tests with MockMVC")
public class MatchControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private MatchService matchService;

    // Mocking UserService is crucial to solve the "Found 2 UserDetailsService beans" issue
    @MockBean
    private UserService userService;

    private User player1;
    private User player2;
    private Competition competition;
    private Match scheduledMatch;

    @BeforeEach
    void setUp() {
        objectMapper.findAndRegisterModules();

        player1 = new User(1L, "john.doe", "password123", "john.doe@example.com", Roles.PLAYER, true, LocalDateTime.now(), LocalDateTime.now());
        player2 = new User(2L, "jane.smith", "password456", "jane.smith@example.com", Roles.PLAYER, true, LocalDateTime.now(), LocalDateTime.now());

        competition = new Competition(100L, "Local Championship", CompetitionType.KNOCKOUT,
                CompetitionStatus.ACTIVE, LocalDateTime.now().plusDays(1), LocalDateTime.now().plusMonths(1),
                LocalDateTime.now(), LocalDateTime.now());

        scheduledMatch = new Match(1L, competition, 1, player1, player2, null, MatchStatus.SCHEDULED,
                null, null, LocalDateTime.now().plusDays(5), null, null);
    }

    // --- Test Cases for createMatch (POST /api/matches/competition/{competitionId}) ---
    @Test
    @DisplayName("Should create a new match successfully by Organizer")
    @WithMockUser(roles = {"ORGANIZER"})
    void createMatch_Success_ByOrganizer() throws Exception {
        when(matchService.createMatch(any(Match.class), eq(competition.getId()))).thenReturn(scheduledMatch);
        mockMvc.perform(post("/api/matches/competition/{competitionId}", competition.getId())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(scheduledMatch)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(scheduledMatch.getId()));
    }

    @Test
    @DisplayName("Should return 403 Forbidden for Player trying to create match")
    @WithMockUser(roles = {"PLAYER"})
    void createMatch_Forbidden_ByPlayer() throws Exception {
        mockMvc.perform(post("/api/matches/competition/{competitionId}", competition.getId())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(scheduledMatch)))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Should return 404 if competition not found during match creation")
    @WithMockUser(roles = {"ORGANIZER"})
    void createMatch_CompetitionNotFound_ReturnsNotFound() throws Exception {
        when(matchService.createMatch(any(Match.class), eq(999L)))
                .thenThrow(new ResourceNotFoundException("Competition not found"));
        mockMvc.perform(post("/api/matches/competition/{competitionId}", 999L)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(scheduledMatch)))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Should return 400 if match creation fails due to invalid input")
    @WithMockUser(roles = {"ORGANIZER"})
    void createMatch_InvalidInput_ReturnsBadRequest() throws Exception {
        when(matchService.createMatch(any(Match.class), eq(competition.getId())))
                .thenThrow(new IllegalArgumentException("Invalid input"));
        mockMvc.perform(post("/api/matches/competition/{competitionId}", competition.getId())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new Match())))
                .andExpect(status().isBadRequest());
    }

    // --- Test Cases for getAllMatches (GET /api/matches) ---
    @Test
    @DisplayName("Should return a list of all matches for Player role")
    @WithMockUser(roles = {"PLAYER"})
    void getAllMatches_ReturnsListOfMatches_ByPlayer() throws Exception {
        when(matchService.findAllMatches()).thenReturn(List.of(scheduledMatch));
        mockMvc.perform(get("/api/matches"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(1));
    }

    @Test
    @DisplayName("Should return empty list if no matches exist")
    @WithMockUser(roles = {"PLAYER"})
    void getAllMatches_NoMatches_ReturnsEmptyList() throws Exception {
        when(matchService.findAllMatches()).thenReturn(Collections.emptyList());
        mockMvc.perform(get("/api/matches"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(0));
    }

    // --- Test Cases for getMatchById (GET /api/matches/{matchId}) ---
    @Test
    @DisplayName("Should return a match by its ID for Player role")
    @WithMockUser(roles = {"PLAYER"})
    void getMatchById_Found_ReturnsMatch_ByPlayer() throws Exception {
        when(matchService.findMatchById(scheduledMatch.getId())).thenReturn(scheduledMatch);
        mockMvc.perform(get("/api/matches/{matchId}", scheduledMatch.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(scheduledMatch.getId()));
    }

    @Test
    @DisplayName("Should return 404 if match not found by ID")
    @WithMockUser(roles = {"PLAYER"})
    void getMatchById_NotFound_ReturnsNotFound() throws Exception {
        when(matchService.findMatchById(999L)).thenThrow(new ResourceNotFoundException("Not Found"));
        mockMvc.perform(get("/api/matches/{matchId}", 999L))
                .andExpect(status().isNotFound());
    }

    // --- Test Cases for getMatchesByCompetitionId ---
    @Test
    @DisplayName("Should return list of matches for a given competition ID for Player role")
    @WithMockUser(roles = {"PLAYER"})
    void getMatchesByCompetitionId_Found_ReturnsListOfMatches_ByPlayer() throws Exception {
        when(matchService.findMatchesByCompetitionId(competition.getId())).thenReturn(List.of(scheduledMatch));
        mockMvc.perform(get("/api/matches/by-competition/id/{competitionId}", competition.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(1));
    }

    @Test
    @DisplayName("Should return empty list if no matches for competition ID")
    @WithMockUser(roles = {"PLAYER"})
    void getMatchesByCompetitionId_NotFound_ReturnsEmptyList() throws Exception {
        when(matchService.findMatchesByCompetitionId(998L)).thenReturn(Collections.emptyList());
        mockMvc.perform(get("/api/matches/by-competition/id/{competitionId}", 998L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(0));
    }

    // --- Test Cases for getMatchesByCompetitionIdAndRoundNumber ---
    @Test
    @DisplayName("Should return list of matches for a given competition and round number")
    @WithMockUser(roles = {"PLAYER"})
    void getMatchesByCompetitionIdAndRoundNumber_Found_ReturnsListOfMatches_ByPlayer() throws Exception {
        when(matchService.findMatchesByCompetitionIdAndRoundNumber(competition.getId(), 1)).thenReturn(List.of(scheduledMatch));
        mockMvc.perform(get("/api/matches/by-round/{competitionId}/{roundNumber}", competition.getId(), 1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(1));
    }

    @Test
    @DisplayName("Should return empty list if no matches for competition and round number")
    @WithMockUser(roles = {"PLAYER"})
    void getMatchesByCompetitionIdAndRoundNumber_NotFound_ReturnsEmptyList() throws Exception {
        when(matchService.findMatchesByCompetitionIdAndRoundNumber(competition.getId(), 99)).thenReturn(Collections.emptyList());
        mockMvc.perform(get("/api/matches/by-round/{competitionId}/{roundNumber}", competition.getId(), 99))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(0));
    }


    // --- Test Cases for updateMatch (PUT /api/matches/{matchId}) ---
    @Test
    @DisplayName("Should update an existing match successfully by Organizer")
    @WithMockUser(roles = {"ORGANIZER"})
    void updateMatch_Success_ByOrganizer() throws Exception {
        when(matchService.updateMatch(eq(scheduledMatch.getId()), any(Match.class))).thenReturn(scheduledMatch);
        mockMvc.perform(put("/api/matches/{matchId}", scheduledMatch.getId())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(scheduledMatch)))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Should return 403 Forbidden for Player trying to update match")
    @WithMockUser(roles = {"PLAYER"})
    void updateMatch_Forbidden_ByPlayer() throws Exception {
        mockMvc.perform(put("/api/matches/{matchId}", scheduledMatch.getId())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(scheduledMatch)))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Should return 404 if match not found during update")
    @WithMockUser(roles = {"ORGANIZER"})
    void updateMatch_NotFound_ReturnsNotFound() throws Exception {
        when(matchService.updateMatch(eq(999L), any(Match.class)))
                .thenThrow(new ResourceNotFoundException("Not Found"));
        mockMvc.perform(put("/api/matches/{matchId}", 999L)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(scheduledMatch)))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Should return 400 if update input is invalid")
    @WithMockUser(roles = {"ORGANIZER"})
    void updateMatch_InvalidInput_ReturnsBadRequest() throws Exception {
        when(matchService.updateMatch(eq(scheduledMatch.getId()), any(Match.class)))
                .thenThrow(new IllegalArgumentException("Invalid data"));
        mockMvc.perform(put("/api/matches/{matchId}", scheduledMatch.getId())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new Match())))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should update match score successfully by Organizer")
    @WithMockUser(roles = "ORGANIZER")
    void updateMatchScore_Success_ByOrganizer() throws Exception {
        String scoreRequestJson = "{\"scorePlayerOne\": 3, \"scorePlayerTwo\": 2}";
        // We don't care about the returned object, just that the service was called
        when(matchService.updateMatchScore(eq(scheduledMatch.getId()), any(UpdateMatchScoreRequest.class)))
                .thenReturn(scheduledMatch);

        mockMvc.perform(patch("/api/matches/{matchId}/score", scheduledMatch.getId())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(scoreRequestJson))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Should return 403 Forbidden for Player trying to update score")
    @WithMockUser(roles = "PLAYER")
    void updateMatchScore_Forbidden_ByPlayer() throws Exception {
        String scoreRequestJson = "{\"scorePlayerOne\": 3, \"scorePlayerTwo\": 2}";

        mockMvc.perform(patch("/api/matches/{matchId}/score", scheduledMatch.getId())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(scoreRequestJson))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Should return 400 Bad Request for invalid score update (negative score)")
    @WithMockUser(roles = "ORGANIZER")
    void updateMatchScore_InvalidInput_ReturnsBadRequest() throws Exception {
        String invalidScoreRequestJson = "{\"scorePlayerOne\": -1, \"scorePlayerTwo\": 2}"; // Invalid negative score

        mockMvc.perform(patch("/api/matches/{matchId}/score", scheduledMatch.getId())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidScoreRequestJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should update match status successfully by Organizer")
    @WithMockUser(roles = "ORGANIZER")
    void updateMatchStatus_Success_ByOrganizer() throws Exception {
        String statusRequestJson = "{\"status\": \"IN_PROGRESS\"}";
        when(matchService.updateMatchStatus(eq(scheduledMatch.getId()), any(UpdateMatchStatusRequest.class)))
                .thenReturn(scheduledMatch);

        mockMvc.perform(patch("/api/matches/{matchId}/status", scheduledMatch.getId())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(statusRequestJson))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Should return 403 Forbidden for Player trying to update status")
    @WithMockUser(roles = "PLAYER")
    void updateMatchStatus_Forbidden_ByPlayer() throws Exception {
        String statusRequestJson = "{\"status\": \"IN_PROGRESS\"}";

        mockMvc.perform(patch("/api/matches/{matchId}/status", scheduledMatch.getId())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(statusRequestJson))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Should return 400 Bad Request for invalid status update (null status)")
    @WithMockUser(roles = "ORGANIZER")
    void updateMatchStatus_InvalidInput_ReturnsBadRequest() throws Exception {
        String invalidStatusRequestJson = "{\"status\": null}"; // Invalid null value

        mockMvc.perform(patch("/api/matches/{matchId}/status", scheduledMatch.getId())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidStatusRequestJson))
                .andExpect(status().isBadRequest());
    }

    // --- Test Cases for deleteMatch (DELETE /api/matches/{matchId}) ---
    @Test
    @DisplayName("Should delete a match successfully by Organizer")
    @WithMockUser(roles = {"ORGANIZER"})
    void deleteMatch_Success_ByOrganizer() throws Exception {
        doNothing().when(matchService).deleteMatch(scheduledMatch.getId());
        mockMvc.perform(delete("/api/matches/{matchId}", scheduledMatch.getId())
                        .with(csrf()))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("Should return 403 Forbidden for Player trying to delete match")
    @WithMockUser(roles = {"PLAYER"})
    void deleteMatch_Forbidden_ByPlayer() throws Exception {
        mockMvc.perform(delete("/api/matches/{matchId}", scheduledMatch.getId())
                        .with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Should return 404 if match not found during deletion")
    @WithMockUser(roles = {"ORGANIZER"})
    void deleteMatch_NotFound_ReturnsNotFound() throws Exception {
        doThrow(new ResourceNotFoundException("Not Found")).when(matchService).deleteMatch(999L);
        mockMvc.perform(delete("/api/matches/{matchId}", 999L)
                        .with(csrf()))
                .andExpect(status().isNotFound());
    }
}