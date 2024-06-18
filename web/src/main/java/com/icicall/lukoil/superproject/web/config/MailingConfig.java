package com.icicall.lukoil.superproject.web.config;

import com.icicall.ideal.portal.spring.core.mail.TemplatingEngine;
import com.icicall.ideal.portal.spring.core.mailingnotifications.processors.DefaultMailingNotificationProcessor;
import com.icicall.ideal.portal.spring.core.mailingnotifications.processors.MailingNotificationProcessor;
import com.icicall.ideal.portal.spring.core.mailingnotifications.publishers.MailingNotificationPublisher;
import com.icicall.ideal.portal.spring.core.mailings.MailingConfigProperty;
import com.icicall.ideal.portal.spring.core.mailings.MailingConfigPropertyHolder;
import com.icicall.ideal.portal.spring.core.mailings.MailingNotificationProperties;
import com.icicall.ideal.portal.spring.core.mailings.MailingService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import static com.icicall.lukoil.superproject.common.NotifyTypeConstants.TANKER_UPDATED;
import static com.icicall.lukoil.superproject.common.NotifyTypeConstants.TANKER_UPDATED_SUBJECT;
import static com.icicall.lukoil.superproject.common.NotifyTypeConstants.TRANSSHIPMENT_ACTS_FILE_UPLOAD;
import static com.icicall.lukoil.superproject.common.NotifyTypeConstants.TRANSSHIPMENT_ACTS_FILE_UPLOAD_SUBJECT;
import static com.icicall.lukoil.superproject.common.NotifyTypeConstants.TRANSSHIPMENT_ACT_DEVIATION;
import static com.icicall.lukoil.superproject.common.NotifyTypeConstants.TRANSSHIPMENT_ACT_DEVIATION_SUBJECT;

/**
 * Конфигурация рассылки.
 */
@Configuration
@RequiredArgsConstructor
public class MailingConfig {
    @Bean
    MailingConfigProperty tankerUpdatedEvent() {
        return MailingConfigProperty.builder()
                .notifyType(TANKER_UPDATED)
                .subject(TANKER_UPDATED_SUBJECT)
                .ftlTemplatePath("/META-INF/resources/templates/ftl/tankerUpdated.ftl")
                .build();
    }

    @Bean
    MailingConfigProperty transshipmentActDeviationEvent() {
        return MailingConfigProperty.builder()
                .notifyType(TRANSSHIPMENT_ACT_DEVIATION)
                .subject(TRANSSHIPMENT_ACT_DEVIATION_SUBJECT)
                .ftlTemplatePath("/META-INF/resources/templates/ftl/transshipmentActDeviation.ftl")
                .build();
    }

    @Bean
    MailingConfigProperty transshipmentActsFileUploadEvent() {
        return MailingConfigProperty.builder()
                .notifyType(TRANSSHIPMENT_ACTS_FILE_UPLOAD)
                .subject(TRANSSHIPMENT_ACTS_FILE_UPLOAD_SUBJECT)
                .ftlTemplatePath("/META-INF/resources/templates/ftl/transshipmentActsFileUpload.ftl")
                .build();
    }

    @Bean
    public MailingNotificationProcessor defaultMailingNotificationProcessor(
            MailingService mailingService,
            TemplatingEngine templatingEngine,
            MailingNotificationProperties mailingNotificationProperties,
            MailingConfigPropertyHolder mailingConfigPropertyHolder,
            MailingNotificationPublisher mailingNotificationPublisher) {
        return new DefaultMailingNotificationProcessor(
                mailingService,
                templatingEngine,
                mailingNotificationProperties,
                mailingConfigPropertyHolder,
                mailingNotificationPublisher
        );
    }
}
