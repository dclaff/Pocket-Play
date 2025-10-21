package WestmeathEPA.Pocket_Play.model;

import WestmeathEPA.Pocket_Play.enums.Roles;
import WestmeathEPA.Pocket_Play.validation.groups.OnCreate;
import WestmeathEPA.Pocket_Play.validation.groups.OnUpdate;

import jakarta.persistence.*;

import lombok.Data;
import lombok.NoArgsConstructor; //Good practice for JPA entities
import lombok.AllArgsConstructor; //Good practice for JPA entities
import lombok.ToString;

import org.springframework.data.annotation.CreatedDate; //For auditing
import org.springframework.data.annotation.LastModifiedDate; //For auditing
import org.springframework.data.jpa.domain.support.AuditingEntityListener; //For auditing
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime; //Modern Java date/time API
import java.util.Collection;
import java.util.List;

import jakarta.validation.constraints.*;

import org.springframework.security.core.userdetails.UserDetails;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

@Entity
@Data //Lombok annotation for getters, setters, toString, equals, hashCode
@NoArgsConstructor //Lombok: Adds a no-argument constructor (required by JPA)
@AllArgsConstructor //Lombok: Adds a constructor with all arguments (useful for testing/creation)
@EntityListeners(AuditingEntityListener.class) //Enables JPA auditing for this entity
@Table(name= "users")
public class User implements UserDetails {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Username cannot be blank")
    @Size(min = 3, max = 50, message = "Username must be between 3 and 50 characters long")
    @Column(nullable = false, unique = true) //Ensures username is not null and is unique
    private String username;

    @NotBlank(groups = OnCreate.class, message = "Password cannot be blank") // Only mandatory on create
    @Size(min = 8, message = "Password must be at least 8 characters long", groups = {OnCreate.class, OnUpdate.class})
    @Pattern(
            regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$",
            message = "Password must contain at least one uppercase letter, one lowercase letter, one number, and one special character.",
            groups = {OnCreate.class, OnUpdate.class}
    )
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @NotBlank(message = "Email cannot be blank")
    @Email(message = "Please provide a valid email address")
    @Column(unique = true) //Ensures email is unique
    private String email;

    @NotNull(message = "Role cannot be null")
    @Enumerated(EnumType.STRING) //Stores enum as a String in the database
    @Column(nullable = false) //Role cannot be null
    private Roles role;

    @Column(nullable = false) //Enabled should not be null
    private boolean enabled;

    @CreatedDate //Spring Data JPA annotation: automatically sets creation timestamp
    @Column(name = "created_at", updatable = false) //Maps to created_at, not updatable after creation
    private LocalDateTime createdAt;

    @LastModifiedDate //Spring Data JPA annotation: automatically updates timestamp on modification
    @Column(name = "updated_at") //Maps to updated_at
    private LocalDateTime updatedAt;

    //Lombok's @Data will generate all getters/setters/constructors.
    //Any custom constructors or methods can be added below.

    /**
     * Returns the authorities (roles) granted to the user.
     */
    @Override
    @JsonIgnore
    public Collection<? extends GrantedAuthority> getAuthorities(){
        // Convert 'Roles' enum to Spring Security's 'GrantedAuthority'.
        return List.of(new SimpleGrantedAuthority("ROLE_" +role.name()));
    }

    /**
     * Returns the password used to authenticate the user.
     * User object already has 'passwordHash' which stores the encoded password.
     */
    @Override
    @JsonIgnore
    public String getPassword(){
        return this.passwordHash;
    }

    /**
     * Returns the username used to authenticate the user.
     * User object already has 'username'.
     */
    @Override
    public String getUsername(){
        return this.username;
    }

    /**
     * Indicates whether the user's account has expired
     * Always return true for now, potential to implement account expiry logic later.
     */
    @Override
    @JsonIgnore
    public boolean isAccountNonExpired(){
        return true; // For simplicity, accounts don't expire
    }

    /**
     * Indicates whether the user is locked or unlocked.
     * Always return true for now, potential to implement account expiry logic later such as account activation via email.
     */
    @Override
    @JsonIgnore
    public boolean isAccountNonLocked() {
        return true; // For simplicity, accounts are not locked
    }

    /**
     * Indicates whether the user's credentials (password) has expired.
     * Always return true for now, unless you implement credential expiry logic.
     */
    @Override
    @JsonIgnore
    public boolean isCredentialsNonExpired() {
        return true; // For simplicity, credentials don't expire
    }

    /**
     * Indicates whether the user is enabled or disabled.
     * Uses our existing 'enabled' field.
     */
    @Override
    public boolean isEnabled() {
        return this.enabled;
    }
}
