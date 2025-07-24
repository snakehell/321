package com.icicall.lukoil.superproject.upload.files.importer;

import com.icicall.lukoil.superproject.application.uploads.UploadConfigurations;
import com.icicall.lukoil.superproject.common.uploads.DataType;
import com.icicall.lukoil.superproject.common.uploads.filescontent.UploadDocumentContentDto;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.DocumentText;
import com.icicall.lukoil.superproject.domain.main.uploads.UploadConfiguration;
import com.icicall.lukoil.superproject.domain.main.uploads.UploadConfigurationValue;
import com.icicall.lukoil.superproject.parser.UploadConfigurationDto;
import com.icicall.lukoil.superproject.parser.UploadConfigurationValueDto;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ParserUploadConfigurationService {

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
                .map(this::buildUploadConfigurationValueDto)
                .collect(Collectors.toList());
        return new UploadConfigurationDto<>(
                dataType,
                configuration.getId(),
                configuration.getName(),
                configuration.getDisplayName(),
                configuration.getCharset(),
                configuration.getSheetIndex(),
                configuration.getSheetName(),
                configuration.isIncludeHiddenSheets(),
                values);
    }

    private UploadConfigurationValueDto buildUploadConfigurationValueDto(
            UploadConfigurationValue uploadConfigurationValue) {
        String value = uploadConfigurationValue.getPlacement() == UploadConfigurationValue.Placement.CONSTANT
                ? uploadConfigurationValue.getValue()
                : null;

        Integer index = uploadConfigurationValue.getSearchBinding() == UploadConfigurationValue.SearchBinding.INDEX
                ? Integer.parseInt(uploadConfigurationValue.getValue())
                : null;

        String headerName = uploadConfigurationValue.getSearchBinding() == UploadConfigurationValue.SearchBinding.HEADER
                ? uploadConfigurationValue.getValue()
                : null;

        Collection<String> formats = StringUtils.hasText(uploadConfigurationValue.getFormats())
                ? List.of(uploadConfigurationValue.getFormats().split(";"))
                : Collections.emptyList();

        return new UploadConfigurationValueDto(
                uploadConfigurationValue.getEntityOrder(),
                uploadConfigurationValue.getKey(),
                value,
                UploadConfigurationValueDto.Placement.valueOf(uploadConfigurationValue.getPlacement().name()),
                UploadConfigurationValueDto.SearchBinding.valueOf(uploadConfigurationValue.getSearchBinding().name()),
                index,
                headerName,
                uploadConfigurationValue.getRegexp(),
                uploadConfigurationValue.getRegexpCapturingGroup(),
                formats,
                uploadConfigurationValue.isRequired());
    }

    //TODO: refactor
    /**
     * Метод помогает сгенерировать конфигурацию загрузки fpt составляющей файла dbf,
     * в котором содержится текст документа.
     */
    public <T extends UploadDocumentContentDto> Collection<UploadConfigurationDto<T>> buildFptUploadConfigurations(
            DataType dataType,
            Collection<? extends DocumentText> documents,
            String textField,
            String documentTypeField,
            Supplier<T> newEntitySupplier) {
        Collection<UploadConfigurationValueDto> values = documents.stream()
                .flatMap(pd -> {
                    String entityOrder = UUID.randomUUID().toString();

                    UploadConfigurationValueDto textFieldConfig = new UploadConfigurationValueDto(
                            entityOrder,
                            textField,
                            UploadConfigurationValueDto.Placement.ROWS,
                            UploadConfigurationValueDto.SearchBinding.INDEX,
                            pd.getDocumentField() == null
                                    ? null
                                    : Integer.valueOf(pd.getDocumentField()));

                    UploadConfigurationValueDto documentTypeFieldConfig = new UploadConfigurationValueDto(
                            entityOrder,
                            documentTypeField,
                            UploadConfigurationValueDto.Placement.CONSTANT,
                            UploadConfigurationValueDto.SearchBinding.HEADER,
                            pd.getDocumentTypeId() == null
                                    ? null
                                    : pd.getDocumentTypeId().toString());
                    return Stream.of(textFieldConfig, documentTypeFieldConfig);
                })
                .collect(Collectors.toList());

        return List.of(new UploadConfigurationDto<>(
                dataType,
                UUID.randomUUID(),
                dataType.name() + " FPT version",
                dataType.name() + " FPT version",
                "Cp866",
                null,
                null,
                false,
                newEntitySupplier,
                values));
    }
}
