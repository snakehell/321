package com.icicall.lukoil.superproject.db.tankerloads;

import com.icicall.lukoil.superproject.application.tankerloads.TankerloadPrintedFormQuery;
import com.icicall.lukoil.superproject.common.tankers.TankerDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingStatus;
import com.icicall.lukoil.superproject.common.web.tankerloads.SearchCriteria;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPrintedForm;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.converters.CargoTypeConverter;
import com.icicall.lukoil.superproject.db.tankers.TankerNamesView;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Select;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

import static com.icicall.lukoil.superproject.common.utils.DateUtils.convertToDate;
import static com.icicall.lukoil.superproject.db.SeparatePattern.COMMA;
import static com.icicall.lukoil.superproject.db.SeparatePattern.PRINTED_FORM_NEXT_LINE;
import static com.icicall.lukoil.superproject.db.Tables.COUNTERPARTIES;
import static com.icicall.lukoil.superproject.db.Tables.LOADING_INSTRUCTIONS;
import static com.icicall.lukoil.superproject.db.Tables.LOADING_INSTRUCTION_UNLOAD_POINTS;
import static com.icicall.lukoil.superproject.db.Tables.PLAN_BATCHES;
import static com.icicall.lukoil.superproject.db.Tables.ROUTE_NODES;
import static com.icicall.lukoil.superproject.db.Tables.SHIPPING_DOCUMENTS;
import static com.icicall.lukoil.superproject.db.Tables.TANKERLOADS;
import static com.icicall.lukoil.superproject.db.Tables.TANKERLOAD_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TANKERS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.UNLOAD_POINTS;
import static com.icicall.lukoil.superproject.db.tankerloads.TankerloadActualLoadingDataView.LOADING_DATE;
import static com.icicall.lukoil.superproject.db.tankerloads.TankerloadActualLoadingDataView.SHIPPED_VOLUME;
import static com.icicall.lukoil.superproject.db.tankerloads.TankerloadActualLoadingDataView.buildActualLoadingDataJoin;
import static com.icicall.lukoil.superproject.db.tankerloads.TankerloadsInfoView.CARGO_NAME;
import static com.icicall.lukoil.superproject.db.tankerloads.TankerloadsInfoView.buildCargoFromTankerloadPositions;
import static com.icicall.lukoil.superproject.db.tankerloads.TankerloadsInfoView.buildCondition;
import static com.icicall.lukoil.superproject.db.tankers.TankerNamesView.getTankerloadDateForTankerName;
import static com.icicall.lukoil.superproject.db.views.CargoTypeRestrictionsViews.buildUniqueUserCargoTypeRestrictions;
import static com.icicall.lukoil.superproject.db.views.JooqFields.BARREL_VOLUME;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CARGO_TYPE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.DESTINATION;
import static com.icicall.lukoil.superproject.db.views.JooqFields.MASS_GROSS;
import static com.icicall.lukoil.superproject.db.views.JooqFields.TANKER_NAME_ENGLISH;
import static org.jooq.impl.DSL.concat;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.groupConcatDistinct;
import static org.jooq.impl.DSL.inline;
import static org.jooq.impl.DSL.select;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TankerloadsPrintedFormQueryImpl implements TankerloadPrintedFormQuery {
    private static final Field<String> COUNTERPARTIES_NAME = field("counterparties_name", String.class);
    private static final Field<String> LOADING_INSTRUCTIONS_NUMBER = field(
            "loading_instruction_number", String.class);
    private static final Field<String> LINKED_PLAN_BATCHES = field("linked_plan_batches", String.class);
    private static final Field<String> LINKED_TRANSSHIPMENT_ACTS = field("linked_transshipment_acts", String.class);
    Jooq jooq;

    @Override
    public List<TankerloadPrintedForm> perform(SearchCriteria searchCriteria) {
        val availableCargoTypes = buildUniqueUserCargoTypeRestrictions(searchCriteria.getUsername());
        val actualLoadingData = buildActualLoadingDataJoin(TANKERLOADS.ID);
        val cargoNames = buildCargoFromTankerloadPositions(PRINTED_FORM_NEXT_LINE);
        val tankerName = TankerNamesView.getTankerNameByDate(TANKERS.ID, getTankerloadDateForTankerName(TANKERLOADS));
        val linkedTransshipmentActs = buildTransshipmentActs();
        val additionalInfo = buildAdditionalInfo();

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
                    additionalInfo.field(DESTINATION),
                    additionalInfo.field(COUNTERPARTIES_NAME),
                    additionalInfo.field(LOADING_INSTRUCTIONS_NUMBER),
                    cargoNames.field(CARGO_NAME),
                    additionalInfo.field(LINKED_PLAN_BATCHES),
                    linkedTransshipmentActs.field(LINKED_TRANSSHIPMENT_ACTS),
                    COUNTERPARTIES.NAME)
            .from(TANKERLOADS)
            .join(availableCargoTypes)
                .on(TANKERLOADS.CARGO_TYPE.eq(availableCargoTypes.field(CARGO_TYPE)))
            .join(ROUTE_NODES)
                .on(TANKERLOADS.DEPARTURE_POINT_ID.eq(ROUTE_NODES.ID))
            .leftJoin(TANKERS)
                .on(TANKERLOADS.TANKER_ID.eq(TANKERS.ID))
            .leftJoin(COUNTERPARTIES)
                .on(TANKERLOADS.SURVEYOR_ID.eq(COUNTERPARTIES.ID))
            .outerApply(cargoNames)
            .outerApply(actualLoadingData)
            .outerApply(tankerName)
            .outerApply(linkedTransshipmentActs)
            .outerApply(additionalInfo)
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

                return TankerloadPrintedForm.builder()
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
                    .unloadPoint(r.get(additionalInfo.field(DESTINATION)))
                    .loadingInstructionCustomerNames(r.get(additionalInfo.field(COUNTERPARTIES_NAME)))
                    .loadingInstructionDocumentNumbers(r.get(additionalInfo.field(LOADING_INSTRUCTIONS_NUMBER)))
                    .cargo(r.get(cargoNames.field(CARGO_NAME)))
                    .linkedPlanBatches(r.get(additionalInfo.field(LINKED_PLAN_BATCHES)))
                    .linkedTransshipmentActs(r.get(linkedTransshipmentActs.field(LINKED_TRANSSHIPMENT_ACTS)))
                    .surveyorName(r.get(COUNTERPARTIES.NAME))
                    .build();
            });
    }

    private Select<? extends Record> buildAdditionalInfo() {
        return select(groupConcatDistinct(UNLOAD_POINTS.DESTINATION)
                    .separator(COMMA.getPattern()).as(DESTINATION),
                groupConcatDistinct(LOADING_INSTRUCTIONS.NUMBER)
                    .separator(PRINTED_FORM_NEXT_LINE.getPattern()).as(LOADING_INSTRUCTIONS_NUMBER),
                groupConcatDistinct(COUNTERPARTIES.NAME)
                    .separator(PRINTED_FORM_NEXT_LINE.getPattern()).as(COUNTERPARTIES_NAME),
                groupConcatDistinct(concat(
                    PLAN_BATCHES.ID,
                    field("CASE WHEN {0} IS NOT NULL THEN (' (' || {0} || ')') ELSE '' END",
                        SHIPPING_DOCUMENTS.ROUTE_TELEGRAM_NUMBER)))
                    .separator(COMMA.getPattern()).as(LINKED_PLAN_BATCHES))
            .from(TANKERLOAD_POSITIONS)
            .leftJoin(LOADING_INSTRUCTIONS)
                .on(LOADING_INSTRUCTIONS.TANKERLOAD_ID.eq(TANKERLOAD_POSITIONS.TANKERLOAD_ID))
            .leftJoin(LOADING_INSTRUCTION_UNLOAD_POINTS)
                .on(LOADING_INSTRUCTION_UNLOAD_POINTS.LOADING_INSTRUCTION_ID.eq(LOADING_INSTRUCTIONS.ID))
            .leftJoin(UNLOAD_POINTS)
                .on(LOADING_INSTRUCTION_UNLOAD_POINTS.UNLOAD_POINT_ID.eq(UNLOAD_POINTS.ID))
            .leftJoin(COUNTERPARTIES)
                .on(LOADING_INSTRUCTIONS.CUSTOMER_ID.eq(COUNTERPARTIES.ID))
            .join(PLAN_BATCHES)
                .on(PLAN_BATCHES.ID.eq(TANKERLOAD_POSITIONS.PLAN_BATCH_ID))
            .leftJoin(SHIPPING_DOCUMENTS)
                .on(SHIPPING_DOCUMENTS.PLAN_BATCH_ID.eq(PLAN_BATCHES.ID))
            .where(TANKERLOAD_POSITIONS.TANKERLOAD_ID.eq(TANKERLOADS.ID))
                .andNot(TANKERLOAD_POSITIONS.DELETED);
    }

    private Select<? extends  Record> buildTransshipmentActs() {
        return select(groupConcatDistinct(concat(
            TRANSSHIPMENT_ACTS.NUMBER,
            inline(" от "),
            field("to_char({0}, 'DD.MM.YYYY')", TRANSSHIPMENT_ACTS.DATE)))
            .separator(COMMA.getPattern()).as(LINKED_TRANSSHIPMENT_ACTS))
            .from(TRANSSHIPMENT_ACTS)
            .join(TRANSSHIPMENT_ACT_POSITIONS)
                .on(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(TRANSSHIPMENT_ACTS.ID))
            .join(TANKERLOAD_POSITIONS)
                .on(TANKERLOAD_POSITIONS.ID.eq(TRANSSHIPMENT_ACT_POSITIONS.TANKERLOAD_POSITION_ID))
            .where(TANKERLOAD_POSITIONS.TANKERLOAD_ID.eq(TANKERLOADS.ID))
                .andNot(TRANSSHIPMENT_ACT_POSITIONS.DELETED);
    }
}
