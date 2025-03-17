package com.icicall.lukoil.superproject.web.mailings;

import com.icicall.ideal.portal.spring.core.mailings.converters.SubscriberSetting;
import com.icicall.ideal.portal.spring.web.administration.mailings.MailingSubscriberWrapper;
import com.icicall.lukoil.superproject.application.counterparties.CounterpartyService;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartySearchCriteria;
import com.icicall.lukoil.superproject.common.web.counterparties.Role;
import com.icicall.lukoil.superproject.web.converters.filterconverters.CounterpartiesFilterConverter;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.annotation.PostConstruct;
import javax.faces.view.ViewScoped;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

import static com.icicall.lukoil.superproject.common.MailingSettingsConstants.COUNTERPARTIES_SETTINGS;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SubscriberEditorCardWithProducer {
    final MailingSubscriberWrapper subscriber;
    final CounterpartiesFilterConverter counterpartiesConverter;
    final CounterpartyService counterpartyService;
    @Getter
    List<CounterpartyDto> availableProducers;
    SubscriberSetting<Collection<CounterpartyDto>> producersSetting;

    @PostConstruct
    public void init() {
        CounterpartySearchCriteria searchCriteria = CounterpartySearchCriteria.builder()
                .role(Role.NPZ)
                .build();
        availableProducers = counterpartyService.getAll(searchCriteria);
        producersSetting = new SubscriberSetting<>(COUNTERPARTIES_SETTINGS, counterpartiesConverter);
    }

    public Collection<CounterpartyDto> getProducers() {
        return subscriber.getSettingValue(producersSetting)
                .orElseGet(ArrayList::new);
    }

    public void setProducers(Collection<CounterpartyDto> producers) {
        if (CollectionUtils.isEmpty(producers)) {
            subscriber.setSettingValue(producersSetting, Collections.EMPTY_LIST);
            return;
        }

        subscriber.setSettingValue(producersSetting, producers);
    }
}
