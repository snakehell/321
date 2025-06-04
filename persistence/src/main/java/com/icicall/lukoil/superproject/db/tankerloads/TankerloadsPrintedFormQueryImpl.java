package com.icicall.lukoil.superproject.db.tankerloads;

import com.icicall.lukoil.superproject.application.tankerloads.TankerloadPrintedFormQuery;
import com.icicall.lukoil.superproject.common.tankers.TankerDto;
import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActContent;
import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingStatus;
import com.icicall.lukoil.superproject.common.web.tankerloads.SearchCriteria;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPrintedFormDto;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.converters.CargoTypeConverter;
import com.icicall.lukoil.superproject.db.tankers.TankerNamesView;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.Value;
import lombok.experimental.FieldDefaults;
import lombok.experimental.FieldNameConstants;
import lombok.val;
import org.jooq.Field;
import org.jooq.JSONB;
import org.jooq.Record;
import org.jooq.Select;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.utils.DateUtils.convertToDate;
import static com.icicall.lukoil.superproject.db.SeparatePattern.PRINTED_FORM_NEXT_LINE;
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
import static com.icicall.lukoil.superproject.db.contracts.ContractsUtils.getContractNumberField;
import static com.icicall.lukoil.superproject.db.tankerloads.TankerloadActualLoadingDataView.LOADING_DATE;
import static com.icicall.lukoil.superproject.db.tankerloads.TankerloadActualLoadingDataView.SHIPPED_VOLUME;
import static com.icicall.lukoil.superproject.db.tankerloads.TankerloadActualLoadingDataView.buildActualLoadingDataJoin;
import static com.icicall.lukoil.superproject.db.tankerloads.TankerloadsInfoView.CARGO_NAME;
import static com.icicall.lukoil.superproject.db.tankerloads.TankerloadsInfoView.buildCargoFromTankerloadPositions;
import static com.icicall.lukoil.superproject.db.tankerloads.TankerloadsInfoView.buildCondition;
import static com.icicall.lukoil.superproject.db.tankerloads.TankerloadsInfoView.buildDestinations;
import static com.icicall.lukoil.superproject.db.tankers.TankerNamesView.getTankerloadDateForTankerName;
import static com.icicall.lukoil.superproject.db.views.CargoTypeRestrictionsViews.buildUniqueUserCargoTypeRestrictions;
import static com.icicall.lukoil.superproject.db.views.JooqFields.BARREL_VOLUME;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CARGO_TYPE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.MASS_GROSS;
import static com.icicall.lukoil.superproject.db.views.JooqFields.TANKER_NAME_ENGLISH;
import static org.jooq.impl.DSL.arrayAgg;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.jsonObject;
import static org.jooq.impl.DSL.key;
import static org.jooq.impl.DSL.select;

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
        val cargoNames = buildCargoFromTankerloadPositions(PRINTED_FORM_NEXT_LINE, TANKERLOADS);
        val transshipmentActsDataField = field("transshipment_acts_data", JSONB[].class);
        val transshipmentActsData = buildTransshipmentActsData(transshipmentActsDataField);
        val planBatchesDataField = field("plan_batches_data", JSONB[].class);
        val planBatchesData = buildPlanBatchesData(planBatchesDataField);
        val instructionsDataField = field("instructions_data", JSONB[].class);
        val instructionsData = buildInstructionsData(instructionsDataField);

        return jooq.create()
            .select(TANKERLOADS.ID,
                    TANKERLOADS.CARGO_TYPE,
                    TANKERLOADS.DELETED,
                    ROUTE_NODES.NAME,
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
                    actualLoadingData.field(MASS_GROSS),
                    actualLoadingData.field(SHIPPED_VOLUME),
                    actualLoadingData.field(BARREL_VOLUME),
                    COUNTERPARTIES.NAME,
                    transshipmentActsDataField,
                    planBatchesDataField,
                    instructionsDataField,
                    cargoNames.field(CARGO_NAME))
            .from(TANKERLOADS)
            .join(availableCargoTypes)
                .on(TANKERLOADS.CARGO_TYPE.eq(availableCargoTypes.field(CARGO_TYPE)))
            .join(ROUTE_NODES)
                .on(TANKERLOADS.DEPARTURE_POINT_ID.eq(ROUTE_NODES.ID))
            .leftJoin(TANKERS)
                .on(TANKERLOADS.TANKER_ID.eq(TANKERS.ID))
            .leftJoin(COUNTERPARTIES)
                .on(TANKERLOADS.SURVEYOR_ID.eq(COUNTERPARTIES.ID))
            .outerApply(actualLoadingData)
            .outerApply(tankerName)
            .outerApply(transshipmentActsData)
            .outerApply(planBatchesData)
            .outerApply(instructionsData)
            .outerApply(cargoNames)
            .where(buildCondition(searchCriteria, actualLoadingData))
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
                    .departurePointName(r.get(ROUTE_NODES.NAME))
                    .loadingOrderPosition(r.get(TANKERLOADS.LOADING_ORDER_POSITION))
                    .berth(r.get(TANKERLOADS.BERTH))
                    .shippingDateSince(convertToDate(r.get(TANKERLOADS.SHIPPING_DATE_SINCE)))
                    .shippingDateTill(convertToDate(r.get(TANKERLOADS.SHIPPING_DATE_TILL)))
                    .actualLoadingDate(actualLoadingDate)
                    .tankerName(tanker.getDisplayName())
                    .tankerFlag(r.get(TANKERLOADS.TANKER_FLAG))
                    .plannedGrossVolume(r.get(TANKERLOADS.PLANNED_GROSS_LOADING_VOLUME))
                    .plannedNetVolume(r.get(TANKERLOADS.PLANNED_NET_LOADING_VOLUME))
                    .shippedGrossVolume(r.get(actualLoadingData.field(MASS_GROSS)))
                    .shippedNetVolume(r.get(actualLoadingData.field(SHIPPED_VOLUME)))
                    .shippedBarrels(r.get(actualLoadingData.field(BARREL_VOLUME)))
                    .surveyorName(r.get(COUNTERPARTIES.NAME))
                    .transshipmentActs(buildTransshipmentActs(r, transshipmentActsDataField))
                    .planBatches(buildPlanBatches(r, planBatchesDataField))
                    .instructions(buildInstructions(r, instructionsDataField))
                    .cargo(r.get(cargoNames.field(CARGO_NAME)))
                    .build();
            });
    }

    private Select<? extends Record> buildTransshipmentActsData(Field<JSONB[]> transshipmentActsDataField) {
        return select(arrayAgg(
                jsonObject(
                        key(TransshipmentActsData.Fields.number)
                                .value(TRANSSHIPMENT_ACTS.NUMBER),
                        key(TransshipmentActsData.Fields.date)
                                .value(TRANSSHIPMENT_ACTS.DATE.cast(String.class))))
                .as(transshipmentActsDataField))
                .from(TRANSSHIPMENT_ACTS)
                .join(TRANSSHIPMENT_ACT_POSITIONS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(TRANSSHIPMENT_ACTS.ID))
                .join(TANKERLOAD_POSITIONS)
                    .on(TANKERLOAD_POSITIONS.ID.eq(TRANSSHIPMENT_ACT_POSITIONS.TANKERLOAD_POSITION_ID))
                .where(TANKERLOAD_POSITIONS.TANKERLOAD_ID.eq(TANKERLOADS.ID)
                        .andNot(TRANSSHIPMENT_ACT_POSITIONS.DELETED));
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

    private Select<? extends Record> buildInstructionsData(Field<JSONB[]> instructionsDataField) {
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
                        key(InstructionData.Fields.unloadPoints)
                                .value(destinations.field(destinationsField))))
                .as(instructionsDataField))
                .from(LOADING_INSTRUCTIONS)
                .join(COUNTERPARTIES)
                    .on(COUNTERPARTIES.ID.eq(LOADING_INSTRUCTIONS.CUSTOMER_ID))
                .outerApply(destinations)
                .where(LOADING_INSTRUCTIONS.TANKERLOAD_ID.eq(TANKERLOADS.ID));
    }

    private List<TransshipmentActContent> buildTransshipmentActs(
            Record r,
            Field<JSONB[]> transshipmentActsDataField) {

        val transshipmentActsArray = r.get(transshipmentActsDataField, TransshipmentActsData[].class);

        if (transshipmentActsArray != null && transshipmentActsArray.length > 0) {
            return Arrays.stream(transshipmentActsArray)
                    .map(t -> new TransshipmentActContent() {
                        @Override
                        public String getNumber() {
                            return t.getNumber();
                        }

                        @Override
                        public LocalDate getDate() {
                            return t.getDate();
                        }
                    })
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
                            .buyerName(i.getBuyerName())
                            .unloadPoints(i.getUnloadPoints())
                            .build())
                    .collect(Collectors.toList());
        }

        return new ArrayList<>();
    }

    @Value
    @FieldNameConstants
    private static class TransshipmentActsData {
        String number;
        String date;

        LocalDate getDate() {
            return DateUtils.parse(date);
        }
    }

    @Value
    @FieldNameConstants
    private static class InstructionData {
        String number;
        String creationDate;
        String charterPartyDate;
        String buyerName;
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
