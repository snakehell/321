package com.icicall.lukoil.superproject.integration.paymentassignmentstatuses;

import com.icicall.ideal.integrator.importer.api.Config;
import com.icicall.ideal.integrator.importer.api.Importer;
import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.domain.main.paymentassignmentstatuses.PaymentAssignmentStatus;
import com.icicall.lukoil.superproject.integration.common.DocumentStatus;
import com.icicall.lukoil.superproject.integration.common.TransferDto;
import com.icicall.lukoil.superproject.integration.config.RabbitConfig;
import com.icicall.lukoil.superproject.integration.notifications.PaymentAssignmentStatusProcessingStatusEvent;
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

import static com.icicall.lukoil.superproject.common.utils.DateUtils.DatePattern.DEFAULT_WITHOUT_DOTS_REVERSED;

@Component
@Transactional
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Slf4j
public class PaymentAssignmentStatusImporter {
    final Config<PaymentAssignmentStatusDto, PaymentAssignmentStatus> importConfiguration;
    @com.icicall.ideal.integrator.importer.impl.Transactional
    final Importer importer;
    final ApplicationEventPublisher publisher;
    @org.springframework.beans.factory.annotation.Value("${integration.system.sender}")
    String systemSender;

    @RabbitListener(queues = RabbitConfig.PAYMENT_ASSIGNMENT_STATUSES_QUEUE)
    public void doImport(Collection<PaymentAssignmentStatusDto> dtos) {
        Map<MessageGroup, Collection<DocumentStatus>> groups = new HashMap<>();
        dtos.forEach(dto -> {
            Status<PaymentAssignmentStatus> status = doImport(dto);
            Collection<DocumentStatus> documentStatuses =
                    groups.computeIfAbsent(MessageGroup.of(dto), i -> new ArrayList<>());
            documentStatuses.add(
                    StatusUtils.buildDocumentStatus(dto, status, this::extractDocumentId, this::extractDocumentNumber)
            );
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
            publisher.publishEvent(new PaymentAssignmentStatusProcessingStatusEvent(processingStatus));
        });
    }

    private Status<PaymentAssignmentStatus> doImport(PaymentAssignmentStatusDto dto) {
        return importer.importData(dto, importConfiguration);
    }

    private String extractDocumentId(PaymentAssignmentStatusDto dto) {
        return String.format("%s_%s",
                dto.getPaymentOrderNumber(),
                DateUtils.getDateFormatter(DEFAULT_WITHOUT_DOTS_REVERSED).format(dto.getPaymentOrderDate()));
    }

    private String extractDocumentNumber(PaymentAssignmentStatusDto dto) {
        return dto.getPaymentOrderNumber();
    }

    @Value
    private static class MessageGroup {
        String systemSender;
        UUID messageGuid;

        static MessageGroup of(PaymentAssignmentStatusDto paymentAssignmentStatusDto) {
            return new MessageGroup(paymentAssignmentStatusDto.getSystemSender(),
                    UUID.fromString(paymentAssignmentStatusDto.getMessageGuid()));
        }
    }
}
