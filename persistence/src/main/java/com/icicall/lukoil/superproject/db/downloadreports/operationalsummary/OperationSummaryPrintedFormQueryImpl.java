package com.icicall.lukoil.superproject.db.downloadreports.operationalsummary;

import com.icicall.lukoil.superproject.application.downloadreports.operationsummary.OperationSummaryPrintedFormQuery;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.downloadreports.operationsummary.OperationSummaryPrintedForm;
import com.icicall.lukoil.superproject.common.web.downloadreports.operationsummary.OperationSummaryPrintedFormPosition;
import com.icicall.lukoil.superproject.common.web.downloadreports.operationsummary.OperationSummaryPrintedFormProducer;
import com.icicall.lukoil.superproject.common.web.downloadreports.operationsummary.OperationSummaryPrintedFormSalesPlace;
import com.icicall.lukoil.superproject.common.web.downloadreports.operationsummary.OperationSummarySearchCriteria;
import com.icicall.lukoil.superproject.common.web.enums.ReadinessStatus;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.converters.LoadingStatusConverter;
import com.icicall.lukoil.superproject.domain.main.userrestrictions.UserRestrictionType;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.NonNull;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.CommonTableExpression;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Result;
import org.jooq.Select;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.KG;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.TON;
import static com.icicall.lukoil.superproject.common.utils.DateUtils.convertToDate;
import static com.icicall.lukoil.superproject.common.utils.UomUtils.getConversionRate;
import static com.icicall.lukoil.superproject.common.web.cargomovement.ActionType.COMMISSION_ACCEPTANCE;
import static com.icicall.lukoil.superproject.common.web.cargomovement.CargoType.OIL;
import static com.icicall.lukoil.superproject.common.web.downloadreports.operationsummary.LoadingStatus.LOADED;
import static com.icicall.lukoil.superproject.common.web.downloadreports.operationsummary.LoadingStatus.LOADING_WAITING;
import static com.icicall.lukoil.superproject.common.web.downloadreports.operationsummary.LoadingStatus.REGISTRATION;
import static com.icicall.lukoil.superproject.common.web.downloadreports.operationsummary.LoadingStatus.RESOURCES_CONFIRMATION;
import static com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchType.COMMISSION_OIL_WITHOUT_TRANSPORTATION;
import static com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchType.COMMISSION_OIL_WITH_TRANSPORTATION;
import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;
import static com.icicall.lukoil.superproject.db.Tables.BUSINESS_OPERATIONS;
import static com.icicall.lukoil.superproject.db.Tables.CONTRACTS;
import static com.icicall.lukoil.superproject.db.Tables.COUNTERPARTIES;
import static com.icicall.lukoil.superproject.db.Tables.CUSTOM_CARGO_DECLARATIONS;
import static com.icicall.lukoil.superproject.db.Tables.PLAN_BATCHES;
import static com.icicall.lukoil.superproject.db.Tables.SALES_PLACES;
import static com.icicall.lukoil.superproject.db.Tables.SHIPMENT_CONDITIONS;
import static com.icicall.lukoil.superproject.db.Tables.SHIPPING_DOCUMENTS;
import static com.icicall.lukoil.superproject.db.Tables.TANKERLOAD_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_TYPES;
import static com.icicall.lukoil.superproject.db.Tables.UOMS;
import static com.icicall.lukoil.superproject.db.planbatches.PipeTransportationValuesView.TAIL_VALUE;
import static com.icicall.lukoil.superproject.db.planbatches.PipeTransportationValuesView.buildPipeTransportationValues;
import static com.icicall.lukoil.superproject.db.tankers.TankerNamesView.getTankerNameByDate;
import static com.icicall.lukoil.superproject.db.transshipmentacts.LinkedNextTransshipmentActPositionsView.buildActInPreviousActNumber;
import static com.icicall.lukoil.superproject.db.transshipmentacts.TransshipmentActPositionsAdditionalVolumeView.buildTransshipmentActPositionsAdditionalVolumes;
import static com.icicall.lukoil.superproject.db.views.CargoTypeRestrictionsViews.buildUniqueUserCargoTypeRestrictions;
import static com.icicall.lukoil.superproject.db.views.JooqFields.BARREL_VOLUME;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CARGO_TYPE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.DOCUMENT_DATE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.MASS_GOST;
import static com.icicall.lukoil.superproject.db.views.JooqFields.MASS_GROSS;
import static com.icicall.lukoil.superproject.db.views.JooqFields.NET_MASS_IN_TONS;
import static com.icicall.lukoil.superproject.db.views.JooqFields.STATUS;
import static com.icicall.lukoil.superproject.db.views.JooqFields.TANKER_NAME_ENGLISH;
import static com.icicall.lukoil.superproject.db.views.ProducerSalesPlaceRestrictionConditionBuilder.buildProducerSalesPlaceRestriction;
import static com.icicall.lukoil.superproject.db.views.RouteNodeRestrictionConditionBuilder.permittedRouteNodeCondition;
import static com.icicall.lukoil.superproject.db.views.UserRestrictionConditionBuilder.buildUserRestrictionCondition;
import static java.util.stream.Collectors.toList;
import static org.jooq.impl.DSL.coalesce;
import static org.jooq.impl.DSL.exists;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.inline;
import static org.jooq.impl.DSL.name;
import static org.jooq.impl.DSL.notExists;
import static org.jooq.impl.DSL.select;
import static org.jooq.impl.DSL.selectOne;
import static org.jooq.impl.DSL.sum;
import static org.jooq.impl.DSL.when;

