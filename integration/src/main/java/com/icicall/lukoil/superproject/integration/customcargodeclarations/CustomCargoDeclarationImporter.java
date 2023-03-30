package com.icicall.lukoil.superproject.integration.customcargodeclarations;

import com.icicall.ideal.integrator.importer.api.Config;
import com.icicall.ideal.integrator.importer.api.Importer;
import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.lukoil.superproject.domain.main.customcargodeclarations.CustomCargoDeclaration;
import com.icicall.lukoil.superproject.integration.common.DocumentStatus;
import com.icicall.lukoil.superproject.integration.common.TransferDto;
import com.icicall.lukoil.superproject.integration.config.RabbitConfig;
import com.icicall.lukoil.superproject.integration.notifications.CustomCargoDeclarationProcessingStatusEvent;
import com.icicall.lukoil.superproject.integration.utils.StatusUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.Value;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Component
@Transactional
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class CustomCargoDeclarationImporter {
    Config<CustomCargoDeclarationDto, CustomCargoDeclaration> importConfiguration;
    @com.icicall.ideal.integrator.importer.impl.Transactional
    Importer importer;
    ApplicationEventPublisher publisher;
    @org.springframework.beans.factory.annotation.Value("${integration.system.sender}")
    String systemSender;

    @RabbitListener(queues = RabbitConfig.CUSTOM_CARGO_DECLARATION_QUEUE)
    public void doImport(Collection<CustomCargoDeclarationDto> dtos) {
        Map<MessageGroup, Collection<DocumentStatus>> groups = new HashMap<>();
        dtos.forEach(dto -> {
            Status<CustomCargoDeclaration> status = doImport(dto);
            Collection<DocumentStatus> documentStatuses =
                    groups.computeIfAbsent(MessageGroup.of(dto), i -> new ArrayList<>());
            documentStatuses.add(StatusUtils.buildDocumentStatus(dto, status, this::extractDocumentNumber));
        });

        Instant currentTime = Instant.now();
        groups.forEach((group, documents) -> {
            TransferDto<Collection<DocumentStatus>> processingStatus = TransferDto.<Collection<DocumentStatus>>builder()
                    .systemReceivers(List.of(group.getSystemSender()))
                    .systemSender(systemSender)
                    .messageGuid(group.getMessageGuid())
                    .messageTimestamp(currentTime)
                    .exportObject(documents)
                    .build();
            publisher.publishEvent(new CustomCargoDeclarationProcessingStatusEvent(processingStatus));
        });
    }

    private Status<CustomCargoDeclaration> doImport(CustomCargoDeclarationDto dto) {
        return importer.importData(dto, importConfiguration);
    }

    private String extractDocumentNumber(Status<CustomCargoDeclaration> status) {
        return status.getResult()
                .map(CustomCargoDeclaration::getId)
                .map(UUID::toString)
                .orElse(null);
    }

    @Value
    private static class MessageGroup {
        String systemSender;
        UUID messageGuid;

        static CustomCargoDeclarationImporter.MessageGroup of(CustomCargoDeclarationDto ccdDto) {
            return new CustomCargoDeclarationImporter.MessageGroup(ccdDto.getSystemSender(),
                    UUID.fromString(ccdDto.getMessageGuid()));
        }
    }
}
