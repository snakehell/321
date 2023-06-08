package com.icicall.lukoil.superproject.web.dictionaries.routes;

import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.currencies.CurrencyDto;
import com.icicall.lukoil.superproject.common.web.enums.Unit;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.routes.RouteDto;
import com.icicall.lukoil.superproject.common.web.routes.RouteSectionDto;
import com.icicall.lukoil.superproject.common.web.tariffs.TariffDto;
import com.icicall.lukoil.superproject.common.web.tariffsections.TariffSectionDto;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.BinaryOperator;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static java.math.RoundingMode.HALF_UP;
import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.reducing;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RouteProcessor {

    public Map<CurrencyDto, BigDecimal> calculateCostForRoute(RouteDto route,
                                                              BigDecimal volume,
                                                              LocalDate tariffStartDate) {
        Stream<Map<CurrencyDto, BigDecimal>> mapStream = route.getRouteSections().stream()
                .map(RouteSectionDto::getTariffSection)
                .map(tariffSection -> calculateCostForTariffSection(tariffSection, volume, tariffStartDate));

        return mergeMaps(mapStream);
    }

    public Map<CurrencyDto, BigDecimal> calculateCostForServiceProvider(RouteDto route,
                                                                        CounterpartyDto serviceProvider,
                                                                        BigDecimal volume,
                                                                        LocalDate tariffStartDate) {
        Stream<Map<CurrencyDto, BigDecimal>> mapStream = route.getRouteSections().stream()
                .map(RouteSectionDto::getTariffSection)
                .filter(ts -> ts.getServiceProvider().equals(serviceProvider))
                .map(tariffSection -> calculateCostForTariffSection(tariffSection, volume, tariffStartDate));

        return mergeMaps(mapStream);
    }

    public Map<CurrencyDto, BigDecimal> calculateCostForTariffSection(TariffSectionDto tariffSection,
                                                                      BigDecimal volume,
                                                                      LocalDate tariffStartDate) {
        Function<TariffDto, BigDecimal> priceMapper = tariff -> calculateCostForTariff(tariff, volume);

        var filteredTariffByDate = getTariffsFilteredByDate(tariffSection, tariffStartDate);

        return filteredTariffByDate
                .stream()
                .collect(groupingBy(
                        TariffDto::getCurrency,
                        reducing(BigDecimal.ZERO, priceMapper, BigDecimal::add))
                );
    }

    public BigDecimal calculateCostForTariff(TariffDto tariff, BigDecimal volume) {
        var tariffSection = tariff.getTariffSection();
        BigDecimal length = tariffSection.getLength();
        var multiplied = volume;

        boolean isPresentUnitTkm = tariff.getUnit() == Unit.TKM_1 || tariff.getUnit() == Unit.TKM_100;
        var isPresentUnitT = tariff.getUnit() == Unit.T_1 || tariff.getUnit() == Unit.T_100;

        if (isPresentUnitTkm) {
            if (length == null || length.equals(BigDecimal.ZERO)) {
                return BigDecimal.ZERO;
            }

            var priceMultipliedByLength = tariff.getPrice().multiply(length);

            multiplied = tariff.getUnit() == Unit.TKM_1
                    ? multiplied.multiply(priceMultipliedByLength)
                    : multiplied.multiply(priceMultipliedByLength.divide(BigDecimal.valueOf(100), HALF_UP));
        } else if (isPresentUnitT) {
            multiplied = tariff.getUnit() == Unit.T_1
                    ? multiplied.multiply(tariff.getPrice())
                    : multiplied.multiply(tariff.getPrice().divide(BigDecimal.valueOf(100), HALF_UP));
        }

        return multiplied.setScale(2, HALF_UP);
    }

    private Map<CurrencyDto, BigDecimal> mergeMaps(Stream<Map<CurrencyDto, BigDecimal>> mapStream) {
        Supplier<Map<CurrencyDto, BigDecimal>> mapSupplier = HashMap::new;
        BinaryOperator<BigDecimal> mergeFunction = BigDecimal::add;
        BiConsumer<Map<CurrencyDto, BigDecimal>, Map<CurrencyDto, BigDecimal>> accumulator =
                (a, b) -> b.forEach((k, v) -> a.merge(k, v, mergeFunction));
        BiConsumer<Map<CurrencyDto, BigDecimal>, Map<CurrencyDto, BigDecimal>> combiner = Map::putAll;

        return mapStream.collect(
                mapSupplier,
                accumulator,
                combiner
        );
    }

    public List<TariffDto> getTariffsFilteredByDate(TariffSectionDto tariffSection,
                                                    LocalDate tariffStartDate) {
        var groupedByServiceType = tariffSection.getTariffs().stream()
                .collect(Collectors.groupingBy(TariffDto::getServiceType));

        return tariffSection.getTariffs()
                .stream()
                .filter(t -> filteringByDate(t, groupedByServiceType, tariffStartDate))
                .collect(Collectors.toList());

    }

    private boolean filteringByDate(TariffDto tariff,
                                    Map<MaterialTechnicalResourceNodeDto, List<TariffDto>> groupedByServiceType,
                                    LocalDate tariffStartDate) {
        return groupedByServiceType.get(tariff.getServiceType()).stream()
                .filter(t -> t.getStartDate().isBefore(tariffStartDate) || t.getStartDate().isEqual(tariffStartDate))
                .max(Comparator.comparing(TariffDto::getStartDate))
                .filter(tariffByDate -> tariffByDate.equals(tariff))
                .isPresent();
    }

    public String formatDecimalValue(BigDecimal value) {
        String pattern = "#,##0.####";

        DecimalFormatSymbols dfs = new DecimalFormatSymbols();
        dfs.setGroupingSeparator(' ');
        dfs.setDecimalSeparator('.');

        DecimalFormat decimalFormat = new DecimalFormat(pattern, dfs);

        return value != null
                ? decimalFormat.format(value)
                : "";
    }
}
