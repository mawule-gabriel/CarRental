package com.crs.authservice.service.tokens;

import com.crs.authservice.entity.PasswordResetToken;
import com.crs.authservice.entity.User;
import com.crs.authservice.repository.PasswordResetTokenRepository;
import com.crs.authservice.utils.TokenUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class ResetTokenService {
    private final PasswordResetTokenRepository resetTokenRepository;

    public String createResetToken(User user) {
        String resetToken = TokenUtil.generateEmailConfirmationToken();
        PasswordResetToken passwordResetToken = new PasswordResetToken();
        passwordResetToken.setToken(resetToken);
        passwordResetToken.setCreatedAt(LocalDateTime.now());
        passwordResetToken.setExpiresAt(LocalDateTime.now().plusMinutes(50));
        passwordResetToken.setUser(user);
        resetTokenRepository.save(passwordResetToken);
        return resetToken;

    }
}