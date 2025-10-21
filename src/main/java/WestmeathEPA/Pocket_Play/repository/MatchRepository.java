package WestmeathEPA.Pocket_Play.repository;

import WestmeathEPA.Pocket_Play.model.Match;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository // Optional, but good practice for clarity
public interface MatchRepository extends JpaRepository<Match, Long> {

    // You can add custom query methods here if needed
    // For example, finding matches by competition:
    List<Match> findByCompetitionId(Long competitionId);

    List<Match> findByCompetitionName(String name);

    // Finding matches by round number within a competition:
    List<Match> findByCompetitionIdAndRoundNumber(Long competitionId, int roundNumber);

    List<Match> findByCompetitionNameAndRoundNumber(String competitionName, int roundNumber);

    // Finding matches for a specific player:
    List<Match> findByPlayerOneIdOrPlayerTwoId(Long playerOneId, Long playerTwoId);

    // Check for duplicate matches
    boolean existsByCompetitionIdAndRoundNumberAndPlayerOneIdAndPlayerTwoId(
            Long competitionId, int roundNumber, Long playerOneId, Long PlayerTwoId);

    // Check with inverse player order Validation (PlayerTwo vs PlayerOne)
    boolean existsByCompetitionIdAndRoundNumberAndPlayerTwoIdAndPlayerOneId(
            Long competitionId, int roundNumber, Long playerTwoId, Long PlayerOneId);

    // More complex queries can be defined using @Query annotation
    // Example: Find matches with a certain status
    // @Query("SELECT m FROM Match m WHERE m.status = :status")
    // List<Match> findByMatchStatus(@Param("status") MatchStatus status);

}