package com.bankflow.joao.service.webhook;

import com.bankflow.joao.domain.entity.WebhookEvent;
import com.bankflow.joao.domain.roles.StatusWebhook;
import com.bankflow.joao.dto.request.WebhookRequest;
import com.bankflow.joao.repository.WebhookRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;

@Slf4j
@Service
public class WebhookProcessingService {

    private final WebhookRepository webhookRepository;
    private final RetryService retryService;
    private final ObjectMapper objectMapper;

    public WebhookProcessingService(WebhookRepository webhookRepository, RetryService retryService, ObjectMapper objectMapper) {
        this.webhookRepository = webhookRepository;
        this.retryService = retryService;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public void receber(String payload) {
        WebhookRequest req = objectMapper.readValue(payload, WebhookRequest.class);
        WebhookEvent webhookEvent = webhookRepository.findByEventId(req.eventId()).orElseThrow();

        if (webhookEvent.getStatus() == StatusWebhook.PROCESSADO || webhookEvent.getStatus() == StatusWebhook.PROCESSANDO) {
            log.info("error status processado ou processando eventId={}", webhookEvent.getEventId());
            return;
        }

        if (webhookEvent.getStatus() == StatusWebhook.FALHA && webhookEvent.getProximaTentativaEm() != null
                && webhookEvent.getProximaTentativaEm().isAfter(LocalDateTime.now())) {
            log.info("error, eventId={} status falha, proxima tentativa nula e proxima tentativa expirada", webhookEvent.getEventId());
            return;
        }

        try {
            webhookEvent.setStatus(StatusWebhook.PROCESSANDO);
            regraDeNegocio(webhookEvent.getPayload());
            webhookEvent.setStatus(StatusWebhook.PROCESSADO);
            webhookEvent.setProcessadoEm(LocalDateTime.now());
            webhookRepository.save(webhookEvent);
        } catch (Exception e) {
            log.info("Error, message={}", e.getMessage());
            calcularProximaTentativa(webhookEvent);
        }
    }

    public void regraDeNegocio(String payload) {
        //em breve
        WebhookRequest webhookRequest = objectMapper.readValue(payload, WebhookRequest.class);
    }

    @Transactional
    public void calcularProximaTentativa(WebhookEvent webhookEvent) {
        webhookEvent.setTentativas(webhookEvent.getTentativas() + 1);

        if (webhookEvent.getTentativas() >= 5) {
            webhookEvent.setStatus(StatusWebhook.FALHA);
            return;
        } else {
            webhookEvent.setStatus(StatusWebhook.PROCESSANDO);
        }

        LocalDateTime localDateTime = retryService.calcularProximaTentativa(webhookEvent.getTentativas());

        webhookEvent.setProcessadoEm(null);
        webhookEvent.setProximaTentativaEm(localDateTime);
        webhookRepository.save(webhookEvent);
    }

}
