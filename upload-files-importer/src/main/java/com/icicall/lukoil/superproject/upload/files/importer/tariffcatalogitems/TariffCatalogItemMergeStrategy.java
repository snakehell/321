package com.icicall.lukoil.superproject.upload.files.importer.tariffcatalogitems;

import com.icicall.lukoil.superproject.application.counterparties.CounterpartyService;
import com.icicall.lukoil.superproject.application.currencies.CurrencyService;
import com.icicall.lukoil.superproject.application.materialtechnicalresources.MaterialTechnicalResourceService;
import com.icicall.lukoil.superproject.common.uploads.UploadResult;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.TariffCatalogItemDto;
import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryBelonging;
import com.icicall.lukoil.superproject.domain.main.counterparties.Counterparty;
import com.icicall.lukoil.superproject.domain.main.currencies.Currency;
import com.icicall.lukoil.superproject.domain.main.enums.CargoType;
import com.icicall.lukoil.superproject.domain.main.enums.Unit;
import com.icicall.lukoil.superproject.domain.main.materialtechnicalresources.MaterialTechnicalResource;
import com.icicall.lukoil.superproject.domain.main.tariffs.Tariff;
import com.icicall.lukoil.superproject.domain.main.tariffsections.TariffSection;
import com.icicall.lukoil.superproject.upload.files.importer.impl.DtoMergeStrategy;
import com.icicall.lukoil.superproject.upload.files.importer.utils.ConversionUtils;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.ResourceBundle;

