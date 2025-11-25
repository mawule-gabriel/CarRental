package com.crs.authservice.service.registration;

import com.crs.authservice.entity.Role;
import com.crs.authservice.entity.User;
import com.crs.authservice.event.EmployeeAccountRegistrationCompleteEvent;
import com.crs.authservice.exceptions.RoleNotAvailableException;
import com.crs.authservice.exceptions.UserAlreadyExistsException;
import com.crs.authservice.repository.RoleRepository;
import com.crs.authservice.repository.UserRepository;
import com.crs.authservice.request.EmployeeRegistrationRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeRegistrationTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private RoleRepository roleRepository;
    @Mock
    private ApplicationEventPublisher eventPublisher;
    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private EmployeeRegistration employeeRegistration;

    @Captor
    private ArgumentCaptor<User> userCaptor;
    @Captor
    private ArgumentCaptor<EmployeeAccountRegistrationCompleteEvent> eventCaptor;

    @Test
    @DisplayName("Should register employee, hash password, and publish event successfully")
    void registerAccount_Success() {
        EmployeeRegistrationRequest request = new EmployeeRegistrationRequest("New Employee", "new.employee@example.com", "STAFF", 1L, "223445");
        Role staffRole = new Role();
        staffRole.setName("STAFF");
        String hashedPassword = "a-very-secure-hashed-password";

        when(roleRepository.findByName("STAFF")).thenReturn(staffRole);
        when(userRepository.findUserByEmail(request.email())).thenReturn(null);
        when(passwordEncoder.encode(anyString())).thenReturn(hashedPassword);
        doNothing().when(eventPublisher).publishEvent(any(EmployeeAccountRegistrationCompleteEvent.class));
        employeeRegistration.registerAccount(request);

        verify(userRepository).save(userCaptor.capture());
        User savedUser = userCaptor.getValue();

        assertThat(savedUser.getFullName()).isEqualTo("New Employee");
        assertThat(savedUser.getEmail()).isEqualTo("new.employee@example.com");
        assertThat(savedUser.getRole()).isEqualTo(staffRole);
        assertThat(savedUser.getPassword()).isEqualTo(hashedPassword);
        assertThat(savedUser.isPasswordResetRequired()).isTrue();

        verify(eventPublisher).publishEvent(eventCaptor.capture());
        EmployeeAccountRegistrationCompleteEvent publishedEvent = eventCaptor.getValue();
        assertThat(publishedEvent.getUser()).isEqualTo(savedUser);
        assertThat(publishedEvent.getPassword()).isNotNull();
    }

    @Test
    @DisplayName("Should throw RoleNotAvailableException when role does not exist")
    void registerAccount_RoleNotAvailable_ThrowsException() {

        EmployeeRegistrationRequest request = new EmployeeRegistrationRequest("Test User", "test@example.com", "NON_EXISTENT_ROLE", 1L, "22334");
        when(roleRepository.findByName("NON_EXISTENT_ROLE")).thenReturn(null);


        assertThrows(RoleNotAvailableException.class, () -> {
            employeeRegistration.registerAccount(request);
        });

        verify(userRepository, never()).save(any(User.class));
        verify(eventPublisher, never()).publishEvent(any());
    }

    @Test
    @DisplayName("Should throw UserAlreadyExistsException when user email already exists")
    void registerAccount_UserAlreadyExists_ThrowsException() {
        EmployeeRegistrationRequest request = new EmployeeRegistrationRequest("Existing User", "existing.user@example.com", "ADMIN", 1L, "223445");
        Role adminRole = new Role();
        adminRole.setName("ADMIN");
        User existingUser = new User();

        when(roleRepository.findByName("ADMIN")).thenReturn(adminRole);
        when(userRepository.findUserByEmail("existing.user@example.com")).thenReturn(existingUser);

        assertThrows(UserAlreadyExistsException.class, () -> {
            employeeRegistration.registerAccount(request);
        });

        verify(userRepository, never()).save(any(User.class));
        verify(eventPublisher, never()).publishEvent(any());
    }
}
