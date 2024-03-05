package com.icicall.lukoil.superproject.db.transshipmentacts;

import com.icicall.lukoil.superproject.application.transshipmentacts.PreviousStageTransshipmentActFindQuery;
import com.icicall.lukoil.superproject.common.integration.transshipmentacts.PreviousStageTransshipmentActData;
import com.icicall.lukoil.superproject.common.web.cargomovement.Operation;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.converters.OperationConverter;
import com.icicall.lukoil.superproject.db.tankers.TankerNamesView;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.Value;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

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
import static com.icicall.lukoil.superproject.db.tankers.TankerNamesView.TANKER_NAME_RU;
import static org.springframework.util.StringUtils.hasText;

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
        val previousActTankerNameSubquery =
                TankerNamesView.getTankerNameByDate(previousActTankers.ID, previousActs.DATE);
        val previousStageDispatchActs = TRANSSHIPMENT_ACTS.as("previous_stage_dispatch_acts");
        val previousStageDispatchActTankers = TANKERS.as("previous_stage_dispatch_act_tankers");
        val previousStageDispatchActTankerNameSubquery =
                TankerNamesView.getTankerNameByDate(previousStageDispatchActTankers.ID, previousStageDispatchActs.DATE);
        val previousStageDispatchActShipmentCondition =
                SHIPMENT_CONDITIONS.as("previous_stage_dispatch_act_ship_conditions");
        val shipmentShipmentConditions = SHIPMENT_CONDITIONS.as("shipment_shipment_conditions");
        val shipmentTankers = TANKERS.as("shipment_tankers");
        val shipmentTankerNameSubquery =
                TankerNamesView.getTankerNameByDate(shipmentTankers.ID, SHIPMENTS.SHIPMENT_DATE);
        val operationConverter = new OperationConverter();

        return jooq.create()
                .select(TRANSSHIPMENT_ACTS.OPERATION,
                        SHIPMENTS.WAYBILL_NUMBER,
                        SHIPMENTS.SHIPMENT_DATE,
                        shipmentShipmentConditions.CODE,
                        SHIPMENTS.VEHICLE_NUMBER,
                        shipmentTankerNameSubquery.field(TANKER_NAME_RU),
                        shipmentTankers.ID,
                        previousActs.NUMBER,
                        previousActs.DATE,
                        SHIPMENT_CONDITIONS.CODE,
                        previousActs.VEHICLE_NUMBER,
                        previousActTankerNameSubquery.field(TANKER_NAME_RU),
                        previousActTankers.ID,
                        previousStageDispatchActs.NUMBER,
                        previousStageDispatchActs.DATE,
                        previousStageDispatchActShipmentCondition.CODE,
                        previousStageDispatchActs.VEHICLE_NUMBER,
                        previousStageDispatchActTankerNameSubquery.field(TANKER_NAME_RU),
                        previousStageDispatchActTankers.ID)
                .from(TRANSSHIPMENT_ACT_POSITIONS)
                .join(TRANSSHIPMENT_ACTS).on(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(TRANSSHIPMENT_ACTS.ID))
                .leftJoin(previousActs).on(TRANSSHIPMENT_ACT_POSITIONS.PREVIOUS_ACT_ID.eq(previousActs.ID))
                .leftJoin(previousActPositions).on(previousActs.ID.eq(previousActPositions.ACT_ID)
                        .and(TRANSSHIPMENT_ACT_POSITIONS.SHIPMENT_ID
                                .isNotDistinctFrom(previousActPositions.SHIPMENT_ID))
                        .and(TRANSSHIPMENT_ACT_POSITIONS.PLAN_BATCH_ID
                                .isNotDistinctFrom(previousActPositions.PLAN_BATCH_ID)))
                .leftJoin(SHIPMENT_CONDITIONS).on(previousActs.SHIPMENT_CONDITION_ID.eq(SHIPMENT_CONDITIONS.ID))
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
                .leftJoin(shipmentTankers).on(SHIPMENTS.TANKER_ID.eq(shipmentTankers.ID))
                .outerApply(previousActTankerNameSubquery)
                .outerApply(previousStageDispatchActTankerNameSubquery)
                .outerApply(shipmentTankerNameSubquery)
                .where(TRANSSHIPMENT_ACT_POSITIONS.ID.eq(transshipmentActPositionId))
                .limit(1)
                .fetchOptional(r -> {
                    val actOperation = r.get(TRANSSHIPMENT_ACTS.OPERATION, operationConverter);

                    val shipmentWaybillNumber = r.get(SHIPMENTS.WAYBILL_NUMBER);
                    val shipmentShipmentDate = r.get(SHIPMENTS.SHIPMENT_DATE);
                    val shipmentShipmentConditionCode = r.get(shipmentShipmentConditions.CODE);
                    val shipmentVehicleNumber = r.get(SHIPMENTS.VEHICLE_NUMBER);
                    val shipmentTankerName = r.get(shipmentTankerNameSubquery.field(TANKER_NAME_RU));
                    val shipmentTankerCode = r.get(shipmentTankers.ID);

                    val previousActNumber = r.get(previousActs.NUMBER);
                    val previousActDate = r.get(previousActs.DATE);
                    val previousActShipmentConditionCode = r.get(SHIPMENT_CONDITIONS.CODE);
                    val previousActVehicleNumber = r.get(previousActs.VEHICLE_NUMBER);
                    val previousActTankerName = r.get(previousActTankerNameSubquery.field(TANKER_NAME_RU));
                    val previousActTankerCode = r.get(previousActTankers.ID);

                    val previousStageDispatchActNumber = r.get(previousStageDispatchActs.NUMBER);
                    val previousStageDispatchActDate = r.get(previousStageDispatchActs.DATE);
                    val previousStageDispatchActShipmentConditionCode =
                            r.get(previousStageDispatchActShipmentCondition.CODE);
                    val previousStageDispatchActVehicleNumber = r.get(previousStageDispatchActs.VEHICLE_NUMBER);
                    val previousStageDispatchActTankerName =
                            r.get(previousStageDispatchActTankerNameSubquery.field(TANKER_NAME_RU));
                    val previousStageDispatchActTankerCode = r.get(previousActTankers.ID);

                    PreviousStageTransshipmentActData.PreviousStageTransshipmentActDataBuilder
                            builder = PreviousStageTransshipmentActData.builder();

                    boolean dispatch = Operation.DISPATCH == actOperation;
                    boolean receipt = Operation.RECEIPT == actOperation;
                    boolean previousActPipeTransportation = PIPE.equals(previousActShipmentConditionCode);

                    if (dispatch && !previousActPipeTransportation && hasText(previousStageDispatchActNumber)) {
                        ActData actData = new ActData(
                                previousStageDispatchActNumber,
                                previousStageDispatchActDate,
                                previousStageDispatchActShipmentConditionCode,
                                previousStageDispatchActVehicleNumber,
                                previousStageDispatchActTankerName,
                                previousStageDispatchActTankerCode);
                        fillActData(builder, actData);
                    } else if ((dispatch && previousActPipeTransportation)
                            || (receipt && hasText(previousActNumber))) {
                        ActData actData = new ActData(
                                previousActNumber,
                                previousActDate,
                                previousActShipmentConditionCode,
                                previousActVehicleNumber,
                                previousActTankerName,
                                previousActTankerCode);
                        fillActData(builder, actData);
                    } else {
                        ActData actData = new ActData(
                                shipmentWaybillNumber,
                                shipmentShipmentDate,
                                shipmentShipmentConditionCode,
                                shipmentVehicleNumber,
                                shipmentTankerName,
                                shipmentTankerCode);
                        fillActData(builder, actData);
                    }

                    return builder.build();
                });
    }

    private boolean isWaterTransportation(String shipmentConditionCode) {
        return SEA.equals(shipmentConditionCode)
                || RIVER.equals(shipmentConditionCode);
    }

    private void fillActData(PreviousStageTransshipmentActData.PreviousStageTransshipmentActDataBuilder builder,
                             ActData actData) {
        boolean waterTransportation = isWaterTransportation(actData.getShipmentConditionCode());

        String vehicleNumber;
        String vehicleCode = null;

        if (waterTransportation) {
            vehicleNumber = actData.getTankerName();
            vehicleCode = actData.getTankerCode() == null
                    ? null
                    : actData.getTankerCode().toString();
        } else {
            vehicleNumber = actData.getVehicleNumber();
        }

        builder.actNumber(actData.getNumber())
                .actDate(actData.getDate())
                .shipmentConditionCode(actData.getShipmentConditionCode())
                .vehicleNumber(vehicleNumber)
                .vehicleCode(vehicleCode);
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
