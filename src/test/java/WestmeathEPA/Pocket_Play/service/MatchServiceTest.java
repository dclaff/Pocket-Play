package WestmeathEPA.Pocket_Play.service;

import WestmeathEPA.Pocket_Play.enums.CompetitionStatus;
import WestmeathEPA.Pocket_Play.enums.CompetitionType;
import WestmeathEPA.Pocket_Play.enums.MatchStatus;
import WestmeathEPA.Pocket_Play.enums.Roles;
import WestmeathEPA.Pocket_Play.exception.ResourceNotFoundException;
import WestmeathEPA.Pocket_Play.model.Competition;
import WestmeathEPA.Pocket_Play.model.Match;
import WestmeathEPA.Pocket_Play.model.User;
import WestmeathEPA.Pocket_Play.payload.request.UpdateMatchScoreRequest;
import WestmeathEPA.Pocket_Play.payload.request.UpdateMatchStatusRequest;
import WestmeathEPA.Pocket_Play.repository.CompetitionRepository;
import WestmeathEPA.Pocket_Play.repository.MatchRepository;
import WestmeathEPA.Pocket_Play.repository.UserRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("MatchService Business Logic Tests")
public class MatchServiceTest{

    @Mock // Mocks the MatchRepository dependency
    private MatchRepository matchRepository;

    @Mock // Mocks the CompetitionRepository dependency
    private CompetitionRepository competitionRepository;

    @Mock // Mocks the UserRepository dependency
    private UserRepository userRepository;

    @InjectMocks // Injects the mocked repositories into MatchService
    private MatchService matchService;

    // --- Test Data ---
    private Competition roundRobinCompetition;
    private Competition knockoutCompetition;
    private User player1;
    private User player2;
    private User player3;
    private Match scheduledMatch;
    private Match inProgressMatch;
    private Match finishedRoundRobinMatch;
    private Match finishedRoundRobinDrawMatch;
    private Match finishedKnockoutMatch;
    private Match forfeitMatch;


    @BeforeEach
    void setUp() {
        // Corrected Competition constructor calls based on Competition.java @AllArgsConstructor field order:
        // id, name, type, status, startDate, endDate, createdAt, updatedAt
        roundRobinCompetition = new Competition(1L, "Round Robin League",
                CompetitionType.ROUND_ROBIN, // type
                CompetitionStatus.ACTIVE,    // status
                LocalDateTime.now(),         // startDate
                LocalDateTime.now().plusMonths(1), // endDate
                null, null // createdAt, updatedAt (let JPA handle these)
        );
        knockoutCompetition = new Competition(2L, "Knockout Cup",
                CompetitionType.KNOCKOUT,    // type
                CompetitionStatus.ACTIVE,    // status
                LocalDateTime.now(),         // startDate
                LocalDateTime.now().plusWeeks(2), // endDate
                null, null // createdAt, updatedAt
        );

        // Corrected User constructor calls based on User.java @AllArgsConstructor field order:
        // id, username, passwordHash, email, role, enabled, createdAt, updatedAt
        player1 = new User(101L, "player1", "pass1", "p1@example.com",
                Roles.PLAYER, // role
                true, // enabled
                null, null // createdAt, updatedAt
        );
        player2 = new User(102L, "player2", "pass2", "p2@example.com",
                Roles.PLAYER, // role
                true, // enabled
                null, null // createdAt, updatedAt
        );
        player3 = new User(103L, "player3", "pass3", "p3@example.com",
                Roles.PLAYER, // role
                true, // enabled
                null, null // createdAt, updatedAt
        );

        // Match constructor calls (already corrected in previous turn, ensuring consistency)
        // id, competition, roundNumber, playerOne, playerTwo, winner, status, scorePlayerOne, scorePlayerTwo, matchDateTime, createdAt, updatedAt

        scheduledMatch = new Match(null, roundRobinCompetition, 1, // roundNumber
                player1, player2, null, // winner
                MatchStatus.SCHEDULED,
                null, null, // scores
                LocalDateTime.now().plusDays(5), // matchDateTime
                null, null // createdAt, updatedAt (let JPA handle these)
        );

        inProgressMatch = new Match(null, roundRobinCompetition, 2, // roundNumber
                player1, player2, null, // winner
                MatchStatus.IN_PROGRESS,
                3, 2, // scores
                LocalDateTime.now().plusDays(1), // matchDateTime
                null, null // createdAt, updatedAt
        );

        finishedRoundRobinMatch = new Match(null, roundRobinCompetition, 3, // roundNumber
                player1, player2, player1, // winner
                MatchStatus.FINISHED,
                6, 2, // scores
                LocalDateTime.now().minusDays(1), // matchDateTime
                null, null // createdAt, updatedAt
        );

        finishedRoundRobinDrawMatch = new Match(null, roundRobinCompetition, 4, // roundNumber
                player1, player2, null, // winner (for draw)
                MatchStatus.FINISHED,
                5, 5, // scores
                LocalDateTime.now().minusDays(2), // matchDateTime
                null, null // createdAt, updatedAt
        );

        finishedKnockoutMatch = new Match(null, knockoutCompetition, 1, // roundNumber
                player1, player3, player1, // winner
                MatchStatus.FINISHED,
                6, 4, // scores
                LocalDateTime.now().minusDays(1), // matchDateTime
                null, null // createdAt, updatedAt
        );

        forfeitMatch = new Match(null, roundRobinCompetition, 5, // roundNumber
                player1, player2, player2, // winner
                MatchStatus.FORFEIT,
                0, 6, // scores
                LocalDateTime.now().minusDays(3), // matchDateTime
                null, null // createdAt, updatedAt
        );
    }

