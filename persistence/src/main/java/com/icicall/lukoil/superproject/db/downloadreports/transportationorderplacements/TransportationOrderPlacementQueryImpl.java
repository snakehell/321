package com.icicall.lukoil.superproject.db.downloadreports.transportationorderplacements;

import com.icicall.lukoil.superproject.application.transportationorders.TransportationOrderPlacementQuery;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.enums.ReadinessStatus;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchType;
import com.icicall.lukoil.superproject.common.web.responsiblepersons.ResponsiblePersonDto;
import com.icicall.lukoil.superproject.common.web.responsiblepersons.authorities.AuthorityDocumentDto;
import com.icicall.lukoil.superproject.common.web.responsiblepersons.authorities.AuthorityDto;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderDto;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderOperationType;
import com.icicall.lukoil.superproject.common.web.transportationorders.placements.multiple.PlacementOrderSearchCriteria;
import com.icicall.lukoil.superproject.common.web.transportationorders.placements.multiple.PlanBatchOrderPlacementDto;
import com.icicall.lukoil.superproject.common.web.transportationorders.placements.multiple.PlanBatchOrderPlacementGroupRow;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.converters.CargoTypeConverter;
import com.icicall.lukoil.superproject.db.converters.DocumentTypeConverter;
import com.icicall.lukoil.superproject.db.converters.PlanBatchTypeConverter;
import com.icicall.lukoil.superproject.db.converters.PrintedFormAuthorityConverter;
import com.icicall.lukoil.superproject.db.converters.ReadinessStatusConverter;
import com.icicall.lukoil.superproject.db.converters.TransportationOrderTypeConverter;
import com.icicall.lukoil.superproject.db.routines.GetCounterpartyData;
import com.icicall.lukoil.superproject.db.tables.Counterparties;
import com.icicall.lukoil.superproject.db.tables.RouteNodes;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Condition;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Result;
import org.jooq.Select;
import org.jooq.Table;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.web.cargomovement.CargoType.OIL;
import static com.icicall.lukoil.superproject.common.web.cargomovement.CargoType.OIL_PRODUCT;
import static com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderOperationType.CORRECTION;
import static com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderOperationType.CREATION;
import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;
import static com.icicall.lukoil.superproject.db.Routines.getCounterpartyData;
import static com.icicall.lukoil.superproject.db.Tables.AUTHORITIES;
import static com.icicall.lukoil.superproject.db.Tables.AUTHORITY_DOCUMENTS;
import static com.icicall.lukoil.superproject.db.Tables.AUTHORITY_DOCUMENTS_COUNTERPARTIES;
import static com.icicall.lukoil.superproject.db.Tables.BUSINESS_OPERATIONS;
import static com.icicall.lukoil.superproject.db.Tables.COUNTERPARTIES;
import static com.icicall.lukoil.superproject.db.Tables.MATERIAL_TECHNICAL_RESOURCES;
import static com.icicall.lukoil.superproject.db.Tables.OIL_TYPES;
import static com.icicall.lukoil.superproject.db.Tables.PLAN_BATCHES;
import static com.icicall.lukoil.superproject.db.Tables.RESPONSIBLE_PERSONS;
import static com.icicall.lukoil.superproject.db.Tables.ROUTE_NODES;
import static com.icicall.lukoil.superproject.db.Tables.SHIPPING_DOCUMENTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSPORTATION_ORDERS;
import static com.icicall.lukoil.superproject.db.planbatches.PlanBatchesModifiedView.modifiedPlanBatches;
import static com.icicall.lukoil.superproject.db.transportationorders.LastUnloadedTransportationOrdersView.MAX_CHANGE_NUMBER;
import static com.icicall.lukoil.superproject.db.transportationorders.LastUnloadedTransportationOrdersView.MAX_SERIAL_NUMBER;
import static com.icicall.lukoil.superproject.db.transportationorders.LastUnloadedTransportationOrdersView.TRANSPORTATION_ORDER_TYPE;
import static com.icicall.lukoil.superproject.db.transportationorders.LastUnloadedTransportationOrdersView.buildLastUnloadedTransportationOrderFromRecord;
import static com.icicall.lukoil.superproject.db.transportationorders.LastUnloadedTransportationOrdersView.getLastUnloadedOrder;
import static com.icicall.lukoil.superproject.db.views.CargoTypeRestrictionsViews.getAvailableMtrClassesExpression;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CARGO_TYPE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CODE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.ID;
import static com.icicall.lukoil.superproject.db.views.ProducerSalesPlaceRestrictionConditionBuilder.buildProducerSalesPlaceRestriction;
import static com.icicall.lukoil.superproject.domain.main.enums.Market.INTERNAL;
import static com.icicall.lukoil.superproject.domain.main.transportationorders.TransportationOrderType.MULTIPLE;
import static org.jooq.impl.DSL.exists;
import static org.jooq.impl.DSL.field;

