package com.example.roomvoice.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Exchange;
import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class rabbitmq {
    @Bean
    public Queue queue() {
        return new Queue("delete-user", true);
    }

    @Bean
    public Exchange exchange() {
        return new DirectExchange("user");
    }

    @Bean
    public Binding bindingDeleteUser(Queue queue, Exchange exchange) {
        return BindingBuilder.bind(queue)
                .to(exchange)
                .with("delete-user")
                .noargs();
    }
}
