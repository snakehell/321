package com.icicall.lukoil.superproject.web.cargomovement.validation;

import com.icicall.lukoil.superproject.application.shipments.ShipmentService;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActService;
import com.icicall.lukoil.superproject.web.utils.ShipmentNamingHelper;
import com.icicall.lukoil.superproject.web.utils.TransshipmentActNamingHelper;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.util.Collection;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ActCreationValidationHelper {
    ShipmentService shipmentService;
    TransshipmentActService transshipmentActService;
    ShipmentNamingHelper shipmentNamingHelper;
    TransshipmentActNamingHelper transshipmentActNamingHelper;

    public String validateReceivedShipments(Set<UUID> ids) {
        return formatInvalidObjects(ids,
                shipmentService::checkIfShipmentsWereReceived,
                shipmentNamingHelper::getShipmentName);
    }

    public String validateDeletedShipments(Set<UUID> ids) {
        return formatInvalidObjects(ids,
                shipmentService::getDeletedShipments,
                shipmentNamingHelper::getShipmentName);
    }

    public String validateMissingShipmentsOrSurplus(Set<UUID> ids) {
        return formatInvalidObjects(ids,
                transshipmentActService::getTransshipmentActsWithNoShipmentAndSurplus,
                transshipmentActNamingHelper::getActName);
    }

    public String validateActsWithDeletedShipments(Set<UUID> ids) {
        return formatInvalidObjects(ids,
                transshipmentActService::getActsWithDeletedShipments,
                transshipmentActNamingHelper::getActName);
    }

    private <T> String formatInvalidObjects(Set<UUID> ids,
                                            Function<Set<UUID>, Collection<T>> invalidObjectsProvider,
                                            Function<T, String> formatter) {
        return invalidObjectsProvider.apply(ids)
                .stream()
                .map(formatter)
                .distinct()
                .collect(Collectors.joining(", "));
    }
}
