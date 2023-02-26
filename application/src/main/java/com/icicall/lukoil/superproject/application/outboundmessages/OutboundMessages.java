package com.icicall.lukoil.superproject.application.outboundmessages;

import com.icicall.lukoil.superproject.domain.main.messages.MessageBody;
import com.icicall.lukoil.superproject.domain.main.messages.MessageEntity;
import com.icicall.lukoil.superproject.domain.main.messages.OutboundMessage;
import com.icicall.lukoil.superproject.domain.main.messages.Response;

import javax.validation.constraints.NotEmpty;
import java.util.Collection;

public interface OutboundMessages {

    OutboundMessage add(OutboundMessage outboundMessage);

    MessageBody add(MessageBody messageBody);

    void add(@NotEmpty Collection<MessageEntity> messages);

    Response add(Response response);
}
