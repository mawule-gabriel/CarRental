package com.crs.carrentalservice.security;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.Collection;
import java.util.List;

public class JwtConverter implements Converter<Jwt, AbstractAuthenticationToken> {
    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {

        List<String> authorities = jwt.getClaimAsStringList("authorities");
        Long userId = jwt.getClaim("userId");
        String email = jwt.getSubject();
        Collection<SimpleGrantedAuthority> grantedAuthorities = authorities.stream()
                .map(auth -> new SimpleGrantedAuthority(String.format("ROLE_%s", auth)))
                .toList();
        return new CustomAuthToken(
                new SecurityUser(userId, email, grantedAuthorities),
                jwt);
    }
}
