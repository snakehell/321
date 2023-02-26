package com.icicall.lukoil.superproject.application.outboundmessages;

import com.icicall.lukoil.superproject.domain.main.messages.MessageBody;
import com.icicall.lukoil.superproject.domain.main.messages.MessageEntity;
import com.icicall.lukoil.superproject.domain.main.messages.OutboundMessage;
import com.icicall.lukoil.superproject.domain.main.messages.Response;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.Collection;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class OutboundMessageService {
    OutboundMessages outboundMessages;

    @Transactional
    public void save(OutboundMessage outboundMessage, MessageBody messageBody, Collection<MessageEntity> entities) {
        outboundMessages.add(outboundMessage);
        if (messageBody != null) {
            outboundMessages.add(messageBody);
        }
        if (!CollectionUtils.isEmpty(entities)) {
            outboundMessages.add(entities);
        }
    }

    @Transactional
    public Response save(Response response) {
        return outboundMessages.add(response);
    }
}
