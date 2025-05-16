package com.icicall.lukoil.superproject.mail.uploader.dbconnector;

import com.icicall.lukoil.superproject.common.uploads.mail.UploadMessageDto;
import com.icicall.lukoil.superproject.mail.uploader.MessageProcessor;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class MailUploadService {
    MailsService mailsService;
    MessageProcessor messageProcessor;

    @Async("messageAttachmentUploadExecutor")
    public void upload(UploadMessageDto uploadMessage) {
        uploadMessage.getAttachments()
                .forEach(a -> {
                    a.setContent(mailsService.getContent(a.getId()));
                    a.setUploadDocumentHeaderId(UUID.randomUUID());
                });

        try {
            messageProcessor.process(uploadMessage);
        } catch (Exception e) {
            e.printStackTrace();
            messageProcessor.processFailure(uploadMessage);
        }
    }
}
