package com.crs.usermanagementservice.security;

import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.Collection;

/**
 * Represents an authenticated user within the security context.
 * <p>
 * Contains the user's company ID, email, and granted authorities.
 *
 * @param companyId          the ID of the company the user belongs to
 * @param email              the user's email address
 * @param grantedAuthorities the roles or permissions assigned to the user
 */
public record SecurityUser(Long companyId, String email,
                           Collection<SimpleGrantedAuthority> grantedAuthorities) {

}
