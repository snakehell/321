package com.icicall.lukoil.superproject.db.planbatches;

import com.icicall.lukoil.superproject.application.planbatches.PlanBatchPrintedFormQuery;
import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.common.integration.requests.DataFlow;
import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.common.web.enums.ReadinessStatus;
import com.icicall.lukoil.superproject.common.web.enums.TransferStatus;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchPrintedForm;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchSearchCriteria;
import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingStatus;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadDto;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.converters.MarketConverter;
import com.icicall.lukoil.superproject.db.converters.PlanBatchTypeConverter;
import com.icicall.lukoil.superproject.db.converters.TransferStatusConverter;
import com.icicall.lukoil.superproject.db.tables.Counterparties;
import com.icicall.lukoil.superproject.db.tables.CustomCargoDeclarationPositions;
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

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.BARREL;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.TON;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.TON_ASTM;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.TON_GROSS;
import static com.icicall.lukoil.superproject.db.Tables.BUSINESS_OPERATIONS;
import static com.icicall.lukoil.superproject.db.Tables.COUNTERPARTIES;
import static com.icicall.lukoil.superproject.db.Tables.COUNTRIES;
import static com.icicall.lukoil.superproject.db.Tables.CUSTOM_CARGO_DECLARATIONS;
import static com.icicall.lukoil.superproject.db.Tables.CUSTOM_CARGO_DECLARATION_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.CUSTOM_REVINFO;
import static com.icicall.lukoil.superproject.db.Tables.ENLARGED_DIRECTIONS;
import static com.icicall.lukoil.superproject.db.Tables.INTEGRATION_REQUEST_ENTITIES;
import static com.icicall.lukoil.superproject.db.Tables.LOADING_INSTRUCTIONS;
import static com.icicall.lukoil.superproject.db.Tables.MATERIAL_TECHNICAL_RESOURCES;
import static com.icicall.lukoil.superproject.db.Tables.OIL_TYPES;
import static com.icicall.lukoil.superproject.db.Tables.PAYMENT_ASSIGNMENT_STATUSES;
import static com.icicall.lukoil.superproject.db.Tables.PLAN_BATCHES;
import static com.icicall.lukoil.superproject.db.Tables.PLAN_BATCHES_AUD;
import static com.icicall.lukoil.superproject.db.Tables.PLAN_BATCH_SUBSOIL_TRACT_VOLUMES;
import static com.icicall.lukoil.superproject.db.Tables.RELATED_PLAN_BATCHES;
import static com.icicall.lukoil.superproject.db.Tables.ROUTES;
import static com.icicall.lukoil.superproject.db.Tables.SALES_PLACES;
import static com.icicall.lukoil.superproject.db.Tables.SHIPMENT_CONDITIONS;
import static com.icicall.lukoil.superproject.db.Tables.SHIPPING_DOCUMENTS;
import static com.icicall.lukoil.superproject.db.Tables.SHIPPING_DOCUMENT_INTEGRATION_REQUEST_STATUSES;
import static com.icicall.lukoil.superproject.db.Tables.SUBSOIL_TRACTS;
import static com.icicall.lukoil.superproject.db.Tables.SUPPLY_CONDITIONS;
import static com.icicall.lukoil.superproject.db.Tables.SUPPLY_DIRECTIONS;
import static com.icicall.lukoil.superproject.db.Tables.TANKERLOADS;
import static com.icicall.lukoil.superproject.db.Tables.TANKERLOAD_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSPORTATION_ORDERS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITION_AMOUNTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_TYPES;
import static com.icicall.lukoil.superproject.db.Tables.UNLOAD_POINTS;
import static com.icicall.lukoil.superproject.db.Tables.UOMS;
import static com.icicall.lukoil.superproject.db.planbatches.PipeTransportationValuesView.HEAD_VALUE;
import static com.icicall.lukoil.superproject.db.planbatches.PipeTransportationValuesView.TAIL_VALUE;
import static com.icicall.lukoil.superproject.db.planbatches.PipeTransportationValuesView.buildPipeTransportationValues;
import static com.icicall.lukoil.superproject.db.planbatches.PlanBatchesGeneralInfoView.DEPARTURE_POINT;
import static com.icicall.lukoil.superproject.db.planbatches.PlanBatchesGeneralInfoView.PURCHASE_CONTRACTS;
import static com.icicall.lukoil.superproject.db.planbatches.PlanBatchesGeneralInfoView.SALES_CONTRACTS;
import static com.icicall.lukoil.superproject.db.planbatches.PlanBatchesGeneralInfoView.TEMPORARY_CUSTOM_CARGO_DECLARATIONS;
import static com.icicall.lukoil.superproject.db.planbatches.PlanBatchesGeneralInfoView.TRANSPORTATION_CONTRACTS;
import static com.icicall.lukoil.superproject.db.planbatches.PlanBatchesGeneralInfoView.VALUE;
import static com.icicall.lukoil.superproject.db.planbatches.PlanBatchesGeneralInfoView.buildCondition;
import static com.icicall.lukoil.superproject.db.planbatches.PlanBatchesGeneralInfoView.getCurrentRequestStatus;
import static com.icicall.lukoil.superproject.db.planbatches.PlanBatchesGeneralInfoView.getDefaultRequestStatus;
import static com.icicall.lukoil.superproject.db.tankerloads.TankerloadActualLoadingDataView.LOADING_DATE;
import static com.icicall.lukoil.superproject.db.tankerloads.TankerloadActualLoadingDataView.buildActualLoadingDataJoin;
import static com.icicall.lukoil.superproject.db.tankers.TankerNamesView.getTankerloadDateForTankerName;
import static com.icicall.lukoil.superproject.db.transportationorders.LastUnloadedTransportationOrdersView.getLastUnloadedOrder;
import static com.icicall.lukoil.superproject.db.views.CargoTypeRestrictionsViews.getAvailableMtrClassesExpression;
import static com.icicall.lukoil.superproject.db.views.IntegrationRequestStatusViews.STATUS;
import static com.icicall.lukoil.superproject.db.views.IntegrationRequestStatusViews.buildCurrentRequestStatus;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CARGO_TYPE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CODE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.NAME;
import static com.icicall.lukoil.superproject.db.views.JooqFields.TANKER_NAME_ENGLISH;
import static org.jooq.impl.DSL.coalesce;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.inline;
import static org.jooq.impl.DSL.listAgg;
import static org.jooq.impl.DSL.max;
import static org.jooq.impl.DSL.select;
import static org.jooq.impl.DSL.sum;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlanBatchPrintedFormQueryImpl implements PlanBatchPrintedFormQuery {
    private static final Counterparties PRODUCER = COUNTERPARTIES.as("producer");
    private static final Counterparties CUSTOMER = COUNTERPARTIES.as("customer");
    private static final Counterparties SELLER = COUNTERPARTIES.as("seller");
    private static final Field<BigDecimal> SUM_AGENT_OUT = field("sum_agent_out", BigDecimal.class);
    private static final Field<String> ACTS_NUMBERS = field("acts_numbers", String.class);
    private static final CustomCargoDeclarationPositions TEMPORARY_CUSTOM_CARGO_DECLARATIONS_POSITIONS
            = CUSTOM_CARGO_DECLARATION_POSITIONS.as("temporary_custom_cargo_declarations_positions");
    Jooq jooq;

    @Override
    public List<PlanBatchPrintedForm> perform(PlanBatchSearchCriteria searchCriteria) {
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
        val licenseAreaNames = buildLicenseAreaNames();
        val actualLoadingData = buildActualLoadingDataFromPlanBatch();
        val actsNumbers = buildActsNumber();
        val sumAgentOut = buildSumAgentOut();
        val sumVolumeBarrel = buildSumVolume(BARREL).asTable("volume_barrel");
        val sumVolumeNetAstm = buildSumVolumeNet(TON_ASTM).asTable("volume_astm");
        val sumVolumeGross = buildSumVolume(TON_GROSS).asTable("volume_gross");
        val sumVolumeNetGost = buildSumVolumeNet(TON).asTable("volume_net_gost");
        val sumVolumeNetGostWhenAstm = buildSumVolume(TON).asTable("volume_gost");
        val tankerloadPositionWithMaxDate = buildTankerloadPositionWithMaxDate();
        val tankerName = TankerNamesView.getTankerNameByDate(TANKERLOADS.TANKER_ID,
                getTankerloadDateForTankerName(TANKERLOADS));

        var query = jooq.create()
                .withRecursive(availableMtrClasses)
                .select(PLAN_BATCHES.ID,
                        PLAN_BATCHES.CREATION_DATE,
                        CUSTOM_REVINFO.USERNAME,
                        coalesce(currentRequestStatus.field(STATUS), defaultStatusValues.field(STATUS)).as(STATUS),
                        PLAN_BATCHES.EXTERNAL_CODE,
                        PLAN_BATCHES.DELETED,
                        BUSINESS_OPERATIONS.PLAN_BATCH_TYPE,
                        RELATED_PLAN_BATCHES.PLAN_BATCH_PARENT_ID,
                        BUSINESS_OPERATIONS.CODE,
                        PLAN_BATCHES.MARKET,
                        availableMtrClasses.field(CARGO_TYPE),
                        MATERIAL_TECHNICAL_RESOURCES.NAME,
                        OIL_TYPES.NAME,
                        PRODUCER.NAME,
                        CUSTOMER.NAME,
                        COUNTRIES.NAME,
                        SELLER.NAME,
                        PURCHASE_CONTRACTS.FULL_NUMBER,
                        PURCHASE_CONTRACTS.CODE,
                        SALES_CONTRACTS.FULL_NUMBER,
                        SALES_CONTRACTS.CODE,
                        TRANSPORTATION_CONTRACTS.FULL_NUMBER,
                        SALES_PLACES.NAME,
                        SUPPLY_CONDITIONS.NAME,
                        SUPPLY_DIRECTIONS.NAME,
                        pipeTransportationValues.field(HEAD_VALUE),
                        pipeTransportationValues.field(TAIL_VALUE),
                        PLAN_BATCHES.QUANTITY_NET,
                        sumAgentOut.field(SUM_AGENT_OUT),
                        DEPARTURE_POINT.NAME,
                        TANKERLOADS.ID,
                        TANKERLOADS.LOADING_ORDER_POSITION,
                        TANKERLOADS.SHIPPING_DATE_SINCE,
                        TANKERLOADS.SHIPPING_DATE_TILL,
                        UNLOAD_POINTS.DESTINATION,
                        ROUTES.NAME,
                        lastUnloadedOrdersTable.field(TRANSPORTATION_ORDERS.NUMBER),
                        lastUnloadedOrdersTable.field(TRANSPORTATION_ORDERS.CREATION_DATE),
                        lastUnloadedOrdersTable.field(TRANSPORTATION_ORDERS.EXECUTIVE),
                        SHIPPING_DOCUMENTS.PAYMENT_ASSIGNMENT_NUMBER,
                        currentPaymentAssignmentRequestStatus.field(STATUS),
                        SHIPPING_DOCUMENTS.ROUTE_TELEGRAM_NUMBER,
                        currentRouteTelegramRequestStatus.field(STATUS),
                        TEMPORARY_CUSTOM_CARGO_DECLARATIONS.EXTERNAL_NUMBER,
                        TEMPORARY_CUSTOM_CARGO_DECLARATIONS.REGISTRATION_DATE,
                        TEMPORARY_CUSTOM_CARGO_DECLARATIONS_POSITIONS.GROSS_WEIGHT,
                        TEMPORARY_CUSTOM_CARGO_DECLARATIONS_POSITIONS.NET_WEIGHT,
                        CUSTOM_CARGO_DECLARATIONS.EXTERNAL_NUMBER,
                        CUSTOM_CARGO_DECLARATIONS.REGISTRATION_DATE,
                        CUSTOM_CARGO_DECLARATION_POSITIONS.GROSS_WEIGHT,
                        CUSTOM_CARGO_DECLARATION_POSITIONS.NET_WEIGHT,
                        licenseAreaNames.field(NAME),
                        PLAN_BATCHES.NOTE,
                        actsNumbers.field(ACTS_NUMBERS),
                        actualLoadingData.field(LOADING_DATE),
                        sumVolumeGross.field(VALUE),
                        sumVolumeNetAstm.field(VALUE),
                        sumVolumeBarrel.field(VALUE),
                        sumVolumeNetGost.field(VALUE),
                        sumVolumeNetGostWhenAstm.field(VALUE),
                        tankerName.field(TANKER_NAME_ENGLISH))
                .from(PLAN_BATCHES)
                .join(BUSINESS_OPERATIONS).on(PLAN_BATCHES.BUSINESS_OPERATION_ID.eq(BUSINESS_OPERATIONS.ID))
                .join(MATERIAL_TECHNICAL_RESOURCES).on(PLAN_BATCHES.MATERIAL_ID.eq(MATERIAL_TECHNICAL_RESOURCES.ID))
                .leftJoin(TRANSPORTATION_CONTRACTS)
                    .on(PLAN_BATCHES.TRANSPORTATION_CONTRACT_ID.eq(TRANSPORTATION_CONTRACTS.ID))
                .leftJoin(availableMtrClasses)
                    .on(MATERIAL_TECHNICAL_RESOURCES.MATERIAL_CLASS_CODE.eq(availableMtrClasses.field(CODE)))
                .leftJoin(PRODUCER).on(PLAN_BATCHES.PRODUCER_ID.eq(PRODUCER.ID))
                .leftJoin(CUSTOMER).on(PLAN_BATCHES.CUSTOMER_ID.eq(CUSTOMER.ID))
                .leftJoin(SELLER).on(PLAN_BATCHES.SELLER_ID.eq(SELLER.ID))
                .leftJoin(PURCHASE_CONTRACTS).on(PLAN_BATCHES.PURCHASE_CONTRACT_ID.eq(PURCHASE_CONTRACTS.ID))
                .leftJoin(SALES_CONTRACTS).on(PLAN_BATCHES.SALES_CONTRACT_ID.eq(SALES_CONTRACTS.ID))
                 .leftJoin(PLAN_BATCHES_AUD).on(PLAN_BATCHES_AUD.ID.eq(PLAN_BATCHES.ID))
                    .and(PLAN_BATCHES_AUD.REVTYPE.eq((byte) 0))
                .leftJoin(CUSTOM_REVINFO).on(CUSTOM_REVINFO.ID.eq(PLAN_BATCHES_AUD.REV))
                .leftJoin(SUPPLY_DIRECTIONS).on(PLAN_BATCHES.SUPPLY_DIRECTION_ID.eq(SUPPLY_DIRECTIONS.ID))
                .leftJoin(SUPPLY_CONDITIONS).on(PLAN_BATCHES.SUPPLY_CONDITION_ID.eq(SUPPLY_CONDITIONS.ID))
                .leftJoin(DEPARTURE_POINT).on(PLAN_BATCHES.DEPARTURE_POINT_ID.eq(DEPARTURE_POINT.ID))
                .leftJoin(CUSTOM_CARGO_DECLARATIONS).on(PLAN_BATCHES.CCD_ID.eq(CUSTOM_CARGO_DECLARATIONS.ID))
                .leftJoin(TEMPORARY_CUSTOM_CARGO_DECLARATIONS)
                    .on(PLAN_BATCHES.TEMPORARY_CUSTOM_DECLARATION_ID.eq(TEMPORARY_CUSTOM_CARGO_DECLARATIONS.ID))
                .leftJoin(SALES_PLACES).on(PLAN_BATCHES.SALES_PLACE_ID.eq(SALES_PLACES.ID))
                .leftJoin(ENLARGED_DIRECTIONS)
                    .on(SALES_PLACES.ENLARGED_DIRECTION_ID.eq(ENLARGED_DIRECTIONS.ID))
                .leftJoin(RELATED_PLAN_BATCHES).on(PLAN_BATCHES.ID.eq(RELATED_PLAN_BATCHES.PLAN_BATCH_CHILD_ID))
                .leftJoin(OIL_TYPES).on(PLAN_BATCHES.OIL_TYPE_ID.eq(OIL_TYPES.ID))
                .leftJoin(COUNTRIES).on(CUSTOMER.COUNTRY_ID.eq(COUNTRIES.ID))
                .outerApply(tankerloadPositionWithMaxDate)
                .leftJoin(TANKERLOADS)
                    .on(tankerloadPositionWithMaxDate.field(TANKERLOAD_POSITIONS.TANKERLOAD_ID).eq(TANKERLOADS.ID))
                .leftJoin(LOADING_INSTRUCTIONS).on(TANKERLOADS.ID.eq(LOADING_INSTRUCTIONS.TANKERLOAD_ID))
                .leftJoin(UNLOAD_POINTS).on(TANKERLOADS.UNLOAD_POINT_ID.eq(UNLOAD_POINTS.ID))
                .leftJoin(SHIPPING_DOCUMENTS).on(SHIPPING_DOCUMENTS.ID.eq(PLAN_BATCHES.SHIPPING_DOCUMENT_ID))
                .leftJoin(ROUTES).on(SHIPPING_DOCUMENTS.ROUTE_ID.eq(ROUTES.ID))
                .leftJoin(CUSTOM_CARGO_DECLARATION_POSITIONS)
                    .on(CUSTOM_CARGO_DECLARATION_POSITIONS.CUSTOM_CARGO_DECLARATION_ID.eq(CUSTOM_CARGO_DECLARATIONS.ID))
                .leftJoin(TEMPORARY_CUSTOM_CARGO_DECLARATIONS_POSITIONS)
                    .on(TEMPORARY_CUSTOM_CARGO_DECLARATIONS_POSITIONS.TEMPORARY_CUSTOM_DECLARATION_ID
                            .eq(TEMPORARY_CUSTOM_CARGO_DECLARATIONS.ID))
                .join(defaultStatusValues).on(
                        (defaultStatusValues.field(STATUS).eq(TransferStatus.UNAVAILABLE.name())
                                .and(PLAN_BATCHES.READINESS_STATUS.eq(ReadinessStatus.DRAFT.name())))
                                .or(defaultStatusValues.field(STATUS).eq(TransferStatus.ACTUAL_VERSION_NOT_SENT.name())
                                        .and(PLAN_BATCHES.READINESS_STATUS.notEqual(ReadinessStatus.DRAFT.name()))))
                .leftJoin(PAYMENT_ASSIGNMENT_STATUSES)
                    .on(PLAN_BATCHES.SHIPPING_DOCUMENT_ID.eq(PAYMENT_ASSIGNMENT_STATUSES.SHIPPING_DOCUMENT_ID))
                .outerApply(currentRequestStatus)
                .outerApply(currentPaymentAssignmentRequestStatus)
                .outerApply(currentRouteTelegramRequestStatus)
                .outerApply(pipeTransportationValues)
                .outerApply(actualLoadingData)
                .outerApply(actsNumbers)
                .outerApply(sumAgentOut)
                .outerApply(sumVolumeGross)
                .outerApply(sumVolumeNetAstm)
                .outerApply(sumVolumeBarrel)
                .outerApply(licenseAreaNames)
                .outerApply(sumVolumeNetGost)
                .outerApply(sumVolumeNetGostWhenAstm)
                .outerApply(tankerName)
                .outerApply(lastUnloadedOrdersTable)
                .where(buildCondition(searchCriteria,
                        availableMtrClasses,
                        lastUnloadedOrdersTable,
                        defaultStatusValues.field(STATUS),
                        currentRequestStatus.field(STATUS)));

        return query.fetch(r -> {
            val transferStatusConverter = new TransferStatusConverter();
            val planBatchTypeConverter = new PlanBatchTypeConverter();
            val marketConverter = new MarketConverter();

            LocalDate actualLoadingDate = r.get(actualLoadingData.field(LOADING_DATE));
            BigDecimal netGost = r.get(sumVolumeNetGost.field(VALUE)) == null
                    ? r.get(sumVolumeNetGostWhenAstm.field(VALUE))
                    : r.get(sumVolumeNetGost.field(VALUE));
            LoadingStatus loadingStatus = actualLoadingDate == null
                    ? LoadingStatus.AWAITING
                    : LoadingStatus.LOADED;

            TankerloadDto tankerload = TankerloadDto.builder()
                    .id(r.get(TANKERLOADS.ID))
                    .loadingOrderPosition(r.get(TANKERLOADS.LOADING_ORDER_POSITION))
                    .shippingDateSince(r.get(TANKERLOADS.SHIPPING_DATE_SINCE))
                    .shippingDateTill(r.get(TANKERLOADS.SHIPPING_DATE_TILL))
                    .build();

            return PlanBatchPrintedForm.builder()
                    .id(r.get(PLAN_BATCHES.ID))
                    .creationDate(r.get(PLAN_BATCHES.CREATION_DATE))
                    .user(r.get(CUSTOM_REVINFO.USERNAME))
                    .status(r.get(STATUS, transferStatusConverter))
                    .number(r.get(PLAN_BATCHES.EXTERNAL_CODE))
                    .deleted(r.get(PLAN_BATCHES.DELETED))
                    .planBatchType(r.get(BUSINESS_OPERATIONS.PLAN_BATCH_TYPE, planBatchTypeConverter))
                    .planBatch(r.get(RELATED_PLAN_BATCHES.PLAN_BATCH_PARENT_ID))
                    .businessOperationCode(r.get(BUSINESS_OPERATIONS.CODE))
                    .market(r.get(PLAN_BATCHES.MARKET, marketConverter))
                    .cargoType(r.get(MATERIAL_TECHNICAL_RESOURCES.NAME))
                    .cargoName(r.get(OIL_TYPES.NAME))
                    .producerName(r.get(PRODUCER.NAME))
                    .customerName(r.get(CUSTOMER.NAME))
                    .customerCountryName(r.get(COUNTRIES.NAME))
                    .sellerName(r.get(SELLER.NAME))
                    .purchaseContractFullNumber(r.get(PURCHASE_CONTRACTS.FULL_NUMBER))
                    .purchaseContractCode(r.get(PURCHASE_CONTRACTS.CODE))
                    .salesContractFullNumber(r.get(SALES_CONTRACTS.FULL_NUMBER))
                    .salesContractCode(r.get(SALES_CONTRACTS.CODE))
                    .transportationContractFullName(r.get(TRANSPORTATION_CONTRACTS.FULL_NUMBER))
                    .salesPlaceName(r.get(SALES_PLACES.NAME))
                    .supplyConditionsName(r.get(SUPPLY_CONDITIONS.NAME))
                    .supplyDirectionsName(r.get(SUPPLY_DIRECTIONS.NAME))
                    .quantityIn(r.get(pipeTransportationValues.field(HEAD_VALUE)))
                    .quantityOut(r.get(pipeTransportationValues.field(TAIL_VALUE)))
                    .volumeTon(r.get(PLAN_BATCHES.QUANTITY_NET))
                    .sumTail(r.get(sumAgentOut.field(SUM_AGENT_OUT)))
                    .departurePointName(r.get(DEPARTURE_POINT.NAME))
                    .tankerload(tankerload)
                    .tankerName(r.get(tankerName.field(TANKER_NAME_ENGLISH)))
                    .unloadPointName(r.get(UNLOAD_POINTS.DESTINATION))
                    .route(r.get(ROUTES.NAME))
                    .transportationOrderNumber(r.get(lastUnloadedOrdersTable.field(TRANSPORTATION_ORDERS.NUMBER)))
                    .transportationOrderCreationDate(
                            r.get(lastUnloadedOrdersTable.field(TRANSPORTATION_ORDERS.CREATION_DATE)))
                    .executive(r.get(lastUnloadedOrdersTable
                            .field(TRANSPORTATION_ORDERS.EXECUTIVE)))
                    .paymentAssignmentNumber(r.get(SHIPPING_DOCUMENTS.PAYMENT_ASSIGNMENT_NUMBER))
                    .paymentAssignmentStatus(
                            r.get(currentPaymentAssignmentRequestStatus.field(STATUS), transferStatusConverter))
                    .routeTelegramNumber(r.get(SHIPPING_DOCUMENTS.ROUTE_TELEGRAM_NUMBER))
                    .routeTelegramStatus(
                            r.get(currentRouteTelegramRequestStatus.field(STATUS), transferStatusConverter))
                    .temporaryCustomCargoDeclarationNumber(r.get(TEMPORARY_CUSTOM_CARGO_DECLARATIONS.EXTERNAL_NUMBER))
                    .temporaryCustomCargoDeclarationDate(r.get(TEMPORARY_CUSTOM_CARGO_DECLARATIONS.REGISTRATION_DATE))
                    .temporaryCustomCargoDeclarationBrut(
                            r.get(TEMPORARY_CUSTOM_CARGO_DECLARATIONS_POSITIONS.GROSS_WEIGHT))
                    .temporaryCustomCargoDeclarationNet(r.get(TEMPORARY_CUSTOM_CARGO_DECLARATIONS_POSITIONS.NET_WEIGHT))
                    .customCargoDeclarationNumber(r.get(CUSTOM_CARGO_DECLARATIONS.EXTERNAL_NUMBER))
                    .customCargoDeclarationDate(r.get(CUSTOM_CARGO_DECLARATIONS.REGISTRATION_DATE))
                    .customCargoDeclarationBrut(r.get(CUSTOM_CARGO_DECLARATION_POSITIONS.GROSS_WEIGHT))
                    .customCargoDeclarationNet(r.get(CUSTOM_CARGO_DECLARATION_POSITIONS.NET_WEIGHT))
                    .licenseAreaNames(r.get(licenseAreaNames.field(NAME)))
                    .note(r.get(PLAN_BATCHES.NOTE))
                    .actsNumbers((r.get(actsNumbers.field(ACTS_NUMBERS))))
                    .loadingStatus(loadingStatus)
                    .actualLoadingDate(actualLoadingDate)
                    .sumBruto(r.get(sumVolumeGross.field(VALUE)))
                    .sumNetGost(netGost)
                    .astm(r.get(sumVolumeNetAstm.field(VALUE)))
                    .valueBar(r.get(sumVolumeBarrel.field(VALUE)))
                    .build();
        });
    }

    private Select<? extends Record> buildActsNumber() {
        return select(listAgg(TRANSSHIPMENT_ACTS.NUMBER, "; ").withinGroupOrderBy(TRANSSHIPMENT_ACTS.NUMBER)
                .as(ACTS_NUMBERS))
                .from(TRANSSHIPMENT_ACTS)
                .join(TRANSSHIPMENT_ACT_POSITIONS)
                    .on(TRANSSHIPMENT_ACTS.ID.eq(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID))
                .where(TRANSSHIPMENT_ACT_POSITIONS.PLAN_BATCH_ID.eq(PLAN_BATCHES.ID))
                    .and(TRANSSHIPMENT_ACT_POSITIONS.DELETED.isFalse())
                .groupBy(TRANSSHIPMENT_ACT_POSITIONS.PLAN_BATCH_ID);
    }

    private Select<? extends Record> buildLicenseAreaNames() {
        return select(listAgg(SUBSOIL_TRACTS.NAME, "; ").withinGroupOrderBy(SUBSOIL_TRACTS.NAME).as(NAME))
                .from(PLAN_BATCH_SUBSOIL_TRACT_VOLUMES)
                .join(SUBSOIL_TRACTS).on(PLAN_BATCH_SUBSOIL_TRACT_VOLUMES.SUBSOIL_TRACT_ID.eq(SUBSOIL_TRACTS.ID))
                .where(PLAN_BATCH_SUBSOIL_TRACT_VOLUMES.PLAN_BATCH_ID.eq(PLAN_BATCHES.ID))
                .groupBy(PLAN_BATCH_SUBSOIL_TRACT_VOLUMES.PLAN_BATCH_ID);
    }

    private Select<? extends Record> buildSumAgentOut() {
        val pipeTransportationValues = buildPipeTransportationValues(SHIPPING_DOCUMENTS.ID);

        return select(sum(TAIL_VALUE).as(SUM_AGENT_OUT))
                .from(RELATED_PLAN_BATCHES)
                .join(SHIPPING_DOCUMENTS)
                    .on(RELATED_PLAN_BATCHES.PLAN_BATCH_CHILD_ID.eq(SHIPPING_DOCUMENTS.PLAN_BATCH_ID))
                .outerApply(pipeTransportationValues)
                .where(PLAN_BATCHES.ID.eq(RELATED_PLAN_BATCHES.PLAN_BATCH_PARENT_ID))
                .groupBy(RELATED_PLAN_BATCHES.PLAN_BATCH_PARENT_ID);
    }

    private Select<? extends Record> buildSumVolume(String uom) {
        return select(sum(TRANSSHIPMENT_ACT_POSITION_AMOUNTS.VALUE).as(VALUE))
                .from(TANKERLOAD_POSITIONS)
                .join(TRANSSHIPMENT_ACT_POSITIONS)
                    .on(TANKERLOAD_POSITIONS.ID.eq(TRANSSHIPMENT_ACT_POSITIONS.TANKERLOAD_POSITION_ID))
                .join(TRANSSHIPMENT_ACT_POSITION_AMOUNTS)
                .on(TRANSSHIPMENT_ACT_POSITIONS.ID.eq(TRANSSHIPMENT_ACT_POSITION_AMOUNTS.POSITION_ID))
                .join(UOMS).on(UOMS.ID.eq(TRANSSHIPMENT_ACT_POSITION_AMOUNTS.UOM_ID))
                .where(TANKERLOAD_POSITIONS.PLAN_BATCH_ID.eq(PLAN_BATCHES.ID))
                .and(TRANSSHIPMENT_ACT_POSITIONS.DELETED.isFalse())
                .and(UOMS.CODE.eq(uom))
                .groupBy(TANKERLOAD_POSITIONS.PLAN_BATCH_ID);
    }

    private Select<? extends Record> buildTankerloadPositionWithMaxDate() {
        val actualLoadingData = buildActualLoadingDataJoin(TANKERLOADS.ID);

        return select(TANKERLOAD_POSITIONS.PLAN_BATCH_ID, TANKERLOAD_POSITIONS.TANKERLOAD_ID)
                .from(TANKERLOAD_POSITIONS)
                .join(TANKERLOADS)
                .on(TANKERLOAD_POSITIONS.TANKERLOAD_ID.eq(TANKERLOADS.ID))
                .outerApply(actualLoadingData)
                .where(TANKERLOAD_POSITIONS.PLAN_BATCH_ID.eq(PLAN_BATCHES.ID))
                .orderBy(actualLoadingData.field(LOADING_DATE).desc())
                .limit(1);
    }

    private Select<? extends Record> buildSumVolumeNet(String uom) {
        return select(sum(TRANSSHIPMENT_ACT_POSITIONS.VALUE).as(VALUE))
                .from(TANKERLOAD_POSITIONS)
                .join(TRANSSHIPMENT_ACT_POSITIONS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.TANKERLOAD_POSITION_ID.eq(TANKERLOAD_POSITIONS.ID))
                .join(UOMS).on(TRANSSHIPMENT_ACT_POSITIONS.UOM_ID.eq(UOMS.ID))
                .where(TANKERLOAD_POSITIONS.PLAN_BATCH_ID.eq(PLAN_BATCHES.ID))
                .and(TRANSSHIPMENT_ACT_POSITIONS.DELETED.isFalse())
                .and(UOMS.CODE.eq(uom))
                .groupBy(TANKERLOAD_POSITIONS.PLAN_BATCH_ID);
    }

    private Select<? extends Record> buildActualLoadingDataFromPlanBatch() {
        return select(max(TRANSSHIPMENT_ACTS.DATE).as(LOADING_DATE))
                .from(TRANSSHIPMENT_ACTS)
                .join(TRANSSHIPMENT_ACT_POSITIONS).on(TRANSSHIPMENT_ACTS.ID.eq(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID))
                .join(TRANSSHIPMENT_ACT_TYPES)
                    .on(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_ACT_TYPE_ID.eq(TRANSSHIPMENT_ACT_TYPES.ID))
                .join(SHIPMENT_CONDITIONS).on(TRANSSHIPMENT_ACTS.SHIPMENT_CONDITION_ID.eq(SHIPMENT_CONDITIONS.ID))
                .where(TRANSSHIPMENT_ACT_POSITIONS.PLAN_BATCH_ID.eq(PLAN_BATCHES.ID))
                .and(TRANSSHIPMENT_ACT_POSITIONS.DELETED.isFalse())
                .and(TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE.eq(ActionType.DISPATCH.name()))
                .and(SHIPMENT_CONDITIONS.CODE.eq(KsssCodeConstants.ShipmentCondition.SEA));
    }
}
