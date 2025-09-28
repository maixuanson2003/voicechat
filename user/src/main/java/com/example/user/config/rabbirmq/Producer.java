package com.example.user.config.rabbirmq;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class Producer {
    @Autowired
    private RabbitTemplate rabbitTemplate;

    public void sendMessage(Integer userId) {
        rabbitTemplate.convertAndSend(
                "user", "delete-user", userId);
    }

}
