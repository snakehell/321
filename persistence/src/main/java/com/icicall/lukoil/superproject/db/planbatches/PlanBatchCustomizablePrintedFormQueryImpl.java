package com.icicall.lukoil.superproject.db.planbatches;

import com.icicall.lukoil.superproject.application.planbatches.PlanBatchCustomizablePrintedFormQuery;
import com.icicall.lukoil.superproject.common.integration.requests.DataFlow;
import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.common.web.enums.CompareStatus;
import com.icicall.lukoil.superproject.common.web.enums.ReadinessStatus;
import com.icicall.lukoil.superproject.common.web.enums.TransferStatus;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchPrintedForm;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchSearchCriteria;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadDto;
import com.icicall.lukoil.superproject.common.web.utils.PlanBatchVolumeUtils;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.converters.MarketConverter;
import com.icicall.lukoil.superproject.db.converters.PaymentOrderStatusConverter;
import com.icicall.lukoil.superproject.db.converters.PlanBatchTypeConverter;
import com.icicall.lukoil.superproject.db.converters.TransferStatusConverter;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.Collection;

import static com.icicall.lukoil.superproject.common.web.cargomovement.CargoType.OIL;
import static com.icicall.lukoil.superproject.db.Tables.BUSINESS_OPERATIONS;
import static com.icicall.lukoil.superproject.db.Tables.CUSTOM_CARGO_DECLARATIONS;
import static com.icicall.lukoil.superproject.db.Tables.ENLARGED_DIRECTIONS;
import static com.icicall.lukoil.superproject.db.Tables.INTEGRATION_REQUEST_ENTITIES;
import static com.icicall.lukoil.superproject.db.Tables.LOADING_INSTRUCTIONS;
import static com.icicall.lukoil.superproject.db.Tables.MATERIAL_TECHNICAL_RESOURCES;
import static com.icicall.lukoil.superproject.db.Tables.OIL_TYPES;
import static com.icicall.lukoil.superproject.db.Tables.PAYMENT_ASSIGNMENT_STATUSES;
import static com.icicall.lukoil.superproject.db.Tables.PLAN_BATCHES;
import static com.icicall.lukoil.superproject.db.Tables.PLAN_BATCHES_AUD;
import static com.icicall.lukoil.superproject.db.Tables.SALES_PLACES;
import static com.icicall.lukoil.superproject.db.Tables.SHIPMENT_CONDITIONS;
import static com.icicall.lukoil.superproject.db.Tables.SHIPPING_DOCUMENTS;
import static com.icicall.lukoil.superproject.db.Tables.SHIPPING_DOCUMENT_INTEGRATION_REQUEST_STATUSES;
import static com.icicall.lukoil.superproject.db.Tables.TANKERLOADS;
import static com.icicall.lukoil.superproject.db.Tables.TANKERLOAD_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSPORTATION_ORDERS;
import static com.icicall.lukoil.superproject.db.planbatches.PipeTransportationValuesView.HEAD_VALUE;
import static com.icicall.lukoil.superproject.db.planbatches.PipeTransportationValuesView.LOSS_COEFFICIENT;
import static com.icicall.lukoil.superproject.db.planbatches.PipeTransportationValuesView.TAIL_VALUE;
import static com.icicall.lukoil.superproject.db.planbatches.PipeTransportationValuesView.buildPipeTransportationValues;
import static com.icicall.lukoil.superproject.db.planbatches.PlanBatchesGeneralInfoView.ACCEPTANCE_TO_COMMISSION_COUNT;
import static com.icicall.lukoil.superproject.db.planbatches.PlanBatchesGeneralInfoView.CONSIGNEE;
import static com.icicall.lukoil.superproject.db.planbatches.PlanBatchesGeneralInfoView.DEPARTURE_POINT;
import static com.icicall.lukoil.superproject.db.planbatches.PlanBatchesGeneralInfoView.NET_VOLUME;
import static com.icicall.lukoil.superproject.db.planbatches.PlanBatchesGeneralInfoView.PRODUCER;
import static com.icicall.lukoil.superproject.db.planbatches.PlanBatchesGeneralInfoView.PURCHASE_CONTRACTS;
import static com.icicall.lukoil.superproject.db.planbatches.PlanBatchesGeneralInfoView.RESOURCE_OWNER;
import static com.icicall.lukoil.superproject.db.planbatches.PlanBatchesGeneralInfoView.SALES_CONTRACTS;
import static com.icicall.lukoil.superproject.db.planbatches.PlanBatchesGeneralInfoView.SUB_CONSIGNEE;
import static com.icicall.lukoil.superproject.db.planbatches.PlanBatchesGeneralInfoView.TEMPORARY_CUSTOM_CARGO_DECLARATIONS;
import static com.icicall.lukoil.superproject.db.planbatches.PlanBatchesGeneralInfoView.TRANSPORTATION_CONTRACTS;
import static com.icicall.lukoil.superproject.db.planbatches.PlanBatchesGeneralInfoView.buildAcceptanceToCommissionActsInfo;
import static com.icicall.lukoil.superproject.db.planbatches.PlanBatchesGeneralInfoView.buildCompareStatus;
import static com.icicall.lukoil.superproject.db.planbatches.PlanBatchesGeneralInfoView.buildCondition;
import static com.icicall.lukoil.superproject.db.planbatches.PlanBatchesGeneralInfoView.buildNetLeftVolume;
import static com.icicall.lukoil.superproject.db.planbatches.PlanBatchesGeneralInfoView.buildVolumeQuery;
import static com.icicall.lukoil.superproject.db.planbatches.PlanBatchesGeneralInfoView.getCurrentRequestStatus;
import static com.icicall.lukoil.superproject.db.planbatches.PlanBatchesGeneralInfoView.getDefaultRequestStatus;
import static com.icicall.lukoil.superproject.db.subsoiltracts.SubsoilTractsView.buildLicenseAreaNames;
import static com.icicall.lukoil.superproject.db.transportationorders.LastUnloadedTransportationOrdersView.getLastUnloadedOrder;
import static com.icicall.lukoil.superproject.db.views.CargoTypeRestrictionsViews.getAvailableMtrClassesExpression;
import static com.icicall.lukoil.superproject.db.views.IntegrationRequestStatusViews.STATUS;
import static com.icicall.lukoil.superproject.db.views.IntegrationRequestStatusViews.buildCurrentRequestStatus;
import static com.icicall.lukoil.superproject.db.views.JooqFields.BARREL_VOLUME;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CARGO_TYPE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CODE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.MASS_GOST;
import static com.icicall.lukoil.superproject.db.views.JooqFields.MASS_GROSS;
import static com.icicall.lukoil.superproject.db.views.JooqFields.NAME;
import static org.jooq.impl.DSL.coalesce;
import static org.jooq.impl.DSL.inline;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlanBatchCustomizablePrintedFormQueryImpl implements PlanBatchCustomizablePrintedFormQuery {
    Jooq jooq;

    @Override
    public Collection<PlanBatchPrintedForm> perform(PlanBatchSearchCriteria searchCriteria) {
        val availableMtrClasses = getAvailableMtrClassesExpression(searchCriteria.getUsername());
        val currentRequestStatus = getCurrentRequestStatus();
        val defaultStatusValues = getDefaultRequestStatus();
        val lastUnloadedOrdersTable = getLastUnloadedOrder(PLAN_BATCHES.ID);
        val pipeTransportationValues = buildPipeTransportationValues(SHIPPING_DOCUMENTS.ID);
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
        val currentFreightCostsRequestStatus =
                buildCurrentRequestStatus(SHIPPING_DOCUMENTS.ID.cast(String.class),
                        inline(null, INTEGRATION_REQUEST_ENTITIES.ENTITY_INTEGRATION_VERSION),
                        SHIPPING_DOCUMENT_INTEGRATION_REQUEST_STATUSES,
                        DataFlow.FREIGHT_COSTS)
                        .asTable("freight_costs_transfer_status");
        val licenseAreaNames = buildLicenseAreaNames(PLAN_BATCHES.ID);
        val acceptanceToCommissionActsInfo = buildAcceptanceToCommissionActsInfo();
        val acceptedVolume = buildVolumeQuery(ActionType.RECEIPT).asTable("accepted_volume_table");
        val shippedVolume = buildVolumeQuery(ActionType.DISPATCH).asTable("shipped_volume_table");

        val transferStatusConverter = new TransferStatusConverter();
        val planBatchTypeConverter = new PlanBatchTypeConverter();
        val marketConverter = new MarketConverter();
        val paymentOrderStatusConverter = new PaymentOrderStatusConverter();

        var query = jooq.create()
                .withRecursive(availableMtrClasses)
                .select(PLAN_BATCHES.ID,
                        PLAN_BATCHES.CREATION_DATE,
                        coalesce(currentRequestStatus.field(STATUS), defaultStatusValues.field(STATUS)).as(STATUS),
                        PLAN_BATCHES.DELETED,
                        BUSINESS_OPERATIONS.PLAN_BATCH_TYPE,
                        BUSINESS_OPERATIONS.CODE,
                        BUSINESS_OPERATIONS.TRANSPORTABLE,
                        PLAN_BATCHES.MARKET,
                        PLAN_BATCHES.SHIPPING_PERIOD,
                        availableMtrClasses.field(CARGO_TYPE),
                        MATERIAL_TECHNICAL_RESOURCES.NAME,
                        OIL_TYPES.NAME,
                        PRODUCER.NAME,
                        PURCHASE_CONTRACTS.FULL_NUMBER,
                        SALES_CONTRACTS.FULL_NUMBER,
                        TRANSPORTATION_CONTRACTS.FULL_NUMBER,
                        SALES_PLACES.NAME,
                        pipeTransportationValues.field(HEAD_VALUE),
                        pipeTransportationValues.field(TAIL_VALUE),
                        pipeTransportationValues.field(LOSS_COEFFICIENT),
                        PLAN_BATCHES.QUANTITY_NET,
                        DEPARTURE_POINT.NAME,
                        ENLARGED_DIRECTIONS.NAME,
                        TANKERLOADS.ID,
                        TANKERLOADS.LOADING_ORDER_POSITION,
                        TANKERLOADS.SHIPPING_DATE_SINCE,
                        TANKERLOADS.SHIPPING_DATE_TILL,
                        lastUnloadedOrdersTable.field(TRANSPORTATION_ORDERS.NUMBER),
                        lastUnloadedOrdersTable.field(TRANSPORTATION_ORDERS.CREATION_DATE),
                        lastUnloadedOrdersTable.field(TRANSPORTATION_ORDERS.EXECUTIVE),
                        SHIPPING_DOCUMENTS.PAYMENT_ASSIGNMENT_NUMBER,
                        SHIPPING_DOCUMENTS.PAYMENT_ASSIGNMENT_DATE,
                        currentPaymentAssignmentRequestStatus.field(STATUS),
                        SHIPPING_DOCUMENTS.ROUTE_TELEGRAM_NUMBER,
                        SHIPPING_DOCUMENTS.ROUTE_TELEGRAM_DATE,
                        currentRouteTelegramRequestStatus.field(STATUS),
                        TEMPORARY_CUSTOM_CARGO_DECLARATIONS.EXTERNAL_NUMBER,
                        TEMPORARY_CUSTOM_CARGO_DECLARATIONS.REGISTRATION_DATE,
                        CUSTOM_CARGO_DECLARATIONS.EXTERNAL_NUMBER,
                        CUSTOM_CARGO_DECLARATIONS.REGISTRATION_DATE,
                        licenseAreaNames.field(NAME),
                        SHIPMENT_CONDITIONS.NAME,
                        CONSIGNEE.NAME,
                        SUB_CONSIGNEE.NAME,
                        RESOURCE_OWNER.NAME,
                        PAYMENT_ASSIGNMENT_STATUSES.PAYMENT_ORDER_STATUS,
                        acceptanceToCommissionActsInfo.field(ACCEPTANCE_TO_COMMISSION_COUNT),
                        acceptedVolume.field(NET_VOLUME),
                        acceptedVolume.field(MASS_GOST),
                        acceptedVolume.field(MASS_GROSS),
                        acceptedVolume.field(BARREL_VOLUME),
                        shippedVolume.field(NET_VOLUME),
                        shippedVolume.field(MASS_GOST),
                        shippedVolume.field(MASS_GROSS),
                        shippedVolume.field(BARREL_VOLUME),
                        SHIPPING_DOCUMENTS.RECONCILIATION_ROUTE_TELEGRAM_MASS,
                        SHIPPING_DOCUMENTS.RECONCILIATION_ACTUAL_MASS,
                        currentFreightCostsRequestStatus.field(STATUS))
                .from(PLAN_BATCHES)
                .join(BUSINESS_OPERATIONS)
                    .on(PLAN_BATCHES.BUSINESS_OPERATION_ID.eq(BUSINESS_OPERATIONS.ID))
                .join(MATERIAL_TECHNICAL_RESOURCES)
                    .on(PLAN_BATCHES.MATERIAL_ID.eq(MATERIAL_TECHNICAL_RESOURCES.ID))
                .join(availableMtrClasses)
                    .on(MATERIAL_TECHNICAL_RESOURCES.MATERIAL_CLASS_CODE.eq(availableMtrClasses.field(CODE)))
                .leftJoin(TRANSPORTATION_CONTRACTS)
                    .on(PLAN_BATCHES.TRANSPORTATION_CONTRACT_ID.eq(TRANSPORTATION_CONTRACTS.ID))
                .leftJoin(PRODUCER)
                    .on(PLAN_BATCHES.PRODUCER_ID.eq(PRODUCER.ID))
                .leftJoin(PURCHASE_CONTRACTS)
                    .on(PLAN_BATCHES.PURCHASE_CONTRACT_ID.eq(PURCHASE_CONTRACTS.ID))
                .leftJoin(SALES_CONTRACTS)
                    .on(PLAN_BATCHES.SALES_CONTRACT_ID.eq(SALES_CONTRACTS.ID))
                .leftJoin(PLAN_BATCHES_AUD)
                    .on(PLAN_BATCHES_AUD.ID.eq(PLAN_BATCHES.ID))
                        .and(PLAN_BATCHES_AUD.REVTYPE.eq((byte) 0))
                .leftJoin(DEPARTURE_POINT)
                    .on(PLAN_BATCHES.DEPARTURE_POINT_ID.eq(DEPARTURE_POINT.ID))
                .leftJoin(CUSTOM_CARGO_DECLARATIONS)
                    .on(PLAN_BATCHES.CCD_ID.eq(CUSTOM_CARGO_DECLARATIONS.ID))
                .leftJoin(TEMPORARY_CUSTOM_CARGO_DECLARATIONS)
                    .on(PLAN_BATCHES.TEMPORARY_CUSTOM_DECLARATION_ID.eq(TEMPORARY_CUSTOM_CARGO_DECLARATIONS.ID))
                .leftJoin(SALES_PLACES)
                    .on(PLAN_BATCHES.SALES_PLACE_ID.eq(SALES_PLACES.ID))
                .leftJoin(ENLARGED_DIRECTIONS)
                    .on(SALES_PLACES.ENLARGED_DIRECTION_ID.eq(ENLARGED_DIRECTIONS.ID))
                .leftJoin(OIL_TYPES)
                    .on(PLAN_BATCHES.OIL_TYPE_ID.eq(OIL_TYPES.ID))
                .leftJoin(TANKERLOAD_POSITIONS)
                    .on(PLAN_BATCHES.ID.eq(TANKERLOAD_POSITIONS.PLAN_BATCH_ID))
                        .and(TANKERLOAD_POSITIONS.INITIAL)
                .leftJoin(TANKERLOADS)
                    .on(TANKERLOAD_POSITIONS.TANKERLOAD_ID.eq(TANKERLOADS.ID))
                .leftJoin(LOADING_INSTRUCTIONS)
                    .on(TANKERLOADS.ID.eq(LOADING_INSTRUCTIONS.TANKERLOAD_ID))
                .leftJoin(SHIPPING_DOCUMENTS)
                    .on(SHIPPING_DOCUMENTS.ID.eq(PLAN_BATCHES.SHIPPING_DOCUMENT_ID))
                .join(defaultStatusValues)
                    .on((defaultStatusValues.field(STATUS).eq(TransferStatus.UNAVAILABLE.name())
                            .and(PLAN_BATCHES.READINESS_STATUS.eq(ReadinessStatus.DRAFT.name())))
                            .or(defaultStatusValues.field(STATUS).eq(TransferStatus.ACTUAL_VERSION_NOT_SENT.name())
                                    .and(PLAN_BATCHES.READINESS_STATUS.notEqual(ReadinessStatus.DRAFT.name()))))
                .leftJoin(PAYMENT_ASSIGNMENT_STATUSES)
                    .on(PLAN_BATCHES.SHIPPING_DOCUMENT_ID.eq(PAYMENT_ASSIGNMENT_STATUSES.SHIPPING_DOCUMENT_ID))
                .leftJoin(SHIPMENT_CONDITIONS)
                    .on(PLAN_BATCHES.SHIPMENT_CONDITION_ID.eq(SHIPMENT_CONDITIONS.ID))
                .leftJoin(CONSIGNEE)
                    .on(PLAN_BATCHES.CONSIGNEE_ID.eq(CONSIGNEE.ID))
                .leftJoin(SUB_CONSIGNEE)
                    .on(PLAN_BATCHES.SUB_CONSIGNEE_ID.eq(SUB_CONSIGNEE.ID))
                .leftJoin(RESOURCE_OWNER)
                    .on(PLAN_BATCHES.RESOURCE_OWNER_ID.eq(RESOURCE_OWNER.ID))
                .outerApply(currentRequestStatus)
                .outerApply(currentPaymentAssignmentRequestStatus)
                .outerApply(currentRouteTelegramRequestStatus)
                .outerApply(pipeTransportationValues)
                .outerApply(licenseAreaNames)
                .outerApply(lastUnloadedOrdersTable)
                .outerApply(currentFreightCostsRequestStatus)
                .outerApply(acceptanceToCommissionActsInfo)
                .outerApply(acceptedVolume)
                .outerApply(shippedVolume)
                .where(buildCondition(searchCriteria,
                        availableMtrClasses,
                        lastUnloadedOrdersTable,
                        defaultStatusValues.field(STATUS),
                        currentRequestStatus.field(STATUS),
                        currentPaymentAssignmentRequestStatus.field(STATUS),
                        currentRouteTelegramRequestStatus.field(STATUS)));

        return query.fetch(r -> {
            TankerloadDto tankerload = TankerloadDto.builder()
                    .id(r.get(TANKERLOADS.ID))
                    .loadingOrderPosition(r.get(TANKERLOADS.LOADING_ORDER_POSITION))
                    .shippingDateSince(r.get(TANKERLOADS.SHIPPING_DATE_SINCE))
                    .shippingDateTill(r.get(TANKERLOADS.SHIPPING_DATE_TILL))
                    .build();

            val quantityOut = r.get(pipeTransportationValues.field(TAIL_VALUE));
            val reconciliationRouteTelegramMass = r.get(SHIPPING_DOCUMENTS.RECONCILIATION_ROUTE_TELEGRAM_MASS);
            val reconciliationActualMass = r.get(SHIPPING_DOCUMENTS.RECONCILIATION_ACTUAL_MASS);
            CompareStatus reconciliationRouteTelegramStatus =
                    buildCompareStatus(reconciliationRouteTelegramMass, quantityOut);

            CompareStatus reconciliationActualStatus = buildCompareStatus(reconciliationActualMass, quantityOut);

            BigDecimal shippedGostLeftVolume = OIL.name().equals(r.get(availableMtrClasses.field(CARGO_TYPE)))
                    ? PlanBatchVolumeUtils.buildGostLeftVolume(r.get(PLAN_BATCHES.QUANTITY_NET),
                    quantityOut,
                    r.get(shippedVolume.field(MASS_GOST)),
                    r.get(BUSINESS_OPERATIONS.TRANSPORTABLE))
                    : null;

            return PlanBatchPrintedForm.builder()
                    .id(r.get(PLAN_BATCHES.ID))
                    .creationDate(DateUtils.convertToDate(r.get(PLAN_BATCHES.CREATION_DATE)))
                    .status(r.get(STATUS, transferStatusConverter))
                    .deleted(r.get(PLAN_BATCHES.DELETED))
                    .planBatchType(r.get(BUSINESS_OPERATIONS.PLAN_BATCH_TYPE, planBatchTypeConverter))
                    .businessOperationCode(r.get(BUSINESS_OPERATIONS.CODE))
                    .market(r.get(PLAN_BATCHES.MARKET, marketConverter))
                    .cargoType(r.get(MATERIAL_TECHNICAL_RESOURCES.NAME))
                    .cargoName(r.get(OIL_TYPES.NAME))
                    .producerName(r.get(PRODUCER.NAME))
                    .purchaseContractFullNumber(r.get(PURCHASE_CONTRACTS.FULL_NUMBER))
                    .salesContractFullNumber(r.get(SALES_CONTRACTS.FULL_NUMBER))
                    .transportationContractFullName(r.get(TRANSPORTATION_CONTRACTS.FULL_NUMBER))
                    .salesPlaceName(r.get(SALES_PLACES.NAME))
                    .quantityIn(r.get(pipeTransportationValues.field(HEAD_VALUE)))
                    .quantityOut(quantityOut)
                    .lossCoefficient(r.get(pipeTransportationValues.field(LOSS_COEFFICIENT)))
                    .volumeTon(r.get(PLAN_BATCHES.QUANTITY_NET))
                    .departurePointName(r.get(DEPARTURE_POINT.NAME))
                    .enlargedDirectionName(r.get(ENLARGED_DIRECTIONS.NAME))
                    .tankerload(tankerload)
                    .shipmentConditionName(r.get(SHIPMENT_CONDITIONS.NAME))
                    .subConsigneeName(r.get(SUB_CONSIGNEE.NAME))
                    .consigneeName(r.get(CONSIGNEE.NAME))
                    .transportationOrderNumber(r.get(lastUnloadedOrdersTable.field(TRANSPORTATION_ORDERS.NUMBER)))
                    .transportationOrderCreationDate(DateUtils.convertToDate(
                            r.get(lastUnloadedOrdersTable.field(TRANSPORTATION_ORDERS.CREATION_DATE))))
                    .resourceOwnerName(r.get(RESOURCE_OWNER.NAME))
                    .executive(r.get(lastUnloadedOrdersTable
                            .field(TRANSPORTATION_ORDERS.EXECUTIVE)))
                    .paymentOrderStatus(
                            r.get(PAYMENT_ASSIGNMENT_STATUSES.PAYMENT_ORDER_STATUS, paymentOrderStatusConverter))
                    .paymentAssignmentNumber(r.get(SHIPPING_DOCUMENTS.PAYMENT_ASSIGNMENT_NUMBER))
                    .paymentAssignmentDate(DateUtils.convertToDate(r.get(SHIPPING_DOCUMENTS.PAYMENT_ASSIGNMENT_DATE)))
                    .paymentAssignmentStatus(
                            r.get(currentPaymentAssignmentRequestStatus.field(STATUS), transferStatusConverter))
                    .routeTelegramNumber(r.get(SHIPPING_DOCUMENTS.ROUTE_TELEGRAM_NUMBER))
                    .routeTelegramDate(DateUtils.convertToDate(r.get(SHIPPING_DOCUMENTS.ROUTE_TELEGRAM_DATE)))
                    .routeTelegramStatus(
                            r.get(currentRouteTelegramRequestStatus.field(STATUS), transferStatusConverter))
                    .temporaryCustomCargoDeclarationNumber(r.get(TEMPORARY_CUSTOM_CARGO_DECLARATIONS.EXTERNAL_NUMBER))
                    .temporaryCustomCargoDeclarationDate(
                            DateUtils.convertToDate(r.get(TEMPORARY_CUSTOM_CARGO_DECLARATIONS.REGISTRATION_DATE)))
                    .customCargoDeclarationNumber(r.get(CUSTOM_CARGO_DECLARATIONS.EXTERNAL_NUMBER))
                    .customCargoDeclarationDate(
                            DateUtils.convertToDate(r.get(CUSTOM_CARGO_DECLARATIONS.REGISTRATION_DATE)))
                    .licenseAreaNames(r.get(licenseAreaNames.field(NAME)))
                    .numberOfAcceptanceToCommissionActs(
                            r.get(acceptanceToCommissionActsInfo.field(ACCEPTANCE_TO_COMMISSION_COUNT)))
                    .acceptedNetLeftVolume(buildNetLeftVolume(
                            r.get(PLAN_BATCHES.QUANTITY_NET), r.get(acceptedVolume.field(NET_VOLUME))))
                    .acceptedGostVolume(r.get(acceptedVolume.field(MASS_GOST)))
                    .acceptedBarrelVolume(r.get(acceptedVolume.field(BARREL_VOLUME)))
                    .acceptedGrossVolume(r.get(acceptedVolume.field(MASS_GROSS)))
                    .acceptedNetVolume(r.get(acceptedVolume.field(NET_VOLUME)))
                    .shippedNetLeftVolume(buildNetLeftVolume(
                            r.get(PLAN_BATCHES.QUANTITY_NET), r.get(shippedVolume.field(NET_VOLUME))))
                    .shippedGostLeftVolume(shippedGostLeftVolume)
                    .shippedGostVolume(r.get(shippedVolume.field(MASS_GOST)))
                    .shippedBarrelVolume(r.get(shippedVolume.field(BARREL_VOLUME)))
                    .shippedGrossVolume(r.get(shippedVolume.field(MASS_GROSS)))
                    .shippedNetVolume(r.get(shippedVolume.field(NET_VOLUME)))
                    .reconciliationRouteTelegramStatus(reconciliationRouteTelegramStatus)
                    .reconciliationActualStatus(reconciliationActualStatus)
                    .reconciliationRouteTelegramMass(reconciliationRouteTelegramMass)
                    .reconciliationActualMass(reconciliationActualMass)
                    .freightCostsStatus(r.get(currentFreightCostsRequestStatus.field(STATUS), transferStatusConverter))
                    .transportable(r.get(BUSINESS_OPERATIONS.TRANSPORTABLE))
                    .shippingPeriod(YearMonth.from(r.get(PLAN_BATCHES.SHIPPING_PERIOD)))
                    .build();
        });
    }
}
