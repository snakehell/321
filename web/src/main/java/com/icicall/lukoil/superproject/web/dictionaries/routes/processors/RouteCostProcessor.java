package com.icicall.lukoil.superproject.web.dictionaries.routes.processors;

import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.currencies.CurrencyDto;
import com.icicall.lukoil.superproject.common.web.enums.Unit;
import com.icicall.lukoil.superproject.common.web.routes.RouteSectionDto;
import com.icicall.lukoil.superproject.common.web.tariffs.TariffDto;
import com.icicall.lukoil.superproject.common.web.tariffsections.TariffSectionDto;
import com.icicall.lukoil.superproject.web.utils.Constants;
import com.icicall.lukoil.superproject.web.utils.FormatUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.icicall.lukoil.superproject.web.utils.Constants.LINE_BREAK;
import static com.icicall.lukoil.superproject.web.utils.TariffHelper.getTariffsFilteredByDate;
import static java.math.RoundingMode.HALF_UP;
import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.reducing;

public class RouteCostProcessor {

    public Map<CurrencyDto, BigDecimal> calculateCostForRoute(List<RouteSectionDto> routeSections,
                                                              LocalDate tariffStartDate,
                                                              BigDecimal volume) {
        Stream<Map<CurrencyDto, BigDecimal>> mapStream = routeSections
                .stream()
                .map(RouteSectionDto::getTariffSection)
                .map(ts -> calculateCostForTariffSection(ts, tariffStartDate, volume));

        return mergeMaps(mapStream);
    }

    public Map<CurrencyDto, BigDecimal> calculateCostForServiceProvider(List<RouteSectionDto> routeSections,
                                                                        CounterpartyDto serviceProvider,
                                                                        LocalDate tariffStartDate,
                                                                        BigDecimal volume) {
        Stream<Map<CurrencyDto, BigDecimal>> mapStream = routeSections
                .stream()
                .map(RouteSectionDto::getTariffSection)
                .filter(ts -> ts.getServiceProvider().equals(serviceProvider))
                .map(ts -> calculateCostForTariffSection(ts, tariffStartDate, volume));

        return mergeMaps(mapStream);
    }

    public Map<CurrencyDto, BigDecimal> calculateCostForTariffSection(TariffSectionDto tariffSection,
                                                                      LocalDate tariffStartDate,
                                                                      BigDecimal volume) {
        Function<TariffDto, BigDecimal> priceMapper = tariff -> calculateCostForTariff(tariff, volume);

        var filteredTariffByDate =
                getTariffsFilteredByDate(tariffSection.getTariffs(), tariffStartDate);

        return filteredTariffByDate
                .stream()
                .collect(groupingBy(
                        TariffDto::getCurrency,
                        reducing(BigDecimal.ZERO, priceMapper, BigDecimal::add))
                );
    }

    public BigDecimal calculateCostForTariff(TariffDto tariff, BigDecimal volume) {
        BigDecimal length = tariff.getTariffSection().getLength();
        Unit tariffUnit = tariff.getUnit();
        var multiplied = volume;

        boolean isPresentUnitTkm = tariffUnit == Unit.TKM_1 || tariffUnit == Unit.TKM_100;

        if (isPresentUnitTkm && length.signum() == 0) {
            return BigDecimal.ZERO;
        }

        BigDecimal tariffPrice = isPresentUnitTkm
                ? tariff.getPrice().multiply(length)
                : tariff.getPrice();

        multiplied = multiplied.multiply(tariffPrice);

        return multiplied.divide(tariffUnit.getCoefficient(), 4, HALF_UP);
    }

    private Map<CurrencyDto, BigDecimal> mergeMaps(Stream<Map<CurrencyDto, BigDecimal>> mapStream) {
        Supplier<Map<CurrencyDto, BigDecimal>> mapSupplier = HashMap::new;
        BiConsumer<Map<CurrencyDto, BigDecimal>, Map<CurrencyDto, BigDecimal>> accumulator =
                (a, b) -> b.forEach((k, v) -> a.merge(k, v, BigDecimal::add));
        BiConsumer<Map<CurrencyDto, BigDecimal>, Map<CurrencyDto, BigDecimal>> combiner = Map::putAll;

        return mapStream.collect(mapSupplier, accumulator, combiner);
    }

    public String getFormattedCost(Map<CurrencyDto, BigDecimal> summedByCurrency) {
        return getFormattedCost(summedByCurrency, false);
    }

    public String getFormattedCost(Map<CurrencyDto, BigDecimal> summedByCurrency, boolean isHeaderInfo) {
        final String delimiter = isHeaderInfo
                ? " + "
                : LINE_BREAK;

        return summedByCurrency
                .entrySet()
                .stream()
                .filter(e -> e.getValue().signum() != 0)
                .map(e -> getFormattedCost(e.getValue(), e.getKey()))
                .collect(Collectors.joining(delimiter));
    }

    public String getFormattedCost(BigDecimal price, CurrencyDto currency) {
        String formattedPrice = FormatUtils.formatDecimalValue(Constants.PRICE_PATTERN, price);

        return String.format("%s %s", formattedPrice, currency.getName());
    }
}
