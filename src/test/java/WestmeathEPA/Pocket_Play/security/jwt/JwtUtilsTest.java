package WestmeathEPA.Pocket_Play.security.jwt;

import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.io.Encoders;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;
import org.assertj.core.data.Offset;

// NEW IMPORTS FOR THE ANSWER SOLUTION
import org.mockito.stubbing.Answer;
import org.mockito.invocation.InvocationOnMock;
import java.util.ArrayList; // Needed if you use ArrayList inside the Answer

import java.util.Arrays;
import java.util.Collection;
import java.util.Date;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("JwtUtils Unit Tests")
class JwtUtilsTest {

    @InjectMocks
    private JwtUtils jwtUtils;

    @Mock
    private UserDetails userDetails;

    private final String TEST_SECRET = Encoders.BASE64.encode(Keys.secretKeyFor(SignatureAlgorithm.HS256).getEncoded());
    private final int TEST_EXPIRATION_MS = 3600000; // 1 hour

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(jwtUtils, "jwtSecret", TEST_SECRET);
        ReflectionTestUtils.setField(jwtUtils, "jwtExpirationMs", TEST_EXPIRATION_MS);

        // Alternatively, if the above still somehow fails, you can be even more explicit:
        // when(userDetails.getAuthorities()).thenAnswer(new Answer<Collection<? extends GrantedAuthority>>() {
        //     @Override
        //     public Collection<? extends GrantedAuthority> answer(InvocationOnMock invocation) throws Throwable {
        //         List<GrantedAuthority> authoritiesList = new ArrayList<>();
        //         authoritiesList.add(new SimpleGrantedAuthority("ROLE_PLAYER"));
        //         return authoritiesList; // Returning an ArrayList<GrantedAuthority>
        //     }
        // });
    }

    @Test
    @DisplayName("Should generate a valid JWT token with correct claims")
    void generateToken_ShouldGenerateValidTokenWithClaims() {
        when(userDetails.getUsername()).thenReturn("testuser");

        when(userDetails.getAuthorities()).thenAnswer(new Answer<Collection<? extends GrantedAuthority>>() {
            @Override
            public Collection<? extends GrantedAuthority> answer(InvocationOnMock invocation) throws Throwable {
                // You can return any Collection<? extends GrantedAuthority> here.
                // Arrays.asList creates an immutable List, which is a Collection.
                return Arrays.asList(new SimpleGrantedAuthority("ROLE_PLAYER"));
            }
        });
        String token = jwtUtils.generateToken(userDetails);
        assertThat(token).isNotNull().isNotEmpty();

        assertThat(jwtUtils.extractUsername(token)).isEqualTo("testuser");
        List<String> roles = jwtUtils.extractClaim(token, claims -> claims.get("roles", List.class));
        assertThat(roles).containsExactly("ROLE_PLAYER");

        assertTrue(jwtUtils.validateToken(token, userDetails));
    }

    @Test
    @DisplayName("Should extract username from a valid token")
    void extractUsername_ShouldReturnCorrectUsername() {
        when(userDetails.getUsername()).thenReturn("testuser");
        when(userDetails.getAuthorities()).thenAnswer(new Answer<Collection<? extends GrantedAuthority>>() {
            @Override
            public Collection<? extends GrantedAuthority> answer(InvocationOnMock invocation) throws Throwable {
                return Arrays.asList(new SimpleGrantedAuthority("ROLE_PLAYER"));
            }
        });
        String token = jwtUtils.generateToken(userDetails);
        String username = jwtUtils.extractUsername(token);
        assertThat(username).isEqualTo("testuser");
    }

    @Test
    @DisplayName("Should validate a valid token for the correct user")
    void validateToken_ShouldReturnTrueForValidToken() {
        when(userDetails.getUsername()).thenReturn("testuser");

        when(userDetails.getAuthorities()).thenAnswer(new Answer<Collection<? extends GrantedAuthority>>() {
            @Override
            public Collection<? extends GrantedAuthority> answer(InvocationOnMock invocation) throws Throwable {
                // You can return any Collection<? extends GrantedAuthority> here.
                // Arrays.asList creates an immutable List, which is a Collection.
                return Arrays.asList(new SimpleGrantedAuthority("ROLE_PLAYER"));
            }
        });
        String token = jwtUtils.generateToken(userDetails);
        assertTrue(jwtUtils.validateToken(token, userDetails));
    }

    @Test
    @DisplayName("Should return false for an expired token")
    void validateToken_ShouldReturnFalseForExpiredToken() {
        when(userDetails.getUsername()).thenReturn("testuser");

        when(userDetails.getAuthorities()).thenAnswer(new Answer<Collection<? extends GrantedAuthority>>() {
            @Override
            public Collection<? extends GrantedAuthority> answer(InvocationOnMock invocation) throws Throwable {
                // You can return any Collection<? extends GrantedAuthority> here.
                // Arrays.asList creates an immutable List, which is a Collection.
                return Arrays.asList(new SimpleGrantedAuthority("ROLE_PLAYER"));
            }
        });
        ReflectionTestUtils.setField(jwtUtils, "jwtExpirationMs", -1000);
        String expiredToken = jwtUtils.generateToken(userDetails);

        ReflectionTestUtils.setField(jwtUtils, "jwtExpirationMs", TEST_EXPIRATION_MS);

        assertFalse(jwtUtils.validateToken(expiredToken, userDetails));
    }

    @Test
    @DisplayName("Should return false for a token with incorrect username")
    void validateToken_ShouldReturnFalseForIncorrectUsername() {
        when(userDetails.getUsername()).thenReturn("testuser");

        when(userDetails.getAuthorities()).thenAnswer(new Answer<Collection<? extends GrantedAuthority>>() {
            @Override
            public Collection<? extends GrantedAuthority> answer(InvocationOnMock invocation) throws Throwable {
                // You can return any Collection<? extends GrantedAuthority> here.
                // Arrays.asList creates an immutable List, which is a Collection.
                return Arrays.asList(new SimpleGrantedAuthority("ROLE_PLAYER"));
            }
        });
        String token = jwtUtils.generateToken(userDetails);
        when(userDetails.getUsername()).thenReturn("wronguser");
        assertFalse(jwtUtils.validateToken(token, userDetails));
    }

    @Test
    @DisplayName("Should return false for a malformed JWT token")
    void validateJwtToken_ShouldReturnFalseForMalformedToken() {
        String malformedToken = "malformed.jwt.token";
        assertFalse(jwtUtils.validateJwtToken(malformedToken));
    }

    @Test
    @DisplayName("Should return false for an unsupported JWT token")
    void validateJwtToken_ShouldReturnFalseForUnsupportedToken() {
        // A simple string that looks like a JWT but isn't
        String unsupportedToken = "eyJhbGciOiJub25lIiwidHlwIjoiSldUIn0.eyJzdWIiOiIxMjM0NTY3ODkwIiwibmFtZSI6IkpvaG4gRG9lIiwiaWF0IjoxNTE2MjM5MDIyfQ.";
        assertFalse(jwtUtils.validateJwtToken(unsupportedToken));
    }

    @Test
    @DisplayName("Should return false for an empty JWT claims string")
    void validateJwtToken_ShouldReturnFalseForEmptyClaims() {
        String emptyClaimsToken = "";
        assertFalse(jwtUtils.validateJwtToken(emptyClaimsToken));
    }

    @Test
    @DisplayName("Should return false for a JWT token with invalid signature")
    void validateJwtToken_ShouldReturnFalseForInvalidSignature() {
        // Generate a token using a DIFFERENT secret than the one JwtUtils is configured with
        String invalidSecret = Encoders.BASE64.encode(Keys.secretKeyFor(SignatureAlgorithm.HS256).getEncoded());
        String tokenWithInvalidSignature = Jwts.builder()
                .setSubject("testuser")
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + TEST_EXPIRATION_MS))
                .signWith(Keys.hmacShaKeyFor(Decoders.BASE64.decode(invalidSecret)), SignatureAlgorithm.HS256)
                .compact();

        // JwtUtils is still configured with TEST_SECRET (from @BeforeEach)
        assertFalse(jwtUtils.validateJwtToken(tokenWithInvalidSignature));
    }
}