package com.crs.usermanagementservice;

import com.crs.usermanagementservice.repository.UserOutletRepository;
import com.crs.usermanagementservice.repository.UserRepository;
import com.crs.usermanagementservice.service.EmployeeInviteListener;
import com.crs.usermanagementservice.service.EmployeeService;
import com.crs.usermanagementservice.service.producer.SqsProducer;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@ActiveProfiles("test")
@ExtendWith(MockitoExtension.class)
class AuthserviceApplicationTests {

	@Autowired
	private EmployeeInviteListener employeeInviteListener;

	@Test
	void contextLoads() {
		assertNotNull(employeeInviteListener, "EmployeeInviteListener bean should be loaded in the application context");
	}

	@Test
	void employeeInviteListenerBeanIsAvailable() {
		assertNotNull(employeeInviteListener, "EmployeeInviteListener should not be null");
	}

	@Configuration
	@Profile("test")
	static class TestConfiguration {

		@Bean
		public EmployeeService employeeService() {
			return mock(EmployeeService.class);
		}

		@Bean
		public UserOutletRepository userOutletRepository() {
			return mock(UserOutletRepository.class);
		}

		@Bean
		public UserRepository userRepository() {
			return mock(UserRepository.class);
		}

		@Bean
		public SqsProducer sqsProducer() {
			return mock(SqsProducer.class);
		}

		@Bean
		public ObjectMapper objectMapper() {
			return mock(ObjectMapper.class);
		}

		@Bean
		public EmployeeInviteListener employeeInviteListener(UserOutletRepository userOutletRepository, SqsProducer sqsProducer, ObjectMapper objectMapper, UserRepository userRepository) {
			return new EmployeeInviteListener(userOutletRepository, sqsProducer, objectMapper, userRepository);
		}
	}
}