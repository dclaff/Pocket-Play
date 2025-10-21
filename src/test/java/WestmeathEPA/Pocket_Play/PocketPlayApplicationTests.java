package WestmeathEPA.Pocket_Play;// In your PocketPlayApplicationTests.java

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean; // NEW Import
import WestmeathEPA.Pocket_Play.security.jwt.JwtAuthFilter; // Import your filter
import WestmeathEPA.Pocket_Play.security.jwt.JwtUtils; // Might also need to mock JwtUtils
import WestmeathEPA.Pocket_Play.service.UserService; // And UserService if it's causing issues

@SpringBootTest
class PocketPlayApplicationTests {

	@MockBean // This will create a mock JwtAuthFilter and inject it instead of the real one
	private JwtAuthFilter jwtAuthFilter;

	@MockBean // You might also need to mock JwtUtils and UserService if they are directly autowired in components that are loaded by SpringBootTest
	private JwtUtils jwtUtils;

	@MockBean
	private UserService userService;


	// Your existing test methods
	@Test
	void contextLoads() {
		// This test simply ensures the Spring context can load without errors
	}
}