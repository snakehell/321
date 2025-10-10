package com.icicall.lukoil.superproject.web.converters.filterconverters;

import com.icicall.ideal.portal.spring.core.account.converters.WorkplaceFilterConverter;
import com.icicall.lukoil.superproject.application.routenodes.RouteNodeService;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeSearchCriteria;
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
public class RouteNodesFilterConverter implements WorkplaceFilterConverter<Collection<RouteNodeDto>> {
    RouteNodeService service;

    @Override
    public String convertToRaw(Collection<RouteNodeDto> routeNodes) {
        if (CollectionUtils.isEmpty(routeNodes)) {
            return null;
        }

        return routeNodes.stream()
                .map(routeNode -> routeNode.getId().toString())
                .collect(Collectors.joining(FILTER_DELIMITER));
    }

    @Override
    public Collection<RouteNodeDto> convertToValue(String raw) {
        if (!StringUtils.hasText(raw)) {
            return Collections.emptyList();
        }

        Collection<UUID> ids = Arrays.stream(raw.split(FILTER_DELIMITER))
                .map(UUID::fromString)
                .toList();

        RouteNodeSearchCriteria searchCriteria = RouteNodeSearchCriteria.builder()
                .ids(ids)
                .build();

        return service.getAll(searchCriteria);
    }
}
