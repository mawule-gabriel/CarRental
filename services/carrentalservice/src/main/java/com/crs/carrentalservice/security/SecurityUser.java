package com.crs.carrentalservice.security;

import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.Collection;

public record SecurityUser(Long userId, String email, Collection<SimpleGrantedAuthority> grantedAuthorities) {
}
