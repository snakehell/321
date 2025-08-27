package com.icicall.lukoil.superproject.mail.uploader;

import com.icicall.lukoil.superproject.application.uploads.SaveUploadedFileEvent;
import com.icicall.lukoil.superproject.application.uploads.mail.UploadMessageService;
import com.icicall.lukoil.superproject.common.uploads.DataType;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentDto;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentEventDto;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentEventSource;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentHeaderDto;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentState;
import com.icicall.lukoil.superproject.common.uploads.UploadResult;
import com.icicall.lukoil.superproject.common.uploads.filescontent.UploadDocumentContentDto;
import com.icicall.lukoil.superproject.common.uploads.mail.AttachmentDto;
import com.icicall.lukoil.superproject.common.uploads.mail.UploadMessageDto;
import com.icicall.lukoil.superproject.parser.FileType;
import com.icicall.lukoil.superproject.upload.files.importer.UploadDocumentParser;
import com.icicall.lukoil.superproject.upload.files.importer.config.UploadDocumentImportProcessingConfig;
import lombok.AccessLevel;
import lombok.Value;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import net.sf.sevenzipjbinding.ExtractOperationResult;
import net.sf.sevenzipjbinding.IInArchive;
import net.sf.sevenzipjbinding.SevenZip;
import net.sf.sevenzipjbinding.simple.ISimpleInArchiveItem;
import net.sf.sevenzipjbinding.util.ByteArrayStream;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import static org.springframework.util.StringUtils.getFilenameExtension;

