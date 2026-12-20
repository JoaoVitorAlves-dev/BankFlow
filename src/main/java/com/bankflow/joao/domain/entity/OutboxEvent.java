package com.bankflow.joao.domain.entity;

import com.bankflow.joao.domain.roles.StatusOutbox;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "outbox_event")
public class OutboxEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, columnDefinition = "TEXT")
    private String eventId;

    @Column(nullable = false)
    private String eventType;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String payload;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusOutbox status;

    @Column(nullable = false)
    private Integer tentativas;

    @Column(nullable = false)
    private LocalDateTime criadoEm;

    private LocalDateTime processandoEm;

    private LocalDateTime publicadoEm;

    private LocalDateTime proximaTentativaEm;

    @PrePersist
    public void prePersist() {
        if (tentativas == null) {
            tentativas = 0;
        }

        status = StatusOutbox.PENDENTE;
        criadoEm = LocalDateTime.now();
    }

    public OutboxEvent() {
    }

    public OutboxEvent(Long id, String eventId, String eventType, String payload, StatusOutbox status, Integer tentativas, LocalDateTime criadoEm, LocalDateTime processandoEm, LocalDateTime publicadoEm, LocalDateTime proximaTentativaEm) {
        this.id = id;
        this.eventId = eventId;
        this.eventType = eventType;
        this.payload = payload;
        this.status = status;
        this.tentativas = tentativas;
        this.criadoEm = criadoEm;
        this.processandoEm = processandoEm;
        this.publicadoEm = publicadoEm;
        this.proximaTentativaEm = proximaTentativaEm;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getEventId() {
        return eventId;
    }

    public void setEventId(String eventId) {
        this.eventId = eventId;
    }

    public String getEventType() {
        return eventType;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    public String getPayload() {
        return payload;
    }

    public void setPayload(String payload) {
        this.payload = payload;
    }

    public StatusOutbox getStatus() {
        return status;
    }

    public void setStatus(StatusOutbox status) {
        this.status = status;
    }

    public Integer getTentativas() {
        return tentativas;
    }

    public void setTentativas(Integer tentativas) {
        this.tentativas = tentativas;
    }

    public LocalDateTime getCriadoEm() {
        return criadoEm;
    }

    public void setCriadoEm(LocalDateTime criadoEm) {
        this.criadoEm = criadoEm;
    }

    public LocalDateTime getProcessandoEm() {
        return processandoEm;
    }

    public void setProcessandoEm(LocalDateTime processandoEm) {
        this.processandoEm = processandoEm;
    }

    public LocalDateTime getPublicadoEm() {
        return publicadoEm;
    }

    public void setPublicadoEm(LocalDateTime publicadoEm) {
        this.publicadoEm = publicadoEm;
    }

    public LocalDateTime getProximaTentativaEm() {
        return proximaTentativaEm;
    }

    public void setProximaTentativaEm(LocalDateTime proximaTentativaEm) {
        this.proximaTentativaEm = proximaTentativaEm;
    }
}
