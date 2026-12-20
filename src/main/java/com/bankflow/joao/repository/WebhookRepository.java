package com.bankflow.joao.repository;

import com.bankflow.joao.domain.entity.WebhookEvent;
import com.bankflow.joao.domain.roles.StatusWebhook;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface WebhookRepository extends JpaRepository<WebhookEvent, Long> {

    boolean existsByEventId(String eventId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<WebhookEvent> findByEventId(String eventId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    List<WebhookEvent> findAllByStatusAndCriadoEmBefore(StatusWebhook status, LocalDateTime criado);

}
