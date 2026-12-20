package com.bankflow.joao.repository;

import com.bankflow.joao.domain.entity.OutboxEvent;
import com.bankflow.joao.domain.roles.StatusOutbox;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface OutboxRepository extends JpaRepository<OutboxEvent, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    List<OutboxEvent> findAllByStatus(StatusOutbox status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    List<OutboxEvent> findAllByStatusAndProcessadnoEmBefore(StatusOutbox status, LocalDateTime local);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    List<OutboxEvent> find100TopByStatusOrderByAsc(StatusOutbox status);

}