    // --- Test Cases for createMatch ---

    @Test
    @DisplayName("Should successfully create a SCHEDULED match")
    void createMatch_Success_Scheduled() {
        when(competitionRepository.findById(roundRobinCompetition.getId())).thenReturn(Optional.of(roundRobinCompetition));
        when(userRepository.findById(player1.getId())).thenReturn(Optional.of(player1));
        when(userRepository.findById(player2.getId())).thenReturn(Optional.of(player2));
        when(matchRepository.existsByCompetitionIdAndRoundNumberAndPlayerOneIdAndPlayerTwoId(anyLong(), anyInt(), anyLong(), anyLong())).thenReturn(false);
        when(matchRepository.existsByCompetitionIdAndRoundNumberAndPlayerTwoIdAndPlayerOneId(anyLong(), anyInt(), anyLong(), anyLong())).thenReturn(false);
        when(matchRepository.save(any(Match.class))).thenReturn(scheduledMatch);

        Match createdMatch = matchService.createMatch(scheduledMatch, roundRobinCompetition.getId());

        assertNotNull(createdMatch);
        assertEquals(MatchStatus.SCHEDULED, createdMatch.getStatus());
        assertEquals(player1, createdMatch.getPlayerOne());
        assertEquals(player2, createdMatch.getPlayerTwo());
        assertNull(createdMatch.getScorePlayerOne());
        assertNull(createdMatch.getScorePlayerTwo());
        assertNull(createdMatch.getWinner());
        verify(matchRepository, times(1)).save(any(Match.class));
    }

    @Test
    @DisplayName("Should successfully create an IN_PROGRESS match with scores")
    void createMatch_Success_InProgress() {
        when(competitionRepository.findById(roundRobinCompetition.getId())).thenReturn(Optional.of(roundRobinCompetition));
        when(userRepository.findById(player1.getId())).thenReturn(Optional.of(player1));
        when(userRepository.findById(player2.getId())).thenReturn(Optional.of(player2));
        when(matchRepository.existsByCompetitionIdAndRoundNumberAndPlayerOneIdAndPlayerTwoId(anyLong(), anyInt(), anyLong(), anyLong())).thenReturn(false);
        when(matchRepository.existsByCompetitionIdAndRoundNumberAndPlayerTwoIdAndPlayerOneId(anyLong(), anyInt(), anyLong(), anyLong())).thenReturn(false);
        when(matchRepository.save(any(Match.class))).thenReturn(inProgressMatch);

        Match createdMatch = matchService.createMatch(inProgressMatch, roundRobinCompetition.getId());

        assertNotNull(createdMatch);
        assertEquals(MatchStatus.IN_PROGRESS, createdMatch.getStatus());
        assertEquals(3, createdMatch.getScorePlayerOne());
        assertEquals(2, createdMatch.getScorePlayerTwo());
        assertNull(createdMatch.getWinner()); // Winner must be null for IN_PROGRESS
        verify(matchRepository, times(1)).save(any(Match.class));
    }

    @Test
    @DisplayName("Should successfully create a FINISHED (Round Robin) match with winner")
    void createMatch_Success_FinishedRoundRobin() {
        when(competitionRepository.findById(roundRobinCompetition.getId())).thenReturn(Optional.of(roundRobinCompetition));
        when(userRepository.findById(player1.getId())).thenReturn(Optional.of(player1));
        when(userRepository.findById(player2.getId())).thenReturn(Optional.of(player2));
        when(matchRepository.existsByCompetitionIdAndRoundNumberAndPlayerOneIdAndPlayerTwoId(anyLong(), anyInt(), anyLong(), anyLong())).thenReturn(false);
        when(matchRepository.existsByCompetitionIdAndRoundNumberAndPlayerTwoIdAndPlayerOneId(anyLong(), anyInt(), anyLong(), anyLong())).thenReturn(false);
        when(matchRepository.save(any(Match.class))).thenReturn(finishedRoundRobinMatch);

        Match createdMatch = matchService.createMatch(finishedRoundRobinMatch, roundRobinCompetition.getId());

        assertNotNull(createdMatch);
        assertEquals(MatchStatus.FINISHED, createdMatch.getStatus());
        assertEquals(6, createdMatch.getScorePlayerOne());
        assertEquals(2, createdMatch.getScorePlayerTwo());
        assertEquals(player1, createdMatch.getWinner()); // Winner should be set for non-tied FINISHED
        verify(matchRepository, times(1)).save(any(Match.class));
    }

