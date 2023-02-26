package com.icicall.lukoil.superproject.db.outboundmessages;

import com.icicall.lukoil.superproject.application.outboundmessages.OutboundMessages;
import com.icicall.lukoil.superproject.domain.main.messages.MessageBody;
import com.icicall.lukoil.superproject.domain.main.messages.MessageEntity;
import com.icicall.lukoil.superproject.domain.main.messages.OutboundMessage;
import com.icicall.lukoil.superproject.domain.main.messages.Response;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import javax.validation.constraints.NotEmpty;
import java.util.Collection;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class OutboundMessagesImpl implements OutboundMessages {
    EntityManager entityManager;

    @Override
    @Transactional
    public OutboundMessage add(OutboundMessage outboundMessage) {
        return entityManager.merge(outboundMessage);
    }

    @Override
    @Transactional
    public MessageBody add(MessageBody messageBody) {
        return entityManager.merge(messageBody);
    }

    @Override
    @Transactional
    public void add(@NotEmpty Collection<MessageEntity> messages) {
        messages.forEach(entityManager::merge);
    }

    @Override
    @Transactional
    public Response add(Response response) {
        return entityManager.merge(response);
    }
}
