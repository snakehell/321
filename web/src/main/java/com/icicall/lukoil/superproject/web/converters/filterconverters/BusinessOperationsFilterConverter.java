package com.icicall.lukoil.superproject.web.converters.filterconverters;

import com.icicall.ideal.portal.spring.core.account.converters.WorkplaceFilterConverter;
import com.icicall.lukoil.superproject.application.businessoperations.BusinessOperationService;
import com.icicall.lukoil.superproject.common.web.businessoperations.BusinessOperationDto;
import com.icicall.lukoil.superproject.common.web.businessoperations.BusinessOperationSearchCriteria;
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
public class BusinessOperationsFilterConverter implements WorkplaceFilterConverter<Collection<BusinessOperationDto>> {

    BusinessOperationService service;

    @Override
    public String convertToRaw(Collection<BusinessOperationDto> businessOperations) {
        if (CollectionUtils.isEmpty(businessOperations)) {
            return null;
        }

        return businessOperations.stream()
                .map(b -> b.getId().toString())
                .collect(Collectors.joining(FILTER_DELIMITER));
    }

    @Override
    public Collection<BusinessOperationDto> convertToValue(String raw) {
        if (StringUtils.isBlank(raw)) {
            return null;
        }

        List<UUID> ids = Arrays.stream(raw.split(FILTER_DELIMITER))
                .map(UUID::fromString)
                .collect(Collectors.toList());

        return service.getAll(BusinessOperationSearchCriteria.builder().ids(ids).build());
    }
}
