package com.icicall.lukoil.superproject.integration.utils;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
// TODO: dummy, modify as possible Exporter impl
public class RpcSender {
    RabbitTemplate rabbitTemplate;

    public <T> void send(String routingKey, T object) {
        rabbitTemplate.convertAndSend(routingKey, object);
    }
}
