package com.icicall.lukoil.superproject.web.dictionaries.routes;

import com.icicall.ideal.idealfaces.components.EditorController;
import com.icicall.ideal.idealfaces.util.Toasts;
import com.icicall.lukoil.superproject.application.routes.RouteService;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.currencies.CurrencyDto;
import com.icicall.lukoil.superproject.common.web.enums.Unit;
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
import java.text.MessageFormat;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import static java.util.Comparator.comparing;
import static java.util.Comparator.naturalOrder;

@ViewScoped
@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RouteEditor implements EditorController<RouteDto> {

    final RouteService routeService;
    final RouteProcessor routeProcessor;
    final ResourceBundle messagesBundle;

    @Getter
    RouteDto route;

    @Getter
    @Setter
    LocalDate tariffStartDate;

    @Getter
    @Setter
    BigDecimal volume;

    @Getter
    @Setter
    String total;

    @Getter
    List<RouteSectionTableDto> routeSections;

    @Override
    public void prepare(RouteDto route) {
        this.route = route;

        prepareTariffSectionTable();

        this.tariffStartDate = LocalDate.now();
        volume = BigDecimal.ONE;
        total = getFormattedCostForRoute();
    }

    public void updateTotalValue() {
        total = getFormattedCostForRoute();
    }

    private void prepareTariffSectionTable() {
        Map<CounterpartyDto, List<RouteSectionDto>> collect = route.getRouteSections()
                .stream()
                .collect(Collectors.groupingBy(rs -> rs.getTariffSection().getServiceProvider()));

        routeSections = collect.entrySet()
                .stream()
                .map(this::buildRouteSectionTable)
                .sorted(comparing(RouteSectionTableDto::getMinOrdinalNumberFromSections, naturalOrder()))
                .collect(Collectors.toList());
    }

    private RouteSectionTableDto buildRouteSectionTable(
            Map.Entry<CounterpartyDto, List<RouteSectionDto>> groupedByServiceProvider) {
        var sortedRouteSections = groupedByServiceProvider.getValue().stream()
                .sorted(Comparator.comparing(RouteSectionDto::getOrdinal, naturalOrder()))
                .collect(Collectors.toList());

        return RouteSectionTableDto.builder()
                .serviceProvider(groupedByServiceProvider.getKey())
                .routeSections(sortedRouteSections)
                .build();
    }

    @Override
    public void save() {
        routeService.save(route);
    }

    public void remove(RouteSectionTableDto routeSectionTable,
                       RouteSectionDto routeSection) {
        var routeSectionsToBeChangedOrdinal =
                routeSections.subList(routeSections.indexOf(routeSectionTable), routeSections.size())
                        .stream()
                        .flatMap(rst -> rst.getRouteSections()
                                .stream()
                                .filter(rs -> rs.getOrdinal().compareTo(routeSection.getOrdinal()) > 0))
                        .collect(Collectors.toList());

        route.getRouteSections()
                .stream()
                .filter(routeSectionsToBeChangedOrdinal::contains)
                .forEach(rs -> rs.setOrdinal(rs.getOrdinal() - 1));

        route.getRouteSections().remove(routeSection);

        routeSections.stream()
                .filter(rst -> rst.getServiceProvider().equals(routeSection.getTariffSection().getServiceProvider()))
                .findAny()
                .ifPresent(rst -> rst.getRouteSections().remove(routeSection));
    }

    private void validateRouteBeforeCalculation() {
        route.getRouteSections()
                .stream()
                .map(RouteSectionDto::getTariffSection)
                .forEach(this::validateEmptyLengthForTariffSection);
    }

    private void validateEmptyLengthForTariffSection(TariffSectionDto tariffSection) {
        Predicate<TariffDto> validateTariff = t -> (t.getUnit() == Unit.TKM_1 || t.getUnit() == Unit.T_100)
                && (tariffSection.getLength() == null || tariffSection.getLength().equals(BigDecimal.ZERO));

        var isPresentInvalidTariff = routeProcessor.getTariffsFilteredByDate(tariffSection, tariffStartDate)
                .stream()
                .anyMatch(validateTariff);

        if (isPresentInvalidTariff) {
            var errorMessage = messagesBundle.getString("thereIsNoLengthToPerformCalculationForTariffSection");
            Toasts.showError(MessageFormat.format(errorMessage, tariffSection.getName()));
        }
    }

    public List<TariffDto> getTariffsFilteredByDate(TariffSectionDto tariffSection) {
        return routeProcessor.getTariffsFilteredByDate(tariffSection, tariffStartDate);

    }

    public String getFormattedCostForRoute() {
        if (route == null) {
            return "";
        }

        validateRouteBeforeCalculation();

        var summedByCurrency = routeProcessor.calculateCostForRoute(route, volume, tariffStartDate);

        return getFormattedCost(summedByCurrency);
    }

    public String getFormattedCostForTariffSection(TariffSectionDto tariffSection) {
        var summedByCurrency = routeProcessor.calculateCostForTariffSection(tariffSection, volume, tariffStartDate);

        return getFormattedCost(summedByCurrency);
    }

    public String getFormattedCostForServiceProvider(CounterpartyDto serviceProvider) {
        var summedByCurrency =
                routeProcessor.calculateCostForServiceProvider(route, serviceProvider, volume, tariffStartDate);

        return getFormattedCost(summedByCurrency);
    }

    public String getFormattedCostForTariff(TariffDto tariff) {
        var cost = routeProcessor.calculateCostForTariff(tariff, volume);

        if (cost.equals(BigDecimal.ZERO)) {
            return "";
        }

        var formattedCost = routeProcessor.formatDecimalValue(cost);

        return String.format("%s %s", formattedCost, tariff.getCurrency().getName());
    }

    private String getFormattedCost(Map<CurrencyDto, BigDecimal> summedByCurrency) {
        return summedByCurrency
                .entrySet()
                .stream()
                .filter(e -> !e.getValue().equals(BigDecimal.ZERO))
                .map(this::getFormattedCost)
                .collect(Collectors.joining("<br />"));
    }

    private String getFormattedCost(Map.Entry<CurrencyDto, BigDecimal> entry) {
        var formattedCost = routeProcessor.formatDecimalValue(entry.getValue());
        return String.format("%s %s", formattedCost, entry.getKey().getName());
    }
}
