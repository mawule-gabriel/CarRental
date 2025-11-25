package com.crs.vehicleservice.security;

import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.Collection;


/**
 * Represents a user in the security context with an outlet ID, email, and granted authorities.
 */
public record SecurityUser(Long outletId,
                           String email,
                           Long companyId,
                           Collection<SimpleGrantedAuthority> grantedAuthorities) {

}
