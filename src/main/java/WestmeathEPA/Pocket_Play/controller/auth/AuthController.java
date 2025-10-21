package WestmeathEPA.Pocket_Play.controller.auth;

import WestmeathEPA.Pocket_Play.payload.request.LoginRequest;
import WestmeathEPA.Pocket_Play.payload.response.JwtResponse;
import WestmeathEPA.Pocket_Play.security.jwt.JwtUtils;
import WestmeathEPA.Pocket_Play.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/auth") // Base path for authentication endpoints
public class AuthController {

    @Autowired
    AuthenticationManager authenticationManager; // Autowire AuthenticationManager bean defined in SecurityConfig

    @Autowired
    JwtUtils jwtUtils; // Autowire JwtUtils for token generation

    @Autowired
    UserService userService; // Autowire UserService to get additional user details if needed

    /**
     * Handles user login and generates a JWT.
     * @param loginRequest Contains username and password from the client.
     * @return ResponseEntity with JwtResponse containing the JWT and user details.
     */
    @PostMapping("/login")
    public ResponseEntity<?> authenticateUser(@Valid @RequestBody LoginRequest loginRequest){
        // 1. Authenticate the user using Spring Security's authenticationManager
        // This will call your UserService's loadUserByUsername and then compare passwords
        // using the PasswordEncoder bean.
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword()));

        // 2. Set the authenticated object in SecurityContextHolder
        // This is important for Spring Security to recognize the user as authenticated
        // in the current request context.
        SecurityContextHolder.getContext().setAuthentication(authentication);

        // 3. Generate JWT from the authenticated user details
        UserDetails userDetails = (UserDetails) authentication.getPrincipal(); // Get UserDetails from authenticated object
        String jwt = jwtUtils.generateToken(userDetails); // Generate the JWT

        // 4. Extract roles and other necessary user info for the response
        List<String> roles = userDetails.getAuthorities().stream()
                .map(item -> item.getAuthority())
                .collect(Collectors.toList());

        // Assuming 'User' model (which implements UserDetails) can be cast back
        // or there is a way to retrieve full User details from username.
        // For simplicity, we'll cast it here, assuming 'User' model provides the necessary getters for ID and email.
        // If 'User' model doesn't store ID/email directly as part of UserDetails, it will need to be fetched
        // from the full user from UserService.findByUsername(userDetails.getUsername())
        WestmeathEPA.Pocket_Play.model.User authenticatedUser = (WestmeathEPA.Pocket_Play.model.User) userDetails;

        // 5. Return the JWT response
        return ResponseEntity.ok(new JwtResponse(
                jwt,
                authenticatedUser.getId(),
                authenticatedUser.getUsername(),
                authenticatedUser.getEmail(),
                roles));
    }
}
