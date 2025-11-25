package com.crs.usermanagementservice.security;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.Collection;
import java.util.List;

/**
 * Converts a {@link Jwt} into a {@link CustomAuthenticationToken} for Spring Security.
 * <p>
 * Extracts user details and roles from JWT claims to build the authentication object.
 */
public class JwtAuthConverter implements Converter<Jwt, AbstractAuthenticationToken> {

    /**
     * Converts the given {@link Jwt} into an {@link AbstractAuthenticationToken}.
     *
     * @param jwt the JWT containing user claims
     * @return the corresponding authentication token
     */
    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {
        List<String> authorities = jwt.getClaimAsStringList("authorities");
        Long companyId = jwt.getClaim("companyId");
        String email = jwt.getSubject();
        Collection<SimpleGrantedAuthority> grantedAuthorities = authorities.stream()
                .map(auth -> new SimpleGrantedAuthority(String.format("ROLE_%s", auth)))
                .toList();
        return new CustomAuthenticationToken(
                new SecurityUser(companyId, email, grantedAuthorities),
                jwt);
    }
}