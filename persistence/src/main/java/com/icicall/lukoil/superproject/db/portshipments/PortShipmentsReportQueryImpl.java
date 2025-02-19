package com.icicall.lukoil.superproject.db.portshipments;

import com.icicall.lukoil.superproject.application.portshipments.PortShipmentsReportQuery;
import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.common.contracts.ContractDto;
import com.icicall.lukoil.superproject.common.oiltypes.OilTypeDto;
import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.portshipments.PortShipmentGroupItem;
import com.icicall.lukoil.superproject.common.web.portshipments.PortShipmentReportDto;
import com.icicall.lukoil.superproject.common.web.portshipments.PortShipmentSearchCriteria;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.converters.TankerloadPositionShipmentStatusConverter;
import com.icicall.lukoil.superproject.db.tankers.TankerNamesView;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.NonNull;
import lombok.Value;
import lombok.experimental.FieldDefaults;
import lombok.experimental.FieldNameConstants;
import lombok.val;
import org.jooq.Record;
import org.jooq.Select;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.BARREL;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.KG;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.TON;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.TON_GROSS;
import static com.icicall.lukoil.superproject.common.utils.UomUtils.getConversionRate;
import static com.icicall.lukoil.superproject.db.Tables.CONTRACTS;
import static com.icicall.lukoil.superproject.db.Tables.COUNTERPARTIES;
import static com.icicall.lukoil.superproject.db.Tables.LOADING_INSTRUCTIONS;
import static com.icicall.lukoil.superproject.db.Tables.LOADING_INSTRUCTION_UNLOAD_POINTS;
import static com.icicall.lukoil.superproject.db.Tables.OIL_TYPES;
import static com.icicall.lukoil.superproject.db.Tables.PLAN_BATCHES;
import static com.icicall.lukoil.superproject.db.Tables.ROUTE_NODES;
import static com.icicall.lukoil.superproject.db.Tables.SHIPMENT_CONDITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TANKERLOADS;
import static com.icicall.lukoil.superproject.db.Tables.TANKERLOAD_COMMENTS;
import static com.icicall.lukoil.superproject.db.Tables.TANKERLOAD_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TANKERS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITION_AMOUNTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_TYPES;
import static com.icicall.lukoil.superproject.db.Tables.UNLOAD_POINTS;
import static com.icicall.lukoil.superproject.db.Tables.UOMS;
import static com.icicall.lukoil.superproject.db.portshipments.PortShipmentsQueriesUtils.ACTS_DATA;
import static com.icicall.lukoil.superproject.db.portshipments.PortShipmentsQueriesUtils.DESTINATIONS;
import static com.icicall.lukoil.superproject.db.portshipments.PortShipmentsQueriesUtils.INSTRUCTIONS_DATA;
import static com.icicall.lukoil.superproject.db.portshipments.PortShipmentsQueriesUtils.NOTES;
import static com.icicall.lukoil.superproject.db.portshipments.PortShipmentsQueriesUtils.PLAN_BATCHES_DATA;
import static com.icicall.lukoil.superproject.db.portshipments.PortShipmentsQueriesUtils.SURVEYOR;
import static com.icicall.lukoil.superproject.db.portshipments.PortShipmentsQueriesUtils.SURVEYOR_EN;
import static com.icicall.lukoil.superproject.db.portshipments.PortShipmentsQueriesUtils.TANKERLOAD_POSITION_STATUS;
import static com.icicall.lukoil.superproject.db.portshipments.PortShipmentsQueriesUtils.buildCondition;
import static com.icicall.lukoil.superproject.db.portshipments.PortShipmentsQueriesUtils.buildTankerloadPositionsStatusInfo;
import static com.icicall.lukoil.superproject.db.tankerloads.TankerloadActualLoadingDataView.LOADING_DATE;
import static com.icicall.lukoil.superproject.db.tankerloads.TankerloadActualLoadingDataView.buildActualLoadingDataJoinWithRestrictions;
import static com.icicall.lukoil.superproject.db.tankers.TankerNamesView.getTankerloadDateForTankerName;
import static com.icicall.lukoil.superproject.db.views.CargoTypeRestrictionsViews.getAvailableMtrClassesExpression;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CARGO_TYPE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.TANKER_NAME_ENGLISH;
import static org.jooq.impl.DSL.arrayAgg;
import static org.jooq.impl.DSL.jsonObject;
import static org.jooq.impl.DSL.key;
import static org.jooq.impl.DSL.select;
import static org.jooq.impl.DSL.when;

