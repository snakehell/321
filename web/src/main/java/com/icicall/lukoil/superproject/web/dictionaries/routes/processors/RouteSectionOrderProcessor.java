package com.icicall.lukoil.superproject.web.dictionaries.routes.processors;

import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.routes.RouteSectionDto;
import com.icicall.lukoil.superproject.web.dictionaries.routes.TariffSectionReorderException;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.primefaces.event.ReorderEvent;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RouteSectionOrderProcessor {

    public void validateMovedRouteSection(ReorderEvent event,
                                          List<RouteSectionDto> routeSections,
                                          RouteSectionDto movedRouteSection) throws TariffSectionReorderException {
        Map<CounterpartyDto, List<RouteSectionDto>> groupedByServiceProvider = routeSections
                .stream()
                .collect(Collectors.groupingBy(rs -> rs.getTariffSection().getServiceProvider()));

        int providerSizeByMovedRouteSection =
                groupedByServiceProvider.get(movedRouteSection.getTariffSection().getServiceProvider()).size();

        RouteSectionDto previous = null;
        if (event.getToIndex() - 1 >= 0) {
            previous = routeSections.get(event.getToIndex() - 1);
        }
        RouteSectionDto next = null;
        if (event.getToIndex() + 1 < routeSections.size()) {
            next = routeSections.get(event.getToIndex() + 1);
        }

        if (providerSizeByMovedRouteSection == 1) {
            validateSingleTariffSectionBetweenOtherProvider(previous, next);
        } else {
            if (isMovedInFirstPosition(previous, next)) {
                validateNextTariffSectionEqualsMoved(next, movedRouteSection);
            } else if (isMovedInLastPosition(previous, next)) {
                validatePreviousTariffSectionEqualsMoved(previous, movedRouteSection);
            } else if (isMovedInMiddlePosition(previous, next)) {
                validateTariffSectionsFromBothSidesEqualsMoved(previous, next, movedRouteSection);
            }
        }
    }

    private void validateSingleTariffSectionBetweenOtherProvider(
            RouteSectionDto previous,
            RouteSectionDto next) throws TariffSectionReorderException {
        if ((previous != null && next != null) && previous.getTariffSection().getServiceProvider()
                .equals(next.getTariffSection().getServiceProvider())) {
            throw new TariffSectionReorderException(
                    "movedTariffSectionMustBeLocatedInOwnServiceProviderGroup");
        }
    }

    private boolean isMovedInFirstPosition(RouteSectionDto previous, RouteSectionDto next) {
        return previous == null && next != null;
    }

    private void validateNextTariffSectionEqualsMoved(
            RouteSectionDto next,
            RouteSectionDto movedRouteSection) throws TariffSectionReorderException {
        if (!next.getTariffSection().getServiceProvider()
                .equals(movedRouteSection.getTariffSection().getServiceProvider())) {
            throw new TariffSectionReorderException(
                    "movedTariffSectionMustBeLocatedInOwnServiceProviderGroup");
        }
    }

    private boolean isMovedInLastPosition(RouteSectionDto previous, RouteSectionDto next) {
        return previous != null && next == null;
    }

    private void validatePreviousTariffSectionEqualsMoved(
            RouteSectionDto previous,
            RouteSectionDto movedRouteSection) throws TariffSectionReorderException {
        if (!previous.getTariffSection().getServiceProvider()
                .equals(movedRouteSection.getTariffSection().getServiceProvider())) {
            throw new TariffSectionReorderException(
                    "movedTariffSectionMustBeLocatedInOwnServiceProviderGroup");
        }
    }

    private boolean isMovedInMiddlePosition(RouteSectionDto previous, RouteSectionDto next) {
        return previous != null && next != null;
    }

    private void validateTariffSectionsFromBothSidesEqualsMoved(
            RouteSectionDto previous,
            RouteSectionDto next,
            RouteSectionDto movedRouteSection) throws TariffSectionReorderException {
        if (!previous.getTariffSection().getServiceProvider()
                .equals(movedRouteSection.getTariffSection().getServiceProvider())
                && !next.getTariffSection().getServiceProvider()
                .equals(movedRouteSection.getTariffSection().getServiceProvider())) {
            throw new TariffSectionReorderException(
                    "movedTariffSectionMustBeLocatedInOwnServiceProviderGroup");
        }
    }
}
