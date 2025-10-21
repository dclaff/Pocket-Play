package WestmeathEPA.Pocket_Play.repository;

import WestmeathEPA.Pocket_Play.enums.CompetitionStatus;
import WestmeathEPA.Pocket_Play.enums.CompetitionType;
import WestmeathEPA.Pocket_Play.model.Competition;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.data.auditing.DateTimeProvider;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test") // Ensures H2 test profile is used
public class CompetitionRepositoryTest {

    // --- Nested Configuration for JPA Auditing in Tests ---
    // This is crucial to ensure @CreatedDate and @LastModifiedDate work in @DataJpaTest
    @TestConfiguration
    @EnableJpaAuditing
    static class TestAuditingConfiguration {
        @Bean
        public DateTimeProvider auditingDateTimeProvider() {
            return () -> Optional.of(LocalDateTime.now());
        }
    }
    // --- End of Test Configuration ---

    @Autowired
    private CompetitionRepository competitionRepository;

    @Autowired
    private TestEntityManager entityManager; // Useful for directly persisting entities for test setup

    @Test
    void testSaveAndFindCompetition() {
        // Given: A new competition object
        Competition competition = new Competition();
        competition.setName("Spring Championship");
        competition.setType(CompetitionType.ROUND_ROBIN); // Assuming ROUND_ROBIN is a value in CompetitionType
        competition.setStatus(CompetitionStatus.PLANNED); // Assuming PLANNED is a value in CompetitionStatus
        competition.setStartDate(LocalDateTime.now().plusDays(1));
        competition.setEndDate(LocalDateTime.now().plusDays(5));

        // When: Saving the competition
        Competition savedCompetition = competitionRepository.save(competition);

        entityManager.flush(); // Ensure data is written to DB
        entityManager.clear(); // Detach to ensure re-read from DB

        // Then: The competition should be saved with an ID and audit timestamps
        assertThat(savedCompetition).isNotNull();
        assertThat(savedCompetition.getId()).isNotNull();
        assertThat(savedCompetition.getCreatedAt()).isNotNull();
        assertThat(savedCompetition.getUpdatedAt()).isNotNull();

        Optional<Competition> foundCompetition = competitionRepository.findById(savedCompetition.getId());
        assertThat(foundCompetition).isPresent();
        assertThat(foundCompetition.get().getName()).isEqualTo("Spring Championship");
        assertThat(foundCompetition.get().getType()).isEqualTo(CompetitionType.ROUND_ROBIN);
        assertThat(foundCompetition.get().getStatus()).isEqualTo(CompetitionStatus.PLANNED);
    }

    @Test
    void testFindByName() {
        // Given: Competitions exist
        Competition comp1 = new Competition();
        comp1.setName("Summer Tournament");
        comp1.setType(CompetitionType.KNOCKOUT);
        comp1.setStatus(CompetitionStatus.ACTIVE);
        comp1.setStartDate(LocalDateTime.now().plusDays(5));
        entityManager.persist(comp1);

        Competition comp2 = new Competition();
        comp2.setName("Winter League");
        comp2.setType(CompetitionType.ROUND_ROBIN);
        comp2.setStatus(CompetitionStatus.ACTIVE);
        comp2.setStartDate(LocalDateTime.now().plusDays(5));
        entityManager.persist(comp2);

        entityManager.flush();
        entityManager.clear();

        // When: Finding by name
        Optional<Competition> found = competitionRepository.findByName("Summer Tournament");

        // Then: The correct competition should be found
        assertThat(found).isPresent();
        assertThat(found.get().getType()).isEqualTo(CompetitionType.KNOCKOUT);
    }

    @Test
    void testUpdateCompetitionStatus() {
        // Given: An existing competition
        Competition competition = new Competition();
        competition.setName("Old Comp");
        competition.setType(CompetitionType.ROUND_ROBIN);
        competition.setStatus(CompetitionStatus.PLANNED);
        competition.setStartDate(LocalDateTime.now().plusDays(5));
        entityManager.persist(competition);
        entityManager.flush();
        entityManager.clear();

        // When: Updating its status
        Competition compToUpdate = competitionRepository.findById(competition.getId()).get();
        compToUpdate.setStatus(CompetitionStatus.FINISHED);
        competitionRepository.save(compToUpdate);
        entityManager.flush();
        entityManager.clear();

        // Then: The status should be updated
        Optional<Competition> updatedComp = competitionRepository.findById(competition.getId());
        assertThat(updatedComp).isPresent();
        assertThat(updatedComp.get().getStatus()).isEqualTo(CompetitionStatus.FINISHED);
    }

    @Test
    void testDeleteCompetition() {
        // Given: A competition to delete
        Competition competition = new Competition();
        competition.setName("To Be Deleted");
        competition.setType(CompetitionType.KNOCKOUT);
        competition.setStatus(CompetitionStatus.PLANNED);
        competition.setStartDate(LocalDateTime.now().plusDays(5));
        entityManager.persist(competition);
        entityManager.flush();

        // When: Deleting the competition
        competitionRepository.deleteById(competition.getId());
        entityManager.flush();
        entityManager.clear();

        // Then: It should no longer be found
        Optional<Competition> deletedComp = competitionRepository.findById(competition.getId());
        assertThat(deletedComp).isNotPresent();
    }

    @Test
    void testFindByType() {
        // Given: multiple competitions with different types
        entityManager.persist(createCompetition("CompA", CompetitionType.ROUND_ROBIN, CompetitionStatus.ACTIVE));
        entityManager.persist(createCompetition("CompB", CompetitionType.KNOCKOUT, CompetitionStatus.PLANNED));
        entityManager.persist(createCompetition("CompC", CompetitionType.ROUND_ROBIN, CompetitionStatus.FINISHED));
        entityManager.flush();
        entityManager.clear();

        // When: finding competitions of type LEAGUE
        List<Competition> leagues = competitionRepository.findByType(CompetitionType.ROUND_ROBIN);

        // Then: only LEAGUE competitions are returned
        assertThat(leagues).hasSize(2);
        assertThat(leagues).extracting(Competition::getName).containsExactlyInAnyOrder("CompA", "CompC");
    }

    // Helper method for creating Competition objects in tests
    private Competition createCompetition(String name, CompetitionType type, CompetitionStatus status) {
        Competition competition = new Competition();
        competition.setName(name);
        competition.setType(type);
        competition.setStatus(status);
        competition.setStartDate(LocalDateTime.now().plusDays(1)); // Future date for example
        competition.setEndDate(LocalDateTime.now().plusDays(10)); // Future date for example
        return competition;
    }
}