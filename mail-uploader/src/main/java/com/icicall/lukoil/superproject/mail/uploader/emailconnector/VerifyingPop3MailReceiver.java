package com.icicall.lukoil.superproject.mail.uploader.emailconnector;

import com.icicall.lukoil.superproject.application.uploads.mail.UploadMessageService;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.integration.mail.Pop3MailReceiver;

import javax.mail.Folder;
import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.internet.MimeMessage;
import java.util.Arrays;

@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class VerifyingPop3MailReceiver extends Pop3MailReceiver {

    UploadMessageService uploadMessageService;

    public VerifyingPop3MailReceiver(String url, UploadMessageService uploadMessageService) {
        super(url);
        this.uploadMessageService = uploadMessageService;
    }

    @Override
    protected Message[] searchForNewMessages() throws MessagingException {
        Folder folderToUse = getFolder();
        int messageCount = folderToUse.getMessageCount();
        if (messageCount == 0) {
            return new Message[0];
        }

        return Arrays.stream(folderToUse.getMessages())
                .filter(message -> {
                    try {
                        MimeMessage mimeMessage = (MimeMessage) message;
                        boolean isProcessed = uploadMessageService.isAlreadyProcessed(mimeMessage.getMessageID());
                        if (isProcessed) {
                            log.debug("Already processed message with ID {}", mimeMessage.getMessageID());
                            return false;
                        }
                    } catch (MessagingException e) {
                        log.error("Exception while retrieval message ID: ", e);
                        return false;
                    }
                    return true;
                })
                .toArray(Message[]::new);
    }
}
