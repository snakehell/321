package com.icicall.lukoil.superproject.web.dictionaries.routes;

import com.icicall.ideal.idealfaces.components.EditorController;
import com.icicall.lukoil.superproject.application.routes.RouteService;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.currencies.CurrencyDto;
import com.icicall.lukoil.superproject.common.web.routes.RouteDto;
import com.icicall.lukoil.superproject.common.web.routes.RouteSectionDto;
import com.icicall.lukoil.superproject.common.web.routes.RouteSectionTableDto;
import com.icicall.lukoil.superproject.common.web.tariffs.TariffDto;
import com.icicall.lukoil.superproject.common.web.tariffsections.TariffSectionDto;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@ViewScoped
@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RouteEditor implements EditorController<RouteDto> {

    final RouteService routeService;
    final RouteProcessor routeProcessor;

    @Getter
    RouteDto route;

    @Getter
    @Setter
    LocalDate calcDate;

    @Getter
    @Setter
    BigDecimal quantity;

    @Getter
    String calculated;

    @Getter
    List<RouteSectionTableDto> routeSections;

    @Override
    public void prepare(RouteDto route) {
        this.route = route;

        prepareTariffSectionTable();

        this.calcDate = LocalDate.now();
        quantity = BigDecimal.ONE;
        calculateCost();
    }

    private void prepareTariffSectionTable() {
        Map<CounterpartyDto, List<RouteSectionDto>> collect = route.getRouteSections()
                .stream()
                .sorted(Comparator.comparing(RouteSectionDto::getOrdinal, Comparator.naturalOrder()))
                .collect(Collectors.groupingBy(rs -> rs.getTariffSection().getServiceProvider()));

        routeSections = collect.entrySet()
                .stream()
                .map(this::buildRouteSectionTable)
                .collect(Collectors.toList());
    }

    private RouteSectionTableDto buildRouteSectionTable(
            Map.Entry<CounterpartyDto, List<RouteSectionDto>> groupedByServiceProvider) {
        return RouteSectionTableDto.builder()
                .serviceProvider(groupedByServiceProvider.getKey())
                .routeSections(groupedByServiceProvider.getValue())
                .build();
    }

    @Override
    public void save() {
        routeService.save(route);
    }

    public void remove(RouteSectionDto routeSection) {
        route.getRouteSections().remove(routeSection);

        routeSections.stream()
                .filter(rst -> rst.getServiceProvider().equals(routeSection.getTariffSection().getServiceProvider()))
                .findAny()
                .ifPresent(rst -> rst.getRouteSections().remove(routeSection));
    }

    public void calculateCost() {
        var calc = routeProcessor.calculateCost(route, quantity, calcDate);

        calculated =  getFormattedCost(calc);
    }

    public String getFormattedCostForRoute() {
        if (route == null) {
            return "";
        }

        var summedByCurrency =
                routeProcessor.calculateCostForRoute(route, quantity);

        return getFormattedCost(summedByCurrency);
    }

    public String getFormattedCostForTariffSection(TariffSectionDto tariffSection) {
        var summedByCurrency =
                routeProcessor.calculateCostForTariffSection(tariffSection, quantity);

        return getFormattedCost(summedByCurrency);
    }

    public String getFormattedCostForServiceProvider(CounterpartyDto serviceProvider) {
        var summedByCurrency = routeProcessor.calculateForServiceProvider(route, serviceProvider, quantity);

        return getFormattedCost(summedByCurrency);
    }

    private String getFormattedCost(Map<CurrencyDto, BigDecimal> summedByCurrency) {
        return summedByCurrency
                .entrySet()
                .stream()
                .map(this::getFormattedCost)
                .collect(Collectors.joining("<br />"));
    }

    private String getFormattedCost(Map.Entry<CurrencyDto, BigDecimal> entry) {
        return String.format("%s %s", entry.getValue(), entry.getKey().getName());
    }

    public String getFormattedCost(TariffDto tariff) {
        var cost =
                routeProcessor.calculateCostForTariff(tariff, quantity);

        return String.format("%s %s", cost, tariff.getCurrency().getName());
    }
}
