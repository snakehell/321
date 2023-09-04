package com.icicall.lukoil.superproject.web.dictionaries.routes.processors;

import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.currencies.CurrencyDto;
import com.icicall.lukoil.superproject.common.web.enums.Unit;
import com.icicall.lukoil.superproject.common.web.routes.RouteSectionDto;
import com.icicall.lukoil.superproject.common.web.tariffs.TariffDto;
import com.icicall.lukoil.superproject.common.web.tariffsections.TariffSectionDto;
import com.icicall.lukoil.superproject.web.utils.Constants;
import com.icicall.lukoil.superproject.web.utils.FormatUtils;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.faces.view.ViewScoped;
import java.io.Serializable;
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

import static com.icicall.lukoil.superproject.web.utils.TariffHelper.getTariffsFilteredByDate;
import static java.math.RoundingMode.HALF_UP;
import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.reducing;

@Component
@ViewScoped
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RouteCostProcessor {

    @Getter
    CalculationProperty calculationProperty;

    @PostConstruct
    public void init() {
        calculationProperty = new CalculationProperty(LocalDate.now(), BigDecimal.ONE);
    }

    public Map<CurrencyDto, BigDecimal> calculateCostForRoute(List<RouteSectionDto> routeSections) {
        Stream<Map<CurrencyDto, BigDecimal>> mapStream = routeSections
                .stream()
                .map(RouteSectionDto::getTariffSection)
                .map(this::calculateCostForTariffSection);

        return mergeMaps(mapStream);
    }

    public Map<CurrencyDto, BigDecimal> calculateCostForServiceProvider(List<RouteSectionDto> routeSections,
                                                                        CounterpartyDto serviceProvider) {
        Stream<Map<CurrencyDto, BigDecimal>> mapStream = routeSections
                .stream()
                .map(RouteSectionDto::getTariffSection)
                .filter(ts -> ts.getServiceProvider().equals(serviceProvider))
                .map(this::calculateCostForTariffSection);

        return mergeMaps(mapStream);
    }

    public Map<CurrencyDto, BigDecimal> calculateCostForTariffSection(TariffSectionDto tariffSection) {
        Function<TariffDto, BigDecimal> priceMapper = this::calculateCostForTariff;

        var filteredTariffByDate =
                getTariffsFilteredByDate(tariffSection.getTariffs(), calculationProperty.getTariffStartDate());

        return filteredTariffByDate
                .stream()
                .collect(groupingBy(
                        TariffDto::getCurrency,
                        reducing(BigDecimal.ZERO, priceMapper, BigDecimal::add))
                );
    }

    public BigDecimal calculateCostForTariff(TariffDto tariff) {
        var tariffSection = tariff.getTariffSection();
        BigDecimal length = tariffSection.getLength();
        var multiplied = getCalculationProperty().getVolume();

        boolean isPresentUnitTkm = tariff.getUnit() == Unit.TKM_1 || tariff.getUnit() == Unit.TKM_100;
        var isPresentUnitT = tariff.getUnit() == Unit.T_1 || tariff.getUnit() == Unit.T_100;

        if (isPresentUnitTkm) {
            if (length == null || length.signum() != 0) {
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

        return multiplied.setScale(4, HALF_UP);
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
                .filter(e -> e.getValue().signum() != 0)
                .map(e -> String.format("%s %s", formatDecimalValue(e.getValue()), e.getKey().getName()))
                .collect(Collectors.joining("<br/>"));
    }

    public String formatDecimalValue(BigDecimal value) {
        return FormatUtils.formatDecimalValue(Constants.PRICE_PATTERN, value);
    }

    @Getter
    @Setter
    @AllArgsConstructor(access = AccessLevel.PRIVATE)
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class CalculationProperty implements Serializable {
        LocalDate tariffStartDate;
        BigDecimal volume;
    }
}
