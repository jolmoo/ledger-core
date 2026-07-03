package org.fintech.ledgercore.infrastructure.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {
    public static final String EXCHANGE_NAME = "ledger.transactions.exchange";
    public static final String QUEUE_NAME = "ledger.transactions.completed.queue";
    public static final String ROUTING_KEY = "transaction.completed";

    @Bean
    public TopicExchange transactionExchange(){
        return new TopicExchange(EXCHANGE_NAME);
    }
    @Bean
    public Queue transactionQueue() {
        return QueueBuilder.durable(QUEUE_NAME).build();
    }

    @Bean
    public Binding binding(Queue transactionQueue, TopicExchange transactionExchange) {
        return BindingBuilder.bind(transactionQueue).to(transactionExchange).with(ROUTING_KEY);
    }


}
