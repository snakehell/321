package com.icicall.lukoil.superproject.db.transshipmentacts;

import com.icicall.lukoil.superproject.application.transshipmentacts.PreviousStageTransshipmentActFindQuery;
import com.icicall.lukoil.superproject.common.integration.transshipmentacts.PreviousStageTransshipmentActData;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.cargomovement.Operation;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.converters.CargoTypeConverter;
import com.icicall.lukoil.superproject.db.converters.OperationConverter;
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
import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;
import static com.icicall.lukoil.superproject.db.Tables.SHIPMENTS;
import static com.icicall.lukoil.superproject.db.Tables.SHIPMENT_CONDITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITIONS;
import static com.icicall.lukoil.superproject.db.tankers.TankerNamesView.TANKER_NAME_ID;
import static com.icicall.lukoil.superproject.db.tankers.TankerNamesView.getTankerNameByDate;
import static com.icicall.lukoil.superproject.db.views.JooqFields.TANKER_NAME_RU;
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
        val previousActTankerNameSubquery = getTankerNameByDate(previousActs.TANKER_ID, previousActs.DATE);
        val previousStageDispatchActs = TRANSSHIPMENT_ACTS.as("previous_stage_dispatch_acts");
        val previousStageDispatchActTankerNameSubquery =
                getTankerNameByDate(previousStageDispatchActs.TANKER_ID, previousStageDispatchActs.DATE);
        val previousStageDispatchActShipmentCondition =
                SHIPMENT_CONDITIONS.as("previous_stage_dispatch_act_ship_conditions");
        val shipmentShipmentConditions = SHIPMENT_CONDITIONS.as("shipment_shipment_conditions");
        val shipmentTankerNameSubquery =
                getTankerNameByDate(SHIPMENTS.TANKER_ID, SHIPMENTS.SHIPMENT_DATE);
        val operationConverter = new OperationConverter();
        val cargoTypeConverter = new CargoTypeConverter();

        return jooq.create()
                .select(TRANSSHIPMENT_ACTS.OPERATION,
                        TRANSSHIPMENT_ACTS.CARGO_TYPE,
                        SHIPMENTS.WAYBILL_NUMBER,
                        SHIPMENTS.SHIPMENT_DATE,
                        shipmentShipmentConditions.CODE,
                        SHIPMENTS.VEHICLE_NUMBER,
                        shipmentTankerNameSubquery.field(TANKER_NAME_RU),
                        shipmentTankerNameSubquery.field(TANKER_NAME_ID),
                        SHIPMENTS.TANKER_ID,
                        previousActs.NUMBER,
                        previousActs.DATE,
                        SHIPMENT_CONDITIONS.CODE,
                        previousActs.VEHICLE_NUMBER,
                        previousActTankerNameSubquery.field(TANKER_NAME_RU),
                        previousActTankerNameSubquery.field(TANKER_NAME_ID),
                        previousActs.TANKER_ID,
                        previousStageDispatchActs.NUMBER,
                        previousStageDispatchActs.DATE,
                        previousStageDispatchActShipmentCondition.CODE,
                        previousStageDispatchActs.VEHICLE_NUMBER,
                        previousStageDispatchActTankerNameSubquery.field(TANKER_NAME_RU),
                        previousStageDispatchActTankerNameSubquery.field(TANKER_NAME_ID),
                        previousStageDispatchActs.TANKER_ID)
                .from(TRANSSHIPMENT_ACT_POSITIONS)
                .join(TRANSSHIPMENT_ACTS).on(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(TRANSSHIPMENT_ACTS.ID))
                .leftJoin(previousActs).on(TRANSSHIPMENT_ACT_POSITIONS.PREVIOUS_ACT_ID.eq(previousActs.ID))
                .leftJoin(previousActPositions).on(previousActs.ID.eq(previousActPositions.ACT_ID)
                        .and(TRANSSHIPMENT_ACT_POSITIONS.SHIPMENT_ID
                                .isNotDistinctFrom(previousActPositions.SHIPMENT_ID))
                        .and(TRANSSHIPMENT_ACT_POSITIONS.PLAN_BATCH_ID
                                .isNotDistinctFrom(previousActPositions.PLAN_BATCH_ID)))
                .leftJoin(SHIPMENT_CONDITIONS).on(previousActs.SHIPMENT_CONDITION_ID.eq(SHIPMENT_CONDITIONS.ID))
                .leftJoin(previousStageDispatchActs)
                    .on(previousActPositions.PREVIOUS_ACT_ID.eq(previousStageDispatchActs.ID))
                .leftJoin(previousStageDispatchActShipmentCondition)
                    .on(previousStageDispatchActs.SHIPMENT_CONDITION_ID
                            .eq(previousStageDispatchActShipmentCondition.ID))
                .leftJoin(SHIPMENTS).on(TRANSSHIPMENT_ACT_POSITIONS.SHIPMENT_ID.eq(SHIPMENTS.ID))
                .leftJoin(shipmentShipmentConditions)
                    .on(SHIPMENTS.SHIPMENT_CONDITION_ID.eq(shipmentShipmentConditions.ID))
                .outerApply(previousActTankerNameSubquery)
                .outerApply(previousStageDispatchActTankerNameSubquery)
                .outerApply(shipmentTankerNameSubquery)
                .where(TRANSSHIPMENT_ACT_POSITIONS.ID.eq(transshipmentActPositionId))
                .limit(1)
                .fetchOptional(r -> {
                    val actOperation = r.get(TRANSSHIPMENT_ACTS.OPERATION, operationConverter);
                    val cargoType = r.get(TRANSSHIPMENT_ACTS.CARGO_TYPE, cargoTypeConverter);

                    val shipmentWaybillNumber = r.get(SHIPMENTS.WAYBILL_NUMBER);
                    val shipmentShipmentDate = r.get(SHIPMENTS.SHIPMENT_DATE);
                    val shipmentShipmentConditionCode = r.get(shipmentShipmentConditions.CODE);
                    val shipmentVehicleNumber = r.get(SHIPMENTS.VEHICLE_NUMBER);
                    val shipmentTankerName = r.get(shipmentTankerNameSubquery.field(TANKER_NAME_RU));
                    val shipmentTankerNameId = r.get(shipmentTankerNameSubquery.field(TANKER_NAME_ID));
                    val shipmentTankerCode = r.get(SHIPMENTS.TANKER_ID);

                    val previousActNumber = r.get(previousActs.NUMBER);
                    val previousActDate = r.get(previousActs.DATE);
                    val previousActShipmentConditionCode = r.get(SHIPMENT_CONDITIONS.CODE);
                    val previousActVehicleNumber = r.get(previousActs.VEHICLE_NUMBER);
                    val previousActTankerName = r.get(previousActTankerNameSubquery.field(TANKER_NAME_RU));
                    val previousActTankerNameId = r.get(previousActTankerNameSubquery.field(TANKER_NAME_ID));
                    val previousActTankerCode = r.get(previousActs.TANKER_ID);

                    val previousStageDispatchActNumber = r.get(previousStageDispatchActs.NUMBER);
                    val previousStageDispatchActDate = r.get(previousStageDispatchActs.DATE);
                    val previousStageDispatchActShipmentConditionCode =
                            r.get(previousStageDispatchActShipmentCondition.CODE);
                    val previousStageDispatchActVehicleNumber = r.get(previousStageDispatchActs.VEHICLE_NUMBER);
                    val previousStageDispatchActTankerName =
                            r.get(previousStageDispatchActTankerNameSubquery.field(TANKER_NAME_RU));
                    val previousStageDispatchActTankerNameId =
                            r.get(previousStageDispatchActTankerNameSubquery.field(TANKER_NAME_ID));
                    val previousStageDispatchActTankerCode = r.get(previousStageDispatchActs.TANKER_ID);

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
                                previousStageDispatchActTankerNameId,
                                previousStageDispatchActTankerCode);
                        fillActData(builder, actData);
                        return builder.build();
                    } else if ((dispatch && previousActPipeTransportation)
                            || (receipt && hasText(previousActNumber))) {
                        ActData actData = new ActData(
                                previousActNumber,
                                previousActDate,
                                previousActShipmentConditionCode,
                                previousActVehicleNumber,
                                previousActTankerName,
                                previousActTankerNameId,
                                previousActTankerCode);
                        fillActData(builder, actData);
                        return builder.build();
                    } else if (cargoType == CargoType.OIL_PRODUCT) {
                        ActData actData = new ActData(
                                shipmentWaybillNumber,
                                shipmentShipmentDate,
                                shipmentShipmentConditionCode,
                                shipmentVehicleNumber,
                                shipmentTankerName,
                                shipmentTankerNameId,
                                shipmentTankerCode);
                        fillActData(builder, actData);
                        return builder.build();
                    }

                    return null;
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
        String vehicleNumberId = extractField(actData.getTankerNameId(), UUID::toString);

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
                .vehicleCode(vehicleCode)
                .vehicleNameId(vehicleNumberId);
    }

    @Value
    private static class ActData {
        String number;
        LocalDate date;
        String shipmentConditionCode;
        String vehicleNumber;
        String tankerName;
        UUID tankerNameId;
        Integer tankerCode;
    }
}