    @Test
    @DisplayName("Should successfully create a FINISHED (Round Robin) match with draw")
    void createMatch_Success_FinishedRoundRobinDraw() {
        when(competitionRepository.findById(roundRobinCompetition.getId())).thenReturn(Optional.of(roundRobinCompetition));
        when(userRepository.findById(player1.getId())).thenReturn(Optional.of(player1));
        when(userRepository.findById(player2.getId())).thenReturn(Optional.of(player2));
        when(matchRepository.existsByCompetitionIdAndRoundNumberAndPlayerOneIdAndPlayerTwoId(anyLong(), anyInt(), anyLong(), anyLong())).thenReturn(false);
        when(matchRepository.existsByCompetitionIdAndRoundNumberAndPlayerTwoIdAndPlayerOneId(anyLong(), anyInt(), anyLong(), anyLong())).thenReturn(false);
        when(matchRepository.save(any(Match.class))).thenReturn(finishedRoundRobinDrawMatch);

        Match createdMatch = matchService.createMatch(finishedRoundRobinDrawMatch, roundRobinCompetition.getId());

        assertNotNull(createdMatch);
        assertEquals(MatchStatus.FINISHED, createdMatch.getStatus());
        assertEquals(5, createdMatch.getScorePlayerOne());
        assertEquals(5, createdMatch.getScorePlayerTwo());
        assertNull(createdMatch.getWinner()); // Winner should be null for tied FINISHED in ROUND_ROBIN
        verify(matchRepository, times(1)).save(any(Match.class));
    }

    @Test
    @DisplayName("Should successfully create a FINISHED (Knockout) match with winner")
    void createMatch_Success_FinishedKnockout() {
        when(competitionRepository.findById(knockoutCompetition.getId())).thenReturn(Optional.of(knockoutCompetition));
        when(userRepository.findById(player1.getId())).thenReturn(Optional.of(player1));
        when(userRepository.findById(player3.getId())).thenReturn(Optional.of(player3));
        when(matchRepository.existsByCompetitionIdAndRoundNumberAndPlayerOneIdAndPlayerTwoId(anyLong(), anyInt(), anyLong(), anyLong())).thenReturn(false);
        when(matchRepository.existsByCompetitionIdAndRoundNumberAndPlayerTwoIdAndPlayerOneId(anyLong(), anyInt(), anyLong(), anyLong())).thenReturn(false);
        when(matchRepository.save(any(Match.class))).thenReturn(finishedKnockoutMatch);

        Match createdMatch = matchService.createMatch(finishedKnockoutMatch, knockoutCompetition.getId());

        assertNotNull(createdMatch);
        assertEquals(MatchStatus.FINISHED, createdMatch.getStatus());
        assertEquals(6, createdMatch.getScorePlayerOne());
        assertEquals(4, createdMatch.getScorePlayerTwo());
        assertEquals(player1, createdMatch.getWinner()); // Winner must be set for Knockout
        verify(matchRepository, times(1)).save(any(Match.class));
    }

    @Test
    @DisplayName("Should successfully create a FORFEIT match with winner")
    void createMatch_Success_Forfeit() {
        when(competitionRepository.findById(roundRobinCompetition.getId())).thenReturn(Optional.of(roundRobinCompetition));
        when(userRepository.findById(player1.getId())).thenReturn(Optional.of(player1));
        when(userRepository.findById(player2.getId())).thenReturn(Optional.of(player2));
        when(matchRepository.existsByCompetitionIdAndRoundNumberAndPlayerOneIdAndPlayerTwoId(anyLong(), anyInt(), anyLong(), anyLong())).thenReturn(false);
        when(matchRepository.existsByCompetitionIdAndRoundNumberAndPlayerTwoIdAndPlayerOneId(anyLong(), anyInt(), anyLong(), anyLong())).thenReturn(false);
        when(matchRepository.save(any(Match.class))).thenReturn(forfeitMatch);

        Match createdMatch = matchService.createMatch(forfeitMatch, roundRobinCompetition.getId());

        assertNotNull(createdMatch);
        assertEquals(MatchStatus.FORFEIT, createdMatch.getStatus());
        assertEquals(0, createdMatch.getScorePlayerOne()); // Scores are allowed for FORFEIT
        assertEquals(6, createdMatch.getScorePlayerTwo());
        assertEquals(player2, createdMatch.getWinner()); // Winner must be set for FORFEIT
        verify(matchRepository, times(1)).save(any(Match.class));
    }


    @Test
    @DisplayName("Should throw ResourceNotFoundException if Competition not found during creation")
    void createMatch_CompetitionNotFound() {
        Long nonExistentCompId = 99L;
        when(competitionRepository.findById(nonExistentCompId)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
            matchService.createMatch(scheduledMatch, nonExistentCompId);
        });

