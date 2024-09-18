package com.icicall.lukoil.superproject.application.uploads;

import com.icicall.lukoil.superproject.common.uploads.DataType;
import com.icicall.lukoil.superproject.common.uploads.UploadConfigurationDto;
import com.icicall.lukoil.superproject.domain.main.uploads.UploadConfiguration;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.validation.constraints.NotNull;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UploadConfigurationService {

    UploadConfigurations uploadConfigurations;

    public UploadConfigurationDto get(@NotNull UUID id) {
        UploadConfiguration configuration = uploadConfigurations.get(id);

        if (configuration != null) {
            return convert(configuration);
        }

        return null;
    }

    public List<UploadConfigurationDto> find(DataType dataType) {
        if (dataType == null) {
            return Collections.emptyList();
        }
        return uploadConfigurations.find(dataType)
                .stream()
                .map(this::convert)
                .collect(Collectors.toList());
    }

    private UploadConfigurationDto convert(UploadConfiguration configuration) {
        return new UploadConfigurationDto(configuration.getId(),
                configuration.getName(),
                configuration.getDisplayName());
    }
}
