package com.bankflow.joao.service.webhook;

import com.bankflow.joao.domain.entity.OutboxEvent;
import com.bankflow.joao.domain.entity.WebhookEvent;
import com.bankflow.joao.domain.roles.StatusWebhook;
import com.bankflow.joao.dto.request.WebhookRequest;
import com.bankflow.joao.repository.OutboxRepository;
import com.bankflow.joao.repository.WebhookRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;

@Service
public class WebhookService {

    private final WebhookRepository webhookRepository;
    private final OutboxRepository outboxRepository;
    private final ObjectMapper objectMapper;

    public WebhookService(WebhookRepository webhookRepository, OutboxRepository outboxRepository, ObjectMapper objectMapper) {
        this.webhookRepository = webhookRepository;
        this.outboxRepository = outboxRepository;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public void receber(WebhookRequest req) {
        if (webhookRepository.existsByEventId(req.eventId())) {
            throw new IllegalArgumentException();
        }

        WebhookEvent ev = new WebhookEvent();
        ev.setEventId(req.eventId());
        ev.setEventType(req.eventType());
        ev.setRecebidoEm(LocalDateTime.now());
        ev.setStatus(StatusWebhook.RECEBIDO);

        try {
            ev.setPayload(objectMapper.writeValueAsString(req));
        } catch (JacksonException e) {
            throw new RuntimeException(e);
        }

        try {
            webhookRepository.saveAndFlush(ev);
        } catch (DataIntegrityViolationException e) {
            throw new IllegalArgumentException(e);
        }

        OutboxEvent ot = new OutboxEvent();
        ot.setEventId(ev.getEventId());
        ot.setEventType(ev.getEventType());
        ot.setPayload(ev.getPayload());

        outboxRepository.save(ot);
    }


}
