package com.crs.authservice.service.tokens;

import com.crs.authservice.entity.PasswordResetToken;
import com.crs.authservice.entity.User;
import com.crs.authservice.repository.PasswordResetTokenRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class ResetTokenServiceTest {


    @Mock
    private PasswordResetTokenRepository resetTokenRepository;

    @InjectMocks
    private ResetTokenService resetTokenService;

    @Captor
    private ArgumentCaptor<PasswordResetToken> tokenArgumentCaptor;

    @Test
    @DisplayName("should create,save  and return a new resetToken for resetting password")
    void createResetToken() {

        User user = new User();
        user.setId(1L);
        user.setEmail("test@example.com");

        String returnedToken = resetTokenService.createResetToken(user);

        verify(resetTokenRepository).save(tokenArgumentCaptor.capture());
        PasswordResetToken resetToken = tokenArgumentCaptor.getValue();
        assertNotNull(returnedToken);
        assertFalse(returnedToken.isEmpty());
        assertEquals(returnedToken, resetToken.getToken());
        assertNotNull(resetToken.getCreatedAt());
        assertNotNull(resetToken.getExpiresAt());
        assertNotNull(resetToken.getUser());
        assertEquals(user, resetToken.getUser());
        assertTrue(resetToken.getExpiresAt().isAfter(resetToken.getCreatedAt()));
    }
}