package com.icicall.lukoil.superproject.web.dictionaries.routes;

import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.currencies.CurrencyDto;
import com.icicall.lukoil.superproject.common.web.enums.Unit;
import com.icicall.lukoil.superproject.common.web.routes.RouteDto;
import com.icicall.lukoil.superproject.common.web.routes.RouteSectionDto;
import com.icicall.lukoil.superproject.common.web.tariffs.TariffDto;
import com.icicall.lukoil.superproject.common.web.tariffsections.TariffSectionDto;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.function.BiConsumer;
import java.util.function.BinaryOperator;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.reducing;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RouteProcessor {

    final ResourceBundle messagesBundle;

    public Map<CurrencyDto, BigDecimal> calculateCost(RouteDto route,
                                                      BigDecimal quantity,
                                                      LocalDate date) {
        Function<TariffDto, BigDecimal> priceMapper = tariff ->
                calculateCostForTariff(tariff, quantity);

        return route.getRouteSections()
                .stream()
                .map(RouteSectionDto::getTariffSection)
                .flatMap(rs -> rs.getTariffs().stream()
                        .filter(t -> t.getStartDate().isBefore(date) || t.getStartDate().isEqual(date)))
                .max(Comparator.comparing(TariffDto::getStartDate))
                .stream().collect(Collectors.groupingBy(TariffDto::getCurrency,
                        reducing(BigDecimal.ZERO, priceMapper, BigDecimal::add)));
    }

    public Map<CurrencyDto, BigDecimal> calculateForServiceProvider(RouteDto route,
                                                                    CounterpartyDto serviceProvider,
                                                                    BigDecimal quantity) {
        Stream<Map<CurrencyDto, BigDecimal>> mapStream = route.getRouteSections().stream()
                .map(RouteSectionDto::getTariffSection)
                .filter(ts -> ts.getServiceProvider().equals(serviceProvider))
                .map(tariffSection -> calculateCostForTariffSection(tariffSection, quantity));

        return mergeMaps(mapStream);
    }

    public Map<CurrencyDto, BigDecimal> calculateCostForRoute(RouteDto route, BigDecimal quantity) {
        Stream<Map<CurrencyDto, BigDecimal>> mapStream = route.getRouteSections().stream()
                .map(RouteSectionDto::getTariffSection)
                .map(tariffSection -> calculateCostForTariffSection(tariffSection, quantity));

        return mergeMaps(mapStream);
    }

    public Map<CurrencyDto, BigDecimal> calculateCostForTariffSection(TariffSectionDto tariffSection,
                                                                      BigDecimal quantity) {
        Function<TariffDto, BigDecimal> priceMapper = tariff -> calculateCostForTariff(tariff, quantity);

        return tariffSection.getTariffs()
                .stream()
                .collect(groupingBy(
                        TariffDto::getCurrency,
                        reducing(BigDecimal.ZERO, priceMapper, BigDecimal::add))
                );
    }

    public BigDecimal calculateCostForTariff(TariffDto tariff, BigDecimal quantity) {
        var tariffSection = tariff.getTariffSection();
        var multiplied = tariff.getPrice().multiply(quantity);

        boolean isPresentUnitTkm = tariff.getUnit() == Unit.TKM_1 || tariff.getUnit() == Unit.TKM_100;

        multiplied = isPresentUnitTkm
                ? multiplied.multiply(tariffSection.getLength())
                : multiplied;

        return multiplied.setScale(4, RoundingMode.HALF_UP);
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
}
