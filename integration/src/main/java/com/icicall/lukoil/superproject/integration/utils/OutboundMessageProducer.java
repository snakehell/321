package com.icicall.lukoil.superproject.integration.utils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.icicall.lukoil.superproject.domain.main.messages.MessageBody;
import com.icicall.lukoil.superproject.domain.main.messages.OutboundMessage;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.validation.constraints.NotNull;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class OutboundMessageProducer {
    @Value("${integration.system.sender}")
    String systemSender;
    final ObjectMapper objectMapper;

    public OutboundMessage get(@NotNull OutboundMessage.DataFlow dataFlow) {
        return new OutboundMessage(dataFlow, systemSender);
    }

    public <T> MessageBody get(UUID messageId, T object) throws JsonProcessingException {
        MessageBody messageBody = new MessageBody();
        messageBody.setMessageId(messageId);
        messageBody.setSerializedBody(objectMapper.writeValueAsString(object));
        return messageBody;
    }
}
