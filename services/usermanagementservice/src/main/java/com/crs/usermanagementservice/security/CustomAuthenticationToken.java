package com.crs.usermanagementservice.security;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.oauth2.jwt.Jwt;

/**
 * A custom implementation of {@link AbstractAuthenticationToken} used to represent
 * a security context containing a {@link SecurityUser} and a JWT token.
 * <p>
 * This token is typically used after successful authentication to store
 * the authenticated user's details and associated JWT in the Spring Security context.
 */
@Getter
@EqualsAndHashCode(callSuper = true)
public class CustomAuthenticationToken extends AbstractAuthenticationToken {

    private final Jwt token;
    private final transient SecurityUser user;

    public CustomAuthenticationToken(SecurityUser user, Jwt token) {
        super(user.grantedAuthorities());
        this.token = token;
        this.user = user;
        setAuthenticated(true);
    }

    /**
     * Returns the JWT credentials associated with the authentication.
     */
    @Override
    public Object getCredentials() {
        return token;
    }

    /**
     * Returns the authenticated user principal.
     */
    @Override
    public Object getPrincipal() {
        return user;
    }
}
