package com.crs.vehicleservice;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@ActiveProfiles("test")
@TestPropertySource(properties = {
		"spring.config.import=",
		"spring.datasource.url=jdbc:h2:mem:testdb",
		"spring.jpa.hibernate.ddl-auto=create-drop",
		"spring.datasource.driver-class-name=org.h2.Driver",
		"server.servlet.context-path=/vehicle-service"

})
class VehicleserviceApplicationTests {

	@Test
	void contextLoads() {
		// This method is intentionally left empty because it serves as a basic Spring Boot test
		// to verify that the application context loads successfully without requiring specific
		// assertions or logic. It relies on Spring's default behavior to pass if the context
		// initializes without errors, making it a minimal sanity check for the application.
	}

}
