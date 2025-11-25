package com.crs.carrentalservice.security;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.oauth2.jwt.Jwt;

@Getter
@EqualsAndHashCode(callSuper = true)
public class CustomAuthToken extends AbstractAuthenticationToken {
    private final Jwt jwt;
    private final transient SecurityUser user;

    public CustomAuthToken(SecurityUser user, Jwt jwt) {
        super(user.grantedAuthorities());
        this.jwt = jwt;
        this.user = user;
        setAuthenticated(true);
    }

    @Override
    public Object getCredentials() {
        return jwt;
    }

    @Override
    public Object getPrincipal() {
        return user;
    }
}
