package com.crs.authservice.service.tokens;

import com.crs.authservice.entity.AccountVerificationToken;
import com.crs.authservice.entity.User;
import com.crs.authservice.repository.AccountVerificationTokenRepository;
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
class AccountVerificationTokenServiceTest {

    @Mock
    private AccountVerificationTokenRepository accountVerificationTokenRepository;

    @InjectMocks
    private AccountVerificationTokenService accountVerificationTokenService;

    @Captor
    private ArgumentCaptor<AccountVerificationToken> tokenCaptor;

    @Test
    @DisplayName("Should create, save, and return a new verification token successfully")
    void createAndSaveVerificationToken() {

        User user = new User();
        user.setId(1L);
        user.setEmail("test@example.com");

        String returnedToken = accountVerificationTokenService.createAndSaveVerificationToken(user);


        verify(accountVerificationTokenRepository).save(tokenCaptor.capture());

        AccountVerificationToken savedToken = tokenCaptor.getValue();


        assertNotNull(returnedToken);
        assertFalse(returnedToken.isEmpty());
        assertEquals(returnedToken, savedToken.getToken());

        assertNotNull(savedToken.getCreatedAt());
        assertNotNull(savedToken.getExpiresAt());
        assertEquals(user, savedToken.getUser(), "The token should be associated with the correct user.");
        assertTrue(savedToken.getExpiresAt().isAfter(savedToken.getCreatedAt()), "The expiry date must be after the creation date.");
    }
}