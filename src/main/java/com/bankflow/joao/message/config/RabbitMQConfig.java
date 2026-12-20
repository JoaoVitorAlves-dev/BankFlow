package com.bankflow.joao.message.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    @Bean
    public Queue queue() {
        return QueueBuilder.durable("webhook.payment.queue")
                .deadLetterExchange("")
                .deadLetterRoutingKey("webhook.payment.dlq")
                .build();
    }

    @Bean
    public Queue dlq() {
        return new Queue("webhook.payment.dlq");
    }

    @Bean
    public DirectExchange directExchange() {
        return new DirectExchange("webhook.exchange");
    }

    @Bean
    public Binding binding() {
        return BindingBuilder.bind(queue()).to(directExchange()).with("webhook.payment");
    }

}
