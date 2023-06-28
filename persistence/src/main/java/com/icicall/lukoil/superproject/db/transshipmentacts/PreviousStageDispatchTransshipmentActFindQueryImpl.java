package com.icicall.lukoil.superproject.db.transshipmentacts;

import com.icicall.lukoil.superproject.application.transshipmentacts.PreviousStageDispatchTransshipmentActFindQuery;
import com.icicall.lukoil.superproject.common.integration.transshipmentacts.PreviousStageDispatchTransshipmentActData;
import com.icicall.lukoil.superproject.common.web.cargomovement.Operation;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.converters.OperationConverter;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Optional;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.SHIPMENTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITIONS;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PreviousStageDispatchTransshipmentActFindQueryImpl
        implements PreviousStageDispatchTransshipmentActFindQuery {
    Jooq jooq;

    @Override
    public Optional<PreviousStageDispatchTransshipmentActData> perform(
            @NonNull UUID transshipmentActPositionId) {
        val previousActs = TRANSSHIPMENT_ACTS.as("previous_acts");
        val previousActPositions = TRANSSHIPMENT_ACT_POSITIONS.as("previous_act_positions");
        val previousStageDispatchActs = TRANSSHIPMENT_ACTS.as("previous_stage_dispatch_acts");
        val operationConverter = new OperationConverter();

        return jooq.create()
                .select(TRANSSHIPMENT_ACTS.OPERATION,
                        SHIPMENTS.WAYBILL_NUMBER,
                        SHIPMENTS.SHIPMENT_DATE,
                        SHIPMENTS.VEHICLE_NUMBER,
                        previousActs.NUMBER,
                        previousActs.DATE,
                        previousActs.VEHICLE_NUMBER,
                        previousStageDispatchActs.NUMBER,
                        previousStageDispatchActs.DATE,
                        previousStageDispatchActs.VEHICLE_NUMBER)
                .from(TRANSSHIPMENT_ACT_POSITIONS)
                .join(TRANSSHIPMENT_ACTS).on(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(TRANSSHIPMENT_ACTS.ID))
                .leftJoin(previousActs)
                .on(TRANSSHIPMENT_ACT_POSITIONS.PREVIOUS_ACT_ID.eq(previousActs.ID))
                .leftJoin(previousActPositions)
                .on(previousActs.ID.eq(previousActPositions.ACT_ID)
                        .and(TRANSSHIPMENT_ACT_POSITIONS.SHIPMENT_ID.eq(previousActPositions.SHIPMENT_ID)))
                .leftJoin(previousStageDispatchActs)
                .on(previousActPositions.PREVIOUS_ACT_ID.eq(previousStageDispatchActs.ID))
                .leftJoin(SHIPMENTS).on(TRANSSHIPMENT_ACT_POSITIONS.SHIPMENT_ID.eq(SHIPMENTS.ID))
                .where(TRANSSHIPMENT_ACT_POSITIONS.ID.eq(transshipmentActPositionId))
                .limit(1)
                .fetchOptional(r -> {
                    val actOperation = r.get(TRANSSHIPMENT_ACTS.OPERATION, operationConverter);
                    val shipmentWaybillNumber = r.get(SHIPMENTS.WAYBILL_NUMBER);
                    val shipmentShipmentDate = r.get(SHIPMENTS.SHIPMENT_DATE);
                    val shipmentVehicleNumber = r.get(SHIPMENTS.VEHICLE_NUMBER);
                    val actNumberPrevious = r.get(previousActs.NUMBER);
                    val actDatePrevious = r.get(previousActs.DATE);
                    val actVehicleNumberPrevious = r.get(previousActs.VEHICLE_NUMBER);
                    val previousStageDispatchActNumber = r.get(previousStageDispatchActs.NUMBER);
                    val previousStageDispatchActDate = r.get(previousStageDispatchActs.DATE);
                    val previousStageDispatchVehicleNumber = r.get(previousStageDispatchActs.VEHICLE_NUMBER);

                    PreviousStageDispatchTransshipmentActData.PreviousStageDispatchTransshipmentActDataBuilder
                            builder = PreviousStageDispatchTransshipmentActData.builder();

                    boolean dispatch = Operation.DISPATCH == actOperation;
                    boolean receipt = Operation.RECEIPT == actOperation;

                    if (dispatch && StringUtils.hasText(previousStageDispatchActNumber)) {
                        builder.actNumberPrevious(previousStageDispatchActNumber)
                                .actDatePrevious(previousStageDispatchActDate)
                                .vehicleNumberPrevious(previousStageDispatchVehicleNumber);
                    } else if (receipt && StringUtils.hasText(actNumberPrevious)) {
                        builder.actNumberPrevious(actNumberPrevious)
                                .actDatePrevious(actDatePrevious)
                                .vehicleNumberPrevious(actVehicleNumberPrevious);
                    } else {
                        builder.actNumberPrevious(shipmentWaybillNumber)
                                .actDatePrevious(shipmentShipmentDate)
                                .vehicleNumberPrevious(shipmentVehicleNumber);
                    }

                    return builder.build();
                });
    }
}
