package com.icicall.lukoil.superproject.web.converters;

import com.icicall.ideal.portal.spring.core.account.converters.WorkplaceFilterConverter;
import com.icicall.lukoil.superproject.application.counterparties.CounterpartyService;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartySearchCriteria;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CounterpartiesFilterConverter implements WorkplaceFilterConverter<Collection<CounterpartyDto>> {

    static final String DELIMITER = ",";

    CounterpartyService service;

    @Override
    public String convertToRaw(Collection<CounterpartyDto> values) {
        if (values == null || values.isEmpty()) {
            return null;
        }
        return values.stream()
                .map(CounterpartyDto::getId)
                .map(UUID::toString)
                .collect(Collectors.joining(DELIMITER));
    }

    @Override
    public Collection<CounterpartyDto> convertToValue(String raw) {
        if (StringUtils.isEmpty(raw)) {
            return null;
        }

        List<UUID> ids = Arrays.stream(raw.split(DELIMITER))
                .map(UUID::fromString)
                .collect(Collectors.toList());

        return service.getAll(CounterpartySearchCriteria.builder()
                .ids(ids)
                .build());
    }
}
