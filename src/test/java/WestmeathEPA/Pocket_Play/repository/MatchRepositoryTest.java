package WestmeathEPA.Pocket_Play.repository;

import WestmeathEPA.Pocket_Play.model.Competition;
import WestmeathEPA.Pocket_Play.model.Match;
import WestmeathEPA.Pocket_Play.model.User;
import WestmeathEPA.Pocket_Play.enums.CompetitionStatus;
import WestmeathEPA.Pocket_Play.enums.CompetitionType;
import WestmeathEPA.Pocket_Play.enums.MatchStatus;
import WestmeathEPA.Pocket_Play.enums.Roles;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
public class MatchRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private MatchRepository matchRepository;

    @Test
    void testSaveAndFindMatch() {
        // Create and persist a Competition for the Match using persist
        Competition competition = new Competition(
                null, // ID set to null for Long type, expecting auto-generation
                "Test Competition",
                CompetitionType.KNOCKOUT,
                CompetitionStatus.PLANNED,
                LocalDateTime.now().plusDays(1),
                LocalDateTime.now().plusDays(5),
                LocalDateTime.now(),
                LocalDateTime.now()
        );
        entityManager.persist(competition); // Changed from merge to persist
        entityManager.flush(); // Flush to get ID

        // Create and persist Users for players using persist
        User playerOne = new User(
                null, // ID set to null for Long type, expecting auto-generation
                "Player One",
                "player1Pass!",
                "player1@example.com",
                Roles.PLAYER,
                true,
                LocalDateTime.now(),
                LocalDateTime.now()
        );
        entityManager.persist(playerOne); // Changed from merge to persist
        entityManager.flush(); // Flush to get ID

        User playerTwo = new User(
                null, // ID set to null for Long type, expecting auto-generation
                "Player Two",
                "player2Pass!",
                "player2@example.com",
                Roles.PLAYER,
                true,
                LocalDateTime.now(),
                LocalDateTime.now()
        );
        entityManager.persist(playerTwo); // Changed from merge to persist
        entityManager.flush(); // Flush to get ID

        Match match = new Match(
                null, // ID set to null for Long type
                competition,
                1,
                playerOne,
                playerTwo,
                null,
                MatchStatus.SCHEDULED,
                null,
                null,
                LocalDateTime.now().plusDays(1),
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        Match savedMatch = matchRepository.save(match);
        entityManager.flush();

        assertThat(savedMatch).isNotNull();
        assertThat(savedMatch.getId()).isPositive();
        assertThat(savedMatch.getCompetition().getId()).isEqualTo(competition.getId());
        assertThat(savedMatch.getRoundNumber()).isEqualTo(1);
        assertThat(savedMatch.getPlayerOne().getId()).isEqualTo(playerOne.getId());
        assertThat(savedMatch.getPlayerTwo().getId()).isEqualTo(playerTwo.getId());
        assertThat(savedMatch.getStatus()).isEqualTo(MatchStatus.SCHEDULED);

        Optional<Match> foundMatch = matchRepository.findById(savedMatch.getId());
        assertThat(foundMatch).isPresent();
        assertThat(foundMatch.get().getRoundNumber()).isEqualTo(1);
        assertThat(foundMatch.get().getCompetition().getId()).isEqualTo(competition.getId());
    }

    @Test
    void testFindAllMatches() {
        // Create and persist a Competition for the Match using persist
        Competition competition = new Competition(
                null, // ID set to null for Long type
                "Test Competition",
                CompetitionType.KNOCKOUT,
                CompetitionStatus.PLANNED,
                LocalDateTime.now().plusDays(1),
                LocalDateTime.now().plusDays(5),
                LocalDateTime.now(),
                LocalDateTime.now()
        );
        entityManager.persist(competition); // Changed from merge to persist
        entityManager.flush();

        // Create and persist Users for players using persist
        User playerOne = new User(
                null, // ID set to null for Long type
                "Player One",
                "player1Pass!",
                "player1@example.com",
                Roles.PLAYER,
                true,
                LocalDateTime.now(),
                LocalDateTime.now()
        );
        entityManager.persist(playerOne); // Changed from merge to persist
        entityManager.flush();

        User playerTwo = new User(
                null, // ID set to null for Long type
                "Player Two",
                "player2Pass!",
                "player2@example.com",
                Roles.PLAYER,
                true,
                LocalDateTime.now(),
                LocalDateTime.now()
        );
        entityManager.persist(playerTwo); // Changed from merge to persist
        entityManager.flush();

        User winner = new User(
                null, // ID set to null for Long type
                "Winner Player",
                "w1nnerPass!",
                "winner@example.com",
                Roles.PLAYER,
                true,
                LocalDateTime.now(),
                LocalDateTime.now()
        );
        entityManager.persist(winner); // Changed from merge to persist
        entityManager.flush();

        Match match1 = new Match(null, competition, 1, playerOne, playerTwo, null,
                MatchStatus.SCHEDULED, null, null, LocalDateTime.now().plusDays(1),
                LocalDateTime.now(), LocalDateTime.now());
        matchRepository.save(match1);
        Match match2 = new Match(null, competition, 2, playerTwo, playerOne, winner,
                MatchStatus.FINISHED, 3, 1, LocalDateTime.now().plusDays(2),
                LocalDateTime.now(), LocalDateTime.now());
        matchRepository.save(match2);
        entityManager.flush();

        List<Match> matches = matchRepository.findAll();
        assertThat(matches).hasSize(2);
    }

    @Test
    void testUpdateMatch() {
        // Create and persist a Competition for the Match using persist
        Competition competition = new Competition(
                null, // ID set to null for Long type
                "Test Competition",
                CompetitionType.KNOCKOUT,
                CompetitionStatus.PLANNED,
                LocalDateTime.now().plusDays(1),
                LocalDateTime.now().plusDays(5),
                LocalDateTime.now(),
                LocalDateTime.now()
        );
        entityManager.persist(competition); // Changed from merge to persist
        entityManager.flush();

        // Create and persist Users for players using persist
        User playerOne = new User(
                null, // ID set to null for Long type
                "Player One",
                "player1Pass!",
                "player1@example.com",
                Roles.PLAYER,
                true,
                LocalDateTime.now(),
                LocalDateTime.now()
        );
        entityManager.persist(playerOne); // Changed from merge to persist
        entityManager.flush();

        User playerTwo = new User(
                null, // ID set to null for Long type
                "Player Two",
                "player2Pass!",
                "player2@example.com",
                Roles.PLAYER,
                true,
                LocalDateTime.now(),
                LocalDateTime.now()
        );
        entityManager.persist(playerTwo); // Changed from merge to persist
        entityManager.flush();

        User winner = new User(
                null, // ID set to null for Long type
                "Winner Player",
                "hashedW1nPass!",
                "winner@example.com",
                Roles.PLAYER,
                true,
                LocalDateTime.now(),
                LocalDateTime.now()
        );
        entityManager.persist(winner); // Changed from merge to persist
        entityManager.flush();

        Match match = new Match(null, competition, 1, playerOne, playerTwo, null,
                MatchStatus.SCHEDULED, null, null, LocalDateTime.now().plusDays(1),
                LocalDateTime.now(), LocalDateTime.now());
        Match savedMatch = matchRepository.save(match);
        entityManager.flush();

        // For updates, if the entity is detached, merge might still be appropriate
        // However, if savedMatch is still managed by the context, direct modification is fine.
        savedMatch.setStatus(MatchStatus.IN_PROGRESS);
        savedMatch.setWinner(winner);
        savedMatch.setScorePlayerOne(1);
        savedMatch.setScorePlayerTwo(0);
        Match updatedMatch = matchRepository.save(savedMatch); // save() internally uses merge or persist based on entity state
        entityManager.flush();

        Optional<Match> foundMatch = matchRepository.findById(updatedMatch.getId());
        assertThat(foundMatch).isPresent();
        assertThat(foundMatch.get().getStatus()).isEqualTo(MatchStatus.IN_PROGRESS);
        assertThat(foundMatch.get().getWinner()).isNotNull();
        assertThat(foundMatch.get().getWinner().getId()).isEqualTo(winner.getId());
        assertThat(foundMatch.get().getScorePlayerOne()).isEqualTo(1);
        assertThat(foundMatch.get().getScorePlayerTwo()).isEqualTo(0);
    }

    @Test
    void testDeleteMatch() {
        // Create and persist a Competition for the Match using persist
        Competition competition = new Competition(
                null, // ID set to null for Long type
                "Test Competition",
                CompetitionType.KNOCKOUT,
                CompetitionStatus.PLANNED,
                LocalDateTime.now().plusDays(1),
                LocalDateTime.now().plusDays(5),
                LocalDateTime.now(),
                LocalDateTime.now()
        );
        entityManager.persist(competition); // Changed from merge to persist
        entityManager.flush();

        // Create and persist Users for players using persist
        User playerOne = new User(
                null, // ID set to null for Long type
                "Player One",
                "player1Pass!",
                "player1@example.com",
                Roles.PLAYER,
                true,
                LocalDateTime.now(),
                LocalDateTime.now()
        );
        entityManager.persist(playerOne); // Changed from merge to persist
        entityManager.flush();

        User playerTwo = new User(
                null, // ID set to null for Long type
                "Player Two",
                "player2Pass!",
                "player2@example.com",
                Roles.PLAYER,
                true,
                LocalDateTime.now(),
                LocalDateTime.now()
        );
        entityManager.persist(playerTwo); // Changed from merge to persist
        entityManager.flush();

        Match match = new Match(null, competition, 1, playerOne, playerTwo, null,
                MatchStatus.SCHEDULED, null, null, LocalDateTime.now().plusDays(1),
                LocalDateTime.now(), LocalDateTime.now());
        Match savedMatch = matchRepository.save(match);
        entityManager.flush();

        Long matchId = savedMatch.getId();
        matchRepository.deleteById(matchId);
        entityManager.flush();

        Optional<Match> foundMatch = matchRepository.findById(matchId);
        assertThat(foundMatch).isNotPresent();
    }

    @Test
    void testFindByCompetitionId() {
        // Create and persist a Competition for the Match using persist
        Competition competition = new Competition(
                null, // ID set to null for Long type
                "Test Competition",
                CompetitionType.KNOCKOUT,
                CompetitionStatus.PLANNED,
                LocalDateTime.now().plusDays(1),
                LocalDateTime.now().plusDays(5),
                LocalDateTime.now(),
                LocalDateTime.now()
        );
        entityManager.persist(competition); // Changed from merge to persist
        entityManager.flush();

        // Create and persist Users for players using persist
        User playerOne = new User(
                null, // ID set to null for Long type
                "Player One",
                "player1Pass",
                "player1@example.com",
                Roles.PLAYER,
                true,
                LocalDateTime.now(),
                LocalDateTime.now()
        );
        entityManager.persist(playerOne); // Changed from merge to persist
        entityManager.flush();

        User playerTwo = new User(
                null, // ID set to null for Long type
                "Player Two",
                "player2Pass!",
                "player2@example.com",
                Roles.PLAYER,
                true,
                LocalDateTime.now(),
                LocalDateTime.now()
        );
        entityManager.persist(playerTwo); // Changed from merge to persist
        entityManager.flush();

        Match match1 = new Match(null, competition, 1, playerOne, playerTwo, null,
                MatchStatus.SCHEDULED, null, null, LocalDateTime.now().plusDays(1),
                LocalDateTime.now(), LocalDateTime.now());
        matchRepository.save(match1);

        Competition otherCompetition = new Competition(
                null, // ID set to null for Long type
                "Other Comp",
                CompetitionType.ROUND_ROBIN,
                CompetitionStatus.FINISHED,
                LocalDateTime.now().plusDays(1),
                LocalDateTime.now().plusDays(10),
                LocalDateTime.now(),
                LocalDateTime.now());
        entityManager.persist(otherCompetition); // Changed from merge to persist
        entityManager.flush();

        Match match2 = new Match(null, otherCompetition, 1, playerOne, playerTwo, null,
                MatchStatus.SCHEDULED, null, null, LocalDateTime.now().plusDays(1),
                LocalDateTime.now(), LocalDateTime.now());
        matchRepository.save(match2);
        entityManager.flush();

        List<Match> matchesInTestCompetition = matchRepository.findByCompetitionId(competition.getId());
        assertThat(matchesInTestCompetition).hasSize(1);
        assertThat(matchesInTestCompetition.get(0).getId()).isEqualTo(match1.getId());
    }

    @Test
    void testFindByCompetitionIdAndRoundNumber() {
        // Create and persist a Competition for the Match using persist
        Competition competition = new Competition(
                null, // ID set to null for Long type
                "Test Competition",
                CompetitionType.KNOCKOUT,
                CompetitionStatus.PLANNED,
                LocalDateTime.now().plusDays(1),
                LocalDateTime.now().plusDays(5),
                LocalDateTime.now(),
                LocalDateTime.now()
        );
        entityManager.persist(competition); // Changed from merge to persist
        entityManager.flush();

        // Create and persist Users for players using persist
        User playerOne = new User(
                null, // ID set to null for Long type
                "Player One",
                "player1Pass!",
                "player1@example.com",
                Roles.PLAYER,
                true,
                LocalDateTime.now(),
                LocalDateTime.now()
        );
        entityManager.persist(playerOne); // Changed from merge to persist
        entityManager.flush();

        User playerTwo = new User(
                null, // ID set to null for Long type
                "Player Two",
                "player2Pass!",
                "player2@example.com",
                Roles.PLAYER,
                true,
                LocalDateTime.now(),
                LocalDateTime.now()
        );
        entityManager.persist(playerTwo); // Changed from merge to persist
        entityManager.flush();

        Match match1 = new Match(null, competition, 1, playerOne, playerTwo, null,
                MatchStatus.SCHEDULED, null, null, LocalDateTime.now().plusDays(1),
                LocalDateTime.now(), LocalDateTime.now());
        matchRepository.save(match1);
        Match match2 = new Match(null, competition, 2, playerTwo, playerOne, null,
                MatchStatus.SCHEDULED, null, null, LocalDateTime.now().plusDays(2),
                LocalDateTime.now(), LocalDateTime.now());
        matchRepository.save(match2);
        Match match3 = new Match(null, competition, 1, playerOne, playerTwo, null,
                MatchStatus.SCHEDULED, null, null, LocalDateTime.now().plusDays(3),
                LocalDateTime.now(), LocalDateTime.now());
        matchRepository.save(match3);
        entityManager.flush();

        List<Match> matchesInRound1 = matchRepository.findByCompetitionIdAndRoundNumber(competition.getId(), 1);
        assertThat(matchesInRound1).hasSize(2);
        assertThat(matchesInRound1).extracting(Match::getRoundNumber).containsOnly(1);
    }
}