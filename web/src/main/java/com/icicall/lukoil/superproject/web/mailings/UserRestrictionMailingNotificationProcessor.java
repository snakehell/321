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
import com.icicall.lukoil.superproject.web.converters.filterconverters.CounterpartiesFilterConverter;
import lombok.val;

import java.util.Collection;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.MailingSettingsConstants.COUNTERPARTIES_SETTINGS;

public class UserRestrictionMailingNotificationProcessor extends DefaultMailingNotificationProcessor {
    UserRestrictionService userRestrictionService;
    CounterpartiesFilterConverter counterpartiesConverter;

    public UserRestrictionMailingNotificationProcessor(MailingService mailingService,
                                                       TemplatingEngine templatingEngine,
                                                       MailingNotificationProperties mailingProperties,
                                                       MailingConfigPropertyHolder mailingConfigPropertyHolder,
                                                       MailingNotificationPublisher mailingNotificationPublisher,
                                                       UserRestrictionService userRestrictionService,
                                                       CounterpartiesFilterConverter counterpartiesConverter) {
        super(mailingService,
                templatingEngine,
                mailingProperties,
                mailingConfigPropertyHolder,
                mailingNotificationPublisher);

        this.userRestrictionService = userRestrictionService;
        this.counterpartiesConverter = counterpartiesConverter;
    }

    @Override
    protected Collection<String> getEmails(MailingNotificationEvent event, MailingDto mailing) {
        val actsParams = (Set<UserRestrictionsDocumentParams>) event.getFtlParameters().get("documentParams");
        val producerId = (UUID) event.getFtlParameters().get("producerId");

        val subscribers = mailing.getMailingSubscribers();
        val subscribersUsernames = subscribers.stream()
                .filter(MailingSubscriberDto::isEnabled)
                .filter(subscriber -> producerId == null || isProducerAvailable(producerId, subscriber))
                .map(MailingSubscriberDto::getUsername)
                .collect(Collectors.toList());

        val availableUsers = userRestrictionService.checkAvailableUsernames(actsParams, subscribersUsernames);

        return subscribers.stream()
                .filter(s -> availableUsers.contains(s.getUsername()))
                .map(MailingSubscriberDto::getEmail)
                .collect(Collectors.toList());
    }

    private boolean isProducerAvailable(UUID producerId, MailingSubscriberDto subscriber) {
        Map<String, String> settings = subscriber.getSettingValues();
        val counterpartiesSettings = Optional.ofNullable(settings.get(COUNTERPARTIES_SETTINGS))
                .map(v -> counterpartiesConverter.convertToValue(v));

        if (counterpartiesSettings.isEmpty()) {
            return true;
        }

        return counterpartiesSettings.get()
                .stream()
                .anyMatch(p -> Objects.equals(p.getId(), producerId));
    }
}
