package com.crs.authservice.utils;
import com.crs.authservice.entity.User;
import com.crs.authservice.repository.RoleRepository;
import com.crs.authservice.repository.UserRepository;
import com.crs.authservice.service.Interface.AccountCreationRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Component
public class BuildAndSaveUser {
    private final PasswordEncoder passwordEncoder;
    private final RoleRepository roleRepository;

    public User build(AccountCreationRequest accountCreationRequest, UserRepository userRepository, String roleName) {
        var role = roleRepository.findByName(roleName);
        User user = User.builder()
                .fullName(accountCreationRequest.fullName())
                .email(accountCreationRequest.email())
                .role(role)
                .isEnabled(false)
                .password(passwordEncoder.encode(accountCreationRequest.password()))
                .build();
        userRepository.save(user);
        userRepository.flush();
        return user;

    }

}