        assertEquals("Competition not found with id: " + nonExistentCompId, exception.getMessage());
        verify(matchRepository, never()).save(any(Match.class));
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException if PlayerOne not found during creation")
    void createMatch_PlayerOneNotFound() {
        // Temporarily modify the scheduledMatch for this test only
        Match testMatch = new Match(null, roundRobinCompetition, 1,
                new User(999L, null, null, null, null, false, null, null), player2, null,
                MatchStatus.SCHEDULED, null, null, LocalDateTime.now(), null, null);

        when(competitionRepository.findById(roundRobinCompetition.getId())).thenReturn(Optional.of(roundRobinCompetition));
        when(userRepository.findById(999L)).thenReturn(Optional.empty()); // Mock PlayerOne not found

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
            matchService.createMatch(testMatch, roundRobinCompetition.getId());
        });

        assertEquals("Player One not found with id: " + 999L, exception.getMessage());
        verify(matchRepository, never()).save(any(Match.class));
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException if duplicate match exists (same players, same round)")
    void createMatch_DuplicateMatch() {
        when(competitionRepository.findById(roundRobinCompetition.getId())).thenReturn(Optional.of(roundRobinCompetition));
        when(userRepository.findById(player1.getId())).thenReturn(Optional.of(player1));
        when(userRepository.findById(player2.getId())).thenReturn(Optional.of(player2));
        // Mock that a duplicate match already exists
        when(matchRepository.existsByCompetitionIdAndRoundNumberAndPlayerOneIdAndPlayerTwoId(
                roundRobinCompetition.getId(), scheduledMatch.getRoundNumber(), player1.getId(), player2.getId()))
                .thenReturn(true);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            matchService.createMatch(scheduledMatch, roundRobinCompetition.getId());
        });

        assertTrue(exception.getMessage().contains("This match already exists."));
        verify(matchRepository, never()).save(any(Match.class));
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException if Winner is not a participant")
    void createMatch_InvalidWinner() {
        // Temporarily modify the scheduledMatch for this test only
        Match testMatch = new Match(null, roundRobinCompetition, 1,
                player1, player2, player3, // Invalid winner
                MatchStatus.SCHEDULED, null, null, LocalDateTime.now(), null, null);

        when(competitionRepository.findById(roundRobinCompetition.getId())).thenReturn(Optional.of(roundRobinCompetition));
        when(userRepository.findById(player1.getId())).thenReturn(Optional.of(player1));
        when(userRepository.findById(player2.getId())).thenReturn(Optional.of(player2));
        when(userRepository.findById(player3.getId())).thenReturn(Optional.of(player3)); // Mock winner found
        when(matchRepository.existsByCompetitionIdAndRoundNumberAndPlayerOneIdAndPlayerTwoId(anyLong(), anyInt(), anyLong(), anyLong())).thenReturn(false);
        when(matchRepository.existsByCompetitionIdAndRoundNumberAndPlayerTwoIdAndPlayerOneId(anyLong(), anyInt(), anyLong(), anyLong())).thenReturn(false);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            matchService.createMatch(testMatch, roundRobinCompetition.getId());
        });

        assertEquals("Winner must be one of the participating players.", exception.getMessage());
        verify(matchRepository, never()).save(any(Match.class));
    }

    // --- Score/Winner/Status Validation Tests for createMatch ---

    @Test
    @DisplayName("Should throw IllegalArgumentException for SCHEDULED match with scores")
    void createMatch_ScheduledWithScores_ThrowsException() {
        // Temporarily modify the scheduledMatch for this test only
        Match testMatch = new Match(null, roundRobinCompetition, 1,
                player1, player2, null, MatchStatus.SCHEDULED, 1, 0, LocalDateTime.now(), null, null);

        when(competitionRepository.findById(roundRobinCompetition.getId())).thenReturn(Optional.of(roundRobinCompetition));
        when(userRepository.findById(player1.getId())).thenReturn(Optional.of(player1));
        when(userRepository.findById(player2.getId())).thenReturn(Optional.of(player2));
        when(matchRepository.existsByCompetitionIdAndRoundNumberAndPlayerOneIdAndPlayerTwoId(anyLong(), anyInt(), anyLong(), anyLong())).thenReturn(false);
        when(matchRepository.existsByCompetitionIdAndRoundNumberAndPlayerTwoIdAndPlayerOneId(anyLong(), anyInt(), anyLong(), anyLong())).thenReturn(false);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            matchService.createMatch(testMatch, roundRobinCompetition.getId());
        });
        assertEquals("Scores must be null for SCHEDULED or POSTPONED matches.", exception.getMessage());
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException for IN_PROGRESS match with winner")
    void createMatch_InProgressWithWinner_ThrowsException() {
        // Temporarily modify the inProgressMatch for this test only
        Match testMatch = new Match(null, roundRobinCompetition, 2,
                player1, player2, player1, // Winner assigned
                MatchStatus.IN_PROGRESS, 3, 2, LocalDateTime.now(), null, null);

        when(competitionRepository.findById(roundRobinCompetition.getId())).thenReturn(Optional.of(roundRobinCompetition));
        when(userRepository.findById(player1.getId())).thenReturn(Optional.of(player1));
        when(userRepository.findById(player2.getId())).thenReturn(Optional.of(player2));
        when(userRepository.findById(player1.getId())).thenReturn(Optional.of(player1)); // For winner validation
        when(matchRepository.existsByCompetitionIdAndRoundNumberAndPlayerOneIdAndPlayerTwoId(anyLong(), anyInt(), anyLong(), anyLong())).thenReturn(false);
        when(matchRepository.existsByCompetitionIdAndRoundNumberAndPlayerTwoIdAndPlayerOneId(anyLong(), anyInt(), anyLong(), anyLong())).thenReturn(false);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            matchService.createMatch(testMatch, roundRobinCompetition.getId());
        });
        assertEquals("Winner cannot be set for IN_PROGRESS matches.", exception.getMessage());
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException for FINISHED match (Round Robin) with scores null")
    void createMatch_FinishedRRNullScores_ThrowsException() {
        // Temporarily modify the finishedRoundRobinMatch for this test only
        Match testMatch = new Match(null, roundRobinCompetition, 3,
                player1, player2, player1,
                MatchStatus.FINISHED, null, 2, LocalDateTime.now(), null, null); // scorePlayerOne is null

        when(competitionRepository.findById(roundRobinCompetition.getId())).thenReturn(Optional.of(roundRobinCompetition));
        when(userRepository.findById(player1.getId())).thenReturn(Optional.of(player1));
        when(userRepository.findById(player2.getId())).thenReturn(Optional.of(player2));
        when(matchRepository.existsByCompetitionIdAndRoundNumberAndPlayerOneIdAndPlayerTwoId(anyLong(), anyInt(), anyLong(), anyLong())).thenReturn(false);
        when(matchRepository.existsByCompetitionIdAndRoundNumberAndPlayerTwoIdAndPlayerOneId(anyLong(), anyInt(), anyLong(), anyLong())).thenReturn(false);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            matchService.createMatch(testMatch, roundRobinCompetition.getId());
        });
        assertEquals("Scores cannot be null for both players for FINISHED matches.", exception.getMessage());
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException for FINISHED match (Knockout) with tied scores")
    void createMatch_FinishedKnockoutTiedScores_ThrowsException() {
        // Temporarily modify the finishedKnockoutMatch for this test only
        Match testMatch = new Match(null, knockoutCompetition, 1,
                player1, player3, player1, // Still needs a winner even if tied if it passes initial check
                MatchStatus.FINISHED, 5, 5, LocalDateTime.now(), null, null); // Tied scores

        when(competitionRepository.findById(knockoutCompetition.getId())).thenReturn(Optional.of(knockoutCompetition));
        when(userRepository.findById(player1.getId())).thenReturn(Optional.of(player1));
        when(userRepository.findById(player3.getId())).thenReturn(Optional.of(player3));
        when(matchRepository.existsByCompetitionIdAndRoundNumberAndPlayerOneIdAndPlayerTwoId(anyLong(), anyInt(), anyLong(), anyLong())).thenReturn(false);
        when(matchRepository.existsByCompetitionIdAndRoundNumberAndPlayerTwoIdAndPlayerOneId(anyLong(), anyInt(), anyLong(), anyLong())).thenReturn(false);
        when(userRepository.findById(player1.getId())).thenReturn(Optional.of(player1)); // Mock winner found

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            matchService.createMatch(testMatch, knockoutCompetition.getId());
        });
        assertEquals("Scores cannot be tied in KNOCKOUT competitions for FINISHED matches.", exception.getMessage());
    }


    // --- Test Cases for findMatchById ---

    @Test
    @DisplayName("Should find match by ID successfully")
    void findMatchById_Success() {
        Long matchId = 1L;
        Match foundMatch = new Match(matchId, null, 1, null, null, null, null, null, null, null, null, null); // Simple match for finding
        when(matchRepository.findById(matchId)).thenReturn(Optional.of(foundMatch));

        Match result = matchService.findMatchById(matchId);

        assertNotNull(result);
        assertEquals(matchId, result.getId());
        verify(matchRepository, times(1)).findById(matchId);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when match not found by ID")
    void findMatchById_NotFound() {
        Long nonExistentMatchId = 99L;
        when(matchRepository.findById(nonExistentMatchId)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
            matchService.findMatchById(nonExistentMatchId);
        });

        assertEquals("Match not found with id: " + nonExistentMatchId, exception.getMessage());
        verify(matchRepository, times(1)).findById(nonExistentMatchId);
    }

    // --- Test Cases for findAllMatches ---

    @Test
    @DisplayName("Should find all matches")
    void findAllMatches_Success() {
        List<Match> matches = Arrays.asList(scheduledMatch, inProgressMatch);
        when(matchRepository.findAll()).thenReturn(matches);

        List<Match> result = matchService.findAllMatches();

        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.contains(scheduledMatch));
        assertTrue(result.contains(inProgressMatch));
        verify(matchRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Should return empty list if no matches found")
    void findAllMatches_Empty() {
        when(matchRepository.findAll()).thenReturn(Collections.emptyList());

        List<Match> result = matchService.findAllMatches();

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(matchRepository, times(1)).findAll();
    }

    // --- Test Cases for findMatchesByCompetitionId ---

    @Test
    @DisplayName("Should find matches by competition ID successfully")
    void findMatchesByCompetitionId_Success() {
        List<Match> compMatches = Arrays.asList(scheduledMatch, inProgressMatch);
        when(competitionRepository.existsById(roundRobinCompetition.getId())).thenReturn(true);
        when(matchRepository.findByCompetitionId(roundRobinCompetition.getId())).thenReturn(compMatches);

        List<Match> result = matchService.findMatchesByCompetitionId(roundRobinCompetition.getId());

        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.contains(scheduledMatch));
        verify(competitionRepository, times(1)).existsById(roundRobinCompetition.getId());
        verify(matchRepository, times(1)).findByCompetitionId(roundRobinCompetition.getId());
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException if competition not found when finding by competition ID")
    void findMatchesByCompetitionId_CompetitionNotFound() {
        Long nonExistentCompId = 99L;
        when(competitionRepository.existsById(nonExistentCompId)).thenReturn(false);

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
            matchService.findMatchesByCompetitionId(nonExistentCompId);
        });

        assertEquals("Competition not found with id: " + nonExistentCompId, exception.getMessage());
        verify(matchRepository, never()).findByCompetitionId(anyLong());
    }

    // --- Test Cases for findMatchesByCompetitionIdAndRoundNumber ---

    @Test
    @DisplayName("Should find matches by competition ID and round number successfully")
    void findMatchesByCompetitionIdAndRoundNumber_Success() {
        List<Match> roundMatches = Arrays.asList(scheduledMatch); // Assuming scheduledMatch is in round 1
        when(competitionRepository.existsById(roundRobinCompetition.getId())).thenReturn(true);
        when(matchRepository.findByCompetitionIdAndRoundNumber(roundRobinCompetition.getId(), 1)).thenReturn(roundMatches);

        List<Match> result = matchService.findMatchesByCompetitionIdAndRoundNumber(roundRobinCompetition.getId(), 1);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.contains(scheduledMatch));
        verify(competitionRepository, times(1)).existsById(roundRobinCompetition.getId());
        verify(matchRepository, times(1)).findByCompetitionIdAndRoundNumber(roundRobinCompetition.getId(), 1);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException if competition not found when finding by round number")
    void findMatchesByCompetitionIdAndRoundNumber_CompetitionNotFound() {
        Long nonExistentCompId = 99L;
        when(competitionRepository.existsById(nonExistentCompId)).thenReturn(false);

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
            matchService.findMatchesByCompetitionIdAndRoundNumber(nonExistentCompId, 1);
        });

        assertEquals("Competition not found with id: " + nonExistentCompId, exception.getMessage());
        verify(matchRepository, never()).findByCompetitionIdAndRoundNumber(anyLong(), anyInt());
    }

    // --- Test Cases for findMatchesByPlayerId ---

    @Test
    @DisplayName("Should find matches by player ID successfully")
    void findMatchesByPlayerId_Success() {
        List<Match> playerMatches = Arrays.asList(scheduledMatch, inProgressMatch); // Both involve player1
        when(userRepository.existsById(player1.getId())).thenReturn(true);
        when(matchRepository.findByPlayerOneIdOrPlayerTwoId(player1.getId(), player1.getId())).thenReturn(playerMatches);

        List<Match> result = matchService.findMatchesByPlayerId(player1.getId());

        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.contains(scheduledMatch));
        verify(userRepository, times(1)).existsById(player1.getId());
        verify(matchRepository, times(1)).findByPlayerOneIdOrPlayerTwoId(player1.getId(), player1.getId());
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException if player not found when finding by player ID")
    void findMatchesByPlayerId_PlayerNotFound() {
        Long nonExistentPlayerId = 99L;
        when(userRepository.existsById(nonExistentPlayerId)).thenReturn(false);

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
            matchService.findMatchesByPlayerId(nonExistentPlayerId);
        });

        assertEquals("Player not found with id: " + nonExistentPlayerId, exception.getMessage());
        verify(matchRepository, never()).findByPlayerOneIdOrPlayerTwoId(anyLong(), anyLong());
    }


    // --- Test Cases for updateMatch ---

    @Test
    @DisplayName("Should successfully update a match's status and scores to IN_PROGRESS")
    void updateMatch_Success_InProgressStatusAndScores() {
        Long matchId = 1L;
        Match existing = new Match(matchId, roundRobinCompetition, 1,
                player1, player2, null, MatchStatus.SCHEDULED, null, null, LocalDateTime.now().plusDays(1), null, null);

        Match updates = new Match(matchId, roundRobinCompetition, 1,
                player1, player2, null, MatchStatus.IN_PROGRESS, 2, 1, LocalDateTime.now().plusDays(1), null, null);


        when(matchRepository.findById(matchId)).thenReturn(Optional.of(existing));
        //when(userRepository.findById(player1.getId())).thenReturn(Optional.of(player1)); // For winner validation if any
        //when(userRepository.findById(player2.getId())).thenReturn(Optional.of(player2));
        when(matchRepository.save(any(Match.class))).thenReturn(updates);

        Match result = matchService.updateMatch(matchId, updates);

        assertNotNull(result);
        assertEquals(MatchStatus.IN_PROGRESS, result.getStatus());
        assertEquals(2, result.getScorePlayerOne());
        assertEquals(1, result.getScorePlayerTwo());
        assertNull(result.getWinner()); // Still no winner for IN_PROGRESS
        verify(matchRepository, times(1)).save(existing);
    }

    @Test
    @DisplayName("Should successfully update a match to FINISHED (Round Robin) with a winner")
    void updateMatch_Success_FinishedRoundRobin() {
        Long matchId = 1L;
        Match existing = new Match(matchId, roundRobinCompetition, 1,
                player1, player2, null, MatchStatus.IN_PROGRESS, 3, 2, LocalDateTime.now().plusDays(1), null, null);

        Match updates = new Match(matchId, roundRobinCompetition, 1,
                player1, player2, player1, MatchStatus.FINISHED, 6, 4, LocalDateTime.now().plusDays(1), null, null);

        when(matchRepository.findById(matchId)).thenReturn(Optional.of(existing));
        when(userRepository.findById(player1.getId())).thenReturn(Optional.of(player1)); // For winner validation
        //when(userRepository.findById(player2.getId())).thenReturn(Optional.of(player2));
        when(matchRepository.save(any(Match.class))).thenReturn(updates);

        Match result = matchService.updateMatch(matchId, updates);

        assertNotNull(result);
        assertEquals(MatchStatus.FINISHED, result.getStatus());
        assertEquals(6, result.getScorePlayerOne());
        assertEquals(4, result.getScorePlayerTwo());
        assertEquals(player1, result.getWinner());
        verify(matchRepository, times(1)).save(existing);
    }

    @Test
    @DisplayName("Should successfully update a match to FINISHED (Round Robin) with a draw")
    void updateMatch_Success_FinishedRoundRobinDraw() {
        Long matchId = 1L;
        Match existing = new Match(matchId, roundRobinCompetition, 1,
                player1, player2, null, MatchStatus.IN_PROGRESS, 4, 4, LocalDateTime.now().plusDays(1), null, null);

        Match updates = new Match(matchId, roundRobinCompetition, 1,
                player1, player2, null, MatchStatus.FINISHED, 5, 5, LocalDateTime.now().plusDays(1), null, null);

        when(matchRepository.findById(matchId)).thenReturn(Optional.of(existing));
        //when(userRepository.findById(player1.getId())).thenReturn(Optional.of(player1));
        //when(userRepository.findById(player2.getId())).thenReturn(Optional.of(player2));
        when(matchRepository.save(any(Match.class))).thenReturn(updates);

        Match result = matchService.updateMatch(matchId, updates);

        assertNotNull(result);
        assertEquals(MatchStatus.FINISHED, result.getStatus());
        assertEquals(5, result.getScorePlayerOne());
        assertEquals(5, result.getScorePlayerTwo());
        assertNull(result.getWinner()); // Winner is null for a draw in ROUND_ROBIN
        verify(matchRepository, times(1)).save(existing);
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException if updating to FINISHED (Knockout) with tied scores")
    void updateMatch_FinishedKnockoutTiedScores_ThrowsException() {
        Long matchId = 1L;
        Match existing = new Match(matchId, knockoutCompetition, 1,
                player1, player3, null, MatchStatus.IN_PROGRESS, 4, 4, LocalDateTime.now().plusDays(1), null, null);

        Match updates = new Match(matchId, knockoutCompetition, 1,
                player1, player3, null, MatchStatus.FINISHED, 5, 5, LocalDateTime.now().plusDays(1), null, null); // Tied scores

        when(matchRepository.findById(matchId)).thenReturn(Optional.of(existing));
        //when(userRepository.findById(player1.getId())).thenReturn(Optional.of(player1));
        //when(userRepository.findById(player3.getId())).thenReturn(Optional.of(player3));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            matchService.updateMatch(matchId, updates);
        });

        assertEquals("Winner must be set for FINISHED matches.", exception.getMessage());
        verify(matchRepository, never()).save(any(Match.class));
    }


    @Test
    @DisplayName("Should throw ResourceNotFoundException if match to update not found")
    void updateMatch_NotFound() {
        Long nonExistentMatchId = 99L;
        when(matchRepository.findById(nonExistentMatchId)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
            matchService.updateMatch(nonExistentMatchId, new Match());
        });

        assertEquals("Match not found with id: " + nonExistentMatchId, exception.getMessage());
        verify(matchRepository, never()).save(any(Match.class));
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException if updating IN_PROGRESS match with winner")
    void updateMatch_InProgressWithWinner_ThrowsException() {
        Long matchId = 1L;
        Match existing = new Match(matchId, roundRobinCompetition, 1,
                player1, player2, null, MatchStatus.IN_PROGRESS, 3, 2, LocalDateTime.now().plusDays(1), null, null);

        Match updates = new Match(matchId, roundRobinCompetition, 1,
                player1, player2, player1, MatchStatus.IN_PROGRESS, 3, 2, LocalDateTime.now().plusDays(1), null, null);

        when(matchRepository.findById(matchId)).thenReturn(Optional.of(existing));
        when(userRepository.findById(player1.getId())).thenReturn(Optional.of(player1));
        //when(userRepository.findById(player2.getId())).thenReturn(Optional.of(player2));
        when(userRepository.findById(player1.getId())).thenReturn(Optional.of(player1)); // For winner validation

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            matchService.updateMatch(matchId, updates);
        });
        assertEquals("Winner cannot be set for IN_PROGRESS matches.", exception.getMessage());
        verify(matchRepository, never()).save(any(Match.class));
    }

    @Test
    @DisplayName("Should update score when match is IN_PROGRESS")
    void updateMatchScore_Success_WhenInProgress() {
        // Arrange
        Match match = new Match();
        match.setStatus(MatchStatus.IN_PROGRESS);
        UpdateMatchScoreRequest scoreRequest = new UpdateMatchScoreRequest();
        scoreRequest.setScorePlayerOne(5);
        scoreRequest.setScorePlayerTwo(2);

        when(matchRepository.findById(1L)).thenReturn(Optional.of(match));
        // FIX: Use thenAnswer here as well for consistency and robustness
        when(matchRepository.save(any(Match.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Match updatedMatch = matchService.updateMatchScore(1L, scoreRequest);

        // Assert
        assertEquals(5, updatedMatch.getScorePlayerOne());
        assertEquals(2, updatedMatch.getScorePlayerTwo());
    }

    @Test
    @DisplayName("Should throw exception when updating score for a SCHEDULED match")
    void updateMatchScore_ThrowsException_WhenNotInProgress() {
        Match match = new Match();
        // Arrange
        match.setStatus(MatchStatus.SCHEDULED);
        UpdateMatchScoreRequest scoreRequest = new UpdateMatchScoreRequest();
        scoreRequest.setScorePlayerOne(1);
        scoreRequest.setScorePlayerTwo(0);

        when(matchRepository.findById(1L)).thenReturn(Optional.of(match));

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            matchService.updateMatchScore(1L, scoreRequest);
        });
    }

    @Test
    @DisplayName("Should set winner when status changes to FINISHED")
    void updateMatchStatus_SetsWinner_WhenFinished() {
        // Arrange
        // This local match object has players assigned
        Match matchWithPlayers = new Match();
        matchWithPlayers.setPlayerOne(player1);
        matchWithPlayers.setPlayerTwo(player2);
        matchWithPlayers.setStatus(MatchStatus.IN_PROGRESS);
        matchWithPlayers.setScorePlayerOne(10);
        matchWithPlayers.setScorePlayerTwo(5);

        UpdateMatchStatusRequest statusRequest = new UpdateMatchStatusRequest();
        statusRequest.setStatus(MatchStatus.FINISHED);

        when(matchRepository.findById(1L)).thenReturn(Optional.of(matchWithPlayers));
        // FIX: Use thenAnswer to return the object that was passed to save()
        when(matchRepository.save(any(Match.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Match updatedMatch = matchService.updateMatchStatus(1L, statusRequest);

        // Assert
        assertEquals(MatchStatus.FINISHED, updatedMatch.getStatus());
        assertNotNull(updatedMatch.getWinner(), "Winner should not be null");
        assertEquals(player1.getId(), updatedMatch.getWinner().getId()); // Assert against the winner
    }


    @Test
    @DisplayName("Should clear winner when status changes from FINISHED to IN_PROGRESS")
    void updateMatchStatus_ClearsWinner_WhenReOpened() {
        Match match = new Match();
        // Arrange
        match.setStatus(MatchStatus.FINISHED);
        match.setWinner(player1);
        UpdateMatchStatusRequest statusRequest = new UpdateMatchStatusRequest();
        statusRequest.setStatus(MatchStatus.IN_PROGRESS);

        when(matchRepository.findById(1L)).thenReturn(Optional.of(match));
        when(matchRepository.save(any(Match.class))).thenReturn(match);

        // Act
        Match updatedMatch = matchService.updateMatchStatus(1L, statusRequest);

        // Assert
        assertEquals(MatchStatus.IN_PROGRESS, updatedMatch.getStatus());
        assertNull(updatedMatch.getWinner());
    }

    // --- Test Cases for deleteMatch ---

    @Test
    @DisplayName("Should successfully delete a match")
    void deleteMatch_Success() {
        Long matchId = 1L;
        Match matchToDelete = new Match();
        matchToDelete.setId(matchId);
        when(matchRepository.findById(matchId)).thenReturn(Optional.of(matchToDelete));
        doNothing().when(matchRepository).delete(matchToDelete);

        assertDoesNotThrow(() -> matchService.deleteMatch(matchId));

        verify(matchRepository, times(1)).findById(matchId);
        verify(matchRepository, times(1)).delete(matchToDelete);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when deleting a non-existent match")
    void deleteMatch_NotFound() {
        Long nonExistentMatchId = 99L;
        when(matchRepository.findById(nonExistentMatchId)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
            matchService.deleteMatch(nonExistentMatchId);
        });

        assertEquals("Match not found with id: " + nonExistentMatchId, exception.getMessage());
        verify(matchRepository, never()).delete(any(Match.class));
    }
}