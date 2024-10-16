package com.icicall.lukoil.superproject.mail.uploader;

import com.icicall.lukoil.superproject.application.uploads.mail.UploadMessageService;
import com.icicall.lukoil.superproject.common.uploads.DataType;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentEventDto;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentEventSource;
import com.icicall.lukoil.superproject.common.uploads.UploadResult;
import com.icicall.lukoil.superproject.common.uploads.filescontent.UploadDocumentContentDto;
import com.icicall.lukoil.superproject.common.uploads.mail.AttachmentDto;
import com.icicall.lukoil.superproject.common.uploads.mail.UploadMessageDto;
import com.icicall.lukoil.superproject.upload.files.importer.UploadDocumentParser;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static java.util.Comparator.naturalOrder;
import static java.util.Comparator.nullsLast;

@Slf4j
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class MessageProcessor {
    UploadMessageService uploadMessageService;
    UploadDocumentParser uploadDocumentParser;
    @SuppressWarnings("MismatchedQueryAndUpdateOfCollection")
    Map<String, DataType> dataTypesMapper;

    public MessageProcessor(UploadMessageService uploadMessageService,
                            UploadDocumentParser uploadDocumentParser) {
        this.uploadMessageService = uploadMessageService;
        this.uploadDocumentParser = uploadDocumentParser;

        //TODO: save as properties?
        this.dataTypesMapper = new LinkedHashMap<>() {{
                put("order", DataType.TN_ORDERS);
                put("tarifsec", DataType.TN_TARIFF_SECTIONS);
                put("service", DataType.TN_SERVICE);
                put("servpay", DataType.TN_SERVICE_PAYMENTS);
                put("paydoc", DataType.TN_PAYMENT_DOCUMENT);
                put("dp_pay", DataType.TN_PAYMENT_DOCUMENT);
                put("mpdoc", DataType.TN_MPDOC);
                put("dop_mp", DataType.TN_DOP_MP);
                put("remov_zp", DataType.TN_REMOV_ZP);
                put("remov", DataType.TN_REMOV);
                put("tariffcatalog", DataType.TN_TARIFF_CATALOG);
                put("npgloutakt_lukoil", DataType.TN_ROUTE_TELEGRAM_RECEIPTS);
            }};
    }

    @Transactional
    @Async("messageAttachmentUploadExecutor")
    public void process(UploadMessageDto message) {
        message.setStatus(UploadMessageDto.Status.SUCCESS);
        uploadMessageService.saveOrUpdate(message);

        if (message.getAttachments() != null) {
            message.getAttachments()
                    .stream()
                    .sorted(Comparator.comparing(a -> resolveDataType(a.getFileName()), nullsLast(naturalOrder())))
                    .forEach(a -> uploadAttachment(a, message));
        }
    }

    @Transactional
    @Async("messageAttachmentUploadExecutor")
    public void processFailure(UploadMessageDto message) {
        message.setStatus(UploadMessageDto.Status.FAILURE);
        uploadMessageService.saveOrUpdate(message);
    }

    private void uploadAttachment(AttachmentDto attachment,
                                  UploadMessageDto message) {
        DataType dataType = resolveDataType(attachment.getFileName());

        LocalDateTime occurrenceTimestamp = Optional.ofNullable(message.getSentDate())
                .orElse(message.getUploadTimestamp());

        UploadDocumentEventDto event = UploadDocumentEventDto.builder()
                .id(UUID.randomUUID())
                .fileName(attachment.getFileName())
                .contentType(attachment.getContentType())
                .size(attachment.getSize() != null
                        ? attachment.getSize().longValue()
                        : null)
                .dataType(dataType)
                .uploadUsername(message.getFrom())
                .uploadTimestamp(message.getUploadTimestamp())
                .uploadDocumentHeaderId(attachment.getUploadDocumentHeaderId())
                .source(UploadDocumentEventSource.OUTSIDE_LOAD)
                .sourceHost(message.getHost())
                .occurrenceTimestamp(occurrenceTimestamp)
                .build();

        UploadResult<Collection<UploadDocumentContentDto>> uploadResult =
                uploadDocumentParser.parseData(event, attachment.getContent());
        log.info("Attachment import result: {}", uploadResult.getMessages());
    }

    private DataType resolveDataType(String fileName) {
        return dataTypesMapper.entrySet()
                .stream()
                .filter(e -> StringUtils.hasText(fileName) && fileName.toLowerCase().contains(e.getKey()))
                .map(Map.Entry::getValue)
                .findFirst()
                .orElse(null);
    }
}
