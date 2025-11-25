package com.crs.usermanagementservice.security;

import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.Collection;

public record AdminSecurityUser(String email,
                                Collection<SimpleGrantedAuthority> grantedAuthorities) {
}
