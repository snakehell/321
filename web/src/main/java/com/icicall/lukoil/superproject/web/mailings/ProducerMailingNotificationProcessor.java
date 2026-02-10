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
import com.icicall.lukoil.superproject.application.administration.userrestrictions.UserRestrictionService;
import com.icicall.lukoil.superproject.application.userrestrictions.UserRestrictionsDocumentParams;
import lombok.val;

import java.util.Collection;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Кастомный процессор для рассылки по Производителям.
 */
@Deprecated
public class ProducerMailingNotificationProcessor extends DefaultMailingNotificationProcessor {
    UserRepresentationService userRepresentationService;
    UserRestrictionService userRestrictionService;

    public ProducerMailingNotificationProcessor(MailingService mailingService,
                                                TemplatingEngine templatingEngine,
                                                MailingNotificationProperties mailingProperties,
                                                MailingConfigPropertyHolder mailingConfigPropertyHolder,
                                                MailingNotificationPublisher mailingNotificationPublisher,
                                                UserRepresentationService userRepresentationService,
                                                UserRestrictionService userRestrictionService) {
        super(mailingService,
                templatingEngine,
                mailingProperties,
                mailingConfigPropertyHolder,
                mailingNotificationPublisher);

        this.userRepresentationService = userRepresentationService;
        this.userRestrictionService = userRestrictionService;
    }

    //TODO: refactor
    @Override
    protected Collection<String> getEmails(MailingNotificationEvent event, MailingDto mailing) {
        val producerCode = (String) event.getFtlParameters().get("producerCode");
        val documentParams = (Set<UserRestrictionsDocumentParams>) event.getFtlParameters().get("documentParams");

        Map<String, String> subscribers = mailing.getMailingSubscribers()
                .stream()
                .filter(MailingSubscriberDto::isEnabled)
                .filter(subscriber -> userRepresentationService.findByUsername(subscriber.getUsername())
                        .filter(u -> Boolean.TRUE.equals(u.isEnabled()))
                        .map(UserRepresentationUtils::getCompanyId)
                        .filter(s -> s.equalsIgnoreCase(producerCode))
                        .isPresent())
                .collect(Collectors.toMap(MailingSubscriberDto::getUsername, MailingSubscriberDto::getEmail));

        return userRestrictionService.checkAvailableUsernames(documentParams, subscribers.keySet())
                .stream()
                .map(subscribers::get)
                .toList();
    }
}