@Repository
@Transactional(readOnly = true)
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PortShipmentsReportQueryImpl implements PortShipmentsReportQuery {

    Jooq jooq;

    @Override
    public List<PortShipmentReportDto> perform(@NonNull PortShipmentSearchCriteria searchCriteria) {
        String username = searchCriteria.getUsername();

        val availableMtrClasses = getAvailableMtrClassesExpression(username);
        val actualLoadingData = buildActualLoadingDataJoinWithRestrictions(TANKERLOADS.ID, username);
        val tankerName = TankerNamesView.getTankerNameByDate(TANKERS.ID, getTankerloadDateForTankerName(TANKERLOADS));
        val statusInfo = buildTankerloadPositionsStatusInfo();
        val notesData = buildNotesData();
        val actsData = buildActsData();
        val planBatchesData = buildPlanBatchesData();
        val instructionsData = buildInstructionsData();

        val shipmentStatusConverter = new TankerloadPositionShipmentStatusConverter();

        val query = jooq.create()
                .withRecursive(availableMtrClasses)
                .select(ROUTE_NODES.ID,
                        ROUTE_NODES.NAME,
                        ROUTE_NODES.ENGLISH_NAME,
                        TANKERLOADS.LOADING_ORDER_POSITION,
                        TANKERLOADS.SHIPPING_DATE_SINCE,
                        TANKERLOADS.SHIPPING_DATE_TILL,
                        tankerName.field(TANKER_NAME_ENGLISH),
                        TANKERLOADS.PLANNED_GROSS_LOADING_VOLUME,
                        statusInfo.field(TANKERLOAD_POSITION_STATUS),
                        TANKERLOADS.TANKER_FLAG,
                        COUNTERPARTIES.ENGLISH_NAME.as(SURVEYOR_EN),
                        COUNTERPARTIES.NAME.as(SURVEYOR),
                        UNLOAD_POINTS.DESTINATION,
                        notesData.field(NOTES),
                        actsData.field(ACTS_DATA),
                        planBatchesData.field(PLAN_BATCHES_DATA),
                        instructionsData.field(INSTRUCTIONS_DATA))
                .from(TANKERLOADS)
                .join(ROUTE_NODES)
                    .on(TANKERLOADS.DEPARTURE_POINT_ID.eq(ROUTE_NODES.ID))
                .join(availableMtrClasses)
                    .on(availableMtrClasses.field(CARGO_TYPE).eq(CargoType.OIL.name()))
                .leftJoin(TANKERS)
                    .on(TANKERLOADS.TANKER_ID.eq(TANKERS.ID))
                .leftJoin(UNLOAD_POINTS)
                    .on(TANKERLOADS.UNLOAD_POINT_ID.eq(UNLOAD_POINTS.ID))
                .leftJoin(COUNTERPARTIES)
                    .on(TANKERLOADS.SURVEYOR_ID.eq(COUNTERPARTIES.ID))
                .outerApply(actualLoadingData)
                .outerApply(tankerName)
                .outerApply(statusInfo)
                .outerApply(notesData)
                .outerApply(actsData)
                .outerApply(planBatchesData)
                .outerApply(instructionsData)
                .where(buildCondition(searchCriteria, actualLoadingData.field(LOADING_DATE)))
                .orderBy(ROUTE_NODES.ENGLISH_NAME,
                        ROUTE_NODES.NAME,
                        TANKERLOADS.SHIPPING_DATE_SINCE,
                        TANKERLOADS.LOADING_ORDER_POSITION);

        return query.fetch(r -> convert(r,
                notesData,
                actsData,
                planBatchesData,
                instructionsData,
                shipmentStatusConverter));
    }

    private Select<? extends Record> buildNotesData() {
        return select(arrayAgg(TANKERLOAD_COMMENTS.COMMENT).as(NOTES))
                .from(TANKERLOAD_COMMENTS)
                .where(TANKERLOAD_COMMENTS.TANKERLOAD_ID.eq(TANKERLOADS.ID));
    }

    private Select<? extends Record> buildActsData() {
        val convertedPositionAmount =
                when(UOMS.CODE.eq(KG), TRANSSHIPMENT_ACT_POSITIONS.VALUE.multiply(getConversionRate(KG, TON)))
                        .otherwise(TRANSSHIPMENT_ACT_POSITIONS.VALUE);
        val gross = TRANSSHIPMENT_ACT_POSITION_AMOUNTS.as("gross");
        val barrel = TRANSSHIPMENT_ACT_POSITION_AMOUNTS.as("barrel");

        return select(arrayAgg(
                jsonObject(
                        key(ActsData.Fields.date)
                                .value(TRANSSHIPMENT_ACTS.DATE),
                        key(ActsData.Fields.deliveryDate)
                                .value(TRANSSHIPMENT_ACTS.DELIVERY_DATE),
                        key(ActsData.Fields.netVolume)
                                .value(convertedPositionAmount),
                        key(ActsData.Fields.grossVolume)
                                .value(gross.VALUE),
                        key(ActsData.Fields.barrelVolume)
                                .value(barrel.VALUE)))
                .as(ACTS_DATA))
                .from(TRANSSHIPMENT_ACT_POSITIONS)
                .join(TRANSSHIPMENT_ACTS)
                    .on(TRANSSHIPMENT_ACTS.ID.eq(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID))
                .join(TANKERLOAD_POSITIONS)
                    .on(TANKERLOAD_POSITIONS.ID.eq(TRANSSHIPMENT_ACT_POSITIONS.TANKERLOAD_POSITION_ID))
                .join(TRANSSHIPMENT_ACT_TYPES)
                    .on(TRANSSHIPMENT_ACT_TYPES.ID.eq(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_ACT_TYPE_ID))
                .join(SHIPMENT_CONDITIONS)
                    .on(TRANSSHIPMENT_ACTS.SHIPMENT_CONDITION_ID.eq(SHIPMENT_CONDITIONS.ID))
                .join(UOMS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.UOM_ID.eq(UOMS.ID))
                .leftJoin(gross)
                    .on(gross.POSITION_ID.eq(TRANSSHIPMENT_ACT_POSITIONS.ID)
                            .and(gross.UOM_ID.eq(select(UOMS.ID)
                                    .from(UOMS)
                                    .where(UOMS.CODE.eq(TON_GROSS)))))
                .leftJoin(barrel)
                    .on(barrel.POSITION_ID.eq(TRANSSHIPMENT_ACT_POSITIONS.ID)
                            .and(barrel.UOM_ID.eq(select(UOMS.ID)
                                    .from(UOMS)
                                    .where(UOMS.CODE.eq(BARREL)))))
                .where(TANKERLOAD_POSITIONS.TANKERLOAD_ID.eq(TANKERLOADS.ID)
                        .andNot(TRANSSHIPMENT_ACT_POSITIONS.DELETED)
                        .andNot(TANKERLOAD_POSITIONS.DELETED)
                        .and(TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE.eq(ActionType.DISPATCH.name()))
                        .and(SHIPMENT_CONDITIONS.CODE.eq(KsssCodeConstants.ShipmentCondition.SEA)));
    }

    private Select<? extends Record> buildPlanBatchesData() {
        return select(arrayAgg(
                jsonObject(
                        key(PlanBatchData.Fields.oilTypeId)
                                .value(OIL_TYPES.ID),
                        key(PlanBatchData.Fields.oilTypeName)
                                .value(OIL_TYPES.NAME),
                        key(PlanBatchData.Fields.oilTypeEnglishName)
                                .value(OIL_TYPES.ENGLISH_NAME),
                        key(PlanBatchData.Fields.contractId)
                                .value(CONTRACTS.ID),
                        key(PlanBatchData.Fields.contractFullNumber)
                                .value(CONTRACTS.FULL_NUMBER)))
                .as(PLAN_BATCHES_DATA))
                .from(TANKERLOAD_POSITIONS)
                .join(PLAN_BATCHES)
                    .on(PLAN_BATCHES.ID.eq(TANKERLOAD_POSITIONS.PLAN_BATCH_ID))
                .leftJoin(OIL_TYPES)
                    .on(OIL_TYPES.ID.eq(PLAN_BATCHES.OIL_TYPE_ID))
                .leftJoin(CONTRACTS)
                    .on(PLAN_BATCHES.SALES_CONTRACT_ID.eq(CONTRACTS.ID))
                .where(TANKERLOAD_POSITIONS.TANKERLOAD_ID.eq(TANKERLOADS.ID)
                        .andNot(TANKERLOAD_POSITIONS.DELETED))
                .groupBy(TANKERLOAD_POSITIONS.TANKERLOAD_ID);
    }

    private Select<? extends Record> buildInstructionsData() {
        val destinations = buildDestinations();

        return select(arrayAgg(
                jsonObject(
                        key(InstructionData.Fields.buyerName)
                                .value(COUNTERPARTIES.NAME),
                        key(InstructionData.Fields.buyerEnglishName)
                                .value(COUNTERPARTIES.ENGLISH_NAME),
                        key(InstructionData.Fields.charterPartyDate)
                                .value(LOADING_INSTRUCTIONS.CHARTER_PARTY_DATE.cast(String.class)),
                        key(InstructionData.Fields.destinations)
                                .value(destinations.field(DESTINATIONS))))
                .as(INSTRUCTIONS_DATA))
                .from(LOADING_INSTRUCTIONS)
                .join(COUNTERPARTIES)
                    .on(COUNTERPARTIES.ID.eq(LOADING_INSTRUCTIONS.CUSTOMER_ID))
                .outerApply(destinations)
                .where(LOADING_INSTRUCTIONS.TANKERLOAD_ID.eq(TANKERLOADS.ID));
    }

    private Select<? extends Record> buildDestinations() {
        return select(arrayAgg(UNLOAD_POINTS.DESTINATION).as(DESTINATIONS))
                .from(LOADING_INSTRUCTION_UNLOAD_POINTS)
                .join(UNLOAD_POINTS)
                    .on(LOADING_INSTRUCTION_UNLOAD_POINTS.UNLOAD_POINT_ID.eq(UNLOAD_POINTS.ID))
                .where(LOADING_INSTRUCTION_UNLOAD_POINTS.LOADING_INSTRUCTION_ID.eq(LOADING_INSTRUCTIONS.ID));
    }

    private PortShipmentReportDto convert(Record r,
                                          Select<? extends Record> notesData,
                                          Select<? extends Record> actsData,
                                          Select<? extends Record> planBatchesData,
                                          Select<? extends Record> instructionsData,
                                          TankerloadPositionShipmentStatusConverter shipmentStatusConverter) {

        List<String> notes = buildNotes(r, notesData);
        List<PortShipmentReportDto.ActData> acts = buildActs(r, actsData);
        List<PortShipmentReportDto.PlanBatchData> planBatches = buildPlanBatches(r, planBatchesData);
        List<PortShipmentReportDto.InstructionData> instructions = buildInstructions(r, instructionsData);

        return PortShipmentReportDto.builder()
                .port(buildPort(r))
                .position(r.get(TANKERLOADS.LOADING_ORDER_POSITION))
                .shippingDateSince(r.get(TANKERLOADS.SHIPPING_DATE_SINCE))
                .shippingDateTill(r.get(TANKERLOADS.SHIPPING_DATE_TILL))
                .tankerName(r.get(TANKER_NAME_ENGLISH))
                .plannedVolume(r.get(TANKERLOADS.PLANNED_GROSS_LOADING_VOLUME))
                .status(r.get(TANKERLOAD_POSITION_STATUS, shipmentStatusConverter))
                .tankerFlag(r.get(TANKERLOADS.TANKER_FLAG))
                .surveyor(buildSurveyor(r))
                .tankerloadDestination(r.get(UNLOAD_POINTS.DESTINATION))
                .notes(notes)
                .acts(acts)
                .planBatches(planBatches)
                .instructions(instructions)
                .build();
    }

    private PortShipmentGroupItem buildPort(Record r) {
        return PortShipmentGroupItem.builder()
                .id(r.get(ROUTE_NODES.ID))
                .name(r.get(ROUTE_NODES.NAME))
                .englishName(r.get(ROUTE_NODES.ENGLISH_NAME))
                .build();
    }

    private List<String> buildNotes(Record r,
                                    Select<? extends Record> notesData) {
        val notesArray = r.get(notesData.field(NOTES), String[].class);
        return notesArray != null
                ? List.of(notesArray)
                : Collections.emptyList();
    }

    private List<PortShipmentReportDto.ActData> buildActs(Record r,
                                                          Select<? extends Record> actsData) {
        val actsArray = r.get(actsData.field(ACTS_DATA), ActsData[].class);

        if (actsArray != null && actsArray.length > 0) {
            return Arrays.stream(actsArray)
                    .map(a -> {
                        val volumeHolder = PortShipmentReportDto.ActData.VolumeHolder.builder()
                                .netVolume(a.getNetVolume())
                                .grossVolume(a.getGrossVolume())
                                .barrelVolume(a.getBarrelVolume())
                                .build();

                        return PortShipmentReportDto.ActData.builder()
                                .date(a.getDate())
                                .deliveryDate(a.getDeliveryDate())
                                .volumeHolder(volumeHolder)
                                .build();
                    })
                    .collect(Collectors.toList());
        }

        return new ArrayList<>();
    }

    private List<PortShipmentReportDto.PlanBatchData> buildPlanBatches(Record r,
                                                                       Select<? extends Record> planBatchesData) {
        val planBatchesArray = r.get(planBatchesData.field(PLAN_BATCHES_DATA), PlanBatchData[].class);

        if (planBatchesArray != null && planBatchesArray.length > 0) {
            return Arrays.stream(planBatchesArray)
                    .map(p -> {

                        OilTypeDto oilType = null;
                        ContractDto contract = null;
                        if (p.getOilTypeId() != null) {
                            oilType = OilTypeDto.builder()
                                    .id(p.getOilTypeId())
                                    .name(p.getOilTypeName())
                                    .englishName(p.getOilTypeEnglishName())
                                    .build();
                        }

                        if (p.getContractId() != null) {
                            contract = ContractDto.builder()
                                    .id(p.getContractId())
                                    .fullNumber(p.getContractFullNumber())
                                    .build();
                        }

                        return PortShipmentReportDto.PlanBatchData.builder()
                                .oilType(oilType)
                                .contract(contract)
                                .build();
                    })
                    .collect(Collectors.toList());
        }

        return new ArrayList<>();
    }

    private List<PortShipmentReportDto.InstructionData> buildInstructions(Record r,
                                                                          Select<? extends Record> instructionsData) {
        val instructionsArray = r.get(instructionsData.field(INSTRUCTIONS_DATA), InstructionData[].class);

        if (instructionsArray != null && instructionsArray.length > 0) {
            return Arrays.stream(instructionsArray)
                    .map(i -> {
                        CounterpartyDto buyer = CounterpartyDto.builder()
                                .name(i.getBuyerName())
                                .englishName(i.getBuyerEnglishName())
                                .build();

                        return PortShipmentReportDto.InstructionData.builder()
                                .buyer(buyer)
                                .charterPartyDate(i.getCharterPartyDate())
                                .destinations(i.getDestinations())
                                .build();
                    })
                    .collect(Collectors.toList());
        }

        return new ArrayList<>();
    }

    private CounterpartyDto buildSurveyor(Record r) {
        return CounterpartyDto.builder()
                .name(r.get(SURVEYOR))
                .englishName(r.get(SURVEYOR_EN))
                .build();
    }

    @Value
    @FieldNameConstants
    private static class ActsData {
        String date;
        String deliveryDate;
        BigDecimal netVolume;
        BigDecimal grossVolume;
        BigDecimal barrelVolume;

        LocalDate getDate() {
            return DateUtils.parse(date);
        }

        LocalDate getDeliveryDate() {
            return DateUtils.parse(deliveryDate);
        }
    }

    @Value
    @FieldNameConstants
    private static class PlanBatchData {
        UUID oilTypeId;
        String oilTypeName;
        String oilTypeEnglishName;
        UUID contractId;
        String contractFullNumber;
    }

    @Value
    @FieldNameConstants
    private static class InstructionData {
        String buyerName;
        String buyerEnglishName;
        List<String> destinations;
        String charterPartyDate;

        LocalDate getCharterPartyDate() {
            return DateUtils.parse(charterPartyDate);
        }
    }
}
