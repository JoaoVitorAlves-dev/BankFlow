package com.bankflow.joao.service.outbox;

import com.bankflow.joao.domain.entity.OutboxEvent;
import com.bankflow.joao.domain.roles.StatusOutbox;
import com.bankflow.joao.message.producer.WebhookProducer;
import com.bankflow.joao.repository.OutboxRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Slf4j
public class OutboxPublisherService {

    private final OutboxRepository outboxRepository;
    private final WebhookProducer webhookProducer;
    private final TransactionTemplate transactionTemplate;

    public OutboxPublisherService(OutboxRepository outboxRepository, WebhookProducer webhookProducer, TransactionTemplate transactionTemplate) {
        this.outboxRepository = outboxRepository;
        this.webhookProducer = webhookProducer;
        this.transactionTemplate = transactionTemplate;
    }

    public void marcarComoPublicado(Long id) {
        transactionTemplate.executeWithoutResult(transactionStatus -> {

            OutboxEvent outboxEvent = outboxRepository.findById(id)
                    .orElseThrow();

            outboxEvent.setStatus(StatusOutbox.PUBLICADO);
            outboxEvent.setProximaTentativaEm(null);
            outboxEvent.setPublicadoEm(LocalDateTime.now());
            outboxRepository.save(outboxEvent);
        });
    }

    public void marcarComoPendente(Long id) {
        transactionTemplate.executeWithoutResult(transactionStatus -> {

            OutboxEvent outboxEvent = outboxRepository.findById(id)
                    .orElseThrow();

            if (outboxEvent.getTentativas() >= 5) {
                outboxEvent.setStatus(StatusOutbox.FALHA);
                return;
            } else {
                outboxEvent.setStatus(StatusOutbox.PENDENTE);
                outboxEvent.setTentativas(outboxEvent.getTentativas() + 1);
            }

            outboxEvent.setProcessandoEm(null);
            outboxRepository.save(outboxEvent);
        });
    }

    public List<OutboxEvent> reservarPendentes() {
        return transactionTemplate.execute(status -> {

            List<OutboxEvent> all = outboxRepository.find100TopByStatusOrderByAsc(StatusOutbox.PENDENTE);

            for (OutboxEvent a : all) {
               a.setStatus(StatusOutbox.PROCESSANDO);
               a.setProcessandoEm(LocalDateTime.now());
               outboxRepository.save(a);
            }
            return all;
        });
    }

    @Scheduled(fixedDelay = 5000)
    public void publicarProcessando() {
        List<OutboxEvent> outboxEvents = reservarPendentes();

        for (OutboxEvent a: outboxEvents) {
            try {
                webhookProducer.enviar(a.getEventId());
                marcarComoPublicado(a.getId());
            } catch (Exception e) {
                log.info("error webhook send: message={}, stacktrace={}", e.getMessage(), e.getStackTrace());
                marcarComoPendente(a.getId());
            }
        }

    }

    @Transactional
    @Scheduled(fixedDelay = 60000)
    public void recuperarProcessando() {
        LocalDateTime localDateTime = LocalDateTime.now().minusMinutes(5);

        List<OutboxEvent> all = outboxRepository
                .findAllByStatusAndProcessadnoEmBefore(StatusOutbox.PROCESSANDO, localDateTime);

        for (OutboxEvent a: all) {
            a.setTentativas(a.getTentativas() + 1);

            if (a.getTentativas() >= 5) {
                a.setStatus(StatusOutbox.FALHA);
                return;
            } else {
                a.setStatus(StatusOutbox.PENDENTE);
            }

            a.setProcessandoEm(null);
            outboxRepository.save(a);
        }

    }

}
