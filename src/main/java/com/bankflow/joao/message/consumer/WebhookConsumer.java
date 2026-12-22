package com.bankflow.joao.message.consumer;

import com.bankflow.joao.service.webhook.WebhookProcessingService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class WebhookConsumer {

    private final WebhookProcessingService webhookProcessingService;

    public WebhookConsumer(WebhookProcessingService webhookProcessingService) {
        this.webhookProcessingService = webhookProcessingService;
    }

    @RabbitListener(queues = "webhook.payment.queue")
    public void enviar(String payload) {
        webhookProcessingService.receber(payload);
    }

}