/**
 * Запрос на выборку данных для размещения множественного Транспортного заказа.
 */
@Repository
@Transactional(readOnly = true)
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransportationOrderPlacementQueryImpl implements TransportationOrderPlacementQuery {
    private static final GetCounterpartyData CONSIGNOR =
            getCounterpartyData(PLAN_BATCHES.CONSIGNOR_ID, PLAN_BATCHES.CREATION_DATE).as("consignor");
    private static final GetCounterpartyData TARIFF_PAYER =
            getCounterpartyData(PLAN_BATCHES.TRANSPORTATION_TARIFF_PAYER_ID, PLAN_BATCHES.CREATION_DATE)
                    .as("tariff_payer");
    private static final GetCounterpartyData PRODUCER =
            getCounterpartyData(PLAN_BATCHES.PRODUCER_ID, PLAN_BATCHES.CREATION_DATE).as("producer");
    private static final RouteNodes DEPARTURE_POINT = ROUTE_NODES.as("departure_point");
    private static final RouteNodes DESTINATION_POINT = ROUTE_NODES.as("destination_point");
    private static final GetCounterpartyData CONSIGNEE =
            getCounterpartyData(PLAN_BATCHES.CONSIGNEE_ID, PLAN_BATCHES.CREATION_DATE).as("consignee");
    private static final Counterparties AD_COUNTERPARTIES = COUNTERPARTIES.as("ad_counterparties");

    private static final Field<Boolean> MODIFIED = field("MODIFIED", Boolean.class);

    final Jooq jooq;
    final PrintedFormAuthorityConverter printedFormAuthorityConverter = new PrintedFormAuthorityConverter();
    final DocumentTypeConverter documentTypeConverter = new DocumentTypeConverter();

    @Override
    public List<PlanBatchOrderPlacementDto> perform(PlacementOrderSearchCriteria searchCriteria) {
        val availableMtrClasses = getAvailableMtrClassesExpression(searchCriteria.getUsername());
        var lastUnloadedOrdersTable = getLastUnloadedOrder(PLAN_BATCHES.ID);
        val cargoTypeConverter = new CargoTypeConverter();
        val planBatchTypeConverter = new PlanBatchTypeConverter();
        val transportationOrderTypeConverter = new TransportationOrderTypeConverter();
        val readinessStatusConverter = new ReadinessStatusConverter();
        val modifiedPlanBatchesView = modifiedPlanBatches(PLAN_BATCHES.ID,
                lastUnloadedOrdersTable.field(ID),
                SHIPPING_DOCUMENTS.ROUTE_TELEGRAM_NUMBER,
                SHIPPING_DOCUMENTS.ROUTE_TELEGRAM_DATE);

        var query = jooq.create()
                .withRecursive(availableMtrClasses)
                .select(
                        PLAN_BATCHES.ID,
                        PLAN_BATCHES.READINESS_STATUS,
                        BUSINESS_OPERATIONS.CODE,
                        BUSINESS_OPERATIONS.PLAN_BATCH_TYPE,
                        OIL_TYPES.NAME,
                        MATERIAL_TECHNICAL_RESOURCES.NAME,
                        PLAN_BATCHES.QUANTITY_NET,
                        PLAN_BATCHES.PRODUCER_ID,
                        PRODUCER.NAME,
                        PRODUCER.CODE,
                        DEPARTURE_POINT.NAME,
                        DESTINATION_POINT.NAME,
                        CONSIGNEE.NAME,
                        CONSIGNOR.NAME,
                        TARIFF_PAYER.NAME,
                        PLAN_BATCHES.HEAD_LOSS_CALCULATED,
                        availableMtrClasses.field(CARGO_TYPE),
                        lastUnloadedOrdersTable.field(ID),
                        lastUnloadedOrdersTable.field(TRANSPORTATION_ORDERS.SHIPPING_PERIOD),
                        lastUnloadedOrdersTable.field(TRANSPORTATION_ORDERS.QUANTITY),
                        lastUnloadedOrdersTable.field(TRANSPORTATION_ORDERS.NUMBER),
                        lastUnloadedOrdersTable.field(MAX_SERIAL_NUMBER),
                        lastUnloadedOrdersTable.field(MAX_CHANGE_NUMBER),
                        lastUnloadedOrdersTable.field(TRANSPORTATION_ORDER_TYPE),
                        lastUnloadedOrdersTable.field(TRANSPORTATION_ORDERS.OUTGOING_NUMBER),
                        lastUnloadedOrdersTable.field(TRANSPORTATION_ORDERS.OUTGOING_NUMBER_DATE),
                        lastUnloadedOrdersTable.field(TRANSPORTATION_ORDERS.EXECUTIVE),
                        lastUnloadedOrdersTable.field(TRANSPORTATION_ORDERS.PLANNED_ORDER_NUMBER),
                        lastUnloadedOrdersTable.field(TRANSPORTATION_ORDERS.PLANNED_ORDER_DATE),
                        lastUnloadedOrdersTable.field(TRANSPORTATION_ORDERS.PLANNED_ORDER_CHANGE_NUMBER),
                        field(exists(modifiedPlanBatchesView)).as(MODIFIED),
                        PLAN_BATCHES.DELETED,
                        AUTHORITY_DOCUMENTS.ID,
                        AUTHORITY_DOCUMENTS.AUTHORITY_ID,
                        AUTHORITY_DOCUMENTS.NUMBER,
                        AUTHORITY_DOCUMENTS.DOCUMENT_TYPE,
                        AUTHORITY_DOCUMENTS.SINCE_DATE,
                        AUTHORITY_DOCUMENTS.TILL_DATE,
                        AUTHORITIES.ID,
                        AUTHORITIES.PRINTED_FORM_AUTHORITY,
                        AUTHORITIES.BY_DEFAULT,
                        AUTHORITIES.RESPONSIBLE_PERSON_ID,
                        RESPONSIBLE_PERSONS.ID,
                        RESPONSIBLE_PERSONS.NAME,
                        RESPONSIBLE_PERSONS.LAST_NAME,
                        RESPONSIBLE_PERSONS.MIDDLE_NAME,
                        AD_COUNTERPARTIES.ID,
                        AD_COUNTERPARTIES.NAME,
                        AD_COUNTERPARTIES.CODE
                )
                .from(PLAN_BATCHES)
                .join(BUSINESS_OPERATIONS).on(PLAN_BATCHES.BUSINESS_OPERATION_ID.eq(BUSINESS_OPERATIONS.ID))
                .join(MATERIAL_TECHNICAL_RESOURCES).on(PLAN_BATCHES.MATERIAL_ID.eq(MATERIAL_TECHNICAL_RESOURCES.ID))
                .join(availableMtrClasses).on(MATERIAL_TECHNICAL_RESOURCES.MATERIAL_CLASS_CODE
                        .eq(availableMtrClasses.field(CODE)))
                .leftJoin(DEPARTURE_POINT).on(DEPARTURE_POINT.ID.eq(PLAN_BATCHES.DEPARTURE_POINT_ID))
                .leftJoin(DESTINATION_POINT).on(DESTINATION_POINT.ID.eq(PLAN_BATCHES.DESTINATION_POINT_ID))
                .leftJoin(SHIPPING_DOCUMENTS).on(SHIPPING_DOCUMENTS.ID.eq(PLAN_BATCHES.SHIPPING_DOCUMENT_ID))
                .leftJoin(OIL_TYPES).on(PLAN_BATCHES.OIL_TYPE_ID.eq(OIL_TYPES.ID))
                .leftJoin(AUTHORITY_DOCUMENTS)
                    .on(AUTHORITY_DOCUMENTS.ID.eq(PLAN_BATCHES.TRANSPORTATION_ORDER_AUTHORITY_DOCUMENT_ID))
                .leftJoin(AUTHORITIES)
                    .on(AUTHORITIES.ID.eq(AUTHORITY_DOCUMENTS.AUTHORITY_ID))
                .leftJoin(RESPONSIBLE_PERSONS)
                    .on(RESPONSIBLE_PERSONS.ID.eq(AUTHORITIES.RESPONSIBLE_PERSON_ID))
                .leftJoin(AUTHORITY_DOCUMENTS_COUNTERPARTIES)
                    .on(AUTHORITY_DOCUMENTS_COUNTERPARTIES.AUTHORITY_DOCUMENT_ID.eq(AUTHORITY_DOCUMENTS.ID))
                .leftJoin(AD_COUNTERPARTIES)
                    .on(AD_COUNTERPARTIES.ID.eq(AUTHORITY_DOCUMENTS_COUNTERPARTIES.COUNTERPARTY_ID))
                .crossApply(CONSIGNOR)
                .outerApply(lastUnloadedOrdersTable)
                .outerApply(PRODUCER)
                .outerApply(CONSIGNEE)
                .outerApply(TARIFF_PAYER)
                .where(buildCondition(searchCriteria, lastUnloadedOrdersTable));

        Field<?>[] keys = {
                PLAN_BATCHES.ID,
                PLAN_BATCHES.READINESS_STATUS,
                BUSINESS_OPERATIONS.CODE,
                BUSINESS_OPERATIONS.PLAN_BATCH_TYPE,
                OIL_TYPES.NAME,
                MATERIAL_TECHNICAL_RESOURCES.NAME,
                PLAN_BATCHES.QUANTITY_NET,
                PLAN_BATCHES.PRODUCER_ID,
                PRODUCER.NAME,
                PRODUCER.CODE,
                DEPARTURE_POINT.NAME,
                DESTINATION_POINT.NAME,
                CONSIGNEE.NAME,
                CONSIGNOR.NAME,
                TARIFF_PAYER.NAME,
                PLAN_BATCHES.HEAD_LOSS_CALCULATED,
                availableMtrClasses.field(CARGO_TYPE),
                lastUnloadedOrdersTable.field(ID),
                lastUnloadedOrdersTable.field(TRANSPORTATION_ORDERS.SHIPPING_PERIOD),
                lastUnloadedOrdersTable.field(TRANSPORTATION_ORDERS.QUANTITY),
                lastUnloadedOrdersTable.field(TRANSPORTATION_ORDERS.NUMBER),
                lastUnloadedOrdersTable.field(MAX_SERIAL_NUMBER),
                lastUnloadedOrdersTable.field(MAX_CHANGE_NUMBER),
                lastUnloadedOrdersTable.field(TRANSPORTATION_ORDER_TYPE),
                lastUnloadedOrdersTable.field(TRANSPORTATION_ORDERS.OUTGOING_NUMBER),
                lastUnloadedOrdersTable.field(TRANSPORTATION_ORDERS.OUTGOING_NUMBER_DATE),
                lastUnloadedOrdersTable.field(TRANSPORTATION_ORDERS.EXECUTIVE),
                lastUnloadedOrdersTable.field(TRANSPORTATION_ORDERS.PLANNED_ORDER_NUMBER),
                lastUnloadedOrdersTable.field(TRANSPORTATION_ORDERS.PLANNED_ORDER_DATE),
                lastUnloadedOrdersTable.field(TRANSPORTATION_ORDERS.PLANNED_ORDER_CHANGE_NUMBER),
                MODIFIED,
                PLAN_BATCHES.DELETED,
                AUTHORITY_DOCUMENTS.ID,
                AUTHORITY_DOCUMENTS.AUTHORITY_ID,
                AUTHORITY_DOCUMENTS.NUMBER,
                AUTHORITY_DOCUMENTS.DOCUMENT_TYPE,
                AUTHORITY_DOCUMENTS.SINCE_DATE,
                AUTHORITY_DOCUMENTS.TILL_DATE,
                AUTHORITIES.ID,
                AUTHORITIES.PRINTED_FORM_AUTHORITY,
                AUTHORITIES.BY_DEFAULT,
                AUTHORITIES.RESPONSIBLE_PERSON_ID,
                RESPONSIBLE_PERSONS.ID,
                RESPONSIBLE_PERSONS.NAME,
                RESPONSIBLE_PERSONS.LAST_NAME,
                RESPONSIBLE_PERSONS.MIDDLE_NAME
        };

        Field<?>[] values = {
                AD_COUNTERPARTIES.ID,
                AD_COUNTERPARTIES.NAME,
                AD_COUNTERPARTIES.CODE
        };

        return query.fetchGroups(keys, values)
                .entrySet()
                .stream()
                .map(p -> convert(p, availableMtrClasses,
                        cargoTypeConverter,
                        planBatchTypeConverter,
                        transportationOrderTypeConverter,
                        readinessStatusConverter,
                        lastUnloadedOrdersTable))
                .collect(Collectors.toList());
    }

    private PlanBatchOrderPlacementDto convert(Map.Entry<Record, Result<Record>> row,
                                               Table<? extends Record> availableMtrClasses,
                                               CargoTypeConverter cargoTypeConverter,
                                               PlanBatchTypeConverter planBatchTypeConverter,
                                               TransportationOrderTypeConverter transportationOrderTypeConverter,
                                               ReadinessStatusConverter readinessStatusConverter,
                                               Select<? extends Record> lastUnloadOrders) {
        Record key = row.getKey();

        CargoType cargoType = key.get(availableMtrClasses.field(CARGO_TYPE), cargoTypeConverter);
        PlanBatchType planBatchType = key.get(BUSINESS_OPERATIONS.PLAN_BATCH_TYPE, planBatchTypeConverter);
        ReadinessStatus readinessStatus = key.get(PLAN_BATCHES.READINESS_STATUS, readinessStatusConverter);
        CounterpartyDto producer = CounterpartyDto.builder()
                .id(key.get(PLAN_BATCHES.PRODUCER_ID))
                .code(key.get(PRODUCER.CODE))
                .name(key.get(PRODUCER.NAME))
                .build();

        TransportationOrderDto lastUnloadedOrder = buildLastUnloadedTransportationOrderFromRecord(key, lastUnloadOrders,
                transportationOrderTypeConverter);
        Integer outgoingNumber = extractField(lastUnloadedOrder, TransportationOrderDto::getOutgoingNumber);

        AuthorityDocumentDto authorityDocument = buildAuthorityDocument(row);

        return PlanBatchOrderPlacementDto.builder()
                .id(key.get(PLAN_BATCHES.ID))
                .planBatchType(planBatchType)
                .readinessStatus(readinessStatus)
                .volume(key.get(PLAN_BATCHES.QUANTITY_NET))
                .cargoName(buildCargoName(key, cargoType))
                .producer(producer)
                .departurePoint(key.get(DEPARTURE_POINT.NAME))
                .destinationPoint(key.get(DESTINATION_POINT.NAME))
                .consignee(key.get(CONSIGNEE.NAME))
                .consignor(key.get(CONSIGNOR.NAME))
                .tariffPayer(key.get(TARIFF_PAYER.NAME))
                .headLossCalculated(key.get(PLAN_BATCHES.HEAD_LOSS_CALCULATED))
                .lastUnloadedOrder(lastUnloadedOrder)
                .groupKey(buildGroupKey(key, outgoingNumber))
                .modified(key.get(MODIFIED))
                .deleted(key.get(PLAN_BATCHES.DELETED))
                .authorityDocument(authorityDocument)
                .build();
    }

    private String buildCargoName(Record row, CargoType cargoType) {
        if (cargoType == OIL) {
            return row.get(OIL_TYPES.NAME);
        }

        return row.get(MATERIAL_TECHNICAL_RESOURCES.NAME);
    }

    private CounterpartyDto buildCounterparty(Counterparties counterparties, Record row) {
        return CounterpartyDto.builder()
                .id(row.get(counterparties.ID))
                .code(row.get(counterparties.CODE))
                .name(row.get(counterparties.NAME))
                .build();
    }

    private AuthorityDocumentDto buildAuthorityDocument(Map.Entry<Record, Result<Record>> row) {
        Record key = row.getKey();

        AuthorityDto authority = buildAuthority(key);
        var counterparties = row.getValue()
                .stream()
                .map(v -> buildCounterparty(AD_COUNTERPARTIES, v))
                .collect(Collectors.toList());

        return AuthorityDocumentDto.builder()
                .id(key.get(AUTHORITY_DOCUMENTS.ID))
                .counterparties(counterparties)
                .authority(authority)
                .tillDate(key.get(AUTHORITY_DOCUMENTS.TILL_DATE))
                .sinceDate(key.get(AUTHORITY_DOCUMENTS.SINCE_DATE))
                .number(key.get(AUTHORITY_DOCUMENTS.NUMBER))
                .documentType(key.get(AUTHORITY_DOCUMENTS.DOCUMENT_TYPE, documentTypeConverter))
                .build();
    }

    private AuthorityDto buildAuthority(Record row) {
        ResponsiblePersonDto responsiblePerson = buildResponsiblePerson(row);

        return AuthorityDto.builder()
                .id(row.get(AUTHORITIES.ID))
                .byDefault(row.get(AUTHORITIES.BY_DEFAULT))
                .printedFormAuthority(row.get(AUTHORITIES.PRINTED_FORM_AUTHORITY, printedFormAuthorityConverter))
                .responsiblePerson(responsiblePerson)
                .build();
    }

    private ResponsiblePersonDto buildResponsiblePerson(Record row) {
        return ResponsiblePersonDto.builder()
                .id(row.get(RESPONSIBLE_PERSONS.ID))
                .name(row.get(RESPONSIBLE_PERSONS.NAME))
                .middleName(row.get(RESPONSIBLE_PERSONS.MIDDLE_NAME))
                .lastName(row.get(RESPONSIBLE_PERSONS.LAST_NAME))
                .build();
    }

    private PlanBatchOrderPlacementGroupRow buildGroupKey(Record row,
                                                          Integer outgoingNumber) {
        return new PlanBatchOrderPlacementGroupRow(
                row.get(CONSIGNOR.NAME),
                row.get(TARIFF_PAYER.NAME),
                row.get(PLAN_BATCHES.HEAD_LOSS_CALCULATED),
                outgoingNumber);
    }

    private Condition buildCondition(PlacementOrderSearchCriteria searchCriteria,
                                     Select<? extends Record> lastUnloadedOrders) {
        Condition condition = PLAN_BATCHES.MARKET.eq(INTERNAL.name())
                .and(PLAN_BATCHES.CARGO_TYPE.eq(OIL_PRODUCT.name()))
                .and(buildProducerSalesPlaceRestriction(searchCriteria.getUsername(),
                        PLAN_BATCHES.PRODUCER_ID,
                        PLAN_BATCHES.SALES_PLACE_ID));

        Field<UUID> lastUnloadedOrderId = lastUnloadedOrders.field(ID);
        TransportationOrderOperationType currentOperationType = searchCriteria.getOperationType();
        if (CREATION == currentOperationType) {
            condition = condition.and(lastUnloadedOrderId.isNull()
                    .and(PLAN_BATCHES.DELETED.isFalse()));
        } else if (CORRECTION == currentOperationType) {
            condition = condition.and(lastUnloadedOrderId.isNotNull())
                    .and(PLAN_BATCHES.TRANSPORTATION_ORDER_ID.isNull())
                    .and(lastUnloadedOrders.field(TRANSPORTATION_ORDER_TYPE).eq(MULTIPLE.name()));
        }

        if (searchCriteria.getShippingPeriod() != null) {
            condition = condition.and(PLAN_BATCHES.SHIPPING_PERIOD.eq(searchCriteria.getShippingPeriod().atDay(1)));
        }

        return condition;
    }
}