@Slf4j
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class MessageProcessor {
    UploadMessageService uploadMessageService;
    UploadDocumentParser uploadDocumentParser;
    @SuppressWarnings("MismatchedQueryAndUpdateOfCollection")
    Map<String, Collection<DataType>> dataTypesMapper;
    ApplicationEventPublisher publisher;

    public MessageProcessor(UploadMessageService uploadMessageService,
                            UploadDocumentParser uploadDocumentParser,
                            ApplicationEventPublisher publisher) {
        this.uploadMessageService = uploadMessageService;
        this.uploadDocumentParser = uploadDocumentParser;
        this.publisher = publisher;

        //TODO: save as properties?
        this.dataTypesMapper = new LinkedHashMap<>() {{
                put("order", List.of(DataType.TN_ORDERS));
                put("tarifsec", List.of(DataType.TN_TARIFF_SECTIONS));
                put("service", List.of(DataType.TN_SERVICE));
                put("servpay", List.of(DataType.TN_SERVICE_PAYMENTS));
                put("paydoc", List.of(DataType.TN_PAYMENT_DOCUMENT));
                put("dp_pay", List.of(DataType.TN_DP_PAY));
                put("mpdoc", List.of(DataType.TN_MPDOC));
                put("dop_mp", List.of(DataType.TN_DOP_MP));
                put("remov_zp", List.of(DataType.TN_REMOV_ZP));
                put("remov", List.of(DataType.TN_REMOV));
                put("tariffcatalog", List.of(DataType.TN_TARIFF_CATALOG));
                put("vip_tel_lukoil", List.of(DataType.TN_ROUTE_TELEGRAM_RECONCILIATION));
                put("npgloutakt_lukoil",
                        List.of(DataType.TN_ROUTE_TELEGRAM_RECEIPTS, DataType.TN_ROUTE_TELEGRAM_RECONCILIATION));
                put("npgloutakt_aktrn",
                        List.of(DataType.TN_ROUTE_TELEGRAM_RECEIPTS, DataType.TN_ROUTE_TELEGRAM_RECONCILIATION));
            }};
    }

    @Transactional
    public void process(UploadMessageDto message) {
        message.setStatus(UploadMessageDto.Status.SUCCESS);
        uploadMessageService.saveOrUpdate(message);

        if (message.getAttachments() != null) {
            message.getAttachments()
                    .stream()
                    .flatMap(a -> convert(a, message).stream())
                    .filter(a -> a.getDataType() != null)
                    .sorted(Comparator.comparing(AttachmentContent::getDataType))
                    .forEach(this::uploadAttachment);
        }
    }

    @Transactional
    public void processFailure(UploadMessageDto message) {
        message.setStatus(UploadMessageDto.Status.FAILURE);
        uploadMessageService.saveOrUpdate(message);
    }

    private void uploadAttachment(AttachmentContent attachmentContent) {
        UploadResult<Collection<UploadDocumentContentDto>> uploadResult = uploadDocumentParser.parseData(
                attachmentContent.getUploadDocumentEvent(),
                attachmentContent.getContent(),
                attachmentContent.isSaveFile(),
                UploadDocumentImportProcessingConfig.importReport(false));
        log.info("Attachment import result: {}", uploadResult.getMessages());
    }

    private AttachmentContent buildAttachmentContent(AttachmentDto attachment,
                                                     DataType dataType,
                                                     UploadMessageDto message) {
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
                .uploadUserCompanyCode(message.getSenderCompanyCode())
                .uploadTimestamp(message.getUploadTimestamp())
                .uploadDocumentHeaderId(attachment.getUploadDocumentHeaderId())
                .source(UploadDocumentEventSource.OUTSIDE_LOAD)
                .sourceHost(message.getHost())
                .sourceDocumentId(message.getMessageId())
                .occurrenceTimestamp(occurrenceTimestamp)
                .build();

        return new AttachmentContent(event, attachment.getContent(), false);
    }

    private Collection<DataType> resolveDataTypes(String fileName) {
        return dataTypesMapper.entrySet()
                .stream()
                .filter(e -> StringUtils.hasText(fileName) && fileName.toLowerCase().contains(e.getKey()))
                .map(Map.Entry::getValue)
                .findFirst()
                .orElse(List.of());
    }

    private Collection<AttachmentContent> convert(AttachmentDto attachment, UploadMessageDto message) {
        saveUploadedFile(attachment, message);
        try {
            Optional<FileType> fileType = Optional.ofNullable(getFilenameExtension(attachment.getFileName()))
                    .flatMap(FileType::get);
            boolean archived = fileType.filter(t -> t == FileType.RAR)
                    .isPresent();

            if (fileType.isEmpty()) {
                return Collections.emptyList();
            }

            if (archived) {
                return split(attachment, message);
            }

            Collection<DataType> dataTypes = resolveDataTypes(attachment.getFileName());
            if (CollectionUtils.isEmpty(dataTypes)) {
                return Collections.emptyList();
            }

            return dataTypes.stream()
                    .map(dataType -> buildAttachmentContent(attachment, dataType, message))
                    .collect(Collectors.toList());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private Collection<AttachmentContent> split(AttachmentDto attachment, UploadMessageDto message) throws IOException {
        List<AttachmentContent> result = new ArrayList<>();

        ByteArrayStream byteArrayStream = new ByteArrayStream(attachment.getContent(), true);
        IInArchive archive = SevenZip.openInArchive(null, byteArrayStream);

        try (byteArrayStream; archive) {
            for (ISimpleInArchiveItem item : archive.getSimpleInterface().getArchiveItems()) {
                if (!item.isFolder()) {
                    String fileName = item.getPath();
                    Collection<DataType> dataTypes = resolveDataTypes(fileName);

                    if (CollectionUtils.isEmpty(dataTypes)) {
                        continue;
                    }

                    LocalDateTime occurrenceTimestamp = Optional.ofNullable(message.getSentDate())
                            .orElse(message.getUploadTimestamp());

                    try (ByteArrayStream itemContent = new ByteArrayStream(item.getSize().intValue())) {
                        ExtractOperationResult extractContent = item.extractSlow(itemContent);
                        if (extractContent == ExtractOperationResult.OK) {
                            for (DataType dataType : dataTypes) {
                                UploadDocumentEventDto event = UploadDocumentEventDto.builder()
                                        .id(UUID.randomUUID())
                                        .fileName(fileName)
                                        .size(item.getSize())
                                        .dataType(dataType)
                                        .uploadUsername(message.getFrom())
                                        .uploadUserCompanyCode(message.getSenderCompanyCode())
                                        .uploadTimestamp(message.getUploadTimestamp())
                                        .uploadDocumentHeaderId(UUID.randomUUID())
                                        .source(UploadDocumentEventSource.OUTSIDE_LOAD)
                                        .sourceHost(message.getHost())
                                        .sourceDocumentId(message.getMessageId())
                                        .occurrenceTimestamp(occurrenceTimestamp)
                                        .build();

                                result.add(new AttachmentContent(event, itemContent.getBytes(), true));
                            }
                        }
                    }
                }
            }
        }

        return result;
    }

    //TODO: refactor
    private void saveUploadedFile(AttachmentDto attachment, UploadMessageDto message) {
        UploadDocumentHeaderDto uploadDocumentHeaderDto = UploadDocumentHeaderDto.builder()
                .id(attachment.getUploadDocumentHeaderId())
                .fileName(attachment.getFileName())
                .contentType(attachment.getContentType())
                .state(UploadDocumentState.CREATED)
                .username(message.getFrom())
                .build();
        UploadDocumentDto uploadDocumentDto = UploadDocumentDto.builder()
                .header(uploadDocumentHeaderDto)
                .content(attachment.getContent())
                .build();

        publisher.publishEvent(new SaveUploadedFileEvent(uploadDocumentDto));
    }

    @Value
    private static class AttachmentContent {
        UploadDocumentEventDto uploadDocumentEvent;
        byte[] content;
        boolean saveFile;

        DataType getDataType() {
            return uploadDocumentEvent.getDataType();
        }
    }
}
