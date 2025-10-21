package WestmeathEPA.Pocket_Play.repository;

import WestmeathEPA.Pocket_Play.model.User;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

//@Repository is optional but good practice
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    //Spring Data JPA can automatically generate queries based on method names.
    //For example, to find a user by username:
    Optional<User> findByUsername(String username);

    //Or to find by email:
    Optional<User> findByEmail(String email);

    // --- Checks for existing users ---
    boolean existsByUsername(String username);

    boolean existsByEmail(String email);
}
