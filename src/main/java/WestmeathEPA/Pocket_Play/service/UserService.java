package WestmeathEPA.Pocket_Play.service;

import WestmeathEPA.Pocket_Play.enums.Roles;
import WestmeathEPA.Pocket_Play.exception.ResourceNotFoundException;
import WestmeathEPA.Pocket_Play.model.User;
import WestmeathEPA.Pocket_Play.repository.UserRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional; //For transaction management
import org.springframework.security.crypto.password.PasswordEncoder; //For password hashing

import java.time.LocalDateTime;
import java.util.List;

@Service //Marks this class as aSpring Service component
@Transactional //Ensures methods are transactional
public class UserService implements UserDetailsService{

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    //Constructor Injection: Spring will automatically inject UserRepository
    @Autowired
    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder){
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Creates a new user, encodes their password, and sets them as enabled.
     * @param user The user object, pre-validated by the controller.
     * @return The saved user.
     */
    public User createUser(User user) {
        // 1. Check for duplicates (This is core business logic, so it stays)
        if (userRepository.existsByUsername(user.getUsername())) {
            throw new IllegalArgumentException("Username '" + user.getUsername() + "' already exists.");
        }
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new IllegalArgumentException("Email '" + user.getEmail() + "' is already in use.");
        }

        // 2. Encode the password
        user.setPasswordHash(passwordEncoder.encode(user.getPassword()));

        // 3. Set default values for a new user
        user.setEnabled(true); // Ensure new users are enabled by default

        // 4. Save and return the user
        // Timestamps (createdAt, updatedAt) are now handled automatically by JPA Auditing.
        return userRepository.save(user);
    }

    /**
     * Finds a user by their ID.
     * @param "id" The ID of the user to find.
     * @return The user if found.
     * @throws "ResourceNotFoundException" if user is not found.
     */
    public User findUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
    }

    /**
     * Finds a user by their username.
     * @param "username" The username of the user to find.
     * @return The user if found.
     * @throws "ResourceNotFoundException" is user is not found.
     */
    public User findUserByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with username: " + username));
    }

    /**
     * Retrieves all users.
     * @return A list of all users.
     */
    public List<User> findAllUsers(){
        return userRepository.findAll();
    }

     /** @param authentication The security principal of the currently logged-in user.
      * @return The updated user.
      * @throws ResourceNotFoundException if user is not found.
      * @throws AccessDeniedException if the user is not authorized to perform the update.
      */
     public User updateUser(Long id, User userDetails, Authentication authentication) {
         User userToUpdate = findUserById(id);
         User currentUser = findUserByUsername(authentication.getName());

         boolean isAdmin = currentUser.getRole() == Roles.ADMIN;
         boolean isOwner = currentUser.getId().equals(userToUpdate.getId());

         if (!isAdmin && !isOwner) {
             throw new AccessDeniedException("You are not authorized to update this user's profile.");
         }

         userToUpdate.setUsername(userDetails.getUsername());
         userToUpdate.setEmail(userDetails.getEmail());
         userToUpdate.setEnabled(userDetails.isEnabled());
         // `updatedAt` is now handled by JPA Auditing automatically.

         if (isAdmin && userDetails.getRole() != null) {
             userToUpdate.setRole(userDetails.getRole());
         }

         if (userDetails.getPasswordHash() != null && !userDetails.getPasswordHash().isEmpty()) {
             userToUpdate.setPasswordHash(passwordEncoder.encode(userDetails.getPasswordHash()));
         }

         return userRepository.save(userToUpdate);
     }

    /**
     * Deletes a user by thier ID.
     * @param "id" The ID of the user to delete.
     * @throws "ResourceNotFoundException" if user is not found.
     */
    public void deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw new ResourceNotFoundException("User not found with id: " + id);
        }
        userRepository.deleteById(id);
    }

    /**
     * Implements the UserDetails interface method.
     * This method is used by Spring Security to load user details for authentication.
     * It retrieves a User entity from the database based on username.
     *
     * @param username The username to search for.
     * @return A UserDetails object (the User model) containing user information.
     * @throws UsernameNotFoundException if the user with the given username is not found.
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException{
        // Uses existing UserRepository to find the user by username.
        // 'User' model already implements 'UserDetails', so can return it directly.
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with username: " + username));
    }
}
