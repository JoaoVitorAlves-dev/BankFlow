package com.bankflow.joao.message.producer;

import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Component
public class WebhookProducer {

    private final RabbitTemplate rabbitTemplate;

    public WebhookProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void enviar(String eventId) throws ExecutionException, InterruptedException, TimeoutException {
        CorrelationData correlationData = new CorrelationData();

        rabbitTemplate.convertAndSend("webhook.exchange", "webhook.payment", eventId, correlationData);

        CorrelationData.Confirm confirm = correlationData.getFuture().get(5, TimeUnit.MINUTES);

        if (!confirm.ack()) {
            throw new IllegalArgumentException();
        }

        if (correlationData.getReturned() != null) {
            throw new IllegalArgumentException();
        }
    }

}
