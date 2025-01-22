package com.icicall.lukoil.superproject.db.transshipmentacts;

import com.icicall.lukoil.superproject.application.transshipmentacts.PreviousStageTransshipmentActFindQuery;
import com.icicall.lukoil.superproject.common.integration.transshipmentacts.PreviousStageTransshipmentActData;
import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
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
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Select;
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
import static com.icicall.lukoil.superproject.db.views.JooqFields.DATE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.DOCUMENT_NUMBER;
import static com.icicall.lukoil.superproject.db.views.JooqFields.ID;
import static com.icicall.lukoil.superproject.db.views.JooqFields.TANKER_NAME_RU;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.selectDistinct;
import static org.jooq.impl.DSL.when;
import static org.springframework.util.StringUtils.hasText;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PreviousStageTransshipmentActFindQueryImpl implements PreviousStageTransshipmentActFindQuery {
    private static final Field<String> SHIPMENT_CONDITION_CODE = field("shipment_condition_code", String.class);
    private static final Field<String> VEHICLE_NUMBER = field("vehicle_number", String.class);
    private static final Field<Integer> TANKER_ID = field("tanker_id", Integer.class);
    private static final Field<UUID> PREVIOUS_ACT_ID = field("previous_act_id", UUID.class);

    Jooq jooq;

    @Override
    public Optional<PreviousStageTransshipmentActData> perform(@NonNull UUID transshipmentActPositionId) {
        val previousActsData = buildPreviousActsData(TRANSSHIPMENT_ACT_POSITIONS.PREVIOUS_ACT_ID,
                TRANSSHIPMENT_ACTS.OPERATION,
                TRANSSHIPMENT_ACTS.CARGO_TYPE,
                TRANSSHIPMENT_ACT_POSITIONS.SHIPMENT_ID,
                TRANSSHIPMENT_ACT_POSITIONS.INVENTORY_POSITION_ID,
                TRANSSHIPMENT_ACT_POSITIONS.PLAN_BATCH_ID);
        val previousActTankerNameSubquery = getTankerNameByDate(previousActsData.field(TANKER_ID),
                previousActsData.field(DATE));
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
                        previousActsData.field(DOCUMENT_NUMBER),
                        previousActsData.field(DATE),
                        previousActsData.field(SHIPMENT_CONDITION_CODE),
                        previousActsData.field(VEHICLE_NUMBER),
                        previousActTankerNameSubquery.field(TANKER_NAME_RU),
                        previousActTankerNameSubquery.field(TANKER_NAME_ID),
                        previousActsData.field(TANKER_ID),
                        previousStageDispatchActs.NUMBER,
                        previousStageDispatchActs.DATE,
                        previousStageDispatchActShipmentCondition.CODE,
                        previousStageDispatchActs.VEHICLE_NUMBER,
                        previousStageDispatchActTankerNameSubquery.field(TANKER_NAME_RU),
                        previousStageDispatchActTankerNameSubquery.field(TANKER_NAME_ID),
                        previousStageDispatchActs.TANKER_ID)
                .from(TRANSSHIPMENT_ACT_POSITIONS)
                .join(TRANSSHIPMENT_ACTS).on(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(TRANSSHIPMENT_ACTS.ID))
                .outerApply(previousActsData)
                .leftJoin(previousStageDispatchActs)
                    .on(previousActsData.field(PREVIOUS_ACT_ID).eq(previousStageDispatchActs.ID))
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

                    val previousActNumber = r.get(previousActsData.field(DOCUMENT_NUMBER));
                    val previousActDate = r.get(previousActsData.field(DATE));
                    val previousActShipmentConditionCode = r.get(previousActsData.field(SHIPMENT_CONDITION_CODE));
                    val previousActVehicleNumber = r.get(previousActsData.field(VEHICLE_NUMBER));
                    val previousActTankerName = r.get(previousActTankerNameSubquery.field(TANKER_NAME_RU));
                    val previousActTankerNameId = r.get(previousActTankerNameSubquery.field(TANKER_NAME_ID));
                    val previousActTankerCode = r.get(previousActsData.field(TANKER_ID));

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

    //TODO: refactor after Murmansk chain
    private Select<? extends Record> buildPreviousActsData(Field<UUID> transshipmentActId,
                                                           Field<String> transshipmentActOperation,
                                                           Field<String> transshipmentActCargoType,
                                                           Field<UUID> transshipmentActPositionShipmentId,
                                                           Field<UUID> transshipmentActPositionInventoryPositionId,
                                                           Field<Integer> transshipmentActPositionPlanBatchId) {
        val previousActs = TRANSSHIPMENT_ACTS.as("previous_acts");
        val previousActPositions = TRANSSHIPMENT_ACT_POSITIONS.as("previous_act_positions");

        val oilProductJoinCondition = transshipmentActCargoType.eq(CargoType.OIL_PRODUCT.name())
                .and(transshipmentActPositionShipmentId.isNotNull()
                        .and(transshipmentActPositionShipmentId.eq(previousActPositions.SHIPMENT_ID))
                        .or(transshipmentActPositionInventoryPositionId.isNotNull()
                                .and(transshipmentActPositionInventoryPositionId
                                        .eq(previousActPositions.INVENTORY_POSITION_ID))));

        val oilJoinCondition = transshipmentActCargoType.notEqual(CargoType.OIL_PRODUCT.name())
                .and(transshipmentActPositionPlanBatchId.eq(previousActPositions.PLAN_BATCH_ID));

        val transshipmentActPositionsJoinCondition = previousActPositions.ACT_ID.eq(previousActs.ID)
                .and(previousActPositions.DELETED.isFalse())
                .and(oilProductJoinCondition.or(oilJoinCondition));

        val needPreviousActId = transshipmentActOperation.eq(ActionType.DISPATCH.name())
                .and(SHIPMENT_CONDITIONS.CODE.notEqual(PIPE));
        val previousActId = when(needPreviousActId, previousActPositions.PREVIOUS_ACT_ID);

        return selectDistinct(previousActs.ID.as(ID),
                    previousActs.NUMBER.as(DOCUMENT_NUMBER),
                    previousActs.DATE.as(DATE),
                    SHIPMENT_CONDITIONS.CODE.as(SHIPMENT_CONDITION_CODE),
                    previousActs.VEHICLE_NUMBER.as(VEHICLE_NUMBER),
                    previousActs.TANKER_ID.as(TANKER_ID),
                    previousActId.as(PREVIOUS_ACT_ID))
                .from(previousActPositions)
                .join(previousActs).on(transshipmentActPositionsJoinCondition)
                .join(SHIPMENT_CONDITIONS).on(previousActs.SHIPMENT_CONDITION_ID.eq(SHIPMENT_CONDITIONS.ID))
                .where(previousActs.ID.eq(transshipmentActId));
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
