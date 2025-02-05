package com.icicall.lukoil.superproject.db.planbatches;

import com.icicall.lukoil.superproject.application.planbatches.PlanBatchesReportQuery;
import com.icicall.lukoil.superproject.common.contracts.ContractDto;
import com.icicall.lukoil.superproject.common.integration.requests.DataFlow;
import com.icicall.lukoil.superproject.common.tankers.TankerDto;
import com.icicall.lukoil.superproject.common.web.businessoperations.BusinessOperationDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.enums.CompareStatus;
import com.icicall.lukoil.superproject.common.web.enums.PaymentOrderStatus;
import com.icicall.lukoil.superproject.common.web.enums.ReadinessStatus;
import com.icicall.lukoil.superproject.common.web.enums.TransferStatus;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchReportDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchReportDto.SubsoilTractVolumeWithLicenceInfo;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchSearchCriteria;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchType;
import com.icicall.lukoil.superproject.common.web.shippingdocuments.ShippingDocumentDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadDto;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.converters.CargoTypeConverter;
import com.icicall.lukoil.superproject.db.converters.PlanBatchTypeConverter;
import com.icicall.lukoil.superproject.db.converters.ReadinessStatusConverter;
import com.icicall.lukoil.superproject.db.converters.TransferStatusConverter;
import com.icicall.lukoil.superproject.db.converters.TransportationOrderTypeConverter;
import com.icicall.lukoil.superproject.db.tables.BusinessOperations;
import com.icicall.lukoil.superproject.db.tables.Contracts;
import com.icicall.lukoil.superproject.db.tables.Counterparties;
import com.icicall.lukoil.superproject.db.tables.RouteNodes;
import com.icicall.lukoil.superproject.db.tankers.TankerNamesView;
import com.icicall.lukoil.superproject.domain.main.subsoillicences.SubsoilLicenceStatus;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Field;
import org.jooq.JSON;
import org.jooq.Record;
import org.jooq.Select;
import org.jooq.Table;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.BARREL;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.KG;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.TON;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.TON_GROSS;
import static com.icicall.lukoil.superproject.common.utils.UomUtils.getConversionRate;
import static com.icicall.lukoil.superproject.db.Tables.BUSINESS_OPERATIONS;
import static com.icicall.lukoil.superproject.db.Tables.COUNTERPARTIES;
import static com.icicall.lukoil.superproject.db.Tables.CUSTOM_CARGO_DECLARATIONS;
import static com.icicall.lukoil.superproject.db.Tables.ENLARGED_DIRECTIONS;
import static com.icicall.lukoil.superproject.db.Tables.INTEGRATION_REQUEST_ENTITIES;
import static com.icicall.lukoil.superproject.db.Tables.MATERIAL_TECHNICAL_RESOURCES;
import static com.icicall.lukoil.superproject.db.Tables.OIL_TYPES;
import static com.icicall.lukoil.superproject.db.Tables.PAYMENT_ASSIGNMENT_STATUSES;
import static com.icicall.lukoil.superproject.db.Tables.PLAN_BATCHES;
import static com.icicall.lukoil.superproject.db.Tables.PLAN_BATCH_CODES;
import static com.icicall.lukoil.superproject.db.Tables.PLAN_BATCH_SUBSOIL_TRACT_VOLUMES;
import static com.icicall.lukoil.superproject.db.Tables.ROUTE_NODES;
import static com.icicall.lukoil.superproject.db.Tables.SALES_PLACES;
import static com.icicall.lukoil.superproject.db.Tables.SHIPMENT_CONDITIONS;
import static com.icicall.lukoil.superproject.db.Tables.SHIPPING_DOCUMENTS;
import static com.icicall.lukoil.superproject.db.Tables.SHIPPING_DOCUMENT_INTEGRATION_REQUEST_STATUSES;
import static com.icicall.lukoil.superproject.db.Tables.SUBSOIL_LICENCES;
import static com.icicall.lukoil.superproject.db.Tables.SUBSOIL_TRACTS;
import static com.icicall.lukoil.superproject.db.Tables.SUPPLY_DIRECTIONS;
import static com.icicall.lukoil.superproject.db.Tables.TANKERLOADS;
import static com.icicall.lukoil.superproject.db.Tables.TANKERLOAD_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSPORTATION_ORDERS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITION_AMOUNTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_TYPES;
import static com.icicall.lukoil.superproject.db.Tables.UOMS;
import static com.icicall.lukoil.superproject.db.planbatches.LinkedPlanBatchesView.linkedPlanBatches;
import static com.icicall.lukoil.superproject.db.planbatches.LinkedTankerloadPositionsWithTransshipmentActPositionsView.linkedTankerloadPositionsWithTransshipmentActPositions;
import static com.icicall.lukoil.superproject.db.planbatches.LinkedTransshipmentActsView.linkedTransshipmentActs;
import static com.icicall.lukoil.superproject.db.planbatches.PipeTransportationValuesView.HEAD_VALUE;
import static com.icicall.lukoil.superproject.db.planbatches.PipeTransportationValuesView.TAIL_VALUE;
import static com.icicall.lukoil.superproject.db.planbatches.PipeTransportationValuesView.buildPipeTransportationValues;
import static com.icicall.lukoil.superproject.db.planbatches.PlanBatchesGeneralInfoView.DEPARTURE_POINT;
import static com.icicall.lukoil.superproject.db.planbatches.PlanBatchesGeneralInfoView.PURCHASE_CONTRACTS;
import static com.icicall.lukoil.superproject.db.planbatches.PlanBatchesGeneralInfoView.SALES_CONTRACTS;
import static com.icicall.lukoil.superproject.db.planbatches.PlanBatchesGeneralInfoView.TEMPORARY_CUSTOM_CARGO_DECLARATIONS;
import static com.icicall.lukoil.superproject.db.planbatches.PlanBatchesGeneralInfoView.TRANSPORTATION_CONTRACTS;
import static com.icicall.lukoil.superproject.db.planbatches.PlanBatchesGeneralInfoView.buildCargoName;
import static com.icicall.lukoil.superproject.db.planbatches.PlanBatchesGeneralInfoView.buildCondition;
import static com.icicall.lukoil.superproject.db.planbatches.PlanBatchesGeneralInfoView.getCurrentRequestStatus;
import static com.icicall.lukoil.superproject.db.planbatches.PlanBatchesGeneralInfoView.getDefaultRequestStatus;
import static com.icicall.lukoil.superproject.db.planbatches.PlanBatchesModifiedView.modifiedPlanBatches;
import static com.icicall.lukoil.superproject.db.planbatches.PlanBatchesToFreightCostsView.getFreightCosts;
import static com.icicall.lukoil.superproject.db.tankers.TankerNamesView.getTankerloadDateForTankerName;
import static com.icicall.lukoil.superproject.db.transportationorders.LastUnloadedTransportationOrdersView.MAX_CHANGE_NUMBER;
import static com.icicall.lukoil.superproject.db.transportationorders.LastUnloadedTransportationOrdersView.MAX_SERIAL_NUMBER;
import static com.icicall.lukoil.superproject.db.transportationorders.LastUnloadedTransportationOrdersView.TRANSPORTATION_ORDER_TYPE;
import static com.icicall.lukoil.superproject.db.transportationorders.LastUnloadedTransportationOrdersView.buildLastUnloadedTransportationOrderFromRecord;
import static com.icicall.lukoil.superproject.db.transportationorders.LastUnloadedTransportationOrdersView.getLastUnloadedOrder;
import static com.icicall.lukoil.superproject.db.views.CargoTypeRestrictionsViews.getAvailableMtrClassesExpression;
import static com.icicall.lukoil.superproject.db.views.IntegrationRequestStatusViews.STATUS;
import static com.icicall.lukoil.superproject.db.views.IntegrationRequestStatusViews.buildCurrentRequestStatus;
import static com.icicall.lukoil.superproject.db.views.JooqFields.BARREL_VOLUME;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CARGO_TYPE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CODE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.ID;
import static com.icicall.lukoil.superproject.db.views.JooqFields.MASS_GOST;
import static com.icicall.lukoil.superproject.db.views.JooqFields.MASS_GROSS;
import static com.icicall.lukoil.superproject.db.views.JooqFields.TANKER_NAME_ENGLISH;
import static com.icicall.lukoil.superproject.db.views.JooqFields.TANKER_NAME_RU;
import static com.icicall.lukoil.superproject.domain.main.planbatches.PlanBatchCode.EntityCodeType.PLAN_BATCH_LINK_OUTBOUND;
import static org.jooq.impl.DSL.coalesce;
import static org.jooq.impl.DSL.count;
import static org.jooq.impl.DSL.exists;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.inline;
import static org.jooq.impl.DSL.jsonArray;
import static org.jooq.impl.DSL.jsonArrayAgg;
import static org.jooq.impl.DSL.jsonObject;
import static org.jooq.impl.DSL.key;
import static org.jooq.impl.DSL.select;
import static org.jooq.impl.DSL.selectDistinct;
import static org.jooq.impl.DSL.sum;
import static org.jooq.impl.DSL.when;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlanBatchesReportQueryImpl implements PlanBatchesReportQuery {
    private static final Field<Integer> ACCEPTANCE_TO_COMMISSION_COUNT
            = field("acceptance_to_commission_count", Integer.class);
    private static final Field<BigDecimal> NET_VOLUME = field("net_volume", BigDecimal.class);
    private static final Field<Boolean> HAS_LINKED_DOCUMENTS = field("has_linked_documents", Boolean.class);
    private static final Field<Boolean> FREIGHT_COSTS_EXPORT_AVAILABLE =
            field("freight_costs_export_available", Boolean.class);
    private static final Field<Boolean> HAS_LINKED_PLAN_BATCHES = field("has_linked_plan_batches", Boolean.class);
    private static final Field<Boolean> MODIFIED = field("MODIFIED", Boolean.class);
    private static final RouteNodes DESTINATION_POINT = ROUTE_NODES.as("destination_point");
    private static final Counterparties CONSIGNEE = COUNTERPARTIES.as("consignee");
    private static final Counterparties SUB_CONSIGNEE = COUNTERPARTIES.as("sub_consignee");
    private static final Counterparties PRODUCER = COUNTERPARTIES.as("producer");
    private static final Counterparties RESOURCE_OWNER = COUNTERPARTIES.as("resource_owner");

    Jooq jooq;

    @Override
    public List<PlanBatchReportDto> perform(PlanBatchSearchCriteria searchCriteria) {
        val availableMtrClasses = getAvailableMtrClassesExpression(searchCriteria.getUsername());
        val acceptanceToCommissionActsInfo = buildAcceptanceToCommissionActsInfo();
        val acceptedVolume = buildVolumeQuery(ActionType.RECEIPT).asTable("accepted_volume_table");
        val shippedVolume = buildVolumeQuery(ActionType.DISPATCH).asTable("shipped_volume_table");
        val currentRequestStatus = getCurrentRequestStatus();
        val defaultStatusValues = getDefaultRequestStatus();
        val cargoTypeConverter = new CargoTypeConverter();
        val planBatchTypeConverter = new PlanBatchTypeConverter();
        val transportationOrderTypeConverter = new TransportationOrderTypeConverter();
        val transferStatusConverter = new TransferStatusConverter();
        val readinessStatusConverter = new ReadinessStatusConverter();

        var lastUnloadedOrdersTable = getLastUnloadedOrder(PLAN_BATCHES.ID);
        val pipeTransportationValues = buildPipeTransportationValues(SHIPPING_DOCUMENTS.ID);
        val subsoilTractsVolumesWithLicenceField = field("subsoil_tract_volume_with_licence_info", JSON.class);
        val subsoilTractsVolumesWithLicence = buildSubsoilTractVolumeWithLicence(PLAN_BATCHES.ID,
                subsoilTractsVolumesWithLicenceField);
        val currentPaymentAssignmentRequestStatus =
                buildCurrentRequestStatus(SHIPPING_DOCUMENTS.ID.cast(String.class),
                        inline(null, INTEGRATION_REQUEST_ENTITIES.ENTITY_INTEGRATION_VERSION),
                        SHIPPING_DOCUMENT_INTEGRATION_REQUEST_STATUSES,
                        DataFlow.PAYMENT_ASSIGNMENTS)
                .asTable("payment_assignment_transfer_status");
        val currentRouteTelegramRequestStatus =
                buildCurrentRequestStatus(SHIPPING_DOCUMENTS.ID.cast(String.class),
                        inline(null, INTEGRATION_REQUEST_ENTITIES.ENTITY_INTEGRATION_VERSION),
                        SHIPPING_DOCUMENT_INTEGRATION_REQUEST_STATUSES,
                        DataFlow.ROUTE_TELEGRAMS)
                .asTable("route_telegram_transfer_status");

        val linkedTankerloadPositionsWithTransshipmentActPositions =
                linkedTankerloadPositionsWithTransshipmentActPositions(PLAN_BATCHES.ID);
        val currentFreightCostsRequestStatus =
                buildCurrentRequestStatus(SHIPPING_DOCUMENTS.ID.cast(String.class),
                        inline(null, INTEGRATION_REQUEST_ENTITIES.ENTITY_INTEGRATION_VERSION),
                        SHIPPING_DOCUMENT_INTEGRATION_REQUEST_STATUSES,
                        DataFlow.FREIGHT_COSTS)
                        .asTable("freight_costs_transfer_status");
        val linkedTransshipmentActsView = linkedTransshipmentActs(PLAN_BATCHES.ID);
        val linkedPlanBatchesView = linkedPlanBatches(PLAN_BATCHES.ID);
        val freightCostsManualExportAvailable = getFreightCosts(PLAN_BATCHES.ID,
                currentPaymentAssignmentRequestStatus,
                currentRouteTelegramRequestStatus,
                currentRequestStatus,
                acceptedVolume.field(NET_VOLUME));
        val modifiedPlanBatchesView = modifiedPlanBatches(PLAN_BATCHES.ID, lastUnloadedOrdersTable.field(ID));
        val tankerName = TankerNamesView.getTankerNameByDate(TANKERLOADS.TANKER_ID,
                getTankerloadDateForTankerName(TANKERLOADS));

        var query = jooq.create()
                .withRecursive(availableMtrClasses)
                .select(PLAN_BATCHES.ID,
                        coalesce(currentRequestStatus.field(STATUS), defaultStatusValues.field(STATUS)).as(STATUS),
                        currentPaymentAssignmentRequestStatus.field(STATUS),
                        currentRouteTelegramRequestStatus.field(STATUS),
                        currentFreightCostsRequestStatus.field(STATUS),
                        PLAN_BATCHES.INTEGRATION_VERSION,
                        BUSINESS_OPERATIONS.CODE,
                        BUSINESS_OPERATIONS.NAME,
                        BUSINESS_OPERATIONS.PLAN_BATCH_TYPE,
                        BUSINESS_OPERATIONS.TRANSPORTABLE,
                        PRODUCER.NAME,
                        RESOURCE_OWNER.NAME,
                        SUPPLY_DIRECTIONS.NAME,
                        DESTINATION_POINT.NAME,
                        DEPARTURE_POINT.NAME,
                        PLAN_BATCHES.SHIPPING_PERIOD,
                        MATERIAL_TECHNICAL_RESOURCES.NAME,
                        OIL_TYPES.NAME,
                        PLAN_BATCHES.QUANTITY_NET,
                        acceptanceToCommissionActsInfo.field(ACCEPTANCE_TO_COMMISSION_COUNT),
                        acceptedVolume.field(NET_VOLUME),
                        acceptedVolume.field(MASS_GOST),
                        acceptedVolume.field(MASS_GROSS),
                        acceptedVolume.field(BARREL_VOLUME),
                        shippedVolume.field(NET_VOLUME),
                        shippedVolume.field(MASS_GOST),
                        shippedVolume.field(MASS_GROSS),
                        shippedVolume.field(BARREL_VOLUME),
                        pipeTransportationValues.field(HEAD_VALUE),
                        pipeTransportationValues.field(TAIL_VALUE),
                        PURCHASE_CONTRACTS.ID,
                        PURCHASE_CONTRACTS.REGISTRY_NUMBER,
                        PURCHASE_CONTRACTS.FULL_NUMBER,
                        PURCHASE_CONTRACTS.ADDITIONAL_AGREEMENT_NUMBER,
                        SALES_CONTRACTS.ID,
                        SALES_CONTRACTS.REGISTRY_NUMBER,
                        TANKERLOADS.ID,
                        TANKERLOADS.LOADING_ORDER_POSITION,
                        TANKERLOADS.SHIPPING_DATE_SINCE,
                        TANKERLOADS.SHIPPING_DATE_TILL,
                        SALES_CONTRACTS.FULL_NUMBER,
                        SALES_CONTRACTS.ADDITIONAL_AGREEMENT_NUMBER,
                        SHIPMENT_CONDITIONS.NAME,
                        TRANSPORTATION_CONTRACTS.ID,
                        TRANSPORTATION_CONTRACTS.REGISTRY_NUMBER,
                        TRANSPORTATION_CONTRACTS.FULL_NUMBER,
                        TRANSPORTATION_CONTRACTS.ADDITIONAL_AGREEMENT_NUMBER,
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
                        lastUnloadedOrdersTable.field(TRANSPORTATION_ORDERS.MONTHLY_REQUEST_NUMBER),
                        lastUnloadedOrdersTable.field(TRANSPORTATION_ORDERS.EXECUTIVE),
                        SHIPPING_DOCUMENTS.ID,
                        SHIPPING_DOCUMENTS.PAYMENT_ASSIGNMENT_NUMBER,
                        SHIPPING_DOCUMENTS.PAYMENT_ASSIGNMENT_DATE,
                        SHIPPING_DOCUMENTS.ROUTE_TELEGRAM_NUMBER,
                        SHIPPING_DOCUMENTS.ROUTE_TELEGRAM_DATE,
                        SHIPPING_DOCUMENTS.RECONCILIATION_ROUTE_TELEGRAM_MASS,
                        SHIPPING_DOCUMENTS.RECONCILIATION_ACTUAL_MASS,
                        CUSTOM_CARGO_DECLARATIONS.EXTERNAL_NUMBER,
                        TEMPORARY_CUSTOM_CARGO_DECLARATIONS.EXTERNAL_NUMBER,
                        SALES_PLACES.NAME,
                        ENLARGED_DIRECTIONS.NAME,
                        PLAN_BATCHES.READINESS_STATUS,
                        subsoilTractsVolumesWithLicence.field(subsoilTractsVolumesWithLicenceField),
                        CONSIGNEE.NAME,
                        SUB_CONSIGNEE.NAME,
                        PLAN_BATCHES.DELETED,
                        PLAN_BATCH_CODES.VALUE,
                        field(exists(linkedPlanBatchesView)).as(HAS_LINKED_PLAN_BATCHES),
                        field(exists(linkedTankerloadPositionsWithTransshipmentActPositions)
                                .or(exists(linkedTransshipmentActsView)))
                                .as(HAS_LINKED_DOCUMENTS),
                        field(exists(modifiedPlanBatchesView)).as(MODIFIED),
                        tankerName.field(TANKER_NAME_ENGLISH),
                        tankerName.field(TANKER_NAME_RU),
                        PAYMENT_ASSIGNMENT_STATUSES.PAYMENT_ORDER_STATUS,
                        field(exists(freightCostsManualExportAvailable)).as(FREIGHT_COSTS_EXPORT_AVAILABLE))
                .from(PLAN_BATCHES)
                .join(BUSINESS_OPERATIONS)
                    .on(PLAN_BATCHES.BUSINESS_OPERATION_ID.eq(BUSINESS_OPERATIONS.ID))
                .join(MATERIAL_TECHNICAL_RESOURCES)
                    .on(PLAN_BATCHES.MATERIAL_ID.eq(MATERIAL_TECHNICAL_RESOURCES.ID))
                .leftJoin(TRANSPORTATION_CONTRACTS)
                    .on(PLAN_BATCHES.TRANSPORTATION_CONTRACT_ID.eq(TRANSPORTATION_CONTRACTS.ID))
                .join(availableMtrClasses)
                    .on(MATERIAL_TECHNICAL_RESOURCES.MATERIAL_CLASS_CODE.eq(availableMtrClasses.field(CODE)))
                .leftJoin(PRODUCER)
                    .on(PLAN_BATCHES.PRODUCER_ID.eq(PRODUCER.ID))
                .leftJoin(RESOURCE_OWNER)
                    .on(PLAN_BATCHES.RESOURCE_OWNER_ID.eq(RESOURCE_OWNER.ID))
                .leftJoin(PURCHASE_CONTRACTS)
                    .on(PLAN_BATCHES.PURCHASE_CONTRACT_ID.eq(PURCHASE_CONTRACTS.ID))
                .leftJoin(SALES_CONTRACTS)
                    .on(PLAN_BATCHES.SALES_CONTRACT_ID.eq(SALES_CONTRACTS.ID))
                .leftJoin(SHIPMENT_CONDITIONS)
                    .on(PLAN_BATCHES.SHIPMENT_CONDITION_ID.eq(SHIPMENT_CONDITIONS.ID))
                .leftJoin(SUPPLY_DIRECTIONS)
                    .on(PLAN_BATCHES.SUPPLY_DIRECTION_ID.eq(SUPPLY_DIRECTIONS.ID))
                .leftJoin(DEPARTURE_POINT)
                    .on(PLAN_BATCHES.DEPARTURE_POINT_ID.eq(DEPARTURE_POINT.ID))
                .leftJoin(DESTINATION_POINT)
                    .on(PLAN_BATCHES.DESTINATION_POINT_ID.eq(DESTINATION_POINT.ID))
                .leftJoin(OIL_TYPES)
                    .on(PLAN_BATCHES.OIL_TYPE_ID.eq(OIL_TYPES.ID))
                .leftJoin(SHIPPING_DOCUMENTS)
                    .on(SHIPPING_DOCUMENTS.ID.eq(PLAN_BATCHES.SHIPPING_DOCUMENT_ID))
                .leftJoin(CUSTOM_CARGO_DECLARATIONS)
                    .on(PLAN_BATCHES.CCD_ID.eq(CUSTOM_CARGO_DECLARATIONS.ID))
                .leftJoin(TEMPORARY_CUSTOM_CARGO_DECLARATIONS)
                    .on(PLAN_BATCHES.TEMPORARY_CUSTOM_DECLARATION_ID.eq(TEMPORARY_CUSTOM_CARGO_DECLARATIONS.ID))
                .leftJoin(SALES_PLACES)
                    .on(PLAN_BATCHES.SALES_PLACE_ID.eq(SALES_PLACES.ID))
                .leftJoin(ENLARGED_DIRECTIONS)
                    .on(SALES_PLACES.ENLARGED_DIRECTION_ID.eq(ENLARGED_DIRECTIONS.ID))
                .leftJoin(TANKERLOAD_POSITIONS)
                    .on(PLAN_BATCHES.ID.eq(TANKERLOAD_POSITIONS.PLAN_BATCH_ID))
                        .and(TANKERLOAD_POSITIONS.INITIAL)
                .leftJoin(TANKERLOADS)
                    .on(TANKERLOAD_POSITIONS.TANKERLOAD_ID.eq(TANKERLOADS.ID))
                .leftJoin(PAYMENT_ASSIGNMENT_STATUSES)
                    .on(PLAN_BATCHES.SHIPPING_DOCUMENT_ID.eq(PAYMENT_ASSIGNMENT_STATUSES.SHIPPING_DOCUMENT_ID))
                .outerApply(lastUnloadedOrdersTable)
                .outerApply(acceptedVolume)
                .outerApply(shippedVolume)
                .join(defaultStatusValues).on(
                        (defaultStatusValues.field(STATUS).eq(TransferStatus.UNAVAILABLE.name())
                                .and(PLAN_BATCHES.READINESS_STATUS.eq(ReadinessStatus.DRAFT.name())))
                            .or(defaultStatusValues.field(STATUS).eq(TransferStatus.ACTUAL_VERSION_NOT_SENT.name())
                                    .and(PLAN_BATCHES.READINESS_STATUS.notEqual(ReadinessStatus.DRAFT.name()))))
                .leftJoin(CONSIGNEE).on(PLAN_BATCHES.CONSIGNEE_ID.eq(CONSIGNEE.ID))
                .leftJoin(SUB_CONSIGNEE).on(PLAN_BATCHES.SUB_CONSIGNEE_ID.eq(SUB_CONSIGNEE.ID))
                .leftJoin(PLAN_BATCH_CODES)
                    .on(PLAN_BATCH_CODES.PLAN_BATCH_ID.eq(PLAN_BATCHES.ID))
                            .and(PLAN_BATCH_CODES.CODE_TYPE.eq(PLAN_BATCH_LINK_OUTBOUND.name()))
                .outerApply(currentRequestStatus)
                .outerApply(currentPaymentAssignmentRequestStatus)
                .outerApply(currentRouteTelegramRequestStatus)
                .outerApply(currentFreightCostsRequestStatus)
                .outerApply(pipeTransportationValues)
                .outerApply(acceptanceToCommissionActsInfo)
                .outerApply(tankerName)
                .crossApply(subsoilTractsVolumesWithLicence)
                .where(buildCondition(searchCriteria,
                        availableMtrClasses,
                        lastUnloadedOrdersTable,
                        defaultStatusValues.field(STATUS),
                        currentRequestStatus.field(STATUS),
                        currentPaymentAssignmentRequestStatus.field(STATUS),
                        currentRouteTelegramRequestStatus.field(STATUS)));

        return query.fetch(r -> {
            SubsoilTractVolumeWithLicenceInfo[] subsoilTractsVolumesWithLicenceByPlanBatchId = r.get(
                    subsoilTractsVolumesWithLicence.field(subsoilTractsVolumesWithLicenceField),
                    SubsoilTractVolumeWithLicenceInfo[].class);

            TankerDto tanker = TankerDto.builder()
                    .englishName(r.get(tankerName.field(TANKER_NAME_ENGLISH)))
                    .build();

            TankerloadDto initialTankerload = TankerloadDto.builder()
                    .id(r.get(TANKERLOADS.ID))
                    .shippingDateSince(r.get(TANKERLOADS.SHIPPING_DATE_SINCE))
                    .shippingDateTill(r.get(TANKERLOADS.SHIPPING_DATE_TILL))
                    .loadingOrderPosition(r.get(TANKERLOADS.LOADING_ORDER_POSITION))
                    .tanker(tanker)
                    .build();

            return convert(r,
                    availableMtrClasses,
                    acceptedVolume,
                    shippedVolume,
                    acceptanceToCommissionActsInfo,
                    cargoTypeConverter,
                    planBatchTypeConverter,
                    transferStatusConverter,
                    transportationOrderTypeConverter,
                    readinessStatusConverter,
                    lastUnloadedOrdersTable,
                    currentPaymentAssignmentRequestStatus,
                    currentRouteTelegramRequestStatus,
                    currentFreightCostsRequestStatus,
                    pipeTransportationValues,
                    initialTankerload,
                    List.of(subsoilTractsVolumesWithLicenceByPlanBatchId));
        });
    }

    private PlanBatchReportDto convert(Record row,
                                       Table<? extends Record> availableMtrClasses,
                                       Table<? extends Record> acceptedAmount,
                                       Table<? extends Record> shippedAmount,
                                       Select<? extends Record> acceptanceToCommissionActsInfo,
                                       CargoTypeConverter cargoTypeConverter,
                                       PlanBatchTypeConverter planBatchTypeConverter,
                                       TransferStatusConverter transferStatusConverter,
                                       TransportationOrderTypeConverter transportationOrderTypeConverter,
                                       ReadinessStatusConverter readinessStatusConverter,
                                       Select<? extends Record> lastUnloadOrders,
                                       Table<? extends Record> currentPaymentAssignmentRequestStatus,
                                       Table<? extends Record> currentRouteTelegramRequestStatus,
                                       Table<? extends Record> freightCostsRequestStatus,
                                       Select<? extends Record> pipeTransportationValues,
                                       TankerloadDto initialTankerload,
                                       List<SubsoilTractVolumeWithLicenceInfo> subsoilTractsVolumesWithLicence) {
        CargoType cargoType = row.get(availableMtrClasses.field(CARGO_TYPE), cargoTypeConverter);
        PlanBatchType planBatchType = row.get(BUSINESS_OPERATIONS.PLAN_BATCH_TYPE, planBatchTypeConverter);
        PlanBatchReportDto.VolumeInfo acceptedVolume = buildVolumeInfo(row, acceptedAmount);
        PlanBatchReportDto.VolumeInfo shippedVolume = buildVolumeInfo(row, shippedAmount);
        Integer acceptanceToCommissionActs
                = row.get(acceptanceToCommissionActsInfo.field(ACCEPTANCE_TO_COMMISSION_COUNT));
        String planBatchLinkOutboundCode = row.get(PLAN_BATCH_CODES.VALUE);
        boolean hasLinkedPlanBatches = row.get(HAS_LINKED_PLAN_BATCHES);
        boolean hasLinkedOtherDocuments = row.get(HAS_LINKED_DOCUMENTS);
        Boolean freightCostsManualExportAvailable = row.get(FREIGHT_COSTS_EXPORT_AVAILABLE);

        val quantityOut = row.get(pipeTransportationValues.field(TAIL_VALUE));
        val reconciliationRouteTelegramMass = row.get(SHIPPING_DOCUMENTS.RECONCILIATION_ROUTE_TELEGRAM_MASS);
        val reconciliationActualMass = row.get(SHIPPING_DOCUMENTS.RECONCILIATION_ACTUAL_MASS);
        CompareStatus reconciliationRouteTelegramStatus
                = buildCompareStatus(reconciliationRouteTelegramMass, quantityOut);

        CompareStatus reconciliationActualStatus = buildCompareStatus(reconciliationActualMass, quantityOut);

        return PlanBatchReportDto.builder()
                .id(row.get(PLAN_BATCHES.ID))
                .transferStatus(row.get(STATUS, transferStatusConverter))
                .paymentAssignmentTransferStatus(
                        row.get(currentPaymentAssignmentRequestStatus.field(STATUS), transferStatusConverter))
                .routeTelegramTransferStatus(
                        row.get(currentRouteTelegramRequestStatus.field(STATUS), transferStatusConverter))
                .freightCostsTransferStatus(
                        row.get(freightCostsRequestStatus.field(STATUS), transferStatusConverter))
                .planBatchType(planBatchType)
                .producerName(row.get(PRODUCER.NAME))
                .resourceOwner(row.get(RESOURCE_OWNER.NAME))
                .supplyDirectionName(row.get(SUPPLY_DIRECTIONS.NAME))
                .departurePointName(row.get(DEPARTURE_POINT.NAME))
                .destinationPointName(row.get(DESTINATION_POINT.NAME))
                .salesPlaceName(row.get(SALES_PLACES.NAME))
                .enlargedDirectionName(row.get(ENLARGED_DIRECTIONS.NAME))
                .shippingPeriod(YearMonth.from(row.get(PLAN_BATCHES.SHIPPING_PERIOD)))
                .cargoName(buildCargoName(row, cargoType))
                .volume(row.get(PLAN_BATCHES.QUANTITY_NET))
                .acceptedVolume(acceptedVolume)
                .shippedVolume(shippedVolume)
                .quantityIn(row.get(pipeTransportationValues.field(HEAD_VALUE)))
                .quantityOut(quantityOut)
                .purchaseContract(buildContract(row, PURCHASE_CONTRACTS))
                .salesContract(buildContract(row, SALES_CONTRACTS))
                .shipmentConditionName(row.get(SHIPMENT_CONDITIONS.NAME))
                .transportationContract(buildContract(row, TRANSPORTATION_CONTRACTS))
                .lastUnloadedOrder(buildLastUnloadedTransportationOrderFromRecord(row, lastUnloadOrders,
                        transportationOrderTypeConverter))
                .shippingDocument(buildShippingDocument(row))
                .customCargoDeclaration(row.get(CUSTOM_CARGO_DECLARATIONS.EXTERNAL_NUMBER))
                .temporaryCustomCargoDeclaration(row.get(TEMPORARY_CUSTOM_CARGO_DECLARATIONS.EXTERNAL_NUMBER))
                .transportable(row.get(BUSINESS_OPERATIONS.TRANSPORTABLE))
                .businessOperation(buildBusinessOperation(row, BUSINESS_OPERATIONS))
                .readinessStatus(row.get(PLAN_BATCHES.READINESS_STATUS, readinessStatusConverter))
                .deleted(row.get(PLAN_BATCHES.DELETED))
                .hasLinkedDocuments(hasLinkedOtherDocuments || hasLinkedPlanBatches)
                .possibleToSendPlanBatchLinks(hasLinkedPlanBatches || StringUtils.hasText(planBatchLinkOutboundCode))
                .subsoilTractsVolumesWithLicence(subsoilTractsVolumesWithLicence)
                .consigneeName(row.get(CONSIGNEE.NAME))
                .subConsigneeName(row.get(SUB_CONSIGNEE.NAME))
                .numberOfAcceptanceToCommissionActs(acceptanceToCommissionActs)
                .reconciliationRouteTelegramMass(reconciliationRouteTelegramMass)
                .reconciliationActualMass(reconciliationActualMass)
                .reconciliationRouteTelegramStatus(reconciliationRouteTelegramStatus)
                .reconciliationActualStatus(reconciliationActualStatus)
                .initialTankerload(initialTankerload)
                .modified(row.get(MODIFIED))
                .freightCostsManualExportAvailable(freightCostsManualExportAvailable)
                .build();
    }

    //TODO: refactor by plan batch types
    private Select<? extends Record> buildVolumeQuery(ActionType actionType) {
        var gost = TRANSSHIPMENT_ACT_POSITION_AMOUNTS.as("mass_gost");
        var gross = TRANSSHIPMENT_ACT_POSITION_AMOUNTS.as("mass_gross");
        var barrel = TRANSSHIPMENT_ACT_POSITION_AMOUNTS.as("mass_barrel");

        val convertedNetAmount =
                when(UOMS.CODE.eq(KG), TRANSSHIPMENT_ACT_POSITIONS.VALUE.multiply(getConversionRate(KG, TON)))
                        .otherwise(TRANSSHIPMENT_ACT_POSITIONS.VALUE);

        return select(sum(convertedNetAmount).as(NET_VOLUME),
                sum(gost.VALUE).as(MASS_GOST),
                sum(gross.VALUE).as(MASS_GROSS),
                sum(barrel.VALUE).as(BARREL_VOLUME))
                .from(TRANSSHIPMENT_ACT_POSITIONS)
                .join(UOMS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.UOM_ID.eq(UOMS.ID))
                .join(TRANSSHIPMENT_ACTS).on(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(TRANSSHIPMENT_ACTS.ID))
                .join(TRANSSHIPMENT_ACT_TYPES)
                    .on(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_ACT_TYPE_ID.eq(TRANSSHIPMENT_ACT_TYPES.ID))
                .leftJoin(gost)
                    .on(gost.POSITION_ID.eq(TRANSSHIPMENT_ACT_POSITIONS.ID)
                            .and(gost.UOM_ID.eq(select(UOMS.ID)
                                    .from(UOMS)
                                    .where(UOMS.CODE.eq(TON)))))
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
                .where(TRANSSHIPMENT_ACT_POSITIONS.PLAN_BATCH_ID.eq(PLAN_BATCHES.ID))
                .and(TRANSSHIPMENT_ACT_POSITIONS.DELETED.isFalse())
                .and(TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE.eq(actionType.name()));
    }

    private CompareStatus buildCompareStatus(BigDecimal massToCompare, BigDecimal quantityOut) {
        return quantityOut != null
                && massToCompare != null
                && quantityOut.compareTo(massToCompare) == 0
                    ? CompareStatus.EQUAL
                    : CompareStatus.UNEQUAL;
    }

    private Select<? extends Record> buildAcceptanceToCommissionActsInfo() {
        val actIdsFilter = selectDistinct(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID)
                .from(TRANSSHIPMENT_ACT_POSITIONS)
                .where(TRANSSHIPMENT_ACT_POSITIONS.PLAN_BATCH_ID.eq(PLAN_BATCHES.ID))
                .and(TRANSSHIPMENT_ACT_POSITIONS.DELETED.eq(false));

        return select(count().as(ACCEPTANCE_TO_COMMISSION_COUNT))
                .from(TRANSSHIPMENT_ACTS)
                .join(TRANSSHIPMENT_ACT_TYPES)
                    .on(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_ACT_TYPE_ID.eq(TRANSSHIPMENT_ACT_TYPES.ID))
                .where(TRANSSHIPMENT_ACTS.ID.in(actIdsFilter))
                .and(TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE.eq(ActionType.COMMISSION_ACCEPTANCE.name()));
    }

    private Select<? extends Record> buildSubsoilTractVolumeWithLicence(@NotNull Field<Integer> planBatchId,
                                                                        @NotNull Field<JSON> subsoilTractsInfoField) {
        val licenceSeries = field("licence_series", String.class);
        val licenceNumber = field("licence_number", Integer.class);
        val licenceType = field("licence_type", String.class);
        val currentSubsoilTractsLicence = buildLastSubsoilLicence(SUBSOIL_TRACTS.ID,
                licenceSeries,
                licenceNumber,
                licenceType);

        return select(
                coalesce(
                        jsonArrayAgg(
                                jsonObject(
                                        key(SubsoilTractVolumeWithLicenceInfo.Fields.subsoilTractVolume)
                                                .value(PLAN_BATCH_SUBSOIL_TRACT_VOLUMES.QUANTITY),
                                        key(SubsoilTractVolumeWithLicenceInfo.Fields.subsoilTractName)
                                                .value(SUBSOIL_TRACTS.NAME),
                                        key(SubsoilTractVolumeWithLicenceInfo.Fields.subsoilTractLicenceSeries)
                                                .value(currentSubsoilTractsLicence.field(licenceSeries)),
                                        key(SubsoilTractVolumeWithLicenceInfo.Fields.subsoilTractLicenceNumber)
                                                .value(currentSubsoilTractsLicence.field(licenceNumber)),
                                        key(SubsoilTractVolumeWithLicenceInfo.Fields.subsoilTractLicenceType)
                                                .value(currentSubsoilTractsLicence.field(licenceType)))
                        ).orderBy(SUBSOIL_TRACTS.NAME),
                        jsonArray()
                ).as(subsoilTractsInfoField))
                .from(PLAN_BATCH_SUBSOIL_TRACT_VOLUMES)
                .join(SUBSOIL_TRACTS).on(PLAN_BATCH_SUBSOIL_TRACT_VOLUMES.SUBSOIL_TRACT_ID.eq(SUBSOIL_TRACTS.ID))
                .outerApply(currentSubsoilTractsLicence)
                .where(PLAN_BATCH_SUBSOIL_TRACT_VOLUMES.PLAN_BATCH_ID.eq(planBatchId));
    }

    private Select<? extends Record> buildLastSubsoilLicence(Field<UUID> subsoilTractId,
                                                             Field<String> licenceSeries,
                                                             Field<Integer> licenceNumber,
                                                             Field<String> licenceType) {
        val statusPriority = when(SUBSOIL_LICENCES.STATUS.eq(SubsoilLicenceStatus.ACTIVE.name()), 1).otherwise(0);

        return select(SUBSOIL_LICENCES.SERIES.as(licenceSeries),
                    SUBSOIL_LICENCES.NUMBER.as(licenceNumber),
                    SUBSOIL_LICENCES.KIND.as(licenceType))
                .from(SUBSOIL_LICENCES)
                .where(SUBSOIL_LICENCES.TRACT_ID.eq(subsoilTractId))
                .orderBy(statusPriority.desc(), SUBSOIL_LICENCES.END_DATE.desc().nullsLast())
                .limit(1);
    }

    private ContractDto buildContract(Record row, Contracts contracts) {
        return ContractDto.builder()
                .id(row.get(contracts.ID))
                .registryNumber(row.get(contracts.REGISTRY_NUMBER))
                .fullNumber(row.get(contracts.FULL_NUMBER))
                .additionalAgreementNumber(row.get(contracts.ADDITIONAL_AGREEMENT_NUMBER))
                .build();
    }

    private BusinessOperationDto buildBusinessOperation(Record row, BusinessOperations businessOperations) {
        return BusinessOperationDto.builder()
                .code(row.get(businessOperations.CODE))
                .name(row.get(businessOperations.NAME))
                .build();
    }

    private PlanBatchReportDto.VolumeInfo buildVolumeInfo(Record row, Table<? extends Record> volume) {
        return new PlanBatchReportDto.VolumeInfo(
                row.get(PLAN_BATCHES.QUANTITY_NET),
                row.get(volume.field(NET_VOLUME)),
                row.get(volume.field(MASS_GOST)),
                row.get(volume.field(MASS_GROSS)),
                row.get(volume.field(BARREL_VOLUME)));
    }

    private ShippingDocumentDto buildShippingDocument(Record row) {
        UUID shippingDocumentId = row.get(SHIPPING_DOCUMENTS.ID);

        if (shippingDocumentId == null) {
            return null;
        }

        PaymentOrderStatus paymentOrderStatus = row.get(PAYMENT_ASSIGNMENT_STATUSES.PAYMENT_ORDER_STATUS) == null
                ? null
                : PaymentOrderStatus.valueOf(row.get(PAYMENT_ASSIGNMENT_STATUSES.PAYMENT_ORDER_STATUS));

        return ShippingDocumentDto.builder()
                .id(shippingDocumentId)
                .paymentAssignmentNumber(row.get(SHIPPING_DOCUMENTS.PAYMENT_ASSIGNMENT_NUMBER))
                .paymentAssignmentDate(row.get(SHIPPING_DOCUMENTS.PAYMENT_ASSIGNMENT_DATE))
                .routeTelegramNumber(row.get(SHIPPING_DOCUMENTS.ROUTE_TELEGRAM_NUMBER))
                .routeTelegramDate(row.get(SHIPPING_DOCUMENTS.ROUTE_TELEGRAM_DATE))
                .paymentOrderStatus(paymentOrderStatus)
                .build();
    }
}
