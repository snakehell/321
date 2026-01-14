package com.icicall.lukoil.superproject.web.dictionaries.routes.routesections;

import com.icicall.lukoil.superproject.application.tariffsections.TariffSectionService;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.currencies.CurrencyDto;
import com.icicall.lukoil.superproject.common.web.enums.Unit;
import com.icicall.lukoil.superproject.common.web.routes.RouteDto;
import com.icicall.lukoil.superproject.common.web.routes.RouteSectionDto;
import com.icicall.lukoil.superproject.common.web.tariffs.TariffDto;
import com.icicall.lukoil.superproject.common.web.tariffsections.TariffSectionDto;
import com.icicall.lukoil.superproject.web.dictionaries.routes.TariffSectionReorderException;
import com.icicall.lukoil.superproject.web.dictionaries.routes.processors.RouteCostProcessor;
import com.icicall.lukoil.superproject.web.dictionaries.routes.processors.RouteSectionOrderProcessor;
import com.icicall.lukoil.superproject.web.utils.TariffHelper;
import com.icicall.lukoil.superproject.web.utils.ToastAssistant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.primefaces.event.ReorderEvent;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.math.BigDecimal;
import java.text.MessageFormat;
import java.time.LocalDate;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.UUID;
import java.util.function.Predicate;
import java.util.stream.Collectors;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RouteSectionsTableManager {
    final RouteSectionOrderProcessor routeSectionOrderProcessor;
    final ResourceBundle messagesBundle;
    final TariffSectionService tariffSectionService;

    @Getter
    RouteDto route;

    @Getter
    List<RouteSectionDto> routeSections;

    @Getter
    @Setter
    TariffSectionDto chosenTariffSection;

    @Getter
    @Setter
    Map<CurrencyDto, BigDecimal> total;

    @Getter
    @Setter
    LocalDate tariffStartDate;

    @Getter
    @Setter
    BigDecimal volume;

    RouteCostProcessor routeCostProcessor;

    public void init(RouteDto route) {
        if (route == null) {
            return;
        }

        this.route = route;
        this.routeSections = route.getRouteSections();
        this.routeSections.sort(Comparator.comparing(RouteSectionDto::getOrdinal, Comparator.naturalOrder()));

        this.tariffStartDate = LocalDate.now();
        this.volume = BigDecimal.ONE;
        this.routeCostProcessor = new RouteCostProcessor();

        this.total = calculateCostForRoute(routeSections, tariffStartDate, volume);
    }

    public void updateTotalValue() {
        validateRouteBeforeCalculation();
        this.total = calculateCostForRoute(routeSections, tariffStartDate, volume);
    }

    public void reorderTariffSection(ReorderEvent event) {
        RouteSectionDto movedRouteSection = routeSections.get(event.getToIndex());

        try {
            routeSectionOrderProcessor.validateMovedRouteSection(event, routeSections, movedRouteSection);
        } catch (TariffSectionReorderException e) {
            ToastAssistant.showError(messagesBundle.getString(e.getMessage()));

            bringMovedRouteSectionBack(event, movedRouteSection);
            return;
        }

        routeSections.forEach(p -> p.setOrdinal(routeSections.indexOf(p) + 1));

        routeSections.sort(Comparator.comparing(RouteSectionDto::getOrdinal, Comparator.naturalOrder()));
    }

    private void bringMovedRouteSectionBack(ReorderEvent event, RouteSectionDto movedRouteSection) {
        routeSections.remove(event.getToIndex());
        routeSections.add(event.getFromIndex(), movedRouteSection);
    }

    public void addChosenTariffSection() {
        if (chosenTariffSection == null) {
            return;
        }

        TariffSectionDto tariffSection = tariffSectionService.get(chosenTariffSection.getId());

        Optional<RouteSectionDto> isExistProvider = routeSections
                .stream()
                .filter(rs -> rs.getTariffSection().getServiceProvider()
                        .equals(tariffSection.getServiceProvider()))
                .max(Comparator.comparing(RouteSectionDto::getOrdinal));

        RouteSectionDto builtFromChosenTariffSection = RouteSectionDto.builder()
                .id(UUID.randomUUID())
                .tariffSection(tariffSection)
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

    private Map<CurrencyDto, BigDecimal> calculateCostForRoute(List<RouteSectionDto> routeSections,
                                                               LocalDate tariffStartDate,
                                                               BigDecimal volume) {
        return routeCostProcessor.calculateCostForRoute(routeSections, tariffStartDate, volume);
    }

    public String getFormattedCostForHeader() {
        if (route == null) {
            return "";
        }

        return routeCostProcessor.getFormattedCost(total, true);
    }

    public String getFormattedCostForRoute() {
        if (route == null) {
            return "";
        }

        return routeCostProcessor.getFormattedCost(total);
    }

    public String getFormattedCostForServiceProvider(CounterpartyDto serviceProvider) {
        if (serviceProvider == null) {
            return "";
        }

        var summedByCurrency =
                routeCostProcessor.calculateCostForServiceProvider(
                        routeSections, serviceProvider, tariffStartDate, volume);

        return routeCostProcessor.getFormattedCost(summedByCurrency);
    }

    public String getFormattedCostForTariffSection(TariffSectionDto tariffSection) {
        if (tariffSection == null) {
            return "";
        }

        var summedByCurrency = routeCostProcessor.calculateCostForTariffSection(tariffSection, tariffStartDate, volume);

        return routeCostProcessor.getFormattedCost(summedByCurrency);
    }

    public String getFormattedCostForTariff(TariffDto tariff) {
        var cost = routeCostProcessor.calculateCostForTariff(tariff, volume);

        if (cost.signum() == 0) {
            return "";
        }

        return routeCostProcessor.getFormattedCost(cost, tariff.getCurrency());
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
                && tariffSection.getLength().signum() == 0;

        return getTariffsFilteredByDate(tariffSection)
                .stream()
                .anyMatch(validateTariff);
    }

    public List<TariffDto> getTariffsFilteredByDate(TariffSectionDto tariffSection) {
        if (tariffSection == null) {
            return Collections.emptyList();
        }

        return TariffHelper.getTariffsFilteredByDate(tariffSection.getTariffs(), tariffStartDate);

    }

    private void showErrorMessageAboutEmptyLength(String tariffSectionName) {
        var errorMessage = messagesBundle.getString("thereIsNoLengthToPerformCalculationForTariffSection");
        ToastAssistant.showError(MessageFormat.format(errorMessage, tariffSectionName));
    }

    public List<TariffSectionDto> getExistingTariffSections() {
        return routeSections
                .stream()
                .map(RouteSectionDto::getTariffSection)
                .collect(Collectors.toList());
    }
}
