package com.icicall.lukoil.superproject.web.dictionaries.routes.processors;

import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.currencies.CurrencyDto;
import com.icicall.lukoil.superproject.common.web.enums.Unit;
import com.icicall.lukoil.superproject.common.web.routes.RouteDto;
import com.icicall.lukoil.superproject.common.web.routes.RouteSectionDto;
import com.icicall.lukoil.superproject.common.web.tariffs.TariffDto;
import com.icicall.lukoil.superproject.common.web.tariffsections.TariffSectionDto;
import com.icicall.lukoil.superproject.web.utils.Constants;
import com.icicall.lukoil.superproject.web.utils.FormatUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.icicall.lukoil.superproject.web.dictionaries.routes.RouteEditor.CalculationProperty;
import static com.icicall.lukoil.superproject.web.utils.TariffHelper.getTariffsFilteredByDate;
import static java.math.RoundingMode.HALF_UP;
import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.reducing;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RouteCostProcessor {

    public Map<CurrencyDto, BigDecimal> calculateCostForRoute(RouteDto route,
                                                              CalculationProperty calculationProperty) {
        Stream<Map<CurrencyDto, BigDecimal>> mapStream = route.getRouteSections()
                .stream()
                .map(RouteSectionDto::getTariffSection)
                .map(tariffSection -> calculateCostForTariffSection(tariffSection, calculationProperty));

        return mergeMaps(mapStream);
    }

    public Map<CurrencyDto, BigDecimal> calculateCostForServiceProvider(RouteDto route,
                                                                        CounterpartyDto serviceProvider,
                                                                        CalculationProperty calculationProperty) {
        Stream<Map<CurrencyDto, BigDecimal>> mapStream = route.getRouteSections()
                .stream()
                .map(RouteSectionDto::getTariffSection)
                .filter(ts -> ts.getServiceProvider().equals(serviceProvider))
                .map(tariffSection -> calculateCostForTariffSection(tariffSection, calculationProperty));

        return mergeMaps(mapStream);
    }

    public Map<CurrencyDto, BigDecimal> calculateCostForTariffSection(TariffSectionDto tariffSection,
                                                                      CalculationProperty calculationProperty) {
        Function<TariffDto, BigDecimal> priceMapper = tariff ->
                calculateCostForTariff(tariff, calculationProperty.getVolume());

        var filteredTariffByDate =
                getTariffsFilteredByDate(tariffSection.getTariffs(), calculationProperty.getTariffStartDate());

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
        BiConsumer<Map<CurrencyDto, BigDecimal>, Map<CurrencyDto, BigDecimal>> accumulator =
                (a, b) -> b.forEach((k, v) -> a.merge(k, v, BigDecimal::add));
        BiConsumer<Map<CurrencyDto, BigDecimal>, Map<CurrencyDto, BigDecimal>> combiner = Map::putAll;

        return mapStream.collect(mapSupplier, accumulator, combiner);
    }

    public String getFormattedCost(Map<CurrencyDto, BigDecimal> summedByCurrency) {
        return summedByCurrency
                .entrySet()
                .stream()
                .filter(e -> !e.getValue().equals(BigDecimal.ZERO))
                .map(this::getFormattedCost)
                .collect(Collectors.joining("<br />"));
    }

    private String getFormattedCost(Map.Entry<CurrencyDto, BigDecimal> entry) {
        var formattedCost = formatDecimalValue(entry.getValue());
        return String.format("%s %s", formattedCost, entry.getKey().getName());
    }

    public String formatDecimalValue(BigDecimal value) {
        return FormatUtils.formatDecimalValue(Constants.PRICE_PATTERN, value);
    }
}
