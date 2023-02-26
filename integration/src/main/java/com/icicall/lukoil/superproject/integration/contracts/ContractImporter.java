package com.icicall.lukoil.superproject.integration.contracts;

import com.icicall.ideal.integrator.importer.api.Config;
import com.icicall.ideal.integrator.importer.api.Importer;
import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.lukoil.superproject.domain.main.contracts.Contract;
import com.icicall.lukoil.superproject.integration.common.Document;
import com.icicall.lukoil.superproject.integration.common.TransferDto;
import com.icicall.lukoil.superproject.integration.config.RabbitConfig;
import com.icicall.lukoil.superproject.integration.utils.RpcSender;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.Value;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static java.util.stream.Collectors.toList;

@Component
@Transactional
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class ContractImporter {

    Config<ContractDto, Contract> importConfiguration;
    @com.icicall.ideal.integrator.importer.impl.Transactional
    Importer importer;
    RpcSender processingStatusSender;

    @RabbitListener(queues = RabbitConfig.CONTRACTS_QUEUE)
    public void doImport(Collection<ContractDto> dtos) {
        Map<MessageGroup, Collection<Document>> groups = new HashMap<>();
        dtos.forEach(dto -> {
            Status<Contract> status = doImport(dto);
            Collection<Document> documents = groups.computeIfAbsent(MessageGroup.of(dto), i -> new ArrayList<>());
            documents.add(buildDocument(dto, status));
        });
        Instant currentTime = Instant.now();
        groups.forEach((group, documents) -> {
            TransferDto<Collection<Document>> processingStatus = TransferDto.<Collection<Document>>builder()
                    .systemReceivers(List.of(group.getSystemSender()))
                    .systemSender(group.getSystemReceiver())
                    .messageGuid(group.getMessageGuid())
                    .messageTimestamp(currentTime)
                    .exportObject(documents)
                    .build();
            processingStatusSender.send(RabbitConfig.CONTRACT_PROCESSING_STATUSES_QUEUE, processingStatus);
        });
    }

    private Status<Contract> doImport(ContractDto dto) {
        return importer.importData(dto, importConfiguration);
    }

    private Document buildDocument(ContractDto dto, Status<Contract> status) {
        return Document.builder()
                .documentId(dto.getContractNumber())
                .status(status.hasErrors() ? 1 : 0)
                .number(extractDocumentNumber(status))
                .messages(buildMessages(status))
                .build();
    }

    private String extractDocumentNumber(Status<Contract> status) {
        return status.getResult()
                .map(Contract::getId)
                .map(UUID::toString)
                .orElse(null);
    }

    private Collection<Document.Message> buildMessages(Status<Contract> status) {
        if (status.hasErrors()) {
            return status.getMessages()
                    .stream()
                    .map(m -> new Document.Message(
                            null,
                            String.valueOf(m.getIndex()),
                            buildMessage(m)))
                    .collect(toList());
        }
        return null;
    }

    private String buildMessage(Status.Message message) {
        return message.getType().name() + ": "
                + (StringUtils.hasText(message.getObjectCode())
                        ? "object=" + message.getObjectCode() + ", "
                        : "")
                + (StringUtils.hasText(message.getMarker())
                        ? "field=" + message.getMarker() + ", "
                        : "")
                + message.getMessage();
    }

    @Value
    private static class MessageGroup {
        String systemReceiver;
        String systemSender;
        UUID messageGuid;

        static MessageGroup of(ContractDto contractDto) {
            return new MessageGroup(contractDto.getSystemReceiver(),
                    contractDto.getSystemSender(),
                    UUID.fromString(contractDto.getMessageGuid()));
        }
    }
}
