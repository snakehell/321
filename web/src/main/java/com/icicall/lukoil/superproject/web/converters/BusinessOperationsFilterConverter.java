package com.icicall.lukoil.superproject.web.converters;

import com.icicall.ideal.portal.spring.core.account.converters.WorkplaceFilterConverter;
import com.icicall.lukoil.superproject.application.businessoperations.BusinessOperationService;
import com.icicall.lukoil.superproject.common.web.businessoperations.BusinessOperationDto;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.jooq.tools.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.faces.view.ViewScoped;
import java.util.Arrays;
import java.util.Collection;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BusinessOperationsFilterConverter implements WorkplaceFilterConverter<Collection<BusinessOperationDto>> {

    private static final String DELIMITER = ",";
    BusinessOperationService service;

    @Override
    public String convertToRaw(Collection<BusinessOperationDto> businessOperations) {
        if (CollectionUtils.isEmpty(businessOperations)) {
            return null;
        }

        return businessOperations.stream()
                .map(b -> b.getId().toString())
                .collect(Collectors.joining(DELIMITER));
    }

    @Override
    public Collection<BusinessOperationDto> convertToValue(String raw) {
        if (StringUtils.isBlank(raw)) {
            return null;
        }

        return Arrays.stream(raw.split(DELIMITER))
                .map(b -> service.get(UUID.fromString(b)))
                .collect(Collectors.toList());
    }

    public String convertToCodesList(Collection<BusinessOperationDto> businessOperations) {
        if (CollectionUtils.isEmpty(businessOperations)) {
            return null;
        }

        return businessOperations.stream()
                .map(BusinessOperationDto::getCode)
                .collect(Collectors.joining(DELIMITER + " "));
    }
}
