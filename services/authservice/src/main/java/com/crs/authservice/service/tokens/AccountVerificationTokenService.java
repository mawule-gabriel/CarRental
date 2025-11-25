package com.crs.authservice.service.tokens;

import com.crs.authservice.entity.AccountVerificationToken;
import com.crs.authservice.entity.User;
import com.crs.authservice.repository.AccountVerificationTokenRepository;
import com.crs.authservice.utils.TokenUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;


@Component
@RequiredArgsConstructor
public class AccountVerificationTokenService {

    private  final AccountVerificationTokenRepository accountVerificationTokenRepository;

    public String createAndSaveVerificationToken(User user) {
        var verificationToken= TokenUtil.generateEmailConfirmationToken();
        AccountVerificationToken accountVerificationToken= new  AccountVerificationToken();
        accountVerificationToken.setToken(verificationToken);
        accountVerificationToken.setCreatedAt(LocalDateTime.now());
        accountVerificationToken.setExpiresAt(LocalDateTime.now().plusMinutes(15));
        accountVerificationToken.setUser(user);
        accountVerificationTokenRepository.save(accountVerificationToken);
        return verificationToken;
    }





}
