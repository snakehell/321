package com.icicall.lukoil.superproject.integration.transshipmentacts;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.icicall.lukoil.superproject.application.outboundmessages.OutboundMessageService;
import com.icicall.lukoil.superproject.common.integration.transshipmentacts.TransshipmentAct;
import com.icicall.lukoil.superproject.domain.main.messages.MessageBody;
import com.icicall.lukoil.superproject.domain.main.messages.MessageEntity;
import com.icicall.lukoil.superproject.domain.main.messages.OutboundMessage;
import com.icicall.lukoil.superproject.integration.common.TransferDto;
import com.icicall.lukoil.superproject.integration.config.RabbitConfig;
import com.icicall.lukoil.superproject.integration.utils.OutboundMessageProducer;
import com.icicall.lukoil.superproject.integration.utils.RpcSender;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.validation.constraints.NotEmpty;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@Transactional
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Slf4j
public class TransshipmentActExporter {
    @Value("${integration.system.receiver}")
    String systemReceiver;

    final OutboundMessageProducer outboundMessageProducer;
    final OutboundMessageService outboundMessageService;
    final RpcSender sender;

    public UUID export(@NotEmpty Collection<TransshipmentAct> acts) {
        OutboundMessage outboundMessage = outboundMessageProducer.get(OutboundMessage.DataFlow.ACTS);

        TransferDto<Collection<TransshipmentAct>> transshipmentActs =
                TransferDto.<Collection<TransshipmentAct>>builder()
                        .systemReceivers(List.of(systemReceiver))
                        .systemSender(outboundMessage.getSystemSender())
                        .messageGuid(outboundMessage.getMessageGuid())
                        .messageTimestamp(outboundMessage.getMessageTimestamp())
                        .exportObject(acts)
                        .build();
        if (sender.send(RabbitConfig.TRANSSHIPMENT_ACTS_QUEUE, transshipmentActs)) {
            outboundMessage.setSystemReceiver(String.join(", ", transshipmentActs.getSystemReceivers()));

            MessageBody messageBody;
            try {
                messageBody = outboundMessageProducer.get(outboundMessage.getMessageGuid(), acts);
            } catch (JsonProcessingException e) {
                log.error("Exception while building message body", e);
                messageBody = null;
            }

            Collection<MessageEntity> entities = acts.stream()
                    .flatMap(a -> a.getPositions().stream())
                    .map(p -> new MessageEntity(outboundMessage.getMessageGuid(), p.getId()))
                    .collect(Collectors.toList());

            outboundMessageService.save(outboundMessage, messageBody, entities);

            return outboundMessage.getMessageGuid();
        } else {
            return null;
        }
    }
}
