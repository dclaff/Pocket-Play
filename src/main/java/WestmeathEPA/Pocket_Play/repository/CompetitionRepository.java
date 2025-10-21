package WestmeathEPA.Pocket_Play.repository;

import WestmeathEPA.Pocket_Play.model.Competition; // Make sure to use your actual Competition class's package
import WestmeathEPA.Pocket_Play.enums.CompetitionType;
import WestmeathEPA.Pocket_Play.enums.CompetitionStatus;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository // Optional but good practice
public interface CompetitionRepository extends JpaRepository<Competition, Long> {
    // Custom query methods (Spring Data JPA automatically implements these)

    // Find competitions by their name (case-sensitive)
    Optional<Competition> findByName(String name);

    //Checks to see if competition with the same name already exists
    boolean existsByName(String name);

    // Find competitions by their type
    List<Competition> findByType(CompetitionType type);

    // Find competitions by their status
    List<Competition> findByStatus(CompetitionStatus status);

    // Find competitions by name and type
    Optional<Competition> findByNameAndType(String name, CompetitionType type);

    // Find competitions with a start date after a certain point
    List<Competition> findByStartDateAfter(LocalDateTime dateTime);

    // Find competitions with a status and a start date before a certain point
    List<Competition> findByStatusAndStartDateBefore(CompetitionStatus status, LocalDateTime dateTime);


}