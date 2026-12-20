package com.bankflow.joao.service.webhook;

import com.bankflow.joao.domain.entity.WebhookEvent;
import com.bankflow.joao.domain.roles.StatusWebhook;
import com.bankflow.joao.repository.WebhookRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class WebhookRetryJobService {

    private final WebhookProcessingService webhookProcessingService;
    private final WebhookRepository webhookRepository;

    public WebhookRetryJobService(WebhookProcessingService webhookProcessingService, WebhookRepository webhookRepository) {
        this.webhookProcessingService = webhookProcessingService;
        this.webhookRepository = webhookRepository;
    }

    @Scheduled(fixedDelay = 10000)
    public void reprocessarEvento() {
        List<WebhookEvent> all = webhookRepository.findAllByStatusAndCriadoEmBefore(StatusWebhook.RECEBIDO, LocalDateTime.now());

        for (WebhookEvent ev: all) {
            webhookProcessingService.receber(ev.getPayload());
        }
    }

}
