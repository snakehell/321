package com.icicall.lukoil.superproject.web.mailings;

import com.icicall.ideal.portal.spring.core.mail.TemplatingEngine;
import com.icicall.ideal.portal.spring.core.mailingnotifications.events.MailingNotificationEvent;
import com.icicall.ideal.portal.spring.core.mailingnotifications.processors.DefaultMailingNotificationProcessor;
import com.icicall.ideal.portal.spring.core.mailingnotifications.publishers.MailingNotificationPublisher;
import com.icicall.ideal.portal.spring.core.mailings.MailingConfigPropertyHolder;
import com.icicall.ideal.portal.spring.core.mailings.MailingDto;
import com.icicall.ideal.portal.spring.core.mailings.MailingNotificationProperties;
import com.icicall.ideal.portal.spring.core.mailings.MailingService;
import com.icicall.ideal.portal.spring.core.mailings.MailingSubscriberDto;
import com.icicall.ideal.portal.spring.core.user.UserRepresentationService;
import com.icicall.ideal.portal.spring.core.user.UserRepresentationUtils;

import java.util.Collection;
import java.util.stream.Collectors;

/**
 * Кастомный процессор для рассылки по Производителям.
 */
public class ProducerMailingNotificationProcessor extends DefaultMailingNotificationProcessor {
    UserRepresentationService userRepresentationService;

    public ProducerMailingNotificationProcessor(MailingService mailingService,
                                                TemplatingEngine templatingEngine,
                                                MailingNotificationProperties mailingProperties,
                                                MailingConfigPropertyHolder mailingConfigPropertyHolder,
                                                MailingNotificationPublisher mailingNotificationPublisher,
                                                UserRepresentationService userRepresentationService) {
        super(mailingService,
                templatingEngine,
                mailingProperties,
                mailingConfigPropertyHolder,
                mailingNotificationPublisher);

        this.userRepresentationService = userRepresentationService;
    }

    //TODO: refactor
    @Override
    protected Collection<String> getEmails(MailingNotificationEvent event, MailingDto mailing) {
        String producerCode = (String) event.getFtlParameters().get("producerCode");

        return mailing.getMailingSubscribers()
                .stream()
                .filter(MailingSubscriberDto::isEnabled)
                .filter(subscriber -> userRepresentationService.findByUsername(subscriber.getUsername())
                        .map(UserRepresentationUtils::getCompanyId)
                        .filter(s -> s.equalsIgnoreCase(producerCode))
                        .isPresent())
                .map(MailingSubscriberDto::getEmail)
                .collect(Collectors.toList());
    }
}
