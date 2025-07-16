package com.icicall.lukoil.superproject.web.converters.filterconverters;

import com.icicall.ideal.portal.spring.core.account.converters.WorkplaceFilterConverter;
import com.icicall.lukoil.superproject.application.tankers.TankerService;
import com.icicall.lukoil.superproject.common.tankers.TankerDto;
import com.icicall.lukoil.superproject.common.tankers.TankerSearchCriteria;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.web.utils.Constants.FILTER_DELIMITER;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TankersFilterConverter implements WorkplaceFilterConverter<Collection<TankerDto>> {

    TankerService service;

    @Override
    public String convertToRaw(Collection<TankerDto> tankers) {
        if (CollectionUtils.isEmpty(tankers)) {
            return null;
        }

        return tankers.stream()
                .map(tanker -> tanker.getId().toString())
                .collect(Collectors.joining(FILTER_DELIMITER));
    }

    @Override
    public Collection<TankerDto> convertToValue(String raw) {
        if (!StringUtils.hasText(raw)) {
            return Collections.emptyList();
        }

        Collection<Integer> ids = Arrays.stream(raw.split(FILTER_DELIMITER))
                .map(Integer::parseInt)
                .toList();

        TankerSearchCriteria searchCriteria = TankerSearchCriteria.builder()
                .ids(ids)
                .build();

        return service.getAll(searchCriteria);
    }
}
