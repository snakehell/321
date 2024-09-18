package com.icicall.lukoil.superproject.web.converters.filterconverters;

import com.icicall.ideal.portal.spring.core.account.converters.WorkplaceFilterConverter;
import com.icicall.lukoil.superproject.application.uploads.UploadConfigurationService;
import com.icicall.lukoil.superproject.common.uploads.UploadConfigurationDto;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UploadConfigurationFilterConverter implements WorkplaceFilterConverter<UploadConfigurationDto> {

    UploadConfigurationService service;

    @Override
    public String convertToRaw(UploadConfigurationDto uploadConfiguration) {
        return uploadConfiguration != null
                ? uploadConfiguration.getId().toString()
                : null;
    }

    @Override
    public UploadConfigurationDto convertToValue(String id) {
        return service.get(UUID.fromString(id));
    }
}
