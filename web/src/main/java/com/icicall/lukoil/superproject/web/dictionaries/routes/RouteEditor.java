package com.icicall.lukoil.superproject.web.dictionaries.routes;

import com.icicall.ideal.idealfaces.components.EditorController;
import com.icicall.ideal.idealfaces.util.Toasts;
import com.icicall.lukoil.superproject.application.routes.RouteService;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.enums.Unit;
import com.icicall.lukoil.superproject.common.web.routes.RouteDto;
import com.icicall.lukoil.superproject.common.web.routes.RouteSectionDto;
import com.icicall.lukoil.superproject.common.web.tariffs.TariffDto;
import com.icicall.lukoil.superproject.common.web.tariffsections.TariffSectionDto;
import com.icicall.lukoil.superproject.web.dictionaries.routes.processors.RouteCostProcessor;
import com.icicall.lukoil.superproject.web.dictionaries.routes.processors.RouteSectionOrderProcessor;
import com.icicall.lukoil.superproject.web.utils.TariffHelper;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.primefaces.event.ReorderEvent;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.io.Serializable;
import java.math.BigDecimal;
import java.text.MessageFormat;
import java.time.LocalDate;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.UUID;
import java.util.function.Predicate;
import java.util.stream.Collectors;

@ViewScoped
@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RouteEditor implements EditorController<RouteDto> {

    final RouteService routeService;
    final RouteCostProcessor routeCostProcessor;
    final RouteSectionOrderProcessor routeSectionOrderProcessor;
    final ResourceBundle messagesBundle;

    @Getter
    final CalculationProperty calculationProperty;

    @Getter
    RouteDto route;

    @Getter
    List<RouteSectionDto> routeSections;

    @Getter
    @Setter
    TariffSectionDto chosenTariffSection;

    @Getter
    @Setter
    String total;

    @Override
    public void prepare(RouteDto route) {
        this.route = route;

        this.routeSections = route.getRouteSections()
                .stream()
                .sorted(Comparator.comparing(RouteSectionDto::getOrdinal, Comparator.naturalOrder()))
                .collect(Collectors.toList());

        updateTotalValue();
    }

    public void updateTotalValue() {
        this.total = getCostForRoute();
    }

    @Override
    public void save() {
        route.getRouteSections().clear();

        route.getRouteSections().addAll(routeSections);

        routeService.save(route);
    }

    public void reorderTariffSection(ReorderEvent event) {
        RouteSectionDto movedRouteSection = routeSections.get(event.getToIndex());

        try {
            routeSectionOrderProcessor.validateMovedRouteSection(event, routeSections, movedRouteSection);
        } catch (TariffSectionReorderException e) {
            Toasts.showError(messagesBundle.getString(e.getLocalizedMessage()));

            routeSections.remove(event.getToIndex());
            routeSections.add(event.getFromIndex(), movedRouteSection);
            return;
        }

        routeSections.forEach(p -> p.setOrdinal(routeSections.indexOf(p) + 1));

        routeSections.sort(Comparator.comparing(RouteSectionDto::getOrdinal, Comparator.naturalOrder()));
    }

    public void addChosenTariffSection() {
        if (chosenTariffSection == null) {
            return;
        }

        Optional<RouteSectionDto> isExistProvider = routeSections
                .stream()
                .filter(rs -> rs.getTariffSection().getServiceProvider()
                        .equals(chosenTariffSection.getServiceProvider()))
                .max(Comparator.comparing(RouteSectionDto::getOrdinal));

        RouteSectionDto builtFromChosenTariffSection = RouteSectionDto.builder()
                .id(UUID.randomUUID())
                .tariffSection(chosenTariffSection)
                .build();

        if (isExistProvider.isPresent()) {
            RouteSectionDto found = isExistProvider.get();
            routeSections.add(found.getOrdinal(), builtFromChosenTariffSection);
        } else {
            routeSections.add(builtFromChosenTariffSection);
        }

        routeSections.forEach(p -> p.setOrdinal(routeSections.indexOf(p) + 1));

        updateTotalValue();
    }

    public void remove(RouteSectionDto removable) {
        routeSections.remove(removable);

        routeSections.forEach(p -> p.setOrdinal(routeSections.indexOf(p) + 1));

        updateTotalValue();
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

        var summedByCurrency = routeCostProcessor.calculateCostForRoute(routeSections, calculationProperty);

        return routeCostProcessor.getFormattedCost(summedByCurrency);
    }

    public String getCostForServiceProvider(CounterpartyDto serviceProvider) {
        if (serviceProvider == null) {
            return "";
        }

        var summedByCurrency =
                routeCostProcessor.calculateCostForServiceProvider(routeSections, serviceProvider, calculationProperty);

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
        routeSections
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

    public List<TariffSectionDto> getExistingTariffSections() {
        return routeSections
                .stream()
                .map(RouteSectionDto::getTariffSection)
                .collect(Collectors.toList());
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
