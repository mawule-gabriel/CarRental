package com.crs.reviewservice;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class ReviewServiceApplicationTests {

	@Test
	void contextLoads() {
		// This method is intentionally left empty because it serves as a basic Spring Boot test
		// to verify that the application context loads successfully without requiring specific
		// assertions or logic. It relies on Spring's default behavior to pass if the context
		// initializes without errors, making it a minimal sanity check for the application.
	}

}
