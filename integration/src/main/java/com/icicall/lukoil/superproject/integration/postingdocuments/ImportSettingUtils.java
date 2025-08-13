package com.icicall.lukoil.superproject.integration.postingdocuments;

import com.icicall.lukoil.superproject.integration.postingdocuments.PostingDocumentDto.Acceptance;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;

class ImportSettingUtils {
    static Optional<ImportSetting> findAppropriateImportSetting(Collection<ImportSetting> importSettings,
                                                                PostingDocumentDto dto) {
        return importSettings.stream()
                .filter(s -> isAppropriateImportSetting(s, dto))
                .findFirst();
    }

    private static boolean isAppropriateImportSetting(ImportSetting setting, PostingDocumentDto dto) {
        return setting.getCargoMovementTypeKeysFilter().contains(dto.getCargoMovementTypeKey())
                && (!setting.isAcceptanceTransportNumberRequiredFilter()
                        || isAllFieldsFilled(dto.getAcceptances(), Acceptance::getAcceptanceDocumentNumber))
                && setting.getSubdivisionCodesFilter().contains(dto.getSubdivisionCode())
                && setting.getExporterCodesFilter().contains(dto.getExporterKsssCode())
                && Objects.equals(setting.getTransportTypeCodeFilter(), dto.getTransportTypeCode());
    }

    private static boolean isAllFieldsFilled(List<Acceptance> acceptances,
                                             Function<Acceptance, String> mapper) {
        return !CollectionUtils.isEmpty(acceptances)
                && acceptances.stream()
                .map(mapper)
                .allMatch(StringUtils::hasText);
    }
}
