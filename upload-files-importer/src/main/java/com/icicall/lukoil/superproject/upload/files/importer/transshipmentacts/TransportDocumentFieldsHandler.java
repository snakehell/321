package com.icicall.lukoil.superproject.upload.files.importer.transshipmentacts;

import com.icicall.lukoil.superproject.application.transporthubs.TransportHubService;
import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.domain.main.businessoperations.BusinessOperation;
import com.icicall.lukoil.superproject.domain.main.planbatches.PlanBatch;
import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;

import java.util.Optional;

import static com.icicall.lukoil.superproject.common.KsssCodeConstants.ShipmentCondition.SEA;

class TransportDocumentFieldsHandler {
    //TODO: refactor - move as common service
    static Optional<RouteNode> defineTransshipmentPoint(PlanBatch planBatch, TransportHubService transportHubService) {
        BusinessOperation businessOperation = planBatch.getBusinessOperation();

        if (businessOperation.isTransportable()
                && SEA.equals(businessOperation.getShipmentCondition().getCode())) {
            return transportHubService.findTransshipmentUnitFor(planBatch.getDeparturePort(),
                            KsssCodeConstants.ShipmentCondition.PIPE,
                            planBatch.getCargoType())
                    .or(() -> Optional.ofNullable(planBatch.getDeparturePort()));
        } else {
            return Optional.ofNullable(planBatch.getDestinationPoint());
        }
    }
}
