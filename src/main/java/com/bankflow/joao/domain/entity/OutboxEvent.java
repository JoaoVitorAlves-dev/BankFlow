package com.bankflow.joao.domain.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "outbox_event")
public class OutboxEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

}
