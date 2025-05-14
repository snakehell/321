package com.icicall.lukoil.superproject.db.downloadreports.operationalsummary;

import com.icicall.lukoil.superproject.application.downloadreports.operationsummary.OperationSummaryPrintedFormQuery;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.downloadreports.operationsummary.LoadingStatus;
import com.icicall.lukoil.superproject.common.web.downloadreports.operationsummary.OperationSummaryPrintedForm;
import com.icicall.lukoil.superproject.common.web.downloadreports.operationsummary.OperationSummaryPrintedFormPosition;
import com.icicall.lukoil.superproject.common.web.downloadreports.operationsummary.OperationSummaryPrintedFormProducer;
import com.icicall.lukoil.superproject.common.web.downloadreports.operationsummary.OperationSummaryPrintedFormSalesPlace;
import com.icicall.lukoil.superproject.common.web.downloadreports.operationsummary.OperationSummarySearchCriteria;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.userrestrictions.UserRestrictionType;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.NonNull;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Condition;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Result;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.KsssCodeConstants.ShipmentCondition.SEA;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.KG;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.TON;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.TON_GROSS;
import static com.icicall.lukoil.superproject.common.utils.DateUtils.convertToDate;
import static com.icicall.lukoil.superproject.common.utils.UomUtils.getConversionRate;
import static com.icicall.lukoil.superproject.common.web.cargomovement.ActionType.COMMISSION_ACCEPTANCE;
import static com.icicall.lukoil.superproject.common.web.cargomovement.ActionType.DISPATCH;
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
import static com.icicall.lukoil.superproject.db.Tables.TRANSPORTATION_ORDERS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITION_AMOUNTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_TYPES;
import static com.icicall.lukoil.superproject.db.Tables.UOMS;
import static com.icicall.lukoil.superproject.db.tankers.TankerNamesView.getTankerNameByDate;
import static com.icicall.lukoil.superproject.db.transshipmentacts.LinkedNextTransshipmentActPositionsView.buildActInPreviousActNumber;
import static com.icicall.lukoil.superproject.db.views.CargoTypeRestrictionsViews.buildUniqueUserCargoTypeRestrictions;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CARGO_TYPE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.MASS_GROSS;
import static com.icicall.lukoil.superproject.db.views.JooqFields.NET_MASS_IN_TONS;
import static com.icicall.lukoil.superproject.db.views.JooqFields.TANKER_NAME_ENGLISH;
import static com.icicall.lukoil.superproject.db.views.ProducerSalesPlaceRestrictionConditionBuilder.buildProducerSalesPlaceRestriction;
import static com.icicall.lukoil.superproject.db.views.RouteNodeRestrictionConditionBuilder.permittedRouteNodeCondition;
import static com.icicall.lukoil.superproject.db.views.UserRestrictionConditionBuilder.buildUserRestrictionCondition;
import static java.util.stream.Collectors.toList;
import static org.jooq.impl.DSL.notExists;
import static org.jooq.impl.DSL.select;
import static org.jooq.impl.DSL.sum;
import static org.jooq.impl.DSL.when;

