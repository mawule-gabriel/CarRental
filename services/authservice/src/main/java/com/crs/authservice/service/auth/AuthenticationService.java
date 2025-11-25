
package com.crs.authservice.service.auth;

import com.crs.authservice.Enum.EmailTemplate;
import com.crs.authservice.constants.StringConstants;
import com.crs.authservice.entity.AccountVerificationToken;
import com.crs.authservice.entity.PasswordResetToken;
import com.crs.authservice.entity.User;
import com.crs.authservice.entity.UserDetailsAdapter;
import com.crs.authservice.exceptions.*;
import com.crs.authservice.repository.AccountVerificationTokenRepository;
import com.crs.authservice.repository.PasswordResetTokenRepository;
import com.crs.authservice.repository.UserRepository;
import com.crs.authservice.request.EmployeeInitialPasswordRequest;
import com.crs.authservice.request.LoginRequest;
import com.crs.authservice.request.ResetPasswordRequest;
import com.crs.authservice.request.UpdatePasswordRequest;
import com.crs.authservice.response.LoginResponse;
import com.crs.authservice.service.email.EmailService;
import com.crs.authservice.service.producer.SqsProducer;
import com.crs.authservice.service.tokens.AccountVerificationTokenService;
import com.crs.authservice.service.tokens.ResetTokenService;
import com.crs.authservice.sqsproducerpayloads.UserVerificationPayload;
import com.crs.authservice.utils.TokenUtil;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static com.crs.authservice.constants.StringConstants.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthenticationService {
    private final TokenUtil tokenUtil;
    private final AuthenticationManager authenticationManager;
    private final AccountVerificationTokenRepository accountVerificationTokenRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AccountVerificationTokenService verificationTokenService;
    private final EmailService emailService;
    private final PasswordResetTokenRepository resetTokenRepository;
    private final ResetTokenService resetTokenService;
    private final SqsProducer producer;
    @Value("${app.verification-base-url}")
    private String baseUrl;

    @Value("${app.backend-reset-endpoint}")
    private String passwordResetUrl;
    private static void checkTokenExpiry(PasswordResetToken resetToken) {
        if (resetToken.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new TokenExpiredException(TOKEN_EXPIRED);
        }
    }

    public LoginResponse login(LoginRequest loginRequest) {
        UsernamePasswordAuthenticationToken authenticationToken =
                new UsernamePasswordAuthenticationToken(loginRequest.email(), loginRequest.password());
        var authentication = authenticationManager.authenticate(authenticationToken);
        UserDetailsAdapter userDetailsAdapter = (UserDetailsAdapter) authentication.getPrincipal();
        User user = userDetailsAdapter.user();

        if (!user.isEnabled()) {
            throw new DisabledException(NOT_ENABLED);
        }
        if (user.isPasswordResetRequired()) {
            throw new NeedToResetPasswordException(CHANGE_PASSWORD);
        }
        Map<String, Object> claims = new HashMap<>();

        claims.put("email", user.getEmail());
        claims.put("userId", user.getId());
        if (user.getCompanyId() != null) {
            claims.put("companyId", user.getCompanyId());
        }

        if (user.getOutletId() != null) {
            claims.put("outletId", user.getOutletId());
        }

        String jwtToken = tokenUtil.generateToken(claims, new UserDetailsAdapter(user));
        return new LoginResponse(user.getFullName(),
                user.getEmail(),
                user.getRole().getName(),
                jwtToken);
    }


    public void confirmRegistration(String token) {
        AccountVerificationToken savedToken = (AccountVerificationToken)
                accountTokenValidityCheck(token, StringConstants.VERIFICATION);
        if (savedToken.getExpiresAt().isBefore(LocalDateTime.now())) {
            this.tokenRetry(savedToken);
        }
        var user = userRepository.findById(savedToken.getUser().getId());
        if (user.isPresent()) {
            var presentUser = user.get();
            savedToken.setValidatedAt(LocalDateTime.now());
            accountVerificationTokenRepository.save(savedToken);
            presentUser.enableUser();
            userRepository.save(presentUser);
            UserVerificationPayload userVerificationPayload = new UserVerificationPayload(presentUser.getId(), presentUser.getEmail());
            producer.produce(EMAIL_VERIFICATION_QUEUE, userVerificationPayload);
        }
    }
    public void setInitialPasswordForEmployees(EmployeeInitialPasswordRequest request) {
        User user = userRepository.findUserByEmail(request.email());
        if (!passwordEncoder.matches(request.Password(), user.getPassword())) {
            throw new InvalidOldPasswordException(OLD_PASSWORD_INCORRECT);
        }
        user.setPassword(passwordEncoder.encode(request.newPassword()));
        user.removePasswordResetFlag();
        userRepository.save(user);
    }
    @SneakyThrows
    public void forgotPassword(String email) {
        User user = userRepository.findUserByEmail(email);
        if (user == null) {
            throw new UsernameNotFoundException(USER_NOT_FOUND);
        }
        var token = resetTokenService.createResetToken(user);
        String backendUrl = passwordResetUrl + "?token=" + token;
        emailService.sendEmail(
                user.getEmail(), user.getFullName(),
                EmailTemplate.RESET_PASSWORD, user.getFullName(), backendUrl);
    }

    public void updatePassword(UpdatePasswordRequest request, Principal connectedUser) {
        UserDetails userDetails = (UserDetails) ((UsernamePasswordAuthenticationToken) connectedUser).getPrincipal();
        User loggedInuser = ((UserDetailsAdapter) userDetails).user();
        if (loggedInuser != null) {

            if (!passwordEncoder.matches(request.oldPassword(), loggedInuser.getPassword())) {
                throw new InvalidOldPasswordException(OLD_PASSWORD_INCORRECT);
            }
            loggedInuser.setPassword(passwordEncoder.encode(request.newPassword()));
            userRepository.save(loggedInuser);
        }
    }

    public void resetForgottenPassword(ResetPasswordRequest request) {
        var resetToken = (PasswordResetToken) accountTokenValidityCheck(request.resetToken(), RESET);
        checkTokenExpiry(resetToken);
        User user = resetToken.getUser();
        if (!request.newPassword().equals(request.confirmPassword())) {
            throw new PasswordsMismatchException(" password and confirmPassword do not match");
        }
        user.setPassword(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);
    }

    public void verifyResetToken(String token) {
        accountTokenValidityCheck(token, RESET);
        PasswordResetToken resetToken = (PasswordResetToken) accountTokenValidityCheck(token, RESET);
        checkTokenExpiry(resetToken);
    }

    public void checkEmailExistence(String email) {
        User user = userRepository.findUserByEmail(email);
        if (user != null) {
            throw new UserAlreadyExistsException(USER_EXIST);
        }
    }

    private Object accountTokenValidityCheck(String token, String type) {
        return switch (type) {
            case StringConstants.RESET -> Optional.ofNullable(resetTokenRepository.findByToken(token))
                    .orElseThrow(() -> new InvalidAccountVerificationTokenException(TOKEN_INVALID));

            case StringConstants.VERIFICATION ->
                    Optional.ofNullable(accountVerificationTokenRepository.findByToken(token))
                            .orElseThrow(() -> new InvalidAccountVerificationTokenException(TOKEN_INVALID));

            default -> throw new IllegalArgumentException(NOT_SUPPORTED);
        };
    }

    private void tokenRetry(AccountVerificationToken savedToken) {

        var resendToken = verificationTokenService.createAndSaveVerificationToken(savedToken.getUser());
        String verificationUrl = baseUrl + "?token=" + resendToken;
        emailService.
                sendEmail(savedToken.getUser().getEmail(),
                        COMPLETE_REGISTRATION,
                        EmailTemplate.CONFIRM_ACCOUNT,
                        savedToken.getUser().getFullName(),
                        verificationUrl);
        throw new InvalidAccountVerificationTokenException(TOKEN_EXPIRED);
    }
}

