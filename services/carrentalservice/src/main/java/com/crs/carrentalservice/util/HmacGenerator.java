package com.crs.carrentalservice.util;

import com.crs.carrentalservice.exceptions.WebhookException;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import static com.crs.carrentalservice.constants.StringConstants.HMAC_GENERATION_FAILED;
import static java.nio.charset.StandardCharsets.UTF_8;

public final class HmacGenerator {
    private HmacGenerator() {

    }

    public static String generateHmacSignature(String requestBody, String secret) {
        try {
            Mac sha512Hmac = Mac.getInstance("HmacSHA512");
            SecretKeySpec keySpec = new SecretKeySpec(secret.getBytes(UTF_8), "HmacSHA512");
            sha512Hmac.init(keySpec);
            byte[] hmacData = sha512Hmac.doFinal(requestBody.getBytes(UTF_8));
            StringBuilder stringBuilder = new StringBuilder();
            for (byte b : hmacData) {
                stringBuilder.append(String.format("%02x", b));
            }
            return stringBuilder.toString();
        } catch (Exception e) {
            throw new WebhookException(HMAC_GENERATION_FAILED);
        }

    }


}