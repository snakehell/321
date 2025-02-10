package com.icicall.lukoil.superproject.db.downloadreports.portshipments;

import com.icicall.lukoil.superproject.application.downloadreports.portshipments.PortShipmentsPrintedFormQuery;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.downloadreports.portshipments.PortShipmentsPrintedForm;
import com.icicall.lukoil.superproject.common.web.downloadreports.portshipments.PortShipmentsPrintedFormPosition;
import com.icicall.lukoil.superproject.common.web.downloadreports.portshipments.PortShipmentsSearchCriteria;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.converters.TankerloadPositionShipmentStatusConverter;
import com.icicall.lukoil.superproject.db.tankers.TankerNamesView;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.NonNull;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Condition;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Result;
import org.jooq.Select;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.utils.DateUtils.convertToDate;
import static com.icicall.lukoil.superproject.db.SeparatePattern.COMMA;
import static com.icicall.lukoil.superproject.db.Tables.CONTRACTS;
import static com.icicall.lukoil.superproject.db.Tables.COUNTERPARTIES;
import static com.icicall.lukoil.superproject.db.Tables.LOADING_INSTRUCTIONS;
import static com.icicall.lukoil.superproject.db.Tables.LOADING_INSTRUCTION_UNLOAD_POINTS;
import static com.icicall.lukoil.superproject.db.Tables.OIL_TYPES;
import static com.icicall.lukoil.superproject.db.Tables.PLAN_BATCHES;
import static com.icicall.lukoil.superproject.db.Tables.ROUTE_NODES;
import static com.icicall.lukoil.superproject.db.Tables.TANKERLOADS;
import static com.icicall.lukoil.superproject.db.Tables.TANKERLOAD_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TANKERS;
import static com.icicall.lukoil.superproject.db.Tables.UNLOAD_POINTS;
import static com.icicall.lukoil.superproject.db.tankerloads.TankerloadActualLoadingDataView.LOADING_DATE;
import static com.icicall.lukoil.superproject.db.tankerloads.TankerloadActualLoadingDataView.LOADING_DATE_NON_OUTSIDE;
import static com.icicall.lukoil.superproject.db.tankerloads.TankerloadActualLoadingDataView.SHIPPED_VOLUME;
import static com.icicall.lukoil.superproject.db.tankerloads.TankerloadActualLoadingDataView.buildActualLoadingDataJoinWithRestrictions;
import static com.icicall.lukoil.superproject.db.tankers.TankerNamesView.getTankerloadDateForTankerName;
import static com.icicall.lukoil.superproject.db.views.CargoTypeRestrictionsViews.getAvailableMtrClassesExpression;
import static com.icicall.lukoil.superproject.db.views.JooqFields.BARREL_VOLUME;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CARGO_TYPE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.DESTINATION;
import static com.icicall.lukoil.superproject.db.views.JooqFields.ID;
import static com.icicall.lukoil.superproject.db.views.JooqFields.MASS_GROSS;
import static com.icicall.lukoil.superproject.db.views.JooqFields.TANKER_NAME_ENGLISH;
import static java.util.stream.Collectors.toList;
import static org.jooq.impl.DSL.arrayAggDistinct;
import static org.jooq.impl.DSL.cardinality;
import static org.jooq.impl.DSL.coalesce;
import static org.jooq.impl.DSL.concat;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.groupConcat;
import static org.jooq.impl.DSL.groupConcatDistinct;
import static org.jooq.impl.DSL.min;
import static org.jooq.impl.DSL.select;
import static org.jooq.impl.DSL.when;

