package com.icicall.lukoil.superproject.db.portshipments;

import com.icicall.lukoil.superproject.application.portshipments.PortShipmentsQuery;
import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.common.contracts.ContractDto;
import com.icicall.lukoil.superproject.common.oiltypes.OilTypeDto;
import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.portshipments.PortShipmentDto;
import com.icicall.lukoil.superproject.common.web.portshipments.PortShipmentGroupItem;
import com.icicall.lukoil.superproject.common.web.portshipments.PortShipmentSearchCriteria;
import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingStatus;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.Routines;
import com.icicall.lukoil.superproject.db.converters.TankerloadPositionShipmentStatusConverter;
import com.icicall.lukoil.superproject.db.tankers.TankerNamesView;
import com.icicall.lukoil.superproject.db.utils.QueryUtils;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.NonNull;
import lombok.Value;
import lombok.experimental.FieldDefaults;
import lombok.experimental.FieldNameConstants;
import lombok.val;
import org.jooq.Condition;
import org.jooq.Field;
import org.jooq.JSON;
import org.jooq.Record;
import org.jooq.Select;
import org.jooq.Table;
import org.springframework.data.util.Pair;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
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
import static com.icicall.lukoil.superproject.db.tankerloads.TankerloadActualLoadingDataView.LOADING_DATE;
import static com.icicall.lukoil.superproject.db.tankerloads.TankerloadActualLoadingDataView.MAX_ACT_DATE;
import static com.icicall.lukoil.superproject.db.tankerloads.TankerloadActualLoadingDataView.buildActualLoadingDataJoinWithRestrictions;
import static com.icicall.lukoil.superproject.db.tankerloads.TankerloadsInfoView.addUnloadPointsCondition;
import static com.icicall.lukoil.superproject.db.tankerloads.TankerloadsInfoView.buildDestinations;
import static com.icicall.lukoil.superproject.db.tankers.TankerNamesView.getTankerloadDateForTankerName;
import static com.icicall.lukoil.superproject.db.utils.QueryUtils.getLastDayOfMonthForYearMonth;
import static com.icicall.lukoil.superproject.db.views.CargoTypeRestrictionsViews.getAvailableMtrClassesExpression;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CARGO_TYPE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.TANKER_NAME_ENGLISH;
import static org.jooq.impl.DSL.array;
import static org.jooq.impl.DSL.arrayAgg;
import static org.jooq.impl.DSL.arrayAggDistinct;
import static org.jooq.impl.DSL.cardinality;
import static org.jooq.impl.DSL.coalesce;
import static org.jooq.impl.DSL.exists;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.greatest;
import static org.jooq.impl.DSL.inline;
import static org.jooq.impl.DSL.jsonObject;
import static org.jooq.impl.DSL.key;
import static org.jooq.impl.DSL.least;
import static org.jooq.impl.DSL.min;
import static org.jooq.impl.DSL.noCondition;
import static org.jooq.impl.DSL.select;
import static org.jooq.impl.DSL.selectDistinct;
import static org.jooq.impl.DSL.selectOne;
import static org.jooq.impl.DSL.when;

