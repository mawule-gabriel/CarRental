package com.crs.authservice.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import lombok.Getter;
import lombok.SneakyThrows;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

@Component
@Getter
public class TokenUtil {
    private final RSAPrivateKey privateKey;
    private final RSAPublicKey publicKey;

    public TokenUtil(RsaUtil rsaUtil) {
        this.privateKey = rsaUtil.getPrivateKey();
        this.publicKey = rsaUtil.getPublicKey();
    }

    @SneakyThrows
    public String generateToken(Map<String, Object> claims, UserDetails userDetails) {
        List<String> authorities = userDetails.getAuthorities()
                .stream().
                map(GrantedAuthority::getAuthority).
                toList();

        long issuedAt = System.currentTimeMillis();
        long expiry = issuedAt + 60 * 60 * 1000;

        return Jwts.builder()
                .claims(claims)
                .subject(userDetails.getUsername())
                .issuedAt(new Date(issuedAt))
                .issuer("http://AUTH-SERVICE")
                .expiration(new Date(expiry))
                .claim("authorities", authorities)
                .signWith(privateKey)
                .compact();

    }


    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(publicKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public boolean validToken(UserDetails userDetails, String token) {
        final Claims claims = extractAllClaims(token);
        final String username = claims.getSubject();
        final Date expiration = claims.getExpiration();

        return username.equals(userDetails.getUsername()) && expiration.after(new Date());
    }


    public static String generateEmailConfirmationToken() {
        String pattern = "0123456789";
        StringBuilder tokenBuilder = new StringBuilder();
        SecureRandom secureRandom = new SecureRandom();
        for (int i = 0; i < 6; i++) {
            int randomNum = secureRandom.nextInt(pattern.length());
            tokenBuilder.append(randomNum);
        }
        return tokenBuilder.toString();
    }


}
