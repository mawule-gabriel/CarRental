package com.crs.reviewservice.security;

import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.Collection;


/**
 * Represents a user in the security context with a userId, companyId, outlet ID, email, and granted authorities.
 */
public record SecurityUser(
        Long outletId, 
        Long userId,
        Long companyId,
        String email,
        Collection<SimpleGrantedAuthority> grantedAuthorities) {

}
