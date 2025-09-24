package com.icicall.lukoil.superproject.integration.transshipmentacts.in;

import com.icicall.lukoil.superproject.integration.transshipmentacts.in.loadingacts.LoadingActDto;
import com.icicall.lukoil.superproject.integration.transshipmentacts.in.postingdocuments.PostingDocumentDto;
import lombok.experimental.UtilityClass;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.Collection;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;

@UtilityClass
public class ImportSettingUtils {
    public Optional<ImportSetting> findAppropriateImportSetting(Collection<ImportSetting> importSettings,
                                                                PostingDocumentDto dto) {
        return importSettings.stream()
                .filter(s -> isAppropriateImportSetting(s, dto))
                .findFirst();
    }

    public Optional<ImportSetting> findAppropriateImportSetting(Collection<ImportSetting> importSettings,
                                                                LoadingActDto dto) {
        return importSettings.stream()
                .filter(s -> isAppropriateImportSetting(s, dto))
                .findFirst();
    }

    private boolean isAppropriateImportSetting(ImportSetting setting, PostingDocumentDto dto) {
        return isAcceptanceDataAppropriateImportSetting(setting.getCargoMovementTypeKeyFilter(), dto)
                && setting.getSubdivisionCodesFilter().contains(dto.getSubdivisionCode())
                && setting.getExporterCodesFilter().contains(dto.getExporterKsssCode())
                && Objects.equals(setting.getTransportTypeCodeFilter(), dto.getTransportTypeCode());
    }

    private boolean isAppropriateImportSetting(ImportSetting setting, LoadingActDto dto) {
        return Objects.equals(setting.getCargoMovementTypeKeyFilter().code(), dto.getCargoMovementTypeKey())
                && setting.getSubdivisionCodesFilter().contains(dto.getSubdivisionCode())
                && setting.getExporterCodesFilter().contains(dto.getExporterCode())
                && Objects.equals(setting.getTransportTypeCodeFilter(), dto.getTransportTypeCode())
                && (setting.getPreviousStageCargoMovementTypeKeyFilter().isEmpty()
                        || setting.getPreviousStageCargoMovementTypeKeyFilter()
                                .stream()
                                .anyMatch(s -> dto.getPositions()
                                        .stream()
                                        .flatMap(p -> p.getExpenses().stream())
                                        .anyMatch(a -> isAcceptanceDataAppropriateImportSetting(s, a))));
    }

    public boolean isAcceptanceDataAppropriateImportSetting(
            ImportSetting.CargoMovementTypeKeyFilter cargoMovementTypeKeyFilter, AcceptanceData acceptanceData) {
        return Objects.equals(cargoMovementTypeKeyFilter.code(), acceptanceData.getCargoMovementTypeKey())
                && (!cargoMovementTypeKeyFilter.acceptanceTransportNumberRequired()
                        || isAllFieldsFilled(acceptanceData.getAcceptances(),
                                             AcceptanceData.PositionData::getAcceptanceTransportNumber));
    }

    private boolean isAllFieldsFilled(Collection<AcceptanceData.PositionData> acceptances,
                                      Function<AcceptanceData.PositionData, String> mapper) {
        return !CollectionUtils.isEmpty(acceptances)
                && acceptances.stream()
                .map(mapper)
                .allMatch(StringUtils::hasText);
    }
}
