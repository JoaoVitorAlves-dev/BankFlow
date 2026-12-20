package com.bankflow.joao.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record WebhookRequest(
        @NotBlank String eventId,
        @NotBlank String eventType,
        @NotBlank String payloadId,
        @NotNull @Positive BigDecimal amount,
        @NotBlank String status
) {
}
