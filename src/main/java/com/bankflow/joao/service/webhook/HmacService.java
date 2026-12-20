package com.bankflow.joao.service.webhook;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

@Service
public class HmacService {

    @Value("${spring.webhook.hmac.secret.key}")
    private String secret;

    public boolean validar(String assinatura, String payload) {
        if (assinatura == null || assinatura.isBlank() || payload == null || payload.isBlank()) {
            return false;
        }

        try {
            Mac mac = Mac.getInstance("HmacSHA256");

            SecretKeySpec key = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");

            mac.init(key);

            byte[] bytes = mac.doFinal(secret.getBytes(StandardCharsets.UTF_8));

            String assinaturaConcluida = HexFormat.of().formatHex(bytes);

            return MessageDigest.isEqual(
                    assinaturaConcluida.getBytes(StandardCharsets.UTF_8),
                    assinatura.getBytes(StandardCharsets.UTF_8)
            );
        } catch (InvalidKeyException | NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }

    }

}
