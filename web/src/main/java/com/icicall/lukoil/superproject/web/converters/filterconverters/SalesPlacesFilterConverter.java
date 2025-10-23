package com.icicall.lukoil.superproject.web.converters.filterconverters;

import com.icicall.ideal.portal.spring.core.account.converters.WorkplaceFilterConverter;
import com.icicall.lukoil.superproject.application.salesplaces.SalesPlaceService;
import com.icicall.lukoil.superproject.common.web.salesplaces.SalesPlaceDto;
import com.icicall.lukoil.superproject.common.web.salesplaces.SalesPlaceSearchCriteria;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.web.utils.Constants.FILTER_DELIMITER;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SalesPlacesFilterConverter implements WorkplaceFilterConverter<Collection<SalesPlaceDto>> {

    SalesPlaceService service;

    @Override
    public String convertToRaw(Collection<SalesPlaceDto> salesPlaces) {
        if (CollectionUtils.isEmpty(salesPlaces)) {
            return null;
        }

        return salesPlaces.stream()
                .map(salesPlace -> salesPlace.getId().toString())
                .collect(Collectors.joining(FILTER_DELIMITER));
    }

    @Override
    public Collection<SalesPlaceDto> convertToValue(String raw) {
        if (!StringUtils.hasText(raw)) {
            return Collections.emptyList();
        }

        Collection<UUID> ids = Arrays.stream(raw.split(FILTER_DELIMITER))
                .map(UUID::fromString)
                .toList();

        SalesPlaceSearchCriteria searchCriteria = SalesPlaceSearchCriteria.builder()
                .ids(ids)
                .build();

        return service.getAll(searchCriteria);
    }
}
