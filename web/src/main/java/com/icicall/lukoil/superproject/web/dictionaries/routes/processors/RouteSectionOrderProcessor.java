package com.icicall.lukoil.superproject.web.dictionaries.routes.processors;

import com.icicall.lukoil.superproject.common.web.routes.RouteSectionDto;
import com.icicall.lukoil.superproject.web.dictionaries.routes.TariffSectionReorderException;
import lombok.RequiredArgsConstructor;
import org.primefaces.event.ReorderEvent;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class RouteSectionOrderProcessor {

    public void validateMovedRouteSection(ReorderEvent event,
                                          List<RouteSectionDto> routeSections,
                                          RouteSectionDto movedRouteSection) throws TariffSectionReorderException {
        long providerSizeByMovedRouteSection = routeSections.stream()
                .filter(rs -> rs.getTariffSection().getServiceProvider()
                        .equals(movedRouteSection.getTariffSection().getServiceProvider()))
                .count();

        RouteSectionDto previous = null;
        if (event.getToIndex() - 1 >= 0) {
            previous = routeSections.get(event.getToIndex() - 1);
        }
        RouteSectionDto next = null;
        if (event.getToIndex() + 1 < routeSections.size()) {
            next = routeSections.get(event.getToIndex() + 1);
        }

        if (providerSizeByMovedRouteSection == 1) {
            checkMovedTariffSectionNotLocatesBetweenOtherProvider(previous, next);
        } else {
            if (isMovedInFirstPosition(previous, next)) {
                checkNextTariffSectionEqualsMoved(next, movedRouteSection);
            } else if (isMovedInLastPosition(previous, next)) {
                checkPreviousTariffSectionEqualsMoved(previous, movedRouteSection);
            } else if (isMovedInMiddlePosition(previous, next)) {
                checkMovedTariffSectionInOwnProviderGroup(previous, next, movedRouteSection);
            }
        }
    }

    private void checkMovedTariffSectionNotLocatesBetweenOtherProvider(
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

    private void checkNextTariffSectionEqualsMoved(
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

    private void checkPreviousTariffSectionEqualsMoved(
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

    private void checkMovedTariffSectionInOwnProviderGroup(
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
