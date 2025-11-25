package com.crs.authservice.service.registration;

import com.crs.authservice.entity.Role;
import com.crs.authservice.entity.User;
import com.crs.authservice.event.EmployeeAccountRegistrationCompleteEvent;
import com.crs.authservice.exceptions.RoleNotAvailableException;
import com.crs.authservice.exceptions.UserAlreadyExistsException;
import com.crs.authservice.repository.RoleRepository;
import com.crs.authservice.repository.UserRepository;
import com.crs.authservice.request.EmployeeRegistrationRequest;
import com.crs.authservice.utils.PasswordGeneratorUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
@RequiredArgsConstructor
public class EmployeeRegistration  {
    private  final PasswordEncoder passwordEncoder;
    private  final ApplicationEventPublisher eventPublisher;
    private  final RoleRepository roleRepository;
    private  final UserRepository userRepository;

    public void  registerAccount(EmployeeRegistrationRequest employeeRegistrationRequest) {
          Role  role=  roleRepository.findByName(employeeRegistrationRequest.role());

                  if (role==null)  {
                      throw  new RoleNotAvailableException("role does not exist");
                  }
        var existingUser = userRepository.findUserByEmail(employeeRegistrationRequest.email());

        if(existingUser!=null) {
            throw  new UserAlreadyExistsException("employee already exists");
        }
        String rawPassword = PasswordGeneratorUtil.generatePassword();
        User user = User.builder()
                .fullName(employeeRegistrationRequest.fullName())
                .email(employeeRegistrationRequest.email())
                .role( role)
                .isEnabled(true)
                .isPasswordResetRequired(true)
                .password(passwordEncoder.encode(rawPassword))
                .createdAt(LocalDate.now())
                .build();
                  userRepository.save(user);
           eventPublisher.publishEvent(
                   new EmployeeAccountRegistrationCompleteEvent(user, rawPassword, employeeRegistrationRequest));

    }
}
