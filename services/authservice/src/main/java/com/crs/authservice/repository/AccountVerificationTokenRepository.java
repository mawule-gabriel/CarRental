package com.crs.authservice.repository;

import com.crs.authservice.entity.AccountVerificationToken;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountVerificationTokenRepository  extends JpaRepository<AccountVerificationToken,Long> {
    AccountVerificationToken findByToken(String token);
}
