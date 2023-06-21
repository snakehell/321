package com.icicall.lukoil.superproject.web.dictionaries.routes.processors;

import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.routes.RouteDto;
import com.icicall.lukoil.superproject.common.web.routes.RouteSectionDto;
import com.icicall.lukoil.superproject.common.web.routes.RouteSectionTableDto;
import com.icicall.lukoil.superproject.common.web.tariffsections.TariffSectionDto;
import lombok.Value;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import static java.util.Comparator.naturalOrder;
import static java.util.Comparator.nullsLast;

@Value
public class RouteSectionTableProcessor {
    RouteDto editableRoute;
    List<RouteSectionTableDto> providersTable;

    public RouteSectionTableProcessor(RouteDto editableRoute) {
        this.editableRoute = editableRoute;
        this.providersTable = prepareEntireTable(editableRoute);
    }

    private List<RouteSectionTableDto> prepareEntireTable(RouteDto editableRoute) {
        return editableRoute.getRouteSections()
                .stream()
                .collect(Collectors.groupingBy(rs -> rs.getTariffSection().getServiceProvider()))
                .entrySet()
                .stream()
                .map(this::buildRouteSectionTable)
                .sorted(getProvidersTableComparator())
                .collect(Collectors.toList());
    }

    private RouteSectionTableDto buildRouteSectionTable(
            Map.Entry<CounterpartyDto, List<RouteSectionDto>> groupedByServiceProvider) {
        var sortedRouteSections = groupedByServiceProvider.getValue()
                .stream()
                .sorted(Comparator.comparing(RouteSectionDto::getOrdinal, naturalOrder()))
                .collect(Collectors.toList());

        return RouteSectionTableDto.builder()
                .serviceProvider(groupedByServiceProvider.getKey())
                .routeSections(sortedRouteSections)
                .build();
    }

    public void addRouteSection(TariffSectionDto addedTariffSection) {
        providersTable
                .stream()
                .filter(provider -> provider.getServiceProvider().equals(addedTariffSection.getServiceProvider()))
                .findAny()
                .ifPresentOrElse(
                        retrievedProvider -> processNewRouteSection(retrievedProvider, addedTariffSection),
                        () -> createProvider(addedTariffSection)
            );
    }

    private void createProvider(TariffSectionDto addedTariffSection) {
        var newProvider = RouteSectionTableDto.builder()
                .serviceProvider(addedTariffSection.getServiceProvider())
                .routeSections(new ArrayList<>())
                .build();

        providersTable.add(newProvider);

        processNewRouteSection(newProvider, addedTariffSection);
    }

    private void processNewRouteSection(RouteSectionTableDto retrievedProvider,
                                        TariffSectionDto addedTariffSection) {
        updateOrdinals(retrievedProvider, CollectionUtils.lastElement(retrievedProvider.getRouteSections()), true);

        var newRouteSection = createNewRouteSection(retrievedProvider, addedTariffSection);

        putRouteSectionInTable(retrievedProvider, newRouteSection);
    }

    private RouteSectionDto createNewRouteSection(RouteSectionTableDto retrievedProvider,
                                                  TariffSectionDto addedTariffSection) {
        return RouteSectionDto.builder()
                .id(UUID.randomUUID())
                .ordinal(calculateOrdinalNumber(retrievedProvider))
                .tariffSection(addedTariffSection)
                .build();
    }

    private int calculateOrdinalNumber(RouteSectionTableDto retrievedProvider) {
        if (retrievedProvider.getRouteSections().size() > 1) {
            return retrievedProvider.getMaxOrdinalNumberFromSections() + 1;
        }

        return providersTable
                .stream()
                .map(RouteSectionTableDto::getMaxOrdinalNumberFromSections)
                .filter(Objects::nonNull)
                .max(Integer::compareTo)
                .map(ordinal -> ordinal + 1)
                .orElse(1);
    }

    private void putRouteSectionInTable(RouteSectionTableDto provider,
                                        RouteSectionDto newRouteSection) {
        provider.getRouteSections().add(newRouteSection);
        editableRoute.getRouteSections().add(newRouteSection);
    }

    public void removeRouteSection(RouteSectionTableDto currentProvider,
                                   RouteSectionDto currentRouteSection) {
        updateOrdinals(currentProvider, currentRouteSection, false);

        editableRoute.getRouteSections().remove(currentRouteSection);

        currentProvider.getRouteSections().remove(currentRouteSection);

        if (currentProvider.getRouteSections().size() == 0) {
            providersTable.remove(currentProvider);
        }

        sortTableAfterAction();
    }

    public void updateOrdinals(RouteSectionTableDto currentProvider,
                               RouteSectionDto currentRouteSection,
                               boolean isAddition) {
        Predicate<RouteSectionDto> filterLargeOrdinalNumbers =
                rs -> rs.getOrdinal().compareTo(currentRouteSection.getOrdinal()) > 0;

        var providersToBeChangedOrdinal = getProvidersListToUpdateOrdinals(currentProvider)
                .stream()
                .flatMap(provider -> provider.getRouteSections()
                        .stream()
                        .filter(filterLargeOrdinalNumbers))
                .collect(Collectors.toList());

        Consumer<RouteSectionDto> updateOrdinalStrategy = isAddition
                ? rs -> rs.setOrdinal(rs.getOrdinal() + 1)
                : rs -> rs.setOrdinal(rs.getOrdinal() - 1);

        editableRoute.getRouteSections()
                .stream()
                .filter(providersToBeChangedOrdinal::contains)
                .forEach(updateOrdinalStrategy);
    }

    private void sortTableAfterAction() {
        providersTable.sort(getProvidersTableComparator());
    }

    private List<RouteSectionTableDto> getProvidersListToUpdateOrdinals(RouteSectionTableDto currentProvider) {
        return providersTable.subList(providersTable.indexOf(currentProvider), providersTable.size());
    }

    private Comparator<RouteSectionTableDto> getProvidersTableComparator() {
        return Comparator.comparing(
                RouteSectionTableDto::getMinOrdinalNumberFromSections, nullsLast(Comparator.naturalOrder()));
    }

    public boolean isPresentTariffSection(TariffSectionDto tariffSection) {
        return providersTable
                .stream()
                .filter(t -> t.getServiceProvider().equals(tariffSection.getServiceProvider()))
                .flatMap(t -> t.getRouteSections().stream())
                .anyMatch(rs -> rs.getTariffSection().equals(tariffSection));
    }
}
