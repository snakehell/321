package com.icicall.lukoil.superproject.mail.uploader.dbconnector;

import com.icicall.lukoil.superproject.application.uploads.MailUploaderExecutionStatusService;
import com.icicall.lukoil.superproject.common.uploads.MailUploaderExecutionStatusDto;
import com.icicall.lukoil.superproject.common.uploads.mail.UploadMessageDto;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Slf4j
@Transactional
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class MailUploaderScheduler {
    MailUploadService mailUploadService;
    MailsService mailsService;
    MailUploaderExecutionStatusService executionStatusService;
    String searchMessageSubjects;

    //TODO: try to implement as integration flow with poller
    @Scheduled(fixedDelayString = "${icicall.super.db.connector.poller.delay}",
            cron = "${icicall.super.db.connector.poller.cron}")
    public void upload() {
        upload(LocalDateTime.now(), searchMessageSubjects);
    }

    private void upload(LocalDateTime onDataTime, String searchMessageSubjects) {
        log.debug("Upload from mails db start on {}", onDataTime);

        Optional<MailUploaderExecutionStatusDto> executionStatus = executionStatusService.findExecutionStatus();
        if (executionStatus.isEmpty()) {
            log.warn("Mail uploader execution status not found");
            return;
        }

        MailUploaderExecutionStatusDto currentExecutionStatus = executionStatus.get();

        if (currentExecutionStatus.getLastExecutionTimestamp().isAfter(onDataTime)) {
            log.warn("Mail uploader last execution timestamp is after start date");
            return;
        }

        List<UploadMessageDto> messages = mailsService.getEmails(currentExecutionStatus.getLastExecutionTimestamp(),
                onDataTime,
                currentExecutionStatus.getAdditionalMessagesToUpload(),
                searchMessageSubjects);

        if (CollectionUtils.isEmpty(messages)) {
            log.info("No message attachments to upload");
            return;
        }

        log.info("Found {} message attachments in mails db on {}", messages.size(), onDataTime);

        messages.forEach(mailUploadService::upload);
        executionStatusService.updateExecutionStatus(onDataTime);
    }
}
