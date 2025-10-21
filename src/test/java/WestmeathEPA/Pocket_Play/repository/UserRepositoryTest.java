package WestmeathEPA.Pocket_Play.repository;

import WestmeathEPA.Pocket_Play.enums.Roles;
import WestmeathEPA.Pocket_Play.model.User;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.data.auditing.DateTimeProvider;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime; //Required for auditing fields if you decide to set them manually for some reason
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test") //Ensures H2 test profile is used
public class UserRepositoryTest {

    // --- Nested Configuration for JPA Auditing in Tests ---
    @TestConfiguration // This tells Spring to only load this configuration for tests
    @EnableJpaAuditing // This enables JPA Auditing for the test context
    static class TestAuditingConfiguration {
        // Optional: Provide a custom DateTimeProvider if you need precise control over test timestamps
        // For most cases, the default LocalDateTime.now() is fine, but this shows how to control it
        @Bean
        public DateTimeProvider auditingDateTimeProvider() {
            return () -> Optional.of(LocalDateTime.now());
        }
    }

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void testSaveAndFindUser(){
        //Given: A new user object using the @AllArgsConstructor fields
        //createdAt and updatedAt will be automaitcally set by AuditingEntityListener on save/persist
        User user = new User(null, "testuser1", "hashedpassword1", "test1@example.com", Roles.PLAYER, true, null, null);

        //When: Saving the user via the repository
        User savedUser = userRepository.save(user);

        entityManager.flush(); //Ensure changes are written to the database for retrieval
        entityManager.clear(); //Detach entity to ensure it's re-read from DB

        //Then: The user should be saved with an ID and retrievable
        assertThat(savedUser).isNotNull();
        assertThat(savedUser.getId()).isNotNull();
        assertThat(savedUser.getCreatedAt()).isNotNull(); //Verify auditing fields are set
        assertThat(savedUser.getUpdatedAt()).isNotNull();

        Optional<User> foundUser = userRepository.findById(savedUser.getId());
        assertThat(foundUser).isPresent();
        assertThat(foundUser.get().getUsername()).isEqualTo("testuser1");
        assertThat(foundUser.get().getEmail()).isEqualTo("test1@example.com");
        assertThat(foundUser.get().getRole()).isEqualTo(Roles.PLAYER);
        assertThat(foundUser.get().isEnabled()).isTrue();
    }

    @Test
    void testUpdateUserEmailAndRole(){
        //Given: An existing user
    User user = new User(null, "updateuser", "oldpasshash", "oldemail@example.com",
            Roles.PLAYER, true, LocalDateTime.now(), LocalDateTime.now());
    entityManager.persist(user);
    entityManager.flush();
    entityManager.clear();

    //When: Updating the user's email and role
    User userToUpdate = userRepository.findById(user.getId()).get(); //Re-fetch for update
    userToUpdate.setEmail("newemail@example.com"); //Update email
    userToUpdate.setRole(Roles.ADMIN); //Update Role
    userRepository.save(userToUpdate);
    entityManager.flush();
    entityManager.clear();

    //Then: The email and the Role should be updated in the database, and updatedAt should be newer
    Optional<User> updatedUser = userRepository.findById(user.getId());
    assertThat(updatedUser).isPresent();
    assertThat(updatedUser.get().getEmail()).isEqualTo("newemail@example.com");
    assertThat(updatedUser.get().getRole()).isEqualTo(Roles.ADMIN);
    assertThat(updatedUser.get().getUpdatedAt()).isNotEqualTo(updatedUser.get().getCreatedAt());
    }

    @Test
    void testDeleteUser(){
        //Given: A user to be deleted
        User user = new User(null, "deleteuser","passHash1!", "delete@example.com",
                Roles.PLAYER, false, LocalDateTime.now(), LocalDateTime.now());
        entityManager.persist(user);
        entityManager.flush();

        //When: Deleting the user
        userRepository.deleteById(user.getId());
        entityManager.flush();
        entityManager.clear();

        //Then: The user should no longer be found
        Optional<User> deletedUser = userRepository.findById(user.getId());
        assertThat(deletedUser).isNotPresent();
    }

    @Test
    void testFindByEmail(){
        //Given: Multiple users
        entityManager.persist(new User(null, "userA", "userAPass1!", "emailA@example.com",
                Roles.PLAYER, true, null, null));
        entityManager.persist(new User(null, "userB", "userBPass1!", "emailB@example.com",
                Roles.ADMIN, true, null, null));
        entityManager.flush();
        entityManager.clear();

        //When: Searching by email
        Optional<User> found = userRepository.findByEmail("emailB@example.com");

        //Then: The correct user is returned
        assertThat(found).isPresent();
        assertThat(found.get().getUsername()).isEqualTo("userB");
        assertThat(found.get().getRole()).isEqualTo(Roles.ADMIN);
    }
}
