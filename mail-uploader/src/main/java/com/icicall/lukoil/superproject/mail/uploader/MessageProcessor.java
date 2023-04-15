package com.icicall.lukoil.superproject.mail.uploader;

import com.icicall.lukoil.superproject.application.uploads.UploadConfigurationService;
import com.icicall.lukoil.superproject.application.uploads.UploadDocumentEventService;
import com.icicall.lukoil.superproject.application.uploads.mail.UploadMessageService;
import com.icicall.lukoil.superproject.common.uploads.DataType;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentEventDto;
import com.icicall.lukoil.superproject.common.uploads.UploadResult;
import com.icicall.lukoil.superproject.common.uploads.mail.AttachmentDto;
import com.icicall.lukoil.superproject.common.uploads.mail.UploadMessageDto;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class MessageProcessor {
    UploadMessageService uploadMessageService;
    UploadDocumentEventService uploadDocumentEventService;
    UploadConfigurationService uploadConfigurationService;
    @SuppressWarnings("MismatchedQueryAndUpdateOfCollection")
    Map<String, DataType> dataTypesMapper;

    public MessageProcessor(UploadMessageService uploadMessageService,
                            UploadDocumentEventService uploadDocumentEventService,
                            UploadConfigurationService uploadConfigurationService) {
        this.uploadMessageService = uploadMessageService;
        this.uploadDocumentEventService = uploadDocumentEventService;
        this.uploadConfigurationService = uploadConfigurationService;
        //TODO: save as properties?
        this.dataTypesMapper = new HashMap<>() {{
                put("order", DataType.TN_ORDERS);
                put("tarifsec", DataType.TN_TARIFF_SECTIONS);
                put("service", DataType.TN_SERVICE);
                put("servpay", DataType.TN_SERVICE_PAYMENTS);
                put("paydoc", DataType.TN_PAYMENT_DOCUMENT);
                put("mpdoc", DataType.TN_MPDOC);
            }};
    }

    @Transactional
    @Async("messageAttachmentUploadExecutor")
    public void process(UploadMessageDto message) {
        uploadMessageService.save(message);

        if (message.getAttachments() != null) {
            for (AttachmentDto attachment : message.getAttachments()) {
                uploadAttachment(attachment, message.getFrom(), message.getUploadTimestamp());
            }
        }
    }

    private void uploadAttachment(AttachmentDto attachment,
                                  String email,
                                  LocalDateTime uploadTimestamp) {
        DataType dataType = resolveDataType(attachment.getFileName());

        UploadDocumentEventDto event = UploadDocumentEventDto.builder()
                .fileName(attachment.getFileName())
                .contentType(attachment.getContentType())
                .size(attachment.getSize() != null
                        ? attachment.getSize().longValue()
                        : null)
                .dataType(dataType)
                .uploadUsername(email)
                .uploadTimestamp(uploadTimestamp)
                .uploadDocumentHeaderId(attachment.getUploadDocumentHeaderId())
                .build();

        UploadResult uploadResult = uploadDocumentEventService.upload(event,
                uploadConfigurationService.find(dataType),
                attachment.getContent());
        log.info("Attachment upload result: {}", uploadResult);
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
