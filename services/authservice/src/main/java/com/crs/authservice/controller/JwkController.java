package com.crs.authservice.controller;

import com.crs.authservice.utils.TokenUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.interfaces.RSAPublicKey;
import java.util.Base64;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
class JwkController {
    private final TokenUtil tokenUtil;


    @GetMapping("/well-known/jwks.json")
    public Map<String, Object> getJwk () {
        RSAPublicKey publicKey= tokenUtil.getPublicKey();
         return  Map.of(
                 "keys", List.of(Map.of (
                         "kty", "RSA",
                         "alg", "RS256",
                         "use","sig",
                         "n", Base64.getUrlEncoder().encodeToString(publicKey.getModulus().toByteArray()),
                         "e",Base64.getUrlEncoder().encodeToString(publicKey.getPublicExponent().toByteArray())
                 ))
         );
    }

}
