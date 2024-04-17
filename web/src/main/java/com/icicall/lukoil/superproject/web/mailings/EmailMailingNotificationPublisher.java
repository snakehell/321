package com.icicall.lukoil.superproject.web.mailings;

import com.icicall.ideal.jobs.api.JobFactory;
import com.icicall.ideal.jobs.api.MailJobContent;
import com.icicall.ideal.portal.spring.core.mailingnotifications.publishers.MailingNotificationPublisher;
import com.icicall.ideal.portal.spring.core.mailingnotifications.publishers.MailingNotificationPublisherParameter;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class EmailMailingNotificationPublisher implements MailingNotificationPublisher {
    final JobFactory jobFactory;

    @Value("${ideal.portal.mail.from}")
    String from;

    @Override
    public void publish(@NonNull MailingNotificationPublisherParameter parameter) {
        MailJobContent content = buildContent(parameter);
        log.debug("Created mail job content {}", content);

        jobFactory.createJob(MailJobContent.JOB_TYPE, content);
    }

    private MailJobContent buildContent(MailingNotificationPublisherParameter publisherParameter) {
        MailJobContent content = new MailJobContent();

        content.setFrom(from);
        content.setSubject(publisherParameter.getSubject());
        content.setText(publisherParameter.getText());
        content.setTextHtml(publisherParameter.isTextHtml());

        processRecipients(publisherParameter, content);
        processAttachments(publisherParameter, content);

        return content;
    }

    private void processRecipients(MailingNotificationPublisherParameter publisherParameter,
                                   MailJobContent content) {
        Collection<String> addresses = publisherParameter.getAddresses();

        var recipients = publisherParameter.isHiddenRecipients()
                ? content.getBcc()
                : content.getCc();

        recipients.addAll(addresses);
    }

    private void processAttachments(MailingNotificationPublisherParameter publisherParameter,
                                    MailJobContent content) {
        Map<String, byte[]> attachments = publisherParameter.getAttachments();

        if (attachments == null) {
            return;
        }

        attachments.entrySet()
                .stream()
                .map(this::convertAttachment)
                .forEach(content::addAttachment);
    }

    private MailJobContent.Attachment convertAttachment(Map.Entry<String, byte[]> attachmentEntry) {
        MailJobContent.Attachment attachment = new MailJobContent.Attachment();

        attachment.setFileName(attachmentEntry.getKey());
        attachment.setContent(attachmentEntry.getValue());

        return attachment;
    }
}