@Repository
@Transactional(readOnly = true)
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PortShipmentsQueryImpl implements PortShipmentsQuery {

    private static final Field<String> TANKERLOAD_POSITION_STATUS = field("tankerload_position_status", String.class);
    private static final Field<String> NOTES = field("notes", String.class);
    private static final Field<Object[]> ACTS_DATA = field("acts_data", Object[].class);
    private static final Field<JSON> PLAN_BATCHES_DATA = field("plan_batches_data", JSON.class);
    private static final Field<Object[]> INSTRUCTIONS_DATA = field("instructions_data", Object[].class);

    Jooq jooq;

    @Override
    public List<PortShipmentDto> perform(@NonNull PortShipmentSearchCriteria searchCriteria) {
        String username = searchCriteria.getUsername();

        val availableMtrClasses = getAvailableMtrClassesExpression(username);
        val actualLoadingData = buildActualLoadingDataJoinWithRestrictions(TANKERLOADS.ID, username);
        val tankerName = TankerNamesView.getTankerNameByDate(TANKERS.ID, getTankerloadDateForTankerName(TANKERLOADS));
        val statusInfo = buildTankerloadPositionsStatusInfo();
        val notesData = buildNotesData();
        val actsData = buildActsData(searchCriteria);
        val planBatchesData = buildPlanBatchesData();
        val instructionsData = buildInstructionsData(searchCriteria);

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
                        COUNTERPARTIES.ENGLISH_NAME,
                        COUNTERPARTIES.NAME,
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
                .where(buildCondition(searchCriteria,
                        actualLoadingData.field(LOADING_DATE),
                        actualLoadingData.field(MAX_ACT_DATE),
                        actsData,
                        instructionsData,
                        TANKERLOADS.ID))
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

    private Condition buildCondition(@NonNull PortShipmentSearchCriteria searchCriteria,
                                     @NonNull Field<LocalDate> loadingDate,
                                     @NonNull Field<LocalDate> maxActDate,
                                     @NonNull Select<? extends Record> actsData,
                                     @NonNull Select<? extends Record> instructionsData,
                                     @NonNull Field<UUID> tankerloadId) {

        Condition condition = TANKERLOADS.CARGO_TYPE.eq(CargoType.OIL.name())
                .and(TANKERLOADS.DELETED.isFalse())
                .and(buildDateCondition(searchCriteria, loadingDate, maxActDate));

        if (searchCriteria.getPort() != null) {
            condition = condition.and(TANKERLOADS.DEPARTURE_POINT_ID.eq(searchCriteria.getPort().getId()));
        }

        if (searchCriteria.getLoadingStatus() != null) {
            if (searchCriteria.getLoadingStatus().equals(LoadingStatus.AWAITING)) {
                condition = condition.and(loadingDate.isNull());
            } else {
                condition = condition.and(loadingDate.isNotNull());
            }
        }

        if (!CollectionUtils.isEmpty(searchCriteria.getCustomerIds())
                || searchCriteria.getOilType() != null) {

            condition = condition.and(addPositionsCondition(searchCriteria));
        }

        if (StringUtils.hasText(searchCriteria.getTankerFlag())) {
            condition = condition.and(TANKERLOADS.TANKER_FLAG.likeIgnoreCase(
                    QueryUtils.getPatternToLikeCondition(searchCriteria.getTankerFlag())));
        }

        if (!CollectionUtils.isEmpty(searchCriteria.getUnloadPointIds())) {
            condition = condition.and(addUnloadPointsCondition(searchCriteria.getUnloadPointIds(), tankerloadId));
        }

        if (!CollectionUtils.isEmpty(searchCriteria.getTankerIds())) {
            condition = condition.and(TANKERLOADS.TANKER_ID.in(searchCriteria.getTankerIds()));
        }

        if (searchCriteria.getTankerTypeId() != null) {
            condition = condition.and(TANKERS.TANKER_TYPE_ID.eq(searchCriteria.getTankerTypeId()));
        }

        if (searchCriteria.getTankerSubTypeId() != null) {
            condition = condition.and(TANKERS.TANKER_SUB_TYPE_ID.eq(searchCriteria.getTankerSubTypeId()));
        }

        if (searchCriteria.getTankerSubSubTypeId() != null) {
            condition = condition.and(TANKERS.TANKER_SUB_SUB_TYPE_ID.eq(searchCriteria.getTankerSubSubTypeId()));
        }

        List<UUID> surveyorIds = searchCriteria.getSurveyorIds();
        if (!CollectionUtils.isEmpty(surveyorIds)) {
            condition = condition.and(TANKERLOADS.SURVEYOR_ID.in(surveyorIds));
        }

        if (searchCriteria.getShipmentConditionId() != null) {
            condition = condition.and(TANKERLOADS.SHIPMENT_CONDITION_ID.eq(searchCriteria.getShipmentConditionId()));
        }

        if (StringUtils.hasText(searchCriteria.getPosition())) {
            condition = condition.and(TANKERLOADS.LOADING_ORDER_POSITION.equalIgnoreCase(searchCriteria.getPosition()));
        }

        if (searchCriteria.getShipDateSince() != null
                || searchCriteria.getShipDateTill() != null
                || searchCriteria.getBillOfLadingDateSince() != null
                || searchCriteria.getBillOfLadingDateTill() != null) {

            condition = condition.and(cardinality(actsData.field(ACTS_DATA)).gt(0));
        }

        if (searchCriteria.getCharterPartyDateSince() != null
                || searchCriteria.getCharterPartyDateTill() != null) {

            condition = condition.and(cardinality(instructionsData.field(INSTRUCTIONS_DATA)).gt(0));
        }

        return condition;
    }

    private Condition buildDateCondition(@NonNull PortShipmentSearchCriteria searchCriteria,
                                         @NonNull Field<LocalDate> loadingDate,
                                         @NonNull Field<LocalDate> maxActDate) {

        LocalDate sincePeriod = null;
        LocalDate tillPeriod = null;

        if (searchCriteria.getSince() != null && searchCriteria.getTill() != null) {
            sincePeriod = searchCriteria.getSince().atDay(1);
            tillPeriod = searchCriteria.getTill().atEndOfMonth();
        }

        Field<LocalDate> minDate = least(loadingDate,
                when(TANKERLOADS.TRANSFERRING.isFalse(), TANKERLOADS.SHIPPING_DATE_SINCE)
                        .otherwise(TANKERLOADS.PLAN_BATCH_SINCE));

        Field<LocalDate> maxDate = greatest(maxActDate,
                when(TANKERLOADS.TRANSFERRING.isFalse(), TANKERLOADS.SHIPPING_DATE_TILL)
                        .otherwise(getLastDayOfMonthForYearMonth(TANKERLOADS.PLAN_BATCH_TILL)));

        return minDate.le(tillPeriod)
                .and(maxDate.ge(sincePeriod));
    }

    private Condition addPositionsCondition(@NonNull PortShipmentSearchCriteria searchCriteria) {
        Condition condition = TANKERLOAD_POSITIONS.TANKERLOAD_ID.eq(TANKERLOADS.ID)
                .andNot(TANKERLOAD_POSITIONS.DELETED);

        var positionsSubquery = selectOne()
                .from(TANKERLOAD_POSITIONS);

        if (!CollectionUtils.isEmpty(searchCriteria.getCustomerIds()) || searchCriteria.getOilType() != null) {
            positionsSubquery = positionsSubquery
                    .join(PLAN_BATCHES)
                        .on(TANKERLOAD_POSITIONS.PLAN_BATCH_ID.eq(PLAN_BATCHES.ID));

            if (!CollectionUtils.isEmpty(searchCriteria.getCustomerIds())) {
                condition = condition.and(PLAN_BATCHES.CUSTOMER_ID.in(searchCriteria.getCustomerIds()));
            }

            if (searchCriteria.getOilType() != null) {
                condition = condition.and(PLAN_BATCHES.OIL_TYPE_ID.eq(searchCriteria.getOilType().getId()));
            }
        }

        return exists(positionsSubquery.where(condition));
    }

    private Select<? extends Record> buildTankerloadPositionsStatusInfo() {
        return select(when(cardinality(arrayAggDistinct(TANKERLOAD_POSITIONS.TANKERLOAD_POSITION_SHIPMENT_STATUS))
                        .eq(1),
                min(TANKERLOAD_POSITIONS.TANKERLOAD_POSITION_SHIPMENT_STATUS)).as(TANKERLOAD_POSITION_STATUS))
                .from(TANKERLOAD_POSITIONS)
                .where(TANKERLOAD_POSITIONS.TANKERLOAD_ID.eq(TANKERLOADS.ID)
                        .andNot(TANKERLOAD_POSITIONS.DELETED))
                .groupBy(TANKERLOAD_POSITIONS.TANKERLOAD_ID);
    }

    private Select<? extends Record> buildNotesData() {
        return select(arrayAgg(TANKERLOAD_COMMENTS.COMMENT).as(NOTES))
                .from(TANKERLOAD_COMMENTS)
                .where(TANKERLOAD_COMMENTS.TANKERLOAD_ID.eq(TANKERLOADS.ID));
    }

    private Select<? extends Record> buildActsData(@NonNull PortShipmentSearchCriteria searchCriteria) {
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
                        key(ActsData.Fields.date).value(TRANSSHIPMENT_ACTS.DATE),
                        key(ActsData.Fields.deliveryDate).value(TRANSSHIPMENT_ACTS.DELIVERY_DATE),
                        key(ActsData.Fields.netVolume).value(convertedPositionAmount),
                        key(ActsData.Fields.grossVolume).value(gross.VALUE),
                        key(ActsData.Fields.barrelVolume).value(barrel.VALUE)))
                .as(ACTS_DATA);

        return buildActsSelection(actsDataField,
                false,
                TANKERLOAD_POSITIONS.TANKERLOAD_ID.eq(TANKERLOADS.ID),
                List.of(Pair.of(gross, grossJoinCondition), Pair.of(barrel, barrelJoinCondition)),
                searchCriteria);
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

    private Select<? extends Record> buildInstructionsData(@NonNull PortShipmentSearchCriteria searchCriteria) {
        val destinationsField = field("destinations", String.class);
        val destinations = buildDestinations(destinationsField, LOADING_INSTRUCTIONS.ID);

        val buyerNamesField = field("buyer_names", String[].class);
        val buyerEnglishNamesField = field("buyer_english_names", String[].class);
        val buyerDataByActs = buildBuyerDataByActs(buyerNamesField,
                buyerEnglishNamesField,
                LOADING_INSTRUCTIONS.ID,
                LOADING_INSTRUCTIONS.CUSTOMER_ID,
                searchCriteria);

        return select(arrayAgg(
                jsonObject(
                        key(InstructionData.Fields.buyerId).value(LOADING_INSTRUCTIONS.CUSTOMER_ID.cast(String.class)),
                        key(InstructionData.Fields.buyerNames)
                                .value(coalesce(buyerNamesField, array(COUNTERPARTIES.NAME))),
                        key(InstructionData.Fields.buyerEnglishNames)
                                .value(coalesce(buyerEnglishNamesField, array(COUNTERPARTIES.ENGLISH_NAME))),
                        key(InstructionData.Fields.charterPartyDate)
                                .value(LOADING_INSTRUCTIONS.CHARTER_PARTY_DATE.cast(String.class)),
                        key(InstructionData.Fields.destinations).value(destinationsField)))
                    .as(INSTRUCTIONS_DATA))
                .from(LOADING_INSTRUCTIONS)
                .join(COUNTERPARTIES)
                    .on(COUNTERPARTIES.ID.eq(LOADING_INSTRUCTIONS.CUSTOMER_ID))
                .outerApply(destinations)
                .outerApply(buyerDataByActs)
                .where(buildInstructionsCondition(searchCriteria, LOADING_INSTRUCTIONS.ID));
    }

    private Select<? extends Record> buildBuyerDataByActs(Field<String[]> namesField,
                                                          Field<String[]> englishNamesField,
                                                          Field<UUID> loadingInstructionId,
                                                          Field<UUID> customerId,
                                                          @NonNull PortShipmentSearchCriteria searchCriteria) {
        val actDate = field("act_date", LocalDate.class);
        val actsDates = buildActsSelection(TRANSSHIPMENT_ACTS.DATE.as(actDate),
                true,
                TANKERLOAD_POSITIONS.LOADING_INSTRUCTION_ID.eq(loadingInstructionId),
                Collections.emptyList(),
                searchCriteria);
        val counterpartyData = Routines.getCounterpartyData(customerId, actDate);

        return select(arrayAggDistinct(counterpartyData.NAME).as(namesField),
                    arrayAggDistinct(counterpartyData.ENGLISH_NAME).as(englishNamesField))
                .from(actsDates)
                .crossApply(counterpartyData);
    }

    private Select<? extends Record> buildActsSelection(@NonNull Field<?> field,
                                                        boolean distinct,
                                                        @NonNull Condition condition,
                                                        @NonNull Collection<Pair<Table<?>, Condition>> joins,
                                                        @NonNull PortShipmentSearchCriteria searchCriteria) {
        var select = (distinct
                        ? selectDistinct(field)
                        : select(field))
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
                    .on(TRANSSHIPMENT_ACT_POSITIONS.UOM_ID.eq(UOMS.ID));

        for (Pair<Table<?>, Condition> join : joins) {
            select = select.leftJoin(join.getFirst()).on(join.getSecond());
        }

        return select.where(condition
                .andNot(TRANSSHIPMENT_ACT_POSITIONS.DELETED)
                .andNot(TANKERLOAD_POSITIONS.DELETED)
                .and(TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE.eq(ActionType.DISPATCH.name()))
                .and(SHIPMENT_CONDITIONS.CODE.eq(KsssCodeConstants.ShipmentCondition.SEA))
                .and(buildActsSelectionCondition(searchCriteria)));
    }

    private Condition buildActsSelectionCondition(@NonNull PortShipmentSearchCriteria searchCriteria) {
        Condition condition = noCondition();

        if (searchCriteria.getShipDateSince() != null) {
            condition = condition.and(TRANSSHIPMENT_ACTS.DELIVERY_DATE.ge(searchCriteria.getShipDateSince()));
        }

        if (searchCriteria.getShipDateTill() != null) {
            condition = condition.and(TRANSSHIPMENT_ACTS.DELIVERY_DATE.le(searchCriteria.getShipDateTill()));
        }

        if (searchCriteria.getBillOfLadingDateSince() != null) {
            condition = condition.and(TRANSSHIPMENT_ACTS.DATE.ge(searchCriteria.getBillOfLadingDateSince()));
        }

        if (searchCriteria.getBillOfLadingDateTill() != null) {
            condition = condition.and(TRANSSHIPMENT_ACTS.DATE.le(searchCriteria.getBillOfLadingDateTill()));
        }

        if (searchCriteria.getCharterPartyDateSince() != null
                || searchCriteria.getCharterPartyDateTill() != null) {

            condition = condition.and(exists(selectOne()
                    .from(LOADING_INSTRUCTIONS)
                    .where(LOADING_INSTRUCTIONS.ID.eq(TANKERLOAD_POSITIONS.LOADING_INSTRUCTION_ID)
                            .and(buildCharterPartyDatesCondition(searchCriteria)))));
        }

        return condition;
    }

    private Condition buildInstructionsCondition(@NonNull PortShipmentSearchCriteria searchCriteria,
                                                 @NonNull Field<UUID> loadingInstructionId) {

        Condition condition = LOADING_INSTRUCTIONS.TANKERLOAD_ID.eq(TANKERLOADS.ID)
                .and(buildCharterPartyDatesCondition(searchCriteria));

        if (searchCriteria.getShipDateSince() != null
                || searchCriteria.getShipDateTill() != null
                || searchCriteria.getBillOfLadingDateSince() != null
                || searchCriteria.getBillOfLadingDateTill() != null) {

            condition = condition.and(exists(buildActsSelection(inline(1),
                    false,
                    TANKERLOAD_POSITIONS.LOADING_INSTRUCTION_ID.eq(loadingInstructionId),
                    Collections.emptyList(),
                    searchCriteria)));
        }

        return condition;
    }

    private Condition buildCharterPartyDatesCondition(@NonNull PortShipmentSearchCriteria searchCriteria) {
        Condition condition = noCondition();

        if (searchCriteria.getCharterPartyDateSince() != null) {
            condition = condition.and(LOADING_INSTRUCTIONS.CHARTER_PARTY_DATE
                    .ge(searchCriteria.getCharterPartyDateSince()));
        }

        if (searchCriteria.getCharterPartyDateTill() != null) {
            condition = condition.and(LOADING_INSTRUCTIONS.CHARTER_PARTY_DATE
                    .le(searchCriteria.getCharterPartyDateTill()));
        }

        return condition;
    }

    private PortShipmentDto convert(Record r,
                                    Select<? extends Record> notesData,
                                    Select<? extends Record> actsData,
                                    Select<? extends Record> planBatchesData,
                                    Select<? extends Record> instructionsData,
                                    TankerloadPositionShipmentStatusConverter shipmentStatusConverter) {

        List<String> notes = buildNotes(r, notesData);
        List<PortShipmentDto.ActData> acts = buildActs(r, actsData);
        List<PortShipmentDto.PlanBatchData> planBatches = buildPlanBatches(r, planBatchesData);
        List<PortShipmentDto.InstructionData> instructions = buildInstructions(r, instructionsData);

        return PortShipmentDto.builder()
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

    private List<PortShipmentDto.ActData> buildActs(Record r,
                                                    Select<? extends Record> actsData) {
        val actsArray = r.get(actsData.field(ACTS_DATA), ActsData[].class);

        if (actsArray != null && actsArray.length > 0) {
            return Arrays.stream(actsArray)
                    .map(a -> {
                        val volumeHolder = PortShipmentDto.ActData.VolumeHolder.builder()
                                .netVolume(a.getNetVolume())
                                .grossVolume(a.getGrossVolume())
                                .barrelVolume(a.getBarrelVolume())
                                .build();

                        return PortShipmentDto.ActData.builder()
                                .date(a.getDate())
                                .deliveryDate(a.getDeliveryDate())
                                .volumeHolder(volumeHolder)
                                .build();
                    })
                    .collect(Collectors.toList());
        }

        return new ArrayList<>();
    }

    private List<PortShipmentDto.PlanBatchData> buildPlanBatches(Record r,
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

                        return PortShipmentDto.PlanBatchData.builder()
                                .oilType(oilType)
                                .contract(contract)
                                .build();
                    })
                    .collect(Collectors.toList());
        }

        return new ArrayList<>();
    }

    private List<PortShipmentDto.InstructionData> buildInstructions(Record r,
                                                                    Select<? extends Record> instructionsData) {
        val instructionsArray = r.get(instructionsData.field(INSTRUCTIONS_DATA), InstructionData[].class);

        if (instructionsArray != null && instructionsArray.length > 0) {
            return Arrays.stream(instructionsArray)
                    .map(i -> {
                        PortShipmentDto.BuyerData buyer = new PortShipmentDto.BuyerData(
                                i.getBuyerId(), i.getBuyerNames(), i.getBuyerEnglishNames());

                        return PortShipmentDto.InstructionData.builder()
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
                .name(r.get(COUNTERPARTIES.NAME))
                .englishName(r.get(COUNTERPARTIES.ENGLISH_NAME))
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
        String buyerId;
        List<String> buyerNames;
        List<String> buyerEnglishNames;
        List<String> destinations;
        String charterPartyDate;

        LocalDate getCharterPartyDate() {
            return DateUtils.parse(charterPartyDate);
        }

        UUID getBuyerId() {
            if (StringUtils.hasText(buyerId)) {
                return UUID.fromString(buyerId);
            } else {
                return null;
            }
        }
    }
}
