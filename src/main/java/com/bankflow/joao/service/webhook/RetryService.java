package com.bankflow.joao.service.webhook;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class RetryService {

    public LocalDateTime calcularProximaTentativa(Integer tentativas) {
        if (tentativas == null || tentativas < 1 || tentativas >= 5) {
            throw new IllegalArgumentException();
        }

        LocalDateTime now = LocalDateTime.now();

        return switch (tentativas) {
            case 1 -> now.plusSeconds(10);
            case 2 -> now.plusSeconds(30);
            case 3 -> now.plusMinutes(5);
            case 4 -> now.plusMinutes(10);
            default -> throw new IllegalArgumentException();
        };

    }

}
