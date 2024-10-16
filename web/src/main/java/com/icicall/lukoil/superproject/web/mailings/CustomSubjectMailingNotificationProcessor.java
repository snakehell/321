package com.icicall.lukoil.superproject.web.mailings;

import com.icicall.ideal.portal.spring.core.mail.TemplatingEngine;
import com.icicall.ideal.portal.spring.core.mailingnotifications.events.MailingNotificationEvent;
import com.icicall.ideal.portal.spring.core.mailingnotifications.processors.DefaultMailingNotificationProcessor;
import com.icicall.ideal.portal.spring.core.mailingnotifications.publishers.MailingNotificationPublisher;
import com.icicall.ideal.portal.spring.core.mailings.MailingConfigPropertyHolder;
import com.icicall.ideal.portal.spring.core.mailings.MailingNotificationProperties;
import com.icicall.ideal.portal.spring.core.mailings.MailingService;

import java.util.Locale;

/**
 * Кастомный процессор для рассылки по Производителям.
 */
public class CustomSubjectMailingNotificationProcessor extends DefaultMailingNotificationProcessor {
    public CustomSubjectMailingNotificationProcessor(MailingService mailingService,
                                                     TemplatingEngine templatingEngine,
                                                     MailingNotificationProperties mailingProperties,
                                                     MailingConfigPropertyHolder mailingConfigPropertyHolder,
                                                     MailingNotificationPublisher mailingNotificationPublisher) {
        super(mailingService,
                templatingEngine,
                mailingProperties,
                mailingConfigPropertyHolder,
                mailingNotificationPublisher);
    }

    @Override
    protected String buildSubject(MailingNotificationEvent event, Locale locale) {
        String subject = super.buildSubject(event, locale);

        if (event instanceof CustomSubjectMailingNotificationEvent) {
            return ((CustomSubjectMailingNotificationEvent) event).customizeSubject(subject);
        }

        return subject;
    }
}
