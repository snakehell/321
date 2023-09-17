package com.icicall.lukoil.superproject.db.transshipmentacts;

import com.icicall.lukoil.superproject.application.transshipmentacts.PreviousStageTransshipmentActFindQuery;
import com.icicall.lukoil.superproject.common.integration.transshipmentacts.PreviousStageTransshipmentActData;
import com.icicall.lukoil.superproject.common.web.cargomovement.Operation;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.converters.OperationConverter;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.Value;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static com.icicall.lukoil.superproject.common.KsssCodeConstants.ShipmentCondition.PIPE;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.ShipmentCondition.RIVER;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.ShipmentCondition.SEA;
import static com.icicall.lukoil.superproject.db.Tables.SHIPMENTS;
import static com.icicall.lukoil.superproject.db.Tables.SHIPMENT_CONDITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TANKERS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITIONS;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PreviousStageTransshipmentActFindQueryImpl implements PreviousStageTransshipmentActFindQuery {
    Jooq jooq;

    @Override
    public Optional<PreviousStageTransshipmentActData> perform(@NonNull UUID transshipmentActPositionId) {
        val previousActs = TRANSSHIPMENT_ACTS.as("previous_acts");
        val previousActPositions = TRANSSHIPMENT_ACT_POSITIONS.as("previous_act_positions");
        val previousActTankers = TANKERS.as("previous_act_tankers");
        val previousStageDispatchActs = TRANSSHIPMENT_ACTS.as("previous_stage_dispatch_acts");
        val previousStageDispatchActTankers = TANKERS.as("previous_stage_dispatch_act_tankers");
        val previousStageDispatchActShipmentCondition =
                SHIPMENT_CONDITIONS.as("previous_stage_dispatch_act_ship_conditions");
        val shipmentShipmentConditions = SHIPMENT_CONDITIONS.as("shipment_shipment_conditions");
        val operationConverter = new OperationConverter();

        return jooq.create()
                .select(TRANSSHIPMENT_ACTS.OPERATION,
                        SHIPMENT_CONDITIONS.CODE,
                        SHIPMENTS.WAYBILL_NUMBER,
                        SHIPMENTS.SHIPMENT_DATE,
                        shipmentShipmentConditions.CODE,
                        SHIPMENTS.VEHICLE_NUMBER,
                        previousActs.NUMBER,
                        previousActs.DATE,
                        SHIPMENT_CONDITIONS.CODE,
                        previousActs.VEHICLE_NUMBER,
                        previousActTankers.NAME_RU,
                        previousActTankers.ID,
                        previousStageDispatchActs.NUMBER,
                        previousStageDispatchActs.DATE,
                        previousStageDispatchActShipmentCondition.CODE,
                        previousStageDispatchActs.VEHICLE_NUMBER,
                        previousStageDispatchActTankers.NAME_RU,
                        previousStageDispatchActTankers.ID)
                .from(TRANSSHIPMENT_ACT_POSITIONS)
                .join(TRANSSHIPMENT_ACTS).on(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(TRANSSHIPMENT_ACTS.ID))
                .leftJoin(previousActs).on(TRANSSHIPMENT_ACT_POSITIONS.PREVIOUS_ACT_ID.eq(previousActs.ID))
                .leftJoin(previousActPositions).on(previousActs.ID.eq(previousActPositions.ACT_ID)
                        .and(TRANSSHIPMENT_ACT_POSITIONS.SHIPMENT_ID
                                .isNotDistinctFrom(previousActPositions.SHIPMENT_ID))
                        .and(TRANSSHIPMENT_ACT_POSITIONS.PLAN_BATCH_ID
                                .isNotDistinctFrom(previousActPositions.PLAN_BATCH_ID)))
                .join(SHIPMENT_CONDITIONS).on(previousActs.SHIPMENT_CONDITION_ID.eq(SHIPMENT_CONDITIONS.ID))
                .leftJoin(previousActTankers).on(previousActs.TANKER_ID.eq(previousActTankers.ID))
                .leftJoin(previousStageDispatchActs)
                    .on(previousActPositions.PREVIOUS_ACT_ID.eq(previousStageDispatchActs.ID))
                .leftJoin(previousStageDispatchActTankers)
                    .on(previousStageDispatchActs.TANKER_ID.eq(previousStageDispatchActTankers.ID))
                .leftJoin(previousStageDispatchActShipmentCondition)
                    .on(previousStageDispatchActs.SHIPMENT_CONDITION_ID
                            .eq(previousStageDispatchActShipmentCondition.ID))
                .leftJoin(SHIPMENTS).on(TRANSSHIPMENT_ACT_POSITIONS.SHIPMENT_ID.eq(SHIPMENTS.ID))
                .leftJoin(shipmentShipmentConditions)
                    .on(SHIPMENTS.SHIPMENT_CONDITION_ID.eq(shipmentShipmentConditions.ID))
                .where(TRANSSHIPMENT_ACT_POSITIONS.ID.eq(transshipmentActPositionId))
                .limit(1)
                .fetchOptional(r -> {
                    val actOperation = r.get(TRANSSHIPMENT_ACTS.OPERATION, operationConverter);

                    val shipmentWaybillNumber = r.get(SHIPMENTS.WAYBILL_NUMBER);
                    val shipmentShipmentDate = r.get(SHIPMENTS.SHIPMENT_DATE);
                    val shipmentShipmentConditionCode = r.get(shipmentShipmentConditions.CODE);
                    val shipmentVehicleNumber = r.get(SHIPMENTS.VEHICLE_NUMBER);

                    val previousActNumber = r.get(previousActs.NUMBER);
                    val previousActDate = r.get(previousActs.DATE);
                    val previousActShipmentConditionCode = r.get(SHIPMENT_CONDITIONS.CODE);
                    val previousActVehicleNumber = r.get(previousActs.VEHICLE_NUMBER);
                    val previousActTankerName = r.get(previousActTankers.NAME_RU);
                    val previousActTankerCode = r.get(previousActTankers.ID);

                    val previousStageDispatchActNumber = r.get(previousStageDispatchActs.NUMBER);
                    val previousStageDispatchActDate = r.get(previousStageDispatchActs.DATE);
                    val previousStageDispatchActShipmentConditionCode =
                            r.get(previousStageDispatchActShipmentCondition.CODE);
                    val previousStageDispatchActVehicleNumber = r.get(previousStageDispatchActs.VEHICLE_NUMBER);
                    val previousStageDispatchActTankerName = r.get(previousActTankers.NAME_RU);
                    val previousStageDispatchActTankerCode = r.get(previousActTankers.ID);

                    PreviousStageTransshipmentActData.PreviousStageTransshipmentActDataBuilder
                            builder = PreviousStageTransshipmentActData.builder();

                    boolean dispatch = Operation.DISPATCH == actOperation;
                    boolean receipt = Operation.RECEIPT == actOperation;
                    boolean previousActPipeTransportation = PIPE.equals(previousActShipmentConditionCode);

                    if (dispatch && !previousActPipeTransportation) {
                        ActData actData = new ActData(
                                previousStageDispatchActNumber,
                                previousStageDispatchActDate,
                                previousStageDispatchActShipmentConditionCode,
                                previousStageDispatchActVehicleNumber,
                                previousStageDispatchActTankerName,
                                previousStageDispatchActTankerCode);
                        fillActData(builder, actData);
                    } else if (dispatch || (receipt && StringUtils.hasText(previousActNumber))) {
                        ActData actData = new ActData(
                                previousActNumber,
                                previousActDate,
                                previousActShipmentConditionCode,
                                previousActVehicleNumber,
                                previousActTankerName,
                                previousActTankerCode);
                        fillActData(builder, actData);
                    } else if (receipt) {
                        builder.actNumber(shipmentWaybillNumber)
                                .actDate(shipmentShipmentDate)
                                .shipmentConditionCode(shipmentShipmentConditionCode)
                                .vehicleNumber(shipmentVehicleNumber);
                    }

                    return builder.build();
                });
    }

    private void fillActData(PreviousStageTransshipmentActData.PreviousStageTransshipmentActDataBuilder builder,
                             ActData actData) {
        boolean previousActWaterTransportation = SEA.equals(actData.getShipmentConditionCode())
                || RIVER.equals(actData.getShipmentConditionCode());
        String vehicleNumberPrevious;
        String vehicleCodePrevious = null;

        if (previousActWaterTransportation) {
            vehicleNumberPrevious = actData.getTankerName();
            vehicleCodePrevious = actData.getTankerCode() == null
                    ? null
                    : actData.getTankerCode().toString();
        } else {
            vehicleNumberPrevious = actData.getVehicleNumber();
        }

        builder.actNumber(actData.getNumber())
                .actDate(actData.getDate())
                .shipmentConditionCode(actData.getShipmentConditionCode())
                .vehicleNumber(vehicleNumberPrevious)
                .vehicleCode(vehicleCodePrevious);
    }

    @Value
    private static class ActData {
        String number;
        LocalDate date;
        String shipmentConditionCode;
        String vehicleNumber;
        String tankerName;
        Integer tankerCode;
    }
}
