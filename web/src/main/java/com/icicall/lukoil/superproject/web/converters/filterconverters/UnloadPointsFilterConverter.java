package com.icicall.lukoil.superproject.web.converters.filterconverters;

import com.icicall.ideal.portal.spring.core.account.converters.WorkplaceFilterConverter;
import com.icicall.lukoil.superproject.application.unloadpoints.UnloadPointService;
import com.icicall.lukoil.superproject.common.web.unloadpoints.UnloadPointDto;
import com.icicall.lukoil.superproject.common.web.unloadpoints.UnloadPointSearchCriteria;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.stereotype.Component;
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
public class UnloadPointsFilterConverter implements WorkplaceFilterConverter<Collection<UnloadPointDto>> {

    UnloadPointService service;

    @Override
    public String convertToRaw(Collection<UnloadPointDto> unloadPoints) {
        if (CollectionUtils.isEmpty(unloadPoints)) {
            return null;
        }

        return unloadPoints.stream()
                .map(unloadPoint -> unloadPoint.getId().toString())
                .collect(Collectors.joining(FILTER_DELIMITER));
    }

    @Override
    public Collection<UnloadPointDto> convertToValue(String raw) {
        if (!StringUtils.hasText(raw)) {
            return Collections.emptyList();
        }

        Collection<UUID> ids = Arrays.stream(raw.split(FILTER_DELIMITER))
                .map(UUID::fromString)
                .toList();

        return service.getAll(UnloadPointSearchCriteria.builder()
                .ids(ids)
                .build());
    }
}
