package com.icicall.lukoil.superproject.web.converters.filterconverters;

import com.icicall.ideal.portal.spring.core.account.converters.WorkplaceFilterConverter;
import com.icicall.lukoil.superproject.application.transshipmentacttypes.TransshipmentActTypeService;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActTypeDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActTypeSearchCriteria;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.jooq.tools.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.web.utils.Constants.FILTER_DELIMITER;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransshipmentActTypesFilterConverter implements
        WorkplaceFilterConverter<Collection<TransshipmentActTypeDto>> {

    TransshipmentActTypeService service;

    @Override
    public String convertToRaw(Collection<TransshipmentActTypeDto> transshipmentActTypes) {
        if (CollectionUtils.isEmpty(transshipmentActTypes)) {
            return null;
        }

        return transshipmentActTypes.stream()
                .map(b -> b.getId().toString())
                .collect(Collectors.joining(FILTER_DELIMITER));
    }

    @Override
    public Collection<TransshipmentActTypeDto> convertToValue(String raw) {
        if (StringUtils.isBlank(raw)) {
            return null;
        }

        List<UUID> ids = Arrays.stream(raw.split(FILTER_DELIMITER))
                .map(UUID::fromString)
                .collect(Collectors.toList());

        return service.getAll(TransshipmentActTypeSearchCriteria.builder()
                .ids(ids)
                .build());
    }
}
