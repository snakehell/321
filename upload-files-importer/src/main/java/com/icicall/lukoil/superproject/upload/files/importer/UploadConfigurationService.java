package com.icicall.lukoil.superproject.upload.files.importer;

import com.icicall.lukoil.superproject.application.uploads.UploadConfigurations;
import com.icicall.lukoil.superproject.common.uploads.DataType;
import com.icicall.lukoil.superproject.common.uploads.filescontent.UploadDocumentContentDto;
import com.icicall.lukoil.superproject.domain.main.uploads.UploadConfiguration;
import com.icicall.lukoil.superproject.parser.UploadConfigurationDto;
import com.icicall.lukoil.superproject.parser.UploadConfigurationValueDto;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UploadConfigurationService {

    UploadConfigurations uploadConfigurations;

    public <T extends UploadDocumentContentDto> List<UploadConfigurationDto<T>> find(DataType dataType) {
        if (dataType == null) {
            return Collections.emptyList();
        }
        return uploadConfigurations.find(dataType)
                .stream()
                .<UploadConfigurationDto<T>>map(c -> convert(dataType, c))
                .collect(Collectors.toList());
    }

    private <T extends UploadDocumentContentDto> UploadConfigurationDto<T> convert(DataType dataType,
                                                                     UploadConfiguration configuration) {
        Collection<UploadConfigurationValueDto> values = configuration.getValues()
                .stream()
                .map(v -> new UploadConfigurationValueDto(
                        v.getKey(),
                        UploadConfigurationValueDto.Placement.COLUMNS,
                        UploadConfigurationValueDto.SearchBinding.HEADER,
                        null,
                        v.getValue(),
                        null,
                        Collections.emptyList()
                ))
                .collect(Collectors.toList());
        return new UploadConfigurationDto<>(
                dataType,
                configuration.getName(),
                dataType.getClazz(),
                "Cp866",
                dataType.getNewEntitySupplier(),
                values);
    }
}
