package com.icicall.lukoil.superproject.db.tankerloads;

import com.icicall.lukoil.superproject.application.tankerloads.TankerloadPrintedFormQuery;
import com.icicall.lukoil.superproject.common.DocumentInfo;
import com.icicall.lukoil.superproject.common.DocumentInfoImpl;
import com.icicall.lukoil.superproject.common.tankers.TankerDto;
import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingStatus;
import com.icicall.lukoil.superproject.common.web.tankerloads.SearchCriteria;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPrintedFormDto;
import com.icicall.lukoil.superproject.common.web.utils.NameHolder;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.converters.CargoTypeConverter;
import com.icicall.lukoil.superproject.db.tankers.TankerNamesView;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.Value;
import lombok.experimental.FieldDefaults;
import lombok.experimental.FieldNameConstants;
import lombok.val;
import org.jooq.Condition;
import org.jooq.Field;
import org.jooq.JSONB;
import org.jooq.Record;
import org.jooq.Select;
import org.springframework.data.util.Pair;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.BARREL;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.KG;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.TON;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.TON_GROSS;
import static com.icicall.lukoil.superproject.common.utils.DateUtils.convertToDate;
import static com.icicall.lukoil.superproject.common.utils.UomUtils.getConversionRate;
import static com.icicall.lukoil.superproject.db.Tables.CONTRACTS;
import static com.icicall.lukoil.superproject.db.Tables.COUNTERPARTIES;
import static com.icicall.lukoil.superproject.db.Tables.LOADING_INSTRUCTIONS;
import static com.icicall.lukoil.superproject.db.Tables.MATERIAL_TECHNICAL_RESOURCES;
import static com.icicall.lukoil.superproject.db.Tables.OIL_TYPES;
import static com.icicall.lukoil.superproject.db.Tables.PLAN_BATCHES;
import static com.icicall.lukoil.superproject.db.Tables.ROUTE_NODES;
import static com.icicall.lukoil.superproject.db.Tables.SHIPPING_DOCUMENTS;
import static com.icicall.lukoil.superproject.db.Tables.TANKERLOADS;
import static com.icicall.lukoil.superproject.db.Tables.TANKERLOAD_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TANKERS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITION_AMOUNTS;
import static com.icicall.lukoil.superproject.db.Tables.UNLOAD_POINTS;
import static com.icicall.lukoil.superproject.db.Tables.UOMS;
import static com.icicall.lukoil.superproject.db.contracts.ContractsUtils.getContractNumberField;
import static com.icicall.lukoil.superproject.db.tankerloads.TankerloadActualLoadingDataView.LOADING_DATE;
import static com.icicall.lukoil.superproject.db.tankerloads.TankerloadActualLoadingDataView.buildActualLoadingDataJoin;
import static com.icicall.lukoil.superproject.db.tankerloads.TankerloadLoadingInfoQueryUtils.ActsData;
import static com.icicall.lukoil.superproject.db.tankerloads.TankerloadLoadingInfoQueryUtils.buildActsSelection;
import static com.icicall.lukoil.superproject.db.tankerloads.TankerloadLoadingInfoQueryUtils.buildInstructionsCondition;
import static com.icicall.lukoil.superproject.db.tankerloads.TankerloadLoadingInfoQueryUtils.summarizeVolumeData;
import static com.icicall.lukoil.superproject.db.tankerloads.TankerloadsInfoView.CARGO_NAMES;
import static com.icicall.lukoil.superproject.db.tankerloads.TankerloadsInfoView.buildCargoFromTankerloadPositions;
import static com.icicall.lukoil.superproject.db.tankerloads.TankerloadsInfoView.buildCargoNames;
import static com.icicall.lukoil.superproject.db.tankerloads.TankerloadsInfoView.buildContractCustomers;
import static com.icicall.lukoil.superproject.db.tankerloads.TankerloadsInfoView.buildContractNumbers;
import static com.icicall.lukoil.superproject.db.tankerloads.TankerloadsInfoView.buildDestinations;
import static com.icicall.lukoil.superproject.db.tankerloads.TankerloadsInfoView.buildPositionBasedContracts;
import static com.icicall.lukoil.superproject.db.tankerloads.TankerloadsInfoView.buildSurveyor;
import static com.icicall.lukoil.superproject.db.tankers.TankerNamesView.getTankerloadDateForTankerName;
import static com.icicall.lukoil.superproject.db.views.CargoTypeRestrictionsViews.buildUniqueUserCargoTypeRestrictions;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CARGO_TYPE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.TANKER_NAME_ENGLISH;
import static org.jooq.impl.DSL.arrayAgg;
import static org.jooq.impl.DSL.cardinality;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.jsonObject;
import static org.jooq.impl.DSL.key;
import static org.jooq.impl.DSL.select;
import static org.jooq.impl.DSL.when;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TankerloadsPrintedFormQueryImpl implements TankerloadPrintedFormQuery {
    Jooq jooq;

    @Override
    public List<TankerloadPrintedFormDto> perform(SearchCriteria searchCriteria) {
        val availableCargoTypes = buildUniqueUserCargoTypeRestrictions(searchCriteria.getUsername());
        val actualLoadingData = buildActualLoadingDataJoin(TANKERLOADS.ID);
        val tankerName = TankerNamesView.getTankerNameByDate(TANKERS.ID, getTankerloadDateForTankerName(TANKERLOADS));
        val cargoNames = buildCargoFromTankerloadPositions(TANKERLOADS);
        val transshipmentActsDataField = field("transshipment_acts_data", JSONB[].class);
        val transshipmentActsData = buildActsData(transshipmentActsDataField, searchCriteria);
        val planBatchesDataField = field("plan_batches_data", JSONB[].class);
        val planBatchesData = buildPlanBatchesData(planBatchesDataField);
        val instructionsDataField = field("instructions_data", JSONB[].class);
        val instructionsData = buildInstructionsData(instructionsDataField, searchCriteria);
        val contractDataField = field("contract_data", JSONB.class);
        val contracts = buildContractData(contractDataField, TANKERLOADS.ID);

        return jooq.create()
            .select(TANKERLOADS.ID,
                    TANKERLOADS.CARGO_TYPE,
                    TANKERLOADS.DELETED,
                    ROUTE_NODES.NAME,
                    ROUTE_NODES.ENGLISH_NAME,
                    TANKERLOADS.LOADING_ORDER_POSITION,
                    TANKERLOADS.BERTH,
                    TANKERLOADS.SHIPPING_DATE_SINCE,
                    TANKERLOADS.SHIPPING_DATE_TILL,
                    actualLoadingData.field(LOADING_DATE),
                    tankerName.field(TANKER_NAME_ENGLISH),
                    TANKERS.IMO,
                    TANKERS.MMSI,
                    TANKERLOADS.TANKER_FLAG,
                    TANKERLOADS.PLANNED_GROSS_LOADING_VOLUME,
                    TANKERLOADS.PLANNED_NET_LOADING_VOLUME,
                    COUNTERPARTIES.NAME,
                    COUNTERPARTIES.ENGLISH_NAME,
                    transshipmentActsDataField,
                    planBatchesDataField,
                    instructionsDataField,
                    contractDataField,
                    cargoNames.field(CARGO_NAMES),
                    UNLOAD_POINTS.DESTINATION)
            .from(TANKERLOADS)
            .join(availableCargoTypes)
                .on(TANKERLOADS.CARGO_TYPE.eq(availableCargoTypes.field(CARGO_TYPE)))
            .join(ROUTE_NODES)
                .on(TANKERLOADS.DEPARTURE_POINT_ID.eq(ROUTE_NODES.ID))
            .leftJoin(TANKERS)
                .on(TANKERLOADS.TANKER_ID.eq(TANKERS.ID))
            .leftJoin(COUNTERPARTIES)
                .on(TANKERLOADS.SURVEYOR_ID.eq(COUNTERPARTIES.ID))
            .leftJoin(UNLOAD_POINTS)
                .on(TANKERLOADS.UNLOAD_POINT_ID.eq(UNLOAD_POINTS.ID))
            .outerApply(actualLoadingData)
            .outerApply(tankerName)
            .outerApply(transshipmentActsData)
            .outerApply(planBatchesData)
            .outerApply(instructionsData)
            .outerApply(cargoNames)
            .outerApply(contracts)
            .where(buildCondition(searchCriteria,
                    actualLoadingData,
                    transshipmentActsDataField,
                    instructionsDataField,
                    TANKERLOADS.ID))
            .fetch(r -> {
                TankerDto tanker = TankerDto.builder()
                        .englishName(r.get(tankerName.field(TANKER_NAME_ENGLISH)))
                        .imo(r.get(TANKERS.IMO))
                        .mmsi(r.get(TANKERS.MMSI))
                        .build();

                Date actualLoadingDate = convertToDate(r.get(actualLoadingData.field(LOADING_DATE)));
                LoadingStatus loadingStatus = actualLoadingDate == null
                        ? LoadingStatus.AWAITING
                        : LoadingStatus.LOADED;

                return TankerloadPrintedFormDto.builder()
                    .tankerloadId(r.get(TANKERLOADS.ID))
                    .cargoType(r.get(TANKERLOADS.CARGO_TYPE, new CargoTypeConverter()))
                    .deleted(r.get(TANKERLOADS.DELETED))
                    .loadingStatus(loadingStatus)
                    .departurePoint(new NameHolder(r.get(ROUTE_NODES.NAME), r.get(ROUTE_NODES.ENGLISH_NAME)))
                    .loadingOrderPosition(r.get(TANKERLOADS.LOADING_ORDER_POSITION))
                    .berth(r.get(TANKERLOADS.BERTH))
                    .shippingDateSince(convertToDate(r.get(TANKERLOADS.SHIPPING_DATE_SINCE)))
                    .shippingDateTill(convertToDate(r.get(TANKERLOADS.SHIPPING_DATE_TILL)))
                    .actualLoadingDate(actualLoadingDate)
                    .tankerName(tanker.getDisplayName())
                    .tankerFlag(r.get(TANKERLOADS.TANKER_FLAG))
                    .plannedGrossVolume(r.get(TANKERLOADS.PLANNED_GROSS_LOADING_VOLUME))
                    .plannedNetVolume(r.get(TANKERLOADS.PLANNED_NET_LOADING_VOLUME))
                    .shippedGrossVolume(summarizeVolumeData(r, transshipmentActsDataField, ActsData::getGrossVolume))
                    .shippedNetVolume(summarizeVolumeData(r, transshipmentActsDataField, ActsData::getNetVolume))
                    .shippedBarrels(summarizeVolumeData(r, transshipmentActsDataField, ActsData::getBarrelVolume))
                    .surveyor(buildSurveyor(r, COUNTERPARTIES))
                    .transshipmentActs(buildTransshipmentActs(r, transshipmentActsDataField))
                    .planBatches(buildPlanBatches(r, planBatchesDataField))
                    .instructions(buildInstructions(r, instructionsDataField))
                    .cargoNames(buildCargoNames(r))
                    .unloadPoint(r.get(UNLOAD_POINTS.DESTINATION))
                    .positionContractNumbers(buildContractNumbers(r, contractDataField))
                    .positionCustomers(buildContractCustomers(r, contractDataField))
                    .build();
            });
    }

    private Select<? extends Record> buildActsData(@NonNull Field<JSONB[]> transshipmentActsDataField,
                                                   @NonNull SearchCriteria searchCriteria) {

        val convertedPositionAmount =
                when(UOMS.CODE.eq(KG), TRANSSHIPMENT_ACT_POSITIONS.VALUE.multiply(getConversionRate(KG, TON)))
                        .otherwise(TRANSSHIPMENT_ACT_POSITIONS.VALUE);
        val gross = TRANSSHIPMENT_ACT_POSITION_AMOUNTS.as("gross");
        val grossJoinCondition = gross.POSITION_ID.eq(TRANSSHIPMENT_ACT_POSITIONS.ID)
                .and(gross.UOM_ID.eq(select(UOMS.ID)
                        .from(UOMS)
                        .where(UOMS.CODE.eq(TON_GROSS))));
        val barrel = TRANSSHIPMENT_ACT_POSITION_AMOUNTS.as("barrel");
        val barrelJoinCondition = barrel.POSITION_ID.eq(TRANSSHIPMENT_ACT_POSITIONS.ID)
                .and(barrel.UOM_ID.eq(select(UOMS.ID)
                        .from(UOMS)
                        .where(UOMS.CODE.eq(BARREL))));
        val actsDataField = arrayAgg(
                jsonObject(
                        key(ActsData.Fields.number).value(TRANSSHIPMENT_ACTS.NUMBER),
                        key(ActsData.Fields.date).value(TRANSSHIPMENT_ACTS.DATE),
                        key(ActsData.Fields.netVolume).value(convertedPositionAmount),
                        key(ActsData.Fields.grossVolume).value(gross.VALUE),
                        key(ActsData.Fields.barrelVolume).value(barrel.VALUE)))
                .as(transshipmentActsDataField);

        return buildActsSelection(actsDataField,
                false,
                TANKERLOAD_POSITIONS.TANKERLOAD_ID.eq(TANKERLOADS.ID),
                List.of(Pair.of(gross, grossJoinCondition), Pair.of(barrel, barrelJoinCondition)),
                searchCriteria);
    }

    private Select<? extends Record> buildPlanBatchesData(Field<JSONB[]> planBatchesDataField) {
        return select(arrayAgg(
                jsonObject(
                        key(PlanBatchData.Fields.planBatchId)
                                .value(PLAN_BATCHES.ID),
                        key(PlanBatchData.Fields.contracts)
                                .value(getContractNumberField(CONTRACTS)),
                        key(PlanBatchData.Fields.routeTelegramNumber)
                                .value(SHIPPING_DOCUMENTS.ROUTE_TELEGRAM_NUMBER)))
                .as(planBatchesDataField))
                .from(TANKERLOAD_POSITIONS)
                .join(PLAN_BATCHES)
                    .on(PLAN_BATCHES.ID.eq(TANKERLOAD_POSITIONS.PLAN_BATCH_ID))
                .join(MATERIAL_TECHNICAL_RESOURCES)
                    .on(TANKERLOAD_POSITIONS.MATERIAL_ID.eq(MATERIAL_TECHNICAL_RESOURCES.ID))
                .leftJoin(CONTRACTS)
                    .on(PLAN_BATCHES.SALES_CONTRACT_ID.eq(CONTRACTS.ID))
                .leftJoin(SHIPPING_DOCUMENTS)
                    .on(SHIPPING_DOCUMENTS.PLAN_BATCH_ID.eq(PLAN_BATCHES.ID))
                .leftJoin(OIL_TYPES)
                    .on(PLAN_BATCHES.OIL_TYPE_ID.eq(OIL_TYPES.ID))
                .where(TANKERLOAD_POSITIONS.TANKERLOAD_ID.eq(TANKERLOADS.ID)
                        .andNot(TANKERLOAD_POSITIONS.DELETED))
                .groupBy(TANKERLOAD_POSITIONS.TANKERLOAD_ID);
    }

    private Select<? extends Record> buildInstructionsData(@NonNull Field<JSONB[]> instructionsDataField,
                                                           @NonNull SearchCriteria searchCriteria) {

        val destinationsField = field("destinations", String.class);
        val destinations = buildDestinations(destinationsField, LOADING_INSTRUCTIONS.ID);

        return select(arrayAgg(
                jsonObject(
                        key(InstructionData.Fields.number)
                                .value(LOADING_INSTRUCTIONS.NUMBER),
                        key(InstructionData.Fields.creationDate)
                                .value(LOADING_INSTRUCTIONS.CREATION_DATE.cast(String.class)),
                        key(InstructionData.Fields.charterPartyDate)
                                .value(LOADING_INSTRUCTIONS.CHARTER_PARTY_DATE.cast(String.class)),
                        key(InstructionData.Fields.buyerName)
                                .value(COUNTERPARTIES.NAME),
                        key(InstructionData.Fields.buyerEnglishName)
                                .value(COUNTERPARTIES.ENGLISH_NAME),
                        key(InstructionData.Fields.unloadPoints)
                                .value(destinations.field(destinationsField))))
                .as(instructionsDataField))
                .from(LOADING_INSTRUCTIONS)
                .join(COUNTERPARTIES)
                    .on(COUNTERPARTIES.ID.eq(LOADING_INSTRUCTIONS.CUSTOMER_ID))
                .outerApply(destinations)
                .where(buildInstructionsCondition(searchCriteria, LOADING_INSTRUCTIONS.ID));
    }

    private Select<? extends Record> buildContractData(Field<JSONB> contractDataField,
                                                       Field<UUID> tankerloadId) {

        return select(buildPositionBasedContracts(tankerloadId).asField()
                .as(contractDataField));
    }

    private Condition buildCondition(@NonNull SearchCriteria searchCriteria,
                                     @NonNull Select<? extends Record> actualLoadingData,
                                     @NonNull Field<JSONB[]> transshipmentActsDataField,
                                     @NonNull Field<JSONB[]> instructionsDataField,
                                     @NonNull Field<UUID> tankerloadId) {

        Condition condition = TankerloadsInfoView.buildCondition(searchCriteria, actualLoadingData, tankerloadId);

        if (searchCriteria.getShipDateSince() != null
                || searchCriteria.getShipDateTill() != null
                || searchCriteria.getBillOfLadingDateSince() != null
                || searchCriteria.getBillOfLadingDateTill() != null) {

            condition = condition.and(cardinality(transshipmentActsDataField).gt(0));
        }

        if (searchCriteria.getCharterPartyDateSince() != null
                || searchCriteria.getCharterPartyDateTill() != null) {

            condition = condition.and(cardinality(instructionsDataField).gt(0));
        }

        return condition;
    }

    private List<DocumentInfo> buildTransshipmentActs(
            Record r,
            Field<JSONB[]> transshipmentActsDataField) {

        val transshipmentActsArray = r.get(transshipmentActsDataField, ActsData[].class);

        if (transshipmentActsArray != null && transshipmentActsArray.length > 0) {
            return Arrays.stream(transshipmentActsArray)
                    .map(t -> new DocumentInfoImpl(t.getNumber(), t.getDate()))
                    .collect(Collectors.toList());
        }

        return new ArrayList<>();
    }

    private List<TankerloadPrintedFormDto.PlanBatchData> buildPlanBatches(Record r,
                                                                          Field<JSONB[]> planBatchesDataField) {
        val planBatchesArray = r.get(planBatchesDataField, PlanBatchData[].class);

        if (planBatchesArray != null && planBatchesArray.length > 0) {
            return Arrays.stream(planBatchesArray)
                    .map(p -> TankerloadPrintedFormDto.PlanBatchData.builder()
                            .planBatchId(p.getPlanBatchId())
                            .contracts(p.getContracts())
                            .routeTelegramNumber(p.getRouteTelegramNumber())
                            .build())
                    .collect(Collectors.toList());
        }

        return new ArrayList<>();
    }

    private List<TankerloadPrintedFormDto.InstructionData> buildInstructions(Record r,
                                                                             Field<JSONB[]> instructionsDataField) {
        val instructionsArray = r.get(instructionsDataField, InstructionData[].class);

        if (instructionsArray != null && instructionsArray.length > 0) {
            return Arrays.stream(instructionsArray)
                    .sorted(Comparator.comparing(InstructionData::getCreationDate)
                            .thenComparing(InstructionData::getNumber))
                    .map(i -> TankerloadPrintedFormDto.InstructionData.builder()
                            .number(i.getNumber())
                            .charterPartyDate(i.getCharterPartyDate())
                            .buyer(new NameHolder(i.getBuyerName(), i.getBuyerEnglishName()))
                            .unloadPoints(i.getUnloadPoints())
                            .build())
                    .collect(Collectors.toList());
        }

        return new ArrayList<>();
    }

    @Value
    @FieldNameConstants
    private static class InstructionData {
        String number;
        String creationDate;
        String charterPartyDate;
        String buyerName;
        String buyerEnglishName;
        List<String> unloadPoints;

        LocalDate getCreationDate() {
            return DateUtils.parse(creationDate);
        }

        LocalDate getCharterPartyDate() {
            return DateUtils.parse(charterPartyDate);
        }
    }

    @Value
    @FieldNameConstants
    private static class PlanBatchData {
        Integer planBatchId;
        String contracts;
        String routeTelegramNumber;
    }
}