@Repository
@Transactional(readOnly = true)
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class OperationSummaryPrintedFormQueryImpl implements OperationSummaryPrintedFormQuery {

    Jooq jooq;

    @Override
    public OperationSummaryPrintedForm perform(@NonNull OperationSummarySearchCriteria searchCriteria) {
        val availableCargoTypes = buildUniqueUserCargoTypeRestrictions(searchCriteria.getUsername());
        val tankerName = getTankerNameByDate(TRANSSHIPMENT_ACTS.TANKER_ID, TRANSSHIPMENT_ACTS.DATE);
        val convertedNetAmount =
                when(UOMS.CODE.eq(KG), TRANSSHIPMENT_ACT_POSITIONS.VALUE.multiply(getConversionRate(KG, TON)))
                        .otherwise(TRANSSHIPMENT_ACT_POSITIONS.VALUE);

        val query = jooq.create()
                .select(SALES_PLACES.ID,
                        SALES_PLACES.NAME,
                        COUNTERPARTIES.ID,
                        COUNTERPARTIES.NAME,
                        tankerName.field(TANKER_NAME_ENGLISH).as(TANKER_NAME_ENGLISH),
                        TRANSSHIPMENT_ACTS.DATE,
                        CONTRACTS.FULL_NUMBER,
                        CUSTOM_CARGO_DECLARATIONS.EXTERNAL_NUMBER,
                        SHIPPING_DOCUMENTS.ROUTE_TELEGRAM_NUMBER,
                        sum(TRANSSHIPMENT_ACT_POSITION_AMOUNTS.VALUE).as(MASS_GROSS),
                        sum(convertedNetAmount).as(NET_MASS_IN_TONS),
                        TRANSPORTATION_ORDERS.ID,
                        SHIPMENT_CONDITIONS.CODE,
                        TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE,
                        TANKERLOAD_POSITIONS.TANKERLOAD_POSITION_SHIPMENT_STATUS)
                .from(PLAN_BATCHES)
                .join(availableCargoTypes)
                    .on(availableCargoTypes.field(CARGO_TYPE).eq(OIL.name()))
                .join(BUSINESS_OPERATIONS)
                    .on(PLAN_BATCHES.BUSINESS_OPERATION_ID.eq(BUSINESS_OPERATIONS.ID))
                .leftJoin(SALES_PLACES)
                    .on(PLAN_BATCHES.SALES_PLACE_ID.eq(SALES_PLACES.ID))
                .leftJoin(COUNTERPARTIES)
                    .on(PLAN_BATCHES.PRODUCER_ID.eq(COUNTERPARTIES.ID))
                .leftJoin(TRANSSHIPMENT_ACT_POSITIONS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.PLAN_BATCH_ID.eq(PLAN_BATCHES.ID)
                            .andNot(TRANSSHIPMENT_ACT_POSITIONS.DELETED))
                .leftJoin(TRANSSHIPMENT_ACTS)
                    .on(TRANSSHIPMENT_ACTS.ID.eq(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID))
                .leftJoin(CONTRACTS)
                    .on(PLAN_BATCHES.SALES_CONTRACT_ID.eq(CONTRACTS.ID))
                .leftJoin(CUSTOM_CARGO_DECLARATIONS)
                    .on(PLAN_BATCHES.TEMPORARY_CUSTOM_DECLARATION_ID.eq(CUSTOM_CARGO_DECLARATIONS.ID))
                .leftJoin(SHIPPING_DOCUMENTS)
                    .on(PLAN_BATCHES.SHIPPING_DOCUMENT_ID.eq(SHIPPING_DOCUMENTS.ID))
                .leftJoin(TRANSSHIPMENT_ACT_POSITION_AMOUNTS)
                    .on(TRANSSHIPMENT_ACT_POSITION_AMOUNTS.POSITION_ID.eq(TRANSSHIPMENT_ACT_POSITIONS.ID)
                            .and(TRANSSHIPMENT_ACT_POSITION_AMOUNTS.UOM_ID.eq(select(UOMS.ID)
                                    .from(UOMS)
                                    .where(UOMS.CODE.eq(TON_GROSS)))))
                .leftJoin(UOMS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.UOM_ID.eq(UOMS.ID))
                .leftJoin(SHIPMENT_CONDITIONS)
                    .on(TRANSSHIPMENT_ACTS.SHIPMENT_CONDITION_ID.eq(SHIPMENT_CONDITIONS.ID))
                .leftJoin(TRANSSHIPMENT_ACT_TYPES)
                    .on(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_ACT_TYPE_ID.eq(TRANSSHIPMENT_ACT_TYPES.ID))
                .leftJoin(TRANSPORTATION_ORDERS)
                    .on(PLAN_BATCHES.TRANSPORTATION_ORDER_ID.eq(TRANSPORTATION_ORDERS.ID))
                .leftJoin(TANKERLOAD_POSITIONS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.TANKERLOAD_POSITION_ID.eq(TANKERLOAD_POSITIONS.ID))
                .outerApply(tankerName)
                .where(buildCondition(searchCriteria))
                    .and(buildRestrictionsCondition(searchCriteria))
                .groupBy(PLAN_BATCHES.ID,
                        SALES_PLACES.ID,
                        SALES_PLACES.NAME,
                        COUNTERPARTIES.ID,
                        COUNTERPARTIES.NAME,
                        TANKER_NAME_ENGLISH,
                        TRANSSHIPMENT_ACTS.DATE,
                        CONTRACTS.FULL_NUMBER,
                        CUSTOM_CARGO_DECLARATIONS.EXTERNAL_NUMBER,
                        SHIPPING_DOCUMENTS.ROUTE_TELEGRAM_NUMBER,
                        TRANSPORTATION_ORDERS.ID,
                        SHIPMENT_CONDITIONS.CODE,
                        TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE,
                        TANKERLOAD_POSITIONS.TANKERLOAD_POSITION_SHIPMENT_STATUS)
                .orderBy(SALES_PLACES.NAME, TRANSSHIPMENT_ACTS.DATE);

        Field<?>[] keys = {
                SALES_PLACES.ID,
                SALES_PLACES.NAME,
                COUNTERPARTIES.ID,
                COUNTERPARTIES.NAME
        };

        Field<?>[] values = {
                SALES_PLACES.NAME,
                TANKER_NAME_ENGLISH,
                TRANSSHIPMENT_ACTS.DATE,
                CONTRACTS.FULL_NUMBER,
                CUSTOM_CARGO_DECLARATIONS.EXTERNAL_NUMBER,
                SHIPPING_DOCUMENTS.ROUTE_TELEGRAM_NUMBER,
                MASS_GROSS,
                NET_MASS_IN_TONS,
                TRANSPORTATION_ORDERS.ID,
                SHIPMENT_CONDITIONS.CODE,
                TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE,
                TANKERLOAD_POSITIONS.TANKERLOAD_POSITION_SHIPMENT_STATUS
        };

        return new OperationSummaryPrintedForm(searchCriteria.getMonth(), LocalDate.now(),
                mergeByProducer(query.fetchGroups(keys, values)
                        .entrySet()
                        .stream()
                        .map(this::convert)
                        .collect(Collectors.toList())));
    }

    private Condition buildCondition(@NonNull OperationSummarySearchCriteria searchCriteria) {
        return PLAN_BATCHES.SHIPPING_PERIOD.eq(searchCriteria.getMonth().atDay(1))
                .andNot(PLAN_BATCHES.DELETED)
                .and(TANKERLOAD_POSITIONS.DELETED.isDistinctFrom(true))
                .and(BUSINESS_OPERATIONS.PLAN_BATCH_TYPE.in(COMMISSION_OIL_WITH_TRANSPORTATION.name(),
                        COMMISSION_OIL_WITHOUT_TRANSPORTATION.name()))
                .and(TRANSSHIPMENT_ACTS.ID.isNull()
                        .or(TRANSSHIPMENT_ACTS.CARGO_TYPE.eq(OIL.name())
                                .and(notExists(buildActInPreviousActNumber(TRANSSHIPMENT_ACTS.ID)))
                                .and(TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE.notEqual(COMMISSION_ACCEPTANCE.name()))
                                .andNot(TRANSSHIPMENT_ACT_TYPES.OUTSIDE)));
    }

    private Condition buildRestrictionsCondition(@NonNull OperationSummarySearchCriteria searchCriteria) {
        return permittedRouteNodeCondition(
                searchCriteria.getUsername(),
                PLAN_BATCHES.DEPARTURE_POINT_ID,
                TRANSSHIPMENT_ACTS.DESTINATION_POINT_ID)
                .and(buildUserRestrictionCondition(searchCriteria.getUsername(),
                        SHIPMENT_CONDITIONS.ID,
                        UUID.class,
                        UserRestrictionType.SHIPMENT_CONDITION))
                .and(buildProducerSalesPlaceRestriction(searchCriteria.getUsername(),
                        PLAN_BATCHES.PRODUCER_ID,
                        PLAN_BATCHES.SALES_PLACE_ID));
    }

    private OperationSummaryPrintedFormProducer convert(Map.Entry<Record, Result<Record>> row) {
        Record key = row.getKey();

        var producerName = key.get(COUNTERPARTIES.NAME);
        var producerId = key.get(COUNTERPARTIES.ID);
        var salesPlaceName = key.get(SALES_PLACES.NAME);

        var positions = row.getValue()
                .stream()
                .map(this::buildPosition)
                .collect(toList());

        CounterpartyDto producer = CounterpartyDto.builder()
                .id(producerId)
                .name(producerName)
                .build();
        OperationSummaryPrintedFormSalesPlace salesPlace =
                new OperationSummaryPrintedFormSalesPlace(salesPlaceName, positions);

        return new OperationSummaryPrintedFormProducer(producer, List.of(salesPlace));
    }

    private OperationSummaryPrintedFormPosition buildPosition(Record row) {
        String ccd = row.get(CUSTOM_CARGO_DECLARATIONS.EXTERNAL_NUMBER);

        return OperationSummaryPrintedFormPosition.builder()
                .tankerName(row.get(TANKER_NAME_ENGLISH))
                .salesPlaceName(row.get(SALES_PLACES.NAME))
                .documentDate(convertToDate(row.get(TRANSSHIPMENT_ACTS.DATE)))
                .contractNumber(row.get(CONTRACTS.FULL_NUMBER))
                .ccdLastNumber(ccd == null
                        ? null
                        : ccd.replaceAll(".*/", ""))
                .routeTelegramNumber(row.get(SHIPPING_DOCUMENTS.ROUTE_TELEGRAM_NUMBER))
                .volumeTonGross(row.get(MASS_GROSS))
                .volumeTon(row.get(NET_MASS_IN_TONS))
                .loadingStatus(getLoadingStatus(row))
                .build();
    }

    private LoadingStatus getLoadingStatus(Record row) {
        if (DISPATCH.name().equals(row.get(TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE))
                && SEA.equals(row.get(SHIPMENT_CONDITIONS.CODE))) {
            return row.get(TANKERLOAD_POSITIONS.TANKERLOAD_POSITION_SHIPMENT_STATUS) == null
                    ? null
                    : LoadingStatus.valueOf(row.get(TANKERLOAD_POSITIONS.TANKERLOAD_POSITION_SHIPMENT_STATUS));
        } else {
            if (row.get(TRANSSHIPMENT_ACTS.DATE) != null) {
                return LOADED;
            } else if (row.get(SHIPPING_DOCUMENTS.ROUTE_TELEGRAM_NUMBER) != null) {
                return LOADING_WAITING;
            } else if (row.get(TRANSPORTATION_ORDERS.ID) != null) {
                return REGISTRATION;
            } else {
                return RESOURCES_CONFIRMATION;
            }
        }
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
