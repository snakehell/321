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
import com.icicall.lukoil.superproject.application.administration.userrestrictions.UserRestrictionService;
import com.icicall.lukoil.superproject.application.userrestrictions.UserRestrictionsDocumentParams;
import lombok.val;

import java.util.Collection;
import java.util.Set;
import java.util.stream.Collectors;

public class UserRestrictionMailingNotificationProcessor extends DefaultMailingNotificationProcessor {
    UserRestrictionService userRestrictionService;

    public UserRestrictionMailingNotificationProcessor(MailingService mailingService,
                                                       TemplatingEngine templatingEngine,
                                                       MailingNotificationProperties mailingProperties,
                                                       MailingConfigPropertyHolder mailingConfigPropertyHolder,
                                                       MailingNotificationPublisher mailingNotificationPublisher,
                                                       UserRestrictionService userRestrictionService) {
        super(mailingService,
                templatingEngine,
                mailingProperties,
                mailingConfigPropertyHolder,
                mailingNotificationPublisher);

        this.userRestrictionService = userRestrictionService;
    }

    @Override
    protected Collection<String> getEmails(MailingNotificationEvent event, MailingDto mailing) {
        val actsParams = (Set<UserRestrictionsDocumentParams>) event.getFtlParameters().get("documentParams");

        val subscribers = mailing.getMailingSubscribers();
        val subscribersUsernames = subscribers.stream()
                .filter(MailingSubscriberDto::isEnabled)
                .map(MailingSubscriberDto::getUsername)
                .collect(Collectors.toList());

        val availableUsers = userRestrictionService.checkAvailableUsernames(actsParams, subscribersUsernames);

        return subscribers.stream()
                .filter(s -> availableUsers.contains(s.getUsername()))
                .map(MailingSubscriberDto::getEmail)
                .collect(Collectors.toList());
    }
}
