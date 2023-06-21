package com.icicall.lukoil.superproject.web.dictionaries.routes;

import com.icicall.ideal.idealfaces.components.EditorController;
import com.icicall.ideal.idealfaces.util.Toasts;
import com.icicall.lukoil.superproject.application.routes.RouteService;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.enums.Unit;
import com.icicall.lukoil.superproject.common.web.routes.RouteDto;
import com.icicall.lukoil.superproject.common.web.routes.RouteSectionDto;
import com.icicall.lukoil.superproject.common.web.routes.RouteSectionTableDto;
import com.icicall.lukoil.superproject.common.web.tariffs.TariffDto;
import com.icicall.lukoil.superproject.common.web.tariffsections.TariffSectionDto;
import com.icicall.lukoil.superproject.web.dictionaries.routes.processors.RouteCostProcessor;
import com.icicall.lukoil.superproject.web.dictionaries.routes.processors.RouteSectionTableProcessor;
import com.icicall.lukoil.superproject.web.utils.TariffHelper;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.io.Serializable;
import java.math.BigDecimal;
import java.text.MessageFormat;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.ResourceBundle;
import java.util.function.Predicate;

@ViewScoped
@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RouteEditor implements EditorController<RouteDto> {

    final RouteService routeService;
    final RouteCostProcessor routeCostProcessor;
    final ResourceBundle messagesBundle;

    @Getter
    final CalculationProperty calculationProperty;

    @Getter
    RouteDto route;

    @Getter
    @Setter
    TariffSectionDto chosenTariffSection;

    @Getter
    @Setter
    String total;

    RouteSectionTableProcessor routeSectionTableProcessor;

    @Override
    public void prepare(RouteDto route) {
        this.route = route;
        this.routeSectionTableProcessor = new RouteSectionTableProcessor(route);

        updateTotalValue();
    }

    public void updateTotalValue() {
        this.total = getCostForRoute();
    }

    @Override
    public void save() {
        routeService.save(route);
    }

    public void addChosenTariffSection() {
        if (chosenTariffSection == null) {
            return;
        }

        if (routeSectionTableProcessor.isPresentTariffSection(chosenTariffSection)) {
            Toasts.showError(messagesBundle.getString("selectedTariffSectionAlreadyPresentInRoute"));
            return;
        }

        routeSectionTableProcessor.addRouteSection(chosenTariffSection);

        updateTotalValue();

        chosenTariffSection = null;
    }

    public void remove(RouteSectionTableDto currentProvider,
                       RouteSectionDto routeSection) {
        routeSectionTableProcessor.removeRouteSection(currentProvider, routeSection);
    }

    public List<RouteSectionTableDto> getTable() {
        if (routeSectionTableProcessor == null) {
            return Collections.emptyList();
        }

        return routeSectionTableProcessor.getProvidersTable();
    }

    public List<TariffDto> getTariffsFilteredByDate(TariffSectionDto tariffSection) {
        if (tariffSection == null) {
            return Collections.emptyList();
        }

        return TariffHelper.getTariffsFilteredByDate(
                tariffSection.getTariffs(), calculationProperty.getTariffStartDate());

    }

    public String getCostForRoute() {
        if (route == null) {
            return "";
        }

        validateRouteBeforeCalculation();

        var summedByCurrency = routeCostProcessor.calculateCostForRoute(route, calculationProperty);

        return routeCostProcessor.getFormattedCost(summedByCurrency);
    }

    public String getCostForServiceProvider(CounterpartyDto serviceProvider) {
        if (serviceProvider == null) {
            return "";
        }

        var summedByCurrency =
                routeCostProcessor.calculateCostForServiceProvider(route, serviceProvider, calculationProperty);

        return routeCostProcessor.getFormattedCost(summedByCurrency);
    }

    public String getCostForTariffSection(TariffSectionDto tariffSection) {
        if (tariffSection == null) {
            return "";
        }

        var summedByCurrency = routeCostProcessor.calculateCostForTariffSection(tariffSection, calculationProperty);

        return routeCostProcessor.getFormattedCost(summedByCurrency);
    }

    public String getCostForTariff(TariffDto tariff) {
        var cost = routeCostProcessor.calculateCostForTariff(tariff, calculationProperty.getVolume());

        if (cost.equals(BigDecimal.ZERO)) {
            return "";
        }

        var formattedCost = routeCostProcessor.formatDecimalValue(cost);

        return String.format("%s %s", formattedCost, tariff.getCurrency().getName());
    }

    private void validateRouteBeforeCalculation() {
        route.getRouteSections()
                .stream()
                .map(RouteSectionDto::getTariffSection)
                .filter(this::isPresentEmptyLength)
                .map(TariffSectionDto::getName)
                .forEach(this::showErrorMessageAboutEmptyLength);
    }

    private boolean isPresentEmptyLength(TariffSectionDto tariffSection) {
        Predicate<TariffDto> validateTariff = t -> (t.getUnit() == Unit.TKM_1 || t.getUnit() == Unit.TKM_100)
                && (tariffSection.getLength() == null || tariffSection.getLength().equals(BigDecimal.ZERO));

        return getTariffsFilteredByDate(tariffSection)
                .stream()
                .anyMatch(validateTariff);
    }

    private void showErrorMessageAboutEmptyLength(String tariffSectionName) {
        var errorMessage = messagesBundle.getString("thereIsNoLengthToPerformCalculationForTariffSection");
        Toasts.showError(MessageFormat.format(errorMessage, tariffSectionName));
    }

    @Component
    @ViewScoped
    @Getter
    @Setter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class CalculationProperty implements Serializable {
        LocalDate tariffStartDate;
        BigDecimal volume;

        public CalculationProperty() {
            this.tariffStartDate = LocalDate.now();
            this.volume = BigDecimal.ONE;
        }
    }
}
