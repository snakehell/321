package com.icicall.lukoil.superproject.mail.uploader.emailconnector;

import com.icicall.lukoil.superproject.application.uploads.mail.UploadMessageService;
import com.icicall.lukoil.superproject.common.uploads.mail.AttachmentDto;
import com.icicall.lukoil.superproject.common.uploads.mail.UploadMessageDto;
import com.icicall.lukoil.superproject.mail.uploader.MessageProcessor;
import com.icicall.lukoil.superproject.mail.uploader.config.EmailConnectorConfigurationProperties;
import com.icicall.lukoil.superproject.mail.uploader.utils.DateTimeUtils;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.mail.BodyPart;
import javax.mail.MessagingException;
import javax.mail.Multipart;
import javax.mail.Part;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import javax.mail.internet.MimeUtility;
import java.io.IOException;
import java.io.InputStream;
import java.io.UnsupportedEncodingException;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Slf4j
@EnableConfigurationProperties(value = EmailConnectorConfigurationProperties.class)
@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class MailUploaderImpl implements MailUploader {

    UploadMessageService uploadMessageService;
    MessageProcessor messageProcessor;
    String host;
    String senderCompanyCode;

    public MailUploaderImpl(UploadMessageService uploadMessageService,
                            MessageProcessor messageProcessor,
                            EmailConnectorConfigurationProperties properties,
                            @Value("${icicall.super.mail.integration.sender.company.code}")
                            String senderCompanyCode) {
        this.uploadMessageService = uploadMessageService;
        this.messageProcessor = messageProcessor;
        this.host = properties.getUri();
        this.senderCompanyCode = com.icicall.lukoil.superproject.common.web.utils.StringUtils.strip(senderCompanyCode);
    }

    @Async("messageAttachmentUploadExecutor")
    @Override
    public void upload(MimeMessage message) {
        UploadMessageDto.UploadMessageDtoBuilder uploadMessageBuilder = UploadMessageDto.builder();
        try {
            log.info(String.format(
                    "Headers: [%s]; Content-Type [%s]\nSubject [%s]; Sent [%s]; From [%s]\nMessageID [%s]",
                    message.getAllHeaders(),
                    message.getContentType(),
                    message.getSubject(),
                    message.getSentDate(),
                    Arrays.toString(message.getFrom()),
                    message.getMessageID()));

            boolean isProcessed = uploadMessageService.isAlreadyProcessed(message.getMessageID());
            if (isProcessed) {
                log.info("Already processed message with ID {}", message.getMessageID());
                return;
            }

            val contentType = message.getContentType();

            uploadMessageBuilder
                    .messageId(message.getMessageID())
                    .from(buildFrom(message))
                    .host(host)
                    .sentDate(DateTimeUtils.convertToLocalDateTime(message.getSentDate()))
                    .receivedDate(DateTimeUtils.convertToLocalDateTime(message.getReceivedDate()))
                    .uploadTimestamp(LocalDateTime.now())
                    .subject(message.getSubject())
                    .contentType(contentType)
                    .size(message.getSize())
                    .senderCompanyCode(senderCompanyCode);

            if (contentType.contains("multipart")) {
                handleMultipart((Multipart) message.getContent(), uploadMessageBuilder);
            }

            messageProcessor.process(uploadMessageBuilder.build());
        } catch (IOException | MessagingException e) {
            e.printStackTrace();
            messageProcessor.processFailure(uploadMessageBuilder.build());
        }
    }

    private String buildFrom(MimeMessage message) throws MessagingException {
        String from = Optional.ofNullable(message.getFrom())
                .stream()
                .flatMap(Stream::of)
                .map(a -> (InternetAddress) a)
                .map(InternetAddress::getAddress)
                .collect(Collectors.joining(","));

        if (!StringUtils.hasText(from)) {
            return "tn_mail_uploader";
        }
        return from;
    }

    private void handleMultipart(Multipart msgContent, UploadMessageDto.UploadMessageDtoBuilder uploadMessageBuilder)
            throws IOException, MessagingException {
        val count = msgContent.getCount();
        for (int i = 0; i < count; i++) {
            processAttachments(msgContent.getBodyPart(i), uploadMessageBuilder);
        }
    }

    private void processAttachments(BodyPart part, UploadMessageDto.UploadMessageDtoBuilder uploadMessageBuilder)
            throws IOException, javax.mail.MessagingException {
        val content = part.getContent();

        if (content instanceof InputStream || content instanceof String) {
            if (Part.ATTACHMENT.equalsIgnoreCase(part.getDisposition()) || part.getFileName() != null) {
                log.debug("Found attachment: {}", part.getFileName());
                String fileName;
                try {
                    fileName = MimeUtility.decodeText(part.getFileName());
                } catch (UnsupportedEncodingException e) {
                    fileName = part.getFileName();
                }

                uploadMessageBuilder.attachment(AttachmentDto.builder()
                                .fileName(fileName)
                                .contentType(part.getContentType())
                                .size(part.getSize())
                                .content(part.getInputStream().readAllBytes())
                                .uploadDocumentHeaderId(UUID.randomUUID())
                                .build());
            }
        }
        if (content instanceof Multipart) {
            Multipart multipart = (Multipart) content;
            for (int i = 0; i < multipart.getCount(); i++) {
                val bodyPart = multipart.getBodyPart(i);
                processAttachments(bodyPart, uploadMessageBuilder);
            }
        }
    }
}
