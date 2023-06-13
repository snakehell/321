package com.icicall.lukoil.superproject.web.converters;

import com.icicall.ideal.portal.spring.core.account.converters.WorkplaceFilterConverter;
import com.icicall.lukoil.superproject.application.counterparties.CounterpartyService;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.util.UUID;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CounterpartyFilterConverter implements WorkplaceFilterConverter<CounterpartyDto> {

    CounterpartyService service;

    @Override
    public String convertToRaw(CounterpartyDto counterparty) {
        return counterparty != null
                ? counterparty.getId().toString()
                : null;
    }

    @Override
    public CounterpartyDto convertToValue(String id) {
        return service.get(UUID.fromString(id));
    }
}