@Repository
@Transactional(readOnly = true)
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class OperationSummaryPrintedFormQueryImpl implements OperationSummaryPrintedFormQuery {

    private static final Field<UUID> SALES_PLACE_ID = field("s_p_id", UUID.class);
    private static final Field<Integer> PLAN_BATCH_ID = field("p_b_id", Integer.class);
    private static final Field<String> SALES_PLACE_NAME = field("sales_place_name", String.class);
    private static final Field<UUID> COUNTERPARTY_ID = field("cntp_id", UUID.class);
    private static final Field<String> COUNTERPARTY_NAME = field("cntp_name", String.class);
    private static final Field<String> CONTRACTS_FULL_NUMBER = field("contracts_full_number", String.class);
    private static final Field<String> CCD_EXTERNAL_NUMBER = field("ccd_external_number", String.class);
    private static final Field<String> ROUTE_TELEGRAM_NUMBER = field("rt_number", String.class);
    private static final Field<String> SHIPMENT_CONDITION_CODE = field("shipment_condition_code", String.class);
    private static final Field<String> PB_SHIPMENT_CONDITION_CODE = field("pb_shipment_condition_code", String.class);
    private static final Field<UUID> SHIPPING_DOCUMENT_ID = field("pb_shipping_document_id", UUID.class);
    private static final Field<UUID> DEPARTURE_POINT_ID = field("pb_departure_point_id", UUID.class);
    private static final Field<String> TANKER_NAME = field("tanker_name", String.class);
    private static final Field<UUID> TRANSPORTATION_ORDER_ID = field("pb_transportation_order_id", UUID.class);
    private static final Field<String> PLAN_BATCH_TYPE = field("pb_plan_batch_type", String.class);
    private static final Field<BigDecimal> PB_QUANTITY = field("pb_quantity", BigDecimal.class);

    Jooq jooq;

    @Override
    public OperationSummaryPrintedForm perform(@NonNull OperationSummarySearchCriteria searchCriteria) {
        val loadingStatusConverter = new LoadingStatusConverter();
        val basePlanBatches = buildBasePlanBatches(searchCriteria);
        val commercialDocuments = buildActsQuery(searchCriteria, basePlanBatches);
        val planBatches = buildPlanBatchesQuery(basePlanBatches, commercialDocuments);

        val query = jooq.create()
                .with(basePlanBatches, commercialDocuments)
                .select()
                .from(commercialDocuments)
                .unionAll(planBatches)
                .orderBy(SALES_PLACE_NAME, PLAN_BATCH_ID, DOCUMENT_DATE.asc().nullsFirst());

        Field<?>[] keys = {
                SALES_PLACE_ID,
                SALES_PLACE_NAME,
                COUNTERPARTY_ID,
                COUNTERPARTY_NAME
        };

        Field<?>[] values = {
                SALES_PLACE_NAME,
                TANKER_NAME,
                CONTRACTS_FULL_NUMBER,
                CCD_EXTERNAL_NUMBER,
                ROUTE_TELEGRAM_NUMBER,
                MASS_GROSS,
                NET_MASS_IN_TONS,
                SHIPMENT_CONDITION_CODE,
                STATUS,
                BARREL_VOLUME,
                MASS_GOST,
                DOCUMENT_DATE
        };

        return new OperationSummaryPrintedForm(searchCriteria.getMonth(), LocalDate.now(),
                mergeByProducer(query.fetchGroups(keys, values)
                        .entrySet()
                        .stream()
                        .map(p -> convert(p, loadingStatusConverter))
                        .collect(Collectors.toList())));
    }

    private CommonTableExpression<? extends Record> buildBasePlanBatches(
            @NonNull OperationSummarySearchCriteria searchCriteria) {
        val availableCargoTypes = buildUniqueUserCargoTypeRestrictions(searchCriteria.getUsername());

        final String basePlanBatches = "base_plan_batches";
        return name(basePlanBatches)
                .as(select(PLAN_BATCHES.ID.as(PLAN_BATCH_ID),
                        PLAN_BATCHES.DEPARTURE_POINT_ID.as(DEPARTURE_POINT_ID),
                        SALES_PLACES.ID.as(SALES_PLACE_ID),
                        SALES_PLACES.NAME.as(SALES_PLACE_NAME),
                        COUNTERPARTIES.ID.as(COUNTERPARTY_ID),
                        COUNTERPARTIES.NAME.as(COUNTERPARTY_NAME),
                        CONTRACTS.FULL_NUMBER.as(CONTRACTS_FULL_NUMBER),
                        CUSTOM_CARGO_DECLARATIONS.EXTERNAL_NUMBER.as(CCD_EXTERNAL_NUMBER),
                        SHIPPING_DOCUMENTS.ROUTE_TELEGRAM_NUMBER.as(ROUTE_TELEGRAM_NUMBER),
                        SHIPPING_DOCUMENTS.ID.as(SHIPPING_DOCUMENT_ID),
                        SHIPMENT_CONDITIONS.CODE.as(PB_SHIPMENT_CONDITION_CODE),
                        PLAN_BATCHES.TRANSPORTATION_ORDER_ID.as(TRANSPORTATION_ORDER_ID),
                        BUSINESS_OPERATIONS.PLAN_BATCH_TYPE.as(PLAN_BATCH_TYPE),
                        PLAN_BATCHES.QUANTITY_NET.as(PB_QUANTITY))
                        .from(PLAN_BATCHES)
                        .join(availableCargoTypes)
                            .on(availableCargoTypes.field(CARGO_TYPE).eq(OIL.name()))
                        .join(BUSINESS_OPERATIONS)
                            .on(PLAN_BATCHES.BUSINESS_OPERATION_ID.eq(BUSINESS_OPERATIONS.ID))
                        .leftJoin(SALES_PLACES)
                            .on(PLAN_BATCHES.SALES_PLACE_ID.eq(SALES_PLACES.ID))
                        .leftJoin(COUNTERPARTIES)
                            .on(PLAN_BATCHES.PRODUCER_ID.eq(COUNTERPARTIES.ID))
                        .leftJoin(CONTRACTS)
                            .on(PLAN_BATCHES.SALES_CONTRACT_ID.eq(CONTRACTS.ID))
                        .leftJoin(CUSTOM_CARGO_DECLARATIONS)
                            .on(PLAN_BATCHES.TEMPORARY_CUSTOM_DECLARATION_ID.eq(CUSTOM_CARGO_DECLARATIONS.ID))
                        .leftJoin(SHIPPING_DOCUMENTS)
                            .on(PLAN_BATCHES.SHIPPING_DOCUMENT_ID.eq(SHIPPING_DOCUMENTS.ID))
                        .leftJoin(SHIPMENT_CONDITIONS)
                            .on(PLAN_BATCHES.SHIPMENT_CONDITION_ID.eq(SHIPMENT_CONDITIONS.ID))
                        .where(PLAN_BATCHES.SHIPPING_PERIOD.eq(searchCriteria.getMonth().atDay(1))
                                .and(PLAN_BATCHES.READINESS_STATUS.eq(ReadinessStatus.COMPLETE.name()))
                                .andNot(PLAN_BATCHES.DELETED)
                                .and(BUSINESS_OPERATIONS.PLAN_BATCH_TYPE.in(COMMISSION_OIL_WITH_TRANSPORTATION.name(),
                                        COMMISSION_OIL_WITHOUT_TRANSPORTATION.name()))
                                .and(buildUserRestrictionCondition(searchCriteria.getUsername(),
                                        SHIPMENT_CONDITIONS.ID,
                                        UUID.class,
                                        UserRestrictionType.SHIPMENT_CONDITION))
                                .and(buildProducerSalesPlaceRestriction(searchCriteria.getUsername(),
                                        PLAN_BATCHES.PRODUCER_ID,
                                        PLAN_BATCHES.SALES_PLACE_ID))));
    }

    private CommonTableExpression<? extends Record> buildActsQuery(
            @NonNull OperationSummarySearchCriteria searchCriteria,
            CommonTableExpression<? extends Record> basePlanBatches) {

        val tankerName = getTankerNameByDate(TRANSSHIPMENT_ACTS.TANKER_ID, TRANSSHIPMENT_ACTS.DATE);
        val convertedNetAmount =
                when(UOMS.CODE.eq(KG), TRANSSHIPMENT_ACT_POSITIONS.VALUE.multiply(getConversionRate(KG, TON)))
                        .otherwise(TRANSSHIPMENT_ACT_POSITIONS.VALUE);
        val additionalVolumes = buildTransshipmentActPositionsAdditionalVolumes(TRANSSHIPMENT_ACT_POSITIONS.ID);

        final String commercialDocuments = "commercial_documents";
        return name(commercialDocuments)
                .as(select(basePlanBatches.field(PLAN_BATCH_ID).as(PLAN_BATCH_ID),
                        basePlanBatches.field(SALES_PLACE_ID).as(SALES_PLACE_ID),
                        basePlanBatches.field(SALES_PLACE_NAME).as(SALES_PLACE_NAME),
                        basePlanBatches.field(COUNTERPARTY_ID).as(COUNTERPARTY_ID),
                        basePlanBatches.field(COUNTERPARTY_NAME).as(COUNTERPARTY_NAME),
                        TRANSSHIPMENT_ACTS.DATE.as(DOCUMENT_DATE),
                        tankerName.field(TANKER_NAME_ENGLISH).as(TANKER_NAME),
                        basePlanBatches.field(CONTRACTS_FULL_NUMBER).as(CONTRACTS_FULL_NUMBER),
                        basePlanBatches.field(CCD_EXTERNAL_NUMBER).as(CCD_EXTERNAL_NUMBER),
                        basePlanBatches.field(ROUTE_TELEGRAM_NUMBER).as(ROUTE_TELEGRAM_NUMBER),
                        sum(additionalVolumes.field(MASS_GROSS)).as(MASS_GROSS),
                        sum(convertedNetAmount).as(NET_MASS_IN_TONS),
                        SHIPMENT_CONDITIONS.CODE.as(SHIPMENT_CONDITION_CODE),
                        coalesce(TANKERLOAD_POSITIONS.TANKERLOAD_POSITION_SHIPMENT_STATUS, LOADED.name()).as(STATUS),
                        sum(additionalVolumes.field(BARREL_VOLUME)).as(BARREL_VOLUME),
                        sum(additionalVolumes.field(MASS_GOST)).as(MASS_GOST))
                        .from(basePlanBatches)
                        .join(TRANSSHIPMENT_ACT_POSITIONS)
                            .on(TRANSSHIPMENT_ACT_POSITIONS.PLAN_BATCH_ID.eq(basePlanBatches.field(PLAN_BATCH_ID)))
                        .join(TRANSSHIPMENT_ACTS)
                            .on(TRANSSHIPMENT_ACTS.ID.eq(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID))
                        .join(TRANSSHIPMENT_ACT_TYPES)
                            .on(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_ACT_TYPE_ID.eq(TRANSSHIPMENT_ACT_TYPES.ID))
                        .join(UOMS)
                            .on(TRANSSHIPMENT_ACT_POSITIONS.UOM_ID.eq(UOMS.ID))
                        .join(SHIPMENT_CONDITIONS)
                            .on(TRANSSHIPMENT_ACTS.SHIPMENT_CONDITION_ID.eq(SHIPMENT_CONDITIONS.ID))
                        .leftJoin(TANKERLOAD_POSITIONS)
                            .on(TRANSSHIPMENT_ACT_POSITIONS.TANKERLOAD_POSITION_ID.eq(TANKERLOAD_POSITIONS.ID))
                        .outerApply(tankerName)
                        .outerApply(additionalVolumes)
                        .where(TRANSSHIPMENT_ACT_POSITIONS.DELETED.isFalse()
                                .and(TANKERLOAD_POSITIONS.DELETED.isDistinctFrom(true))
                                .and(TRANSSHIPMENT_ACTS.CARGO_TYPE.eq(OIL.name())
                                        .and(notExists(buildActInPreviousActNumber(TRANSSHIPMENT_ACTS.ID)))
                                        .and(TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE.ne(COMMISSION_ACCEPTANCE.name()))
                                        .andNot(TRANSSHIPMENT_ACT_TYPES.OUTSIDE))
                                .and(permittedRouteNodeCondition(
                                        searchCriteria.getUsername(),
                                        basePlanBatches.field(DEPARTURE_POINT_ID),
                                        TRANSSHIPMENT_ACTS.DESTINATION_POINT_ID))
                                .and(buildUserRestrictionCondition(searchCriteria.getUsername(),
                                        SHIPMENT_CONDITIONS.ID,
                                        UUID.class,
                                        UserRestrictionType.SHIPMENT_CONDITION)))
                        .groupBy(PLAN_BATCH_ID,
                                SALES_PLACE_ID,
                                SALES_PLACE_NAME,
                                COUNTERPARTY_ID,
                                COUNTERPARTY_NAME,
                                TANKER_NAME,
                                TRANSSHIPMENT_ACTS.ID,
                                DOCUMENT_DATE,
                                CONTRACTS_FULL_NUMBER,
                                CCD_EXTERNAL_NUMBER,
                                ROUTE_TELEGRAM_NUMBER,
                                SHIPMENT_CONDITION_CODE,
                                STATUS));
    }

    private Select<? extends Record> buildPlanBatchesQuery(CommonTableExpression<? extends Record> basePlanBatches,
                                                           CommonTableExpression<? extends Record> commercialDocs) {
        val pipeTransportationValues = buildPipeTransportationValues(basePlanBatches.field(SHIPPING_DOCUMENT_ID));
        val grossVolume = resolvePlanBatchesGrossVolume(pipeTransportationValues, basePlanBatches, commercialDocs);
        val status = resolvePlanBatchesStatus(basePlanBatches, commercialDocs);

        return select(basePlanBatches.field(PLAN_BATCH_ID).as(PLAN_BATCH_ID),
                basePlanBatches.field(SALES_PLACE_ID).as(SALES_PLACE_ID),
                basePlanBatches.field(SALES_PLACE_NAME).as(SALES_PLACE_NAME),
                basePlanBatches.field(COUNTERPARTY_ID).as(COUNTERPARTY_ID),
                basePlanBatches.field(COUNTERPARTY_NAME).as(COUNTERPARTY_NAME),
                inline((LocalDate) null).as(DOCUMENT_DATE),
                inline(null, TANKER_NAME).as(TANKER_NAME),
                basePlanBatches.field(CONTRACTS_FULL_NUMBER).as(CONTRACTS_FULL_NUMBER),
                basePlanBatches.field(CCD_EXTERNAL_NUMBER).as(CCD_EXTERNAL_NUMBER),
                basePlanBatches.field(ROUTE_TELEGRAM_NUMBER).as(ROUTE_TELEGRAM_NUMBER),
                grossVolume.as(MASS_GROSS),
                inline(null, NET_MASS_IN_TONS).as(NET_MASS_IN_TONS),
                basePlanBatches.field(PB_SHIPMENT_CONDITION_CODE).as(SHIPMENT_CONDITION_CODE),
                status.as(STATUS),
                inline(null, BARREL_VOLUME).as(BARREL_VOLUME),
                inline(null, MASS_GOST).as(MASS_GOST))
                .from(basePlanBatches)
                .outerApply(pipeTransportationValues)
                .where(grossVolume.ne(BigDecimal.ZERO));
    }

    private Field<BigDecimal> resolvePlanBatchesGrossVolume(Select<?> pipeTransportationValues,
                                                            CommonTableExpression<? extends Record> basePlanBatches,
                                                            CommonTableExpression<? extends Record> commercialDocs) {
        val actsGostAmount = select(sum(MASS_GOST))
                .from(commercialDocs)
                .where(commercialDocs.field(PLAN_BATCH_ID).eq(basePlanBatches.field(PLAN_BATCH_ID)))
                .groupBy(PLAN_BATCH_ID);
        val massGost = coalesce(actsGostAmount, BigDecimal.ZERO);
        val tailValue = coalesce(pipeTransportationValues.field(TAIL_VALUE), BigDecimal.ZERO);
        val planBatchType = basePlanBatches.field(PLAN_BATCH_TYPE);
        val planBatchQuantity = basePlanBatches.field(PB_QUANTITY);

        return when(planBatchType.eq(COMMISSION_OIL_WITHOUT_TRANSPORTATION.name()),
                        planBatchQuantity.subtract(massGost))
               .when(planBatchType.eq(COMMISSION_OIL_WITH_TRANSPORTATION.name()),
                        when(basePlanBatches.field(ROUTE_TELEGRAM_NUMBER).isNull(), planBatchQuantity)
                                .otherwise(tailValue.subtract(massGost)));
    }

    private Field<String> resolvePlanBatchesStatus(CommonTableExpression<? extends Record> basePlanBatches,
                                                   CommonTableExpression<? extends Record> commercialDocuments) {
        val routeTelegramNumber = basePlanBatches.field(ROUTE_TELEGRAM_NUMBER);
        val planBatchType = basePlanBatches.field(PLAN_BATCH_TYPE);
        val orderId = basePlanBatches.field(TRANSPORTATION_ORDER_ID);
        val linkedActsExist = exists(selectOne()
                .from(commercialDocuments)
                .where(commercialDocuments.field(PLAN_BATCH_ID).eq(basePlanBatches.field(PLAN_BATCH_ID))));

        return when(planBatchType.eq(COMMISSION_OIL_WITHOUT_TRANSPORTATION.name()),
                    when(linkedActsExist, LOADING_WAITING.name()).otherwise(RESOURCES_CONFIRMATION.name()))
               .when(planBatchType.eq(COMMISSION_OIL_WITH_TRANSPORTATION.name()),
                   when(orderId.isNull().and(routeTelegramNumber.isNull()), RESOURCES_CONFIRMATION.name())
                   .when(orderId.isNotNull().and(routeTelegramNumber.isNull()), REGISTRATION.name())
                   .when(orderId.isNotNull().and(routeTelegramNumber.isNotNull()), LOADING_WAITING.name()));
    }

    private OperationSummaryPrintedFormProducer convert(Map.Entry<Record, Result<Record>> row,
                                                        LoadingStatusConverter loadingStatusConverter) {
        Record key = row.getKey();

        var producerName = key.get(COUNTERPARTY_NAME);
        var producerId = key.get(COUNTERPARTY_ID);
        var salesPlaceName = key.get(SALES_PLACE_NAME);

        var positions = row.getValue()
                .stream()
                .map(p -> buildPosition(p, loadingStatusConverter))
                .collect(toList());

        CounterpartyDto producer = CounterpartyDto.builder()
                .id(producerId)
                .name(producerName)
                .build();
        OperationSummaryPrintedFormSalesPlace salesPlace =
                new OperationSummaryPrintedFormSalesPlace(salesPlaceName, positions);

        return new OperationSummaryPrintedFormProducer(producer, List.of(salesPlace));
    }

    private OperationSummaryPrintedFormPosition buildPosition(Record row,
                                                              LoadingStatusConverter loadingStatusConverter) {
        String ccd = row.get(CCD_EXTERNAL_NUMBER);

        return OperationSummaryPrintedFormPosition.builder()
                .tankerName(row.get(TANKER_NAME))
                .shipmentConditionCode(row.get(SHIPMENT_CONDITION_CODE))
                .salesPlaceName(row.get(SALES_PLACE_NAME))
                .documentDate(convertToDate(row.get(DOCUMENT_DATE)))
                .contractNumber(row.get(CONTRACTS_FULL_NUMBER))
                .ccdLastNumber(ccd == null
                        ? null
                        : ccd.replaceAll(".*/", ""))
                .routeTelegramNumber(row.get(ROUTE_TELEGRAM_NUMBER))
                .volumeTonGross(row.get(MASS_GROSS))
                .volumeTon(row.get(NET_MASS_IN_TONS))
                .volumeBarrel(row.get(BARREL_VOLUME))
                .volumeTonGost(row.get(MASS_GOST))
                .loadingStatus(row.get(STATUS, loadingStatusConverter))
                .build();
    }

    private List<OperationSummaryPrintedFormProducer> mergeByProducer(List<OperationSummaryPrintedFormProducer> forms) {
        Map<CounterpartyDto, List<OperationSummaryPrintedFormSalesPlace>> groupedPrintedForms = new HashMap<>();

        forms.forEach(f -> groupedPrintedForms.computeIfAbsent(f.getProducer(), k -> new ArrayList<>())
                .addAll(f.getSalesPlaces()));

        return groupedPrintedForms.entrySet()
                .stream()
                .map(entry -> new OperationSummaryPrintedFormProducer(entry.getKey(), entry.getValue()))
                .sorted(Comparator.comparing(o -> extractField(o.getProducer(), CounterpartyDto::getName)))
                .collect(toList());
    }
}