import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.ALREADY_EXISTS_TARIFF;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.MISSING_EXTERNAL_CODE_MAPPING;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.UNKNOWN_OBJECT_CODE;
import static java.text.MessageFormat.format;
import static java.util.Comparator.comparing;
import static java.util.Comparator.naturalOrder;
import static java.util.Comparator.nullsLast;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TariffCatalogItemMergeStrategy
        implements DtoMergeStrategy<Collection<TariffCatalogItemDto>, TariffSection> {
    MaterialTechnicalResourceService materialTechnicalResourceService;
    CounterpartyService counterpartyService;
    CurrencyService currencyService;
    ResourceBundle filesImporterMessagesBundle;

    @Override
    public void merge(Collection<TariffCatalogItemDto> dtos,
                      TariffSection entity,
                      UploadResult.Builder<TariffSection> status) {
        TariffCatalogItemDto tariffSectionInfo = dtos.stream()
                .findAny()
                .orElseThrow(() -> new IllegalStateException("Empty uploads"));

        boolean newTariffSection = !StringUtils.hasText(entity.getCode());
        boolean tariffSectionChanged = TariffCatalogItemUtils.isPresentAnyChangeSign(dtos);

        if (newTariffSection || tariffSectionChanged) {
            mergeTariffSection(entity, tariffSectionInfo, status);

            List<Tariff> existingTariffs = entity.getTariffs();

            dtos.stream()
                    .map(dto -> mapTariff(entity, newTariffSection, dto, status))
                    .filter(Optional::isPresent)
                    .map(Optional::get)
                    .forEach(existingTariffs::add);
        }
    }

    private void mergeTariffSection(TariffSection tariffSection,
                                    TariffCatalogItemDto dto,
                                    UploadResult.Builder<TariffSection> status) {
        tariffSection.setName(buildTariffSectionName(dto));
        tariffSection.setCode(dto.getTariffId().strip());

        Optional<Counterparty> foundServiceProvider = ConversionUtils.convertToInteger(dto.getServiceProviderId())
                .map(String::valueOf)
                .flatMap(c -> counterpartyService.findByCode(c, ExternalEncodingDictionaryBelonging.TN));
        if (foundServiceProvider.isPresent()) {
            tariffSection.setServiceProvider(foundServiceProvider.get());
        } else if (StringUtils.hasText(dto.getServiceProviderId())) {
            status.addError(UploadResult.Category.MISSING_MAPPING,
                    TariffCatalogItemDto.Fields.serviceProviderId,
                    dto.getServiceProviderId(),
                    format(filesImporterMessagesBundle.getString(MISSING_EXTERNAL_CODE_MAPPING),
                            dto.getServiceProviderId()));
        } else {
            tariffSection.setServiceProvider(null);
        }

        tariffSection.setCargoType(CargoType.OIL);
        tariffSection.setActive(true);
    }

    private String buildTariffSectionName(TariffCatalogItemDto dto) {
        String tariffNameTrim = dto.getTariffName().strip();

        return StringUtils.hasText(dto.getComment())
                ? String.format("%s%s", tariffNameTrim, dto.getComment().strip())
                : tariffNameTrim;
    }

    /**
     * Метод создает запись тарифа, при этом определяя был ли тариф изменен на дату начало действия тарифа из загрузки:
     * - строка в загрузочном файле должна иметь признак изменения (для вновь созданных тарифных участков тарифы
     *   загружаются без учета признака изменения);
     * - данные последнего действующего тарифа должны быть отличными от данных загрузки.
     * ВАЖНО! На текущий момент не ясен случай с загрузчками изменений тарифов на дату, поэтому указанный случай
     * помечен как исключительный (выбрасывается SysError).
     */
    private Optional<Tariff> mapTariff(TariffSection entity,
                                       boolean newTariffSection,
                                       TariffCatalogItemDto dto,
                                       UploadResult.Builder<TariffSection> status) {
        boolean changedTariff = TariffCatalogItemUtils.resolveChangeSign(dto.getChangeSign());
        if (!changedTariff && !newTariffSection) {
            return Optional.empty();
        }

        MaterialTechnicalResource serviceType = null;
        String resolvedServiceTypeCode = resolveServiceTypeCode(dto.getTypeCode().strip());
        Optional<MaterialTechnicalResource> foundServiceType =
                materialTechnicalResourceService.findByCode(resolvedServiceTypeCode);
        if (foundServiceType.isPresent()) {
            serviceType = foundServiceType.get();
        } else {
            status.addError(UploadResult.Category.MISSING_ENTITY,
                    TariffCatalogItemDto.Fields.typeCode,
                    dto.getTypeCode(),
                    format(filesImporterMessagesBundle.getString(UNKNOWN_OBJECT_CODE), dto.getTypeCode()));
        }

        Unit unit = null;
        Optional<Unit> foundUnit = resolveUnit(dto);
        if (foundUnit.isPresent()) {
            unit = foundUnit.get();
        } else {
            status.addError(UploadResult.Category.MISSING_ENTITY,
                    TariffCatalogItemDto.Fields.unitCode,
                    dto.getUnitCode(),
                    format(filesImporterMessagesBundle.getString(UNKNOWN_OBJECT_CODE), dto.getUnitCode()));
        }

        Currency currency = null;
        String currencyCode = dto.getCurrency().strip();
        Optional<Currency> foundCurrency =
                currencyService.findByCode(currencyCode, ExternalEncodingDictionaryBelonging.TN);

        if (foundCurrency.isPresent()) {
            currency = foundCurrency.get();
        } else {
            status.addError(UploadResult.Category.MISSING_MAPPING,
                    TariffCatalogItemDto.Fields.currency,
                    dto.getCurrency(),
                    format(filesImporterMessagesBundle.getString(MISSING_EXTERNAL_CODE_MAPPING), dto.getCurrency()));
        }

        if (serviceType == null || unit == null || currency == null) {
            return Optional.empty();
        }

        LocalDate tariffStartDate = ConversionUtils.convertUploadedToDate(dto.getStartDate());
        BigDecimal tariffValue = ConversionUtils.convertToExistBigDecimal(dto.getTariffValue());

        Optional<Tariff> foundPreviousTariff = findPreviousTariff(entity.getTariffs(), tariffStartDate, serviceType);

        if (foundPreviousTariff.isPresent()) {
            Tariff previousTariff = foundPreviousTariff.get();

            if (tariffStartDate.equals(previousTariff.getStartDate())) {
                status.addSysError(format(filesImporterMessagesBundle.getString(ALREADY_EXISTS_TARIFF),
                        dto.getStartDate(),
                        dto.getTypeCode(),
                        dto.getTariffId()));
                return Optional.empty();
            }

            if (previousTariff.getPrice().compareTo(tariffValue) == 0
                    && unit == previousTariff.getUnit()
                    && Objects.equals(currency, previousTariff.getCurrency())) {
                return Optional.empty();
            }
        }

        Tariff tariff = new Tariff();

        tariff.setStartDate(tariffStartDate);
        tariff.setServiceType(serviceType);
        tariff.setPrice(tariffValue);
        tariff.setUnit(unit);
        tariff.setCurrency(currency);
        tariff.setTariffSection(entity);

        return Optional.of(tariff);
    }

    private Optional<Tariff> findPreviousTariff(Collection<Tariff> tariffs,
                                                LocalDate tariffStartDate,
                                                MaterialTechnicalResource serviceType) {
        return tariffs.stream()
                .filter(tariff -> tariff.getStartDate() != null
                        && !tariff.getStartDate().isAfter(tariffStartDate)
                        && Objects.equals(serviceType, tariff.getServiceType()))
                .max(comparing(Tariff::getStartDate, nullsLast(naturalOrder())));
    }

    private String resolveServiceTypeCode(String serviceTypeRaw) {
        return Arrays.stream(ServiceType.values())
                .filter(serviceType -> serviceType.name().equalsIgnoreCase(serviceTypeRaw))
                .findAny()
                .map(ServiceType::getKsssCode)
                .orElseThrow(() -> new IllegalArgumentException("Unexpected service type value " + serviceTypeRaw));
    }

    private Optional<Unit> resolveUnit(TariffCatalogItemDto dto) {
        String unitCode = dto.getUnitCode().strip();

        return Arrays.stream(Unit.values())
                .filter(unit -> unit.name().equalsIgnoreCase(unitCode))
                .findAny();
    }

    @Getter(AccessLevel.PRIVATE)
    @AllArgsConstructor(access = AccessLevel.PRIVATE)
    private enum ServiceType {
        /**
         * Услуги транспортировки.
         */
        TRANSP("172854"),

        /**
         * Услуги диспетчеризации.
         */
        DISP("1753358"),

        /**
         * Прочие услуги.
         */
        OTHER("3546092");

        private final String ksssCode;
    }
}
