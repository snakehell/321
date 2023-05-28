package com.icicall.lukoil.superproject.integration.transshipmentacts;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.icicall.lukoil.superproject.application.outboundmessages.OutboundMessageService;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActService;
import com.icicall.lukoil.superproject.domain.main.messages.MessageBody;
import com.icicall.lukoil.superproject.domain.main.messages.MessageEntity;
import com.icicall.lukoil.superproject.domain.main.messages.OutboundMessage;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.integration.StTransshipmentAct;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.integration.StTransshipmentActPosition;
import com.icicall.lukoil.superproject.integration.common.TransferDto;
import com.icicall.lukoil.superproject.integration.config.RabbitConfig;
import com.icicall.lukoil.superproject.integration.exporter.ExportConfig;
import com.icicall.lukoil.superproject.integration.exporter.ExportResult;
import com.icicall.lukoil.superproject.integration.exporter.ExportStrategy;
import com.icicall.lukoil.superproject.integration.exporter.Exporter;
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
import java.util.ResourceBundle;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.integration.utils.MessageKeys.EXPORT_DATA_ERROR;

@Component
@Transactional
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Slf4j
public class TransshipmentActExporter {
    @Value("${integration.system.receiver.lukoil}")
    String systemReceiver;

    final TransshipmentActService transshipmentActService;
    final Exporter exporter;
    final TransshipmentActIntegrationMapper actIntegrationMapper;
    final ResourceBundle messagesBundle;

    final OutboundMessageProducer outboundMessageProducer;
    final OutboundMessageService outboundMessageService;
    final RpcSender sender;

    public UUID exportActs(@NotEmpty Collection<UUID> ids) {
        OutboundMessage outboundMessage = buildMessage();

        ExportConfig<Collection<StTransshipmentAct>,
                     Collection<UUID>,
                     TransferDto<Collection<TransshipmentAct>>,
                     Boolean>
                config = new ExportConfig<>(
                        (object, exportResult) -> transshipmentActService.getActs(object),
                        (entity, exportResult) -> {},
                        (entity, exportResult) -> convertActsToTransferDto(entity, outboundMessage),
                        getExportStrategy(outboundMessage),
                        (entity, response, exportResult) -> {
                            if (!response) {
                                exportResult.addError(messagesBundle.getString(EXPORT_DATA_ERROR));
                            }
                        }
        );

        ExportResult<Collection<UUID>> exportResult = exporter.export(ids, config);

        if (exportResult.getStatus() == ExportResult.Status.SUCCESS) {
            return outboundMessage.getMessageGuid();
        } else {
            return null;
        }
    }

    public UUID exportActPositions(@NotEmpty Collection<UUID> ids) {
        OutboundMessage outboundMessage = buildMessage();

        ExportConfig<Collection<StTransshipmentActPosition>, Collection<UUID>,
                TransferDto<Collection<TransshipmentAct>>, Boolean> config = new ExportConfig<>(
                        (object, exportResult) -> transshipmentActService.getActPositions(object),
                        (entity, exportResult) -> {},
                        (entity, exportResult) -> convertActPositionsToTransferDto(entity, outboundMessage),
                        getExportStrategy(outboundMessage),
                        (entity, response, exportResult) -> {
                            if (!response) {
                                exportResult.addError(messagesBundle.getString(EXPORT_DATA_ERROR));
                            }
                        });

        ExportResult<Collection<UUID>> exportResult = exporter.export(ids, config);

        if (exportResult.getStatus() == ExportResult.Status.SUCCESS) {
            return outboundMessage.getMessageGuid();
        } else {
            return null;
        }
    }

    private TransferDto<Collection<TransshipmentAct>> convertActsToTransferDto(Collection<StTransshipmentAct> acts,
                                                                               OutboundMessage outboundMessage) {
        Collection<TransshipmentAct> exportObject = acts.stream()
                .flatMap(a -> a.getPositions().stream())
                .collect(Collectors.groupingBy(ActGroup::new))
                .entrySet()
                .stream()
                .map(e -> actIntegrationMapper.mapToDto(e.getKey().getAct(), e.getValue()))
                .collect(Collectors.toList());

        return buildTransferDto(exportObject, outboundMessage);
    }

    private TransferDto<Collection<TransshipmentAct>> convertActPositionsToTransferDto(
            Collection<StTransshipmentActPosition> actPositions, OutboundMessage outboundMessage) {
        Collection<TransshipmentAct> exportObject = actPositions.stream()
                .collect(Collectors.groupingBy(ActGroup::new))
                .entrySet()
                .stream()
                .map(e -> actIntegrationMapper.mapToDto(e.getKey().getAct(), e.getValue()))
                .collect(Collectors.toList());

        return buildTransferDto(exportObject, outboundMessage);
    }

    private TransferDto<Collection<TransshipmentAct>> buildTransferDto(Collection<TransshipmentAct> exportObject,
                                                                       OutboundMessage outboundMessage) {
        return TransferDto.<Collection<TransshipmentAct>>builder()
                .systemReceivers(getSystemReceivers())
                .systemSender(outboundMessage.getSystemSender())
                .messageGuid(outboundMessage.getMessageGuid())
                .messageTimestamp(outboundMessage.getMessageTimestamp())
                .exportObject(exportObject)
                .build();
    }

    private ExportStrategy<TransferDto<Collection<TransshipmentAct>>, Boolean>
            getExportStrategy(OutboundMessage outboundMessage) {
        return (requestDto, exportResult) -> {
            boolean result = sender.send(RabbitConfig.TRANSSHIPMENT_ACTS_QUEUE, requestDto);

            if (result) {
                MessageBody messageBody;
                try {
                    messageBody = outboundMessageProducer.get(outboundMessage.getMessageGuid(),
                            requestDto.getExportObject());
                } catch (JsonProcessingException e) {
                    log.error("Exception while building message body", e);
                    messageBody = null;
                }

                Collection<MessageEntity> entities = requestDto.getExportObject()
                        .stream()
                        .flatMap(a -> a.getPositions().stream())
                        .map(p -> new MessageEntity(outboundMessage.getMessageGuid(), p.getId()))
                        .collect(Collectors.toList());

                outboundMessageService.save(outboundMessage, messageBody, entities);
            }
            return result;
        };
    }

    private OutboundMessage buildMessage() {
        OutboundMessage outboundMessage = outboundMessageProducer.get(OutboundMessage.DataFlow.ACTS);
        outboundMessage.setSystemReceiver(String.join(", ", getSystemReceivers()));
        return outboundMessage;
    }

    private Collection<String> getSystemReceivers() {
        return List.of(systemReceiver);
    }

    @lombok.Value
    private static class ActGroup {
        String ticket;
        StTransshipmentAct act;

        ActGroup(StTransshipmentActPosition position) {
            this.ticket = position.getExternalCode();
            this.act = position.getTransshipmentAct();
        }
    }
}