@Repository
@Transactional(readOnly = true)
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PortShipmentsPrintedFormQueryImpl implements PortShipmentsPrintedFormQuery {

    private static final Field<String> BUYER = field("buyer", String.class);
    private static final Field<String> SURVEYOR = field("surveyor", String.class);
    private static final Field<String> TANKERLOAD_POSITION_STATUS = field("tankerload_position_status", String.class);
    private static final Field<String> GRADE = field("grade", String.class);
    private static final Field<String> IDS = field("ids", String.class);
    private static final Field<Boolean> HAS_LOADING_INSTRUCTIONS = field("has_loading_instructions", Boolean.class);
    private static final Field<String> CHARTER_PARTY_DATES = field("charter_party_dates", String.class);
    private static final Field<String> CONTRACT_FULL_NUMBER = field("contract_full_number", String.class);

    Jooq jooq;

    @Override
    public List<PortShipmentsPrintedForm> perform(@NonNull PortShipmentsSearchCriteria searchCriteria) {
        String username = searchCriteria.getUsername();

        val availableMtrClasses = getAvailableMtrClassesExpression(username);
        val actualLoadingData = buildActualLoadingDataJoinWithRestrictions(TANKERLOADS.ID, username);
        val tankerName = TankerNamesView.getTankerNameByDate(TANKERS.ID, getTankerloadDateForTankerName(TANKERLOADS));
        val statusInfo = buildTankerloadPositionsStatusInfo();
        val planBatchesInfo = buildPlanBatchesInfo();
        val instructionsInfo = buildInstructionsInfo();

        Field<Boolean> hasLoadingInstructions = field(instructionsInfo.field(IDS).isNotNull());
        Field<String> destination = when(hasLoadingInstructions,
                instructionsInfo.field(DESTINATION))
                .otherwise(UNLOAD_POINTS.DESTINATION);

        val query = jooq.create()
                .withRecursive(availableMtrClasses)
                .select(ROUTE_NODES.ID,
                        ROUTE_NODES.NAME,
                        ROUTE_NODES.ENGLISH_NAME,
                        TANKERLOADS.LOADING_ORDER_POSITION,
                        TANKERLOADS.SHIPPING_DATE_SINCE,
                        TANKERLOADS.SHIPPING_DATE_TILL,
                        actualLoadingData.field(LOADING_DATE),
                        tankerName.field(TANKER_NAME_ENGLISH),
                        TANKERLOADS.PLANNED_GROSS_LOADING_VOLUME,
                        actualLoadingData.field(MASS_GROSS),
                        actualLoadingData.field(SHIPPED_VOLUME),
                        actualLoadingData.field(BARREL_VOLUME),
                        destination.as(DESTINATION),
                        hasLoadingInstructions.as(HAS_LOADING_INSTRUCTIONS),
                        statusInfo.field(TANKERLOAD_POSITION_STATUS),
                        planBatchesInfo.field(GRADE),
                        instructionsInfo.field(BUYER),
                        actualLoadingData.field(LOADING_DATE_NON_OUTSIDE),
                        TANKERLOADS.TANKER_FLAG,
                        planBatchesInfo.field(CONTRACT_FULL_NUMBER),
                        instructionsInfo.field(CHARTER_PARTY_DATES),
                        coalesce(COUNTERPARTIES.ENGLISH_NAME, COUNTERPARTIES.NAME).as(SURVEYOR))
                .from(TANKERLOADS)
                .join(ROUTE_NODES)
                    .on(TANKERLOADS.DEPARTURE_POINT_ID.eq(ROUTE_NODES.ID))
                .leftJoin(TANKERS)
                    .on(TANKERLOADS.TANKER_ID.eq(TANKERS.ID))
                .leftJoin(UNLOAD_POINTS)
                    .on(TANKERLOADS.UNLOAD_POINT_ID.eq(UNLOAD_POINTS.ID))
                .join(availableMtrClasses)
                    .on(availableMtrClasses.field(CARGO_TYPE).eq(CargoType.OIL.name()))
                .leftJoin(COUNTERPARTIES)
                    .on(TANKERLOADS.SURVEYOR_ID.eq(COUNTERPARTIES.ID))
                .outerApply(actualLoadingData)
                .outerApply(tankerName)
                .outerApply(statusInfo)
                .outerApply(planBatchesInfo)
                .outerApply(instructionsInfo)
                .where(buildCondition(searchCriteria, actualLoadingData.field(LOADING_DATE)))
                .orderBy(ROUTE_NODES.ENGLISH_NAME,
                        ROUTE_NODES.NAME,
                        TANKERLOADS.SHIPPING_DATE_SINCE,
                        TANKERLOADS.LOADING_ORDER_POSITION);

        Field<?>[] keys = {
                ROUTE_NODES.ID,
                ROUTE_NODES.NAME,
                ROUTE_NODES.ENGLISH_NAME
        };

        Field<?>[] values = {
                TANKERLOADS.LOADING_ORDER_POSITION,
                TANKERLOADS.SHIPPING_DATE_SINCE,
                TANKERLOADS.SHIPPING_DATE_TILL,
                LOADING_DATE,
                TANKER_NAME_ENGLISH,
                TANKERLOADS.PLANNED_GROSS_LOADING_VOLUME,
                MASS_GROSS,
                SHIPPED_VOLUME,
                BARREL_VOLUME,
                DESTINATION,
                HAS_LOADING_INSTRUCTIONS,
                TANKERLOAD_POSITION_STATUS,
                GRADE,
                BUYER,
                LOADING_DATE_NON_OUTSIDE,
                TANKERLOADS.TANKER_FLAG,
                CONTRACT_FULL_NUMBER,
                CHARTER_PARTY_DATES,
                SURVEYOR
        };

        return query.fetchGroups(keys, values)
                .entrySet()
                .stream()
                .map(this::convert)
                .collect(Collectors.toList());
    }

    private Condition buildCondition(@NonNull PortShipmentsSearchCriteria searchCriteria,
                                     @NonNull Field<LocalDate> loadingDate) {

        Condition condition = TANKERLOADS.CARGO_TYPE.eq(CargoType.OIL.name())
                .and(TANKERLOADS.DELETED.isFalse());

        condition = condition.and(buildDateCondition(searchCriteria, loadingDate));

        return condition;
    }

    private Condition buildDateCondition(@NonNull PortShipmentsSearchCriteria searchCriteria,
                                         @NonNull Field<LocalDate> loadingDate) {

        LocalDate sincePeriod = searchCriteria.getSincePeriod().atDay(1);
        LocalDate tillPeriodLastDay = searchCriteria.getTillPeriod().atEndOfMonth();
        LocalDate tillPeriodFirstDay = searchCriteria.getTillPeriod().atDay(1);

        Condition actualLoadingDataCondition = loadingDate.isNotNull()
                .and(loadingDate.between(sincePeriod, tillPeriodLastDay));

        Condition notTransferringNoActualLoadingDateCondition = loadingDate.isNull()
                .and(TANKERLOADS.TRANSFERRING.isFalse())
                .and(TANKERLOADS.SHIPPING_DATE_SINCE.le(tillPeriodLastDay))
                .and(TANKERLOADS.SHIPPING_DATE_TILL.ge(sincePeriod));

        Condition transferringNoActualLoadingDateCondition = loadingDate.isNull()
                .and(TANKERLOADS.TRANSFERRING.isTrue())
                .and(TANKERLOADS.PLAN_BATCH_SINCE.le(tillPeriodFirstDay))
                .and(TANKERLOADS.PLAN_BATCH_TILL.ge(sincePeriod));

        return actualLoadingDataCondition.or(notTransferringNoActualLoadingDateCondition)
                .or(transferringNoActualLoadingDateCondition);
    }

    private static Select<? extends Record> buildTankerloadPositionsStatusInfo() {
        return select(when(cardinality(arrayAggDistinct(TANKERLOAD_POSITIONS.TANKERLOAD_POSITION_SHIPMENT_STATUS))
                        .eq(1),
                min(TANKERLOAD_POSITIONS.TANKERLOAD_POSITION_SHIPMENT_STATUS)).as(TANKERLOAD_POSITION_STATUS))
                .from(TANKERLOAD_POSITIONS)
                .where(TANKERLOAD_POSITIONS.TANKERLOAD_ID.eq(TANKERLOADS.ID)
                        .andNot(TANKERLOAD_POSITIONS.DELETED))
                .groupBy(TANKERLOAD_POSITIONS.TANKERLOAD_ID);
    }

    private static Select<? extends Record> buildPlanBatchesInfo() {
        return select(when(cardinality(arrayAggDistinct(OIL_TYPES.CODE).filterWhere(OIL_TYPES.CODE.isNotNull())).eq(1),
                        min(OIL_TYPES.ENGLISH_NAME))
                        .otherwise("*").as(GRADE),
                when(cardinality(arrayAggDistinct(CONTRACTS.CODE).filterWhere(CONTRACTS.CODE.isNotNull())).eq(1),
                        min(CONTRACTS.FULL_NUMBER))
                        .otherwise("*").as(CONTRACT_FULL_NUMBER))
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

    private static Select<? extends Record> buildInstructionsInfo() {
        val charterPartyDatesInfo = buildCharterPartyDatesInfo();

        return select(groupConcatDistinct(LOADING_INSTRUCTIONS.ID).separator(COMMA.getPattern()).as(IDS),
                groupConcatDistinct(concat(COUNTERPARTIES.ENGLISH_NAME)).separator(COMMA.getPattern()).as(BUYER),
                groupConcatDistinct(UNLOAD_POINTS.DESTINATION).separator(COMMA.getPattern()).as(DESTINATION),
                groupConcatDistinct(charterPartyDatesInfo.field(CHARTER_PARTY_DATES))
                        .separator(COMMA.getPattern()).as(CHARTER_PARTY_DATES))
                .from(LOADING_INSTRUCTIONS)
                .join(COUNTERPARTIES)
                    .on(COUNTERPARTIES.ID.eq(LOADING_INSTRUCTIONS.CUSTOMER_ID))
                .join(charterPartyDatesInfo)
                    .on(charterPartyDatesInfo.field(ID).eq(LOADING_INSTRUCTIONS.TANKERLOAD_ID))
                .leftJoin(LOADING_INSTRUCTION_UNLOAD_POINTS)
                    .on(LOADING_INSTRUCTION_UNLOAD_POINTS.LOADING_INSTRUCTION_ID.eq(LOADING_INSTRUCTIONS.ID))
                .leftJoin(UNLOAD_POINTS)
                    .on(LOADING_INSTRUCTION_UNLOAD_POINTS.UNLOAD_POINT_ID.eq(UNLOAD_POINTS.ID))
                .where(LOADING_INSTRUCTIONS.TANKERLOAD_ID.eq(TANKERLOADS.ID));
    }

    private static Select<? extends Record> buildCharterPartyDatesInfo() {
        val loadingInstructions = LOADING_INSTRUCTIONS.as("loading_instructions");

        return select(groupConcat(field("to_char({0}, 'DD.MM.YYYY')", loadingInstructions.CHARTER_PARTY_DATE))
                        .separator(COMMA.getPattern()).as(CHARTER_PARTY_DATES),
                loadingInstructions.TANKERLOAD_ID.as(ID))
                .from(loadingInstructions)
                .groupBy(loadingInstructions.TANKERLOAD_ID);
    }

    private PortShipmentsPrintedForm convert(Map.Entry<Record, Result<Record>> row) {
        Record key = row.getKey();

        var port = key.get(ROUTE_NODES.ENGLISH_NAME) != null
                ? key.get(ROUTE_NODES.ENGLISH_NAME)
                : key.get(ROUTE_NODES.NAME);

        var positions = row.getValue()
                .stream()
                .map(this::buildPosition)
                .collect(toList());

        return PortShipmentsPrintedForm.builder()
                .port(port)
                .positions(positions)
                .build();
    }

    private PortShipmentsPrintedFormPosition buildPosition(Record row) {
        return PortShipmentsPrintedFormPosition.builder()
                .position(row.get(TANKERLOADS.LOADING_ORDER_POSITION))
                .shippingDateSince(row.get(TANKERLOADS.SHIPPING_DATE_SINCE))
                .shippingDateTill(row.get(TANKERLOADS.SHIPPING_DATE_TILL))
                .loadingDate(convertToDate(row.get(LOADING_DATE)))
                .tankerName(row.get(TANKER_NAME_ENGLISH))
                .plannedVolume(row.get(TANKERLOADS.PLANNED_GROSS_LOADING_VOLUME))
                .actualGrossVolume(row.get(MASS_GROSS))
                .actualNetVolume(row.get(SHIPPED_VOLUME))
                .actualBarrelVolume(row.get(BARREL_VOLUME))
                .unloadPoint(row.get(DESTINATION))
                .hasLoadingInstructions(row.get(HAS_LOADING_INSTRUCTIONS))
                .status(row.get(TANKERLOAD_POSITION_STATUS, new TankerloadPositionShipmentStatusConverter()))
                .grade(row.get(GRADE))
                .buyer(row.get(BUYER))
                .billOfLadingDate(convertToDate(row.get(LOADING_DATE_NON_OUTSIDE)))
                .tankerFlag(row.get(TANKERLOADS.TANKER_FLAG))
                .contract(row.get(CONTRACT_FULL_NUMBER))
                .charterPartyDates(row.get(CHARTER_PARTY_DATES))
                .surveyor(row.get(SURVEYOR))
                .build();
    }
}
