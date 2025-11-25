package com.crs.authservice.security;

import com.crs.authservice.service.CustomUserDetailsService;
import com.crs.authservice.utils.TokenUtil;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.NonNull;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

import java.io.IOException;


@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private  final CustomUserDetailsService customUserDetailsService;
    private   final  TokenUtil tokenUtil;

    private final HandlerExceptionResolver resolver;

    public JwtAuthenticationFilter(CustomUserDetailsService customUserDetailsService, TokenUtil tokenUtil, @Qualifier("handlerExceptionResolver") HandlerExceptionResolver resolver) {
        this.customUserDetailsService = customUserDetailsService;
        this.tokenUtil = tokenUtil;
        this.resolver = resolver;
    }

    @Override
    protected void doFilterInternal (@NonNull HttpServletRequest request,@NonNull HttpServletResponse  response, @NonNull FilterChain filterChain) throws ServletException, IOException {
        final String path= request.getServletPath();


        try {
        final  boolean   isProtectedPath=path.contains("api/v1/account/employees")
                ||path.contains("/api/v1/auth/account/password-updates");

        if (!isProtectedPath) {
            filterChain.doFilter(request,response);
            return;
        }
        String autHeader= request.getHeader("Authorization");

        if(autHeader==null || !autHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request,response);
            return;

        }

        String jwtToken = autHeader.substring(7);
        String userEmail = tokenUtil.extractClaim(jwtToken, Claims::getSubject);

        if(userEmail !=null && SecurityContextHolder.getContext().getAuthentication()==null) {
             UserDetails  details =customUserDetailsService.loadUserByUsername(userEmail);

            if (tokenUtil.validToken(details, jwtToken)) {

                UsernamePasswordAuthenticationToken authenticationToken=
                        new UsernamePasswordAuthenticationToken(details, null,details.getAuthorities() );
                authenticationToken.setDetails( new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authenticationToken);
            }
        }
        filterChain.doFilter(request,response);

        } catch (JwtException jwtException) {
            resolver.resolveException(request, response, null, jwtException);

        }
    }

}
