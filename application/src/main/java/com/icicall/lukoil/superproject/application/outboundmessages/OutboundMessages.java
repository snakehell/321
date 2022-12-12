package com.icicall.lukoil.superproject.application.outboundmessages;

import com.icicall.lukoil.superproject.domain.messages.MessageBody;
import com.icicall.lukoil.superproject.domain.messages.MessageEntity;
import com.icicall.lukoil.superproject.domain.messages.OutboundMessage;
import com.icicall.lukoil.superproject.domain.messages.Response;

import javax.validation.constraints.NotEmpty;
import java.util.Collection;

public interface OutboundMessages {

    OutboundMessage add(OutboundMessage outboundMessage);

    MessageBody add(MessageBody messageBody);

    void add(@NotEmpty Collection<MessageEntity> messages);

    Response add(Response response);
}
