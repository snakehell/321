package com.icicall.lukoil.superproject.db.downloadreports.fullregistershipmentsdata;

import com.icicall.lukoil.superproject.application.downloadreports.fullregistershipmentsdata.FullRegisterShipmentsDataPrintedFormQuery;
import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.common.web.downloadreports.fullregistershipmentsdata.FullRegisterShipmentsDataSearchCriteria;
import com.icicall.lukoil.superproject.common.web.downloadreports.fullregistershipmentsdata.FullRegisterShipmentsPrintedForm;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchType;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.converters.MarketConverter;
import com.icicall.lukoil.superproject.db.converters.PlanBatchTypeConverter;
import com.icicall.lukoil.superproject.db.tables.Contracts;
import com.icicall.lukoil.superproject.db.tables.CustomCargoDeclarations;
import com.icicall.lukoil.superproject.db.tankers.TankerNamesView;
import com.icicall.lukoil.superproject.domain.main.userrestrictions.UserRestrictionType;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Condition;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Select;
import org.jooq.SelectConditionStep;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.time.LocalDate;
import java.util.List;
import java.util.ResourceBundle;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.utils.DateUtils.convertToDate;
import static com.icicall.lukoil.superproject.common.utils.DateUtils.getDateFormatter;
import static com.icicall.lukoil.superproject.common.web.cargomovement.CargoType.OIL;
import static com.icicall.lukoil.superproject.db.Tables.BUSINESS_OPERATIONS;
import static com.icicall.lukoil.superproject.db.Tables.CONTRACTS;
import static com.icicall.lukoil.superproject.db.Tables.COUNTERPARTIES;
import static com.icicall.lukoil.superproject.db.Tables.COUNTRIES;
import static com.icicall.lukoil.superproject.db.Tables.CUSTOM_CARGO_DECLARATIONS;
import static com.icicall.lukoil.superproject.db.Tables.LOADING_INSTRUCTIONS;
import static com.icicall.lukoil.superproject.db.Tables.LOADING_INSTRUCTION_UNLOAD_POINTS;
import static com.icicall.lukoil.superproject.db.Tables.MATERIAL_TECHNICAL_RESOURCES;
import static com.icicall.lukoil.superproject.db.Tables.OIL_TYPES;
import static com.icicall.lukoil.superproject.db.Tables.PLAN_BATCHES;
import static com.icicall.lukoil.superproject.db.Tables.ROUTES;
import static com.icicall.lukoil.superproject.db.Tables.ROUTE_NODES;
import static com.icicall.lukoil.superproject.db.Tables.SALES_PLACES;
import static com.icicall.lukoil.superproject.db.Tables.SHIPPING_DOCUMENTS;
import static com.icicall.lukoil.superproject.db.Tables.SUPPLY_DIRECTIONS;
import static com.icicall.lukoil.superproject.db.Tables.TANKERLOAD_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_TYPES;
import static com.icicall.lukoil.superproject.db.Tables.UNLOAD_POINTS;
import static com.icicall.lukoil.superproject.db.subsoiltracts.SubsoilTractsView.buildLicenseAreaNames;
import static com.icicall.lukoil.superproject.db.transshipmentacts.LinkedNextTransshipmentActPositionsView.buildActInPreviousActNumber;
import static com.icicall.lukoil.superproject.db.transshipmentacts.TransshipmentActPositionsAdditionalVolumeView.buildTransshipmentActPositionsAdditionalVolumes;
import static com.icicall.lukoil.superproject.db.views.CargoTypeRestrictionsViews.buildUniqueUserCargoTypeRestrictions;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CARGO_TYPE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.MASS_GOST;
import static com.icicall.lukoil.superproject.db.views.JooqFields.MASS_GROSS;
import static com.icicall.lukoil.superproject.db.views.JooqFields.NAME;
import static com.icicall.lukoil.superproject.db.views.JooqFields.OIL_TYPE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.PRODUCER;
import static com.icicall.lukoil.superproject.db.views.JooqFields.SALES_PLACE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.TANKER_NAME_ENGLISH;
import static com.icicall.lukoil.superproject.db.views.ProducerSalesPlaceRestrictionConditionBuilder.buildProducerSalesPlaceRestriction;
import static com.icicall.lukoil.superproject.db.views.RouteNodeRestrictionConditionBuilder.permittedRouteNodeCondition;
import static com.icicall.lukoil.superproject.db.views.UserRestrictionConditionBuilder.buildUserRestrictionCondition;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.lower;
import static org.jooq.impl.DSL.notExists;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class FullRegisterShipmentsDataPrintedFormQueryImpl implements FullRegisterShipmentsDataPrintedFormQuery {
    private static final Field<String> SUPPLY_DIRECTION = field("supply_direction", String.class);
    private static final Field<String> ROUTE = field("route", String.class);
    private static final Field<String> ROUTE_NODE = field("route_node", String.class);
    private static final Field<String> CUSTOMER = field("customer", String.class);
    private static final Field<String> COUNTRY_FOR_AGENT = field("country_for_agent", String.class);
    private static final Field<String> CUSTOMER_COUNTRY = field("customer_country", String.class);
    private static final Field<String> PURCHASE_CONTRACT_FULL_NUMBER
            = field("purchase_contract_full_number", String.class);

    Jooq jooq;

    @Override
    public FullRegisterShipmentsPrintedForm perform(
            @NonNull FullRegisterShipmentsDataSearchCriteria searchCriteria,
            @NonNull ResourceBundle downloadReportBundle) {

        val fromTemplate = downloadReportBundle.getString("fromTemplate");
        val incotermsDefault = downloadReportBundle.getString("noInfo");

        val marketConverter = new MarketConverter();
        val planBatchTypeConverter = new PlanBatchTypeConverter();
        val temporaryCustomDeclaration = CUSTOM_CARGO_DECLARATIONS.as("temporary_declaration");
        val fullCustomDeclaration = CUSTOM_CARGO_DECLARATIONS.as("full_declaration");
        val producer = COUNTERPARTIES.as("producer");
        val customer = COUNTERPARTIES.as("customer");
        val salesContract = CONTRACTS.as("sales_contract");
        val purchaseContract = CONTRACTS.as("purchase_contract");
        val countryForAgentOil = COUNTRIES.as("country_for_agent_oil");

        val licenseAreaNames = buildLicenseAreaNames(PLAN_BATCHES.ID);
        val availableCargoTypes = buildUniqueUserCargoTypeRestrictions(searchCriteria.getUsername());
        val additionalVolumes = buildTransshipmentActPositionsAdditionalVolumes(TRANSSHIPMENT_ACT_POSITIONS.ID);
        val tankerName = TankerNamesView.getTankerNameByDate(
                TRANSSHIPMENT_ACTS.TANKER_ID, TRANSSHIPMENT_ACTS.DATE);

        var query = jooq.create()
                .select(TRANSSHIPMENT_ACTS.DATE,
                        producer.NAME.as(PRODUCER),
                        SALES_PLACES.NAME.as(SALES_PLACE),
                        tankerName.field(TANKER_NAME_ENGLISH).as(TANKER_NAME_ENGLISH),
                        additionalVolumes.field(MASS_GROSS),
                        TRANSSHIPMENT_ACT_POSITIONS.VALUE,
                        additionalVolumes.field(MASS_GOST),
                        SHIPPING_DOCUMENTS.ROUTE_TELEGRAM_NUMBER,
                        SHIPPING_DOCUMENTS.PAYMENT_ASSIGNMENT_NUMBER,
                        salesContract.FULL_NUMBER,
                        purchaseContract.FULL_NUMBER.as(PURCHASE_CONTRACT_FULL_NUMBER),
                        temporaryCustomDeclaration.EXTERNAL_NUMBER,
                        temporaryCustomDeclaration.REGISTRATION_DATE,
                        fullCustomDeclaration.EXTERNAL_NUMBER,
                        fullCustomDeclaration.REGISTRATION_DATE,
                        COUNTRIES.NAME.as(CUSTOMER_COUNTRY),
                        countryForAgentOil.NAME.as(COUNTRY_FOR_AGENT),
                        PLAN_BATCHES.MARKET,
                        MATERIAL_TECHNICAL_RESOURCES.NAME,
                        ROUTE_NODES.NAME.as(ROUTE_NODE),
                        ROUTES.NAME.as(ROUTE),
                        BUSINESS_OPERATIONS.PLAN_BATCH_TYPE,
                        SUPPLY_DIRECTIONS.NAME.as(SUPPLY_DIRECTION),
                        UNLOAD_POINTS.DESTINATION,
                        customer.NAME.as(CUSTOMER),
                        PLAN_BATCHES.NOTE,
                        OIL_TYPES.NAME.as(OIL_TYPE),
                        licenseAreaNames.field(NAME))
                .from(TRANSSHIPMENT_ACT_POSITIONS)
                .join(TRANSSHIPMENT_ACTS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(TRANSSHIPMENT_ACTS.ID))
                .join(countryForAgentOil)
                    .on(countryForAgentOil.CODE.eq(KsssCodeConstants.Countries.RUSSIA))
                .join(TRANSSHIPMENT_ACT_TYPES)
                    .on(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_ACT_TYPE_ID.eq(TRANSSHIPMENT_ACT_TYPES.ID))
                .join(PLAN_BATCHES)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.PLAN_BATCH_ID.eq(PLAN_BATCHES.ID))
                .join(BUSINESS_OPERATIONS)
                    .on(PLAN_BATCHES.BUSINESS_OPERATION_ID.eq(BUSINESS_OPERATIONS.ID))
                .join(availableCargoTypes)
                    .on(PLAN_BATCHES.CARGO_TYPE.eq(availableCargoTypes.field(CARGO_TYPE)))
                .join(MATERIAL_TECHNICAL_RESOURCES)
                    .on(PLAN_BATCHES.MATERIAL_ID.eq(MATERIAL_TECHNICAL_RESOURCES.ID))
                .leftJoin(SUPPLY_DIRECTIONS)
                    .on(PLAN_BATCHES.SUPPLY_DIRECTION_ID.eq(SUPPLY_DIRECTIONS.ID))
                .leftJoin(ROUTE_NODES)
                    .on(PLAN_BATCHES.DEPARTURE_POINT_ID.eq(ROUTE_NODES.ID))
                .leftJoin(producer)
                    .on(PLAN_BATCHES.PRODUCER_ID.eq(producer.ID))
                .leftJoin(OIL_TYPES)
                    .on(PLAN_BATCHES.OIL_TYPE_ID.eq(OIL_TYPES.ID))
                .leftJoin(customer)
                    .on(PLAN_BATCHES.CUSTOMER_ID.eq(customer.ID))
                .leftJoin(COUNTRIES)
                    .on(COUNTRIES.ID.eq(customer.COUNTRY_ID))
                .leftJoin(SHIPPING_DOCUMENTS)
                    .on(PLAN_BATCHES.SHIPPING_DOCUMENT_ID.eq(SHIPPING_DOCUMENTS.ID))
                .leftJoin(ROUTES)
                    .on(SHIPPING_DOCUMENTS.ROUTE_ID.eq(ROUTES.ID))
                .leftJoin(SALES_PLACES)
                    .on(PLAN_BATCHES.SALES_PLACE_ID.eq(SALES_PLACES.ID))
                .leftJoin(salesContract)
                    .on(PLAN_BATCHES.SALES_CONTRACT_ID.eq(salesContract.ID))
                .leftJoin(purchaseContract)
                    .on(PLAN_BATCHES.PURCHASE_CONTRACT_ID.eq(purchaseContract.ID))
                .leftJoin(temporaryCustomDeclaration)
                    .on(PLAN_BATCHES.TEMPORARY_CUSTOM_DECLARATION_ID.eq(temporaryCustomDeclaration.ID))
                .leftJoin(fullCustomDeclaration)
                    .on(PLAN_BATCHES.CCD_ID.eq(fullCustomDeclaration.ID))
                .leftJoin(TANKERLOAD_POSITIONS)
                    .on(TANKERLOAD_POSITIONS.ID.eq(TRANSSHIPMENT_ACT_POSITIONS.TANKERLOAD_POSITION_ID))
                .leftJoin(LOADING_INSTRUCTIONS)
                    .on(LOADING_INSTRUCTIONS.ID.eq(TANKERLOAD_POSITIONS.LOADING_INSTRUCTION_ID))
                .leftJoin(LOADING_INSTRUCTION_UNLOAD_POINTS)
                    .on(LOADING_INSTRUCTION_UNLOAD_POINTS.LOADING_INSTRUCTION_ID.eq(LOADING_INSTRUCTIONS.ID)
                            .and(LOADING_INSTRUCTION_UNLOAD_POINTS.BILL_OF_LADING_NUMBER
                                    .eq(TANKERLOAD_POSITIONS.BILL_OF_LADING_PLAN_NUMBER)
                                    .or(LOADING_INSTRUCTION_UNLOAD_POINTS.BILL_OF_LADING_NUMBER.isNull())))
                .leftJoin(UNLOAD_POINTS)
                    .on(LOADING_INSTRUCTION_UNLOAD_POINTS.UNLOAD_POINT_ID.eq(UNLOAD_POINTS.ID))
                .outerApply(additionalVolumes)
                .outerApply(tankerName)
                .outerApply(licenseAreaNames)
                .where(buildCondition(searchCriteria));

        return convert(query,
                temporaryCustomDeclaration,
                fullCustomDeclaration,
                salesContract,
                fromTemplate,
                incotermsDefault,
                additionalVolumes,
                licenseAreaNames,
                marketConverter,
                planBatchTypeConverter,
                searchCriteria);
    }

    private Condition buildCondition(FullRegisterShipmentsDataSearchCriteria searchCriteria) {
        Condition condition = TRANSSHIPMENT_ACT_POSITIONS.DELETED.isFalse()
                .and(TANKERLOAD_POSITIONS.DELETED.isDistinctFrom(true))
                .and(PLAN_BATCHES.CARGO_TYPE.eq(OIL.name())
                        .and(BUSINESS_OPERATIONS.PLAN_BATCH_TYPE.ne(PlanBatchType.PURCHASING_BATCH.name())));

        condition = condition.and(TRANSSHIPMENT_ACTS.CARGO_TYPE.eq(OIL.name())
                .and(notExists(buildActInPreviousActNumber(TRANSSHIPMENT_ACTS.ID)))
                .and(TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE.ne(ActionType.COMMISSION_ACCEPTANCE.name()))
                .and(TRANSSHIPMENT_ACT_TYPES.OUTSIDE.isFalse()));

        String username = searchCriteria.getUsername();

        condition = condition.and(buildUserRestrictionCondition(
                    username,
                    TRANSSHIPMENT_ACTS.SHIPMENT_CONDITION_ID,
                    UUID.class,
                    UserRestrictionType.SHIPMENT_CONDITION))
                .and(buildProducerSalesPlaceRestriction(
                        username,
                        PLAN_BATCHES.PRODUCER_ID,
                        PLAN_BATCHES.SALES_PLACE_ID))
                .and(permittedRouteNodeCondition(
                        username,
                        PLAN_BATCHES.DEPARTURE_POINT_ID,
                        TRANSSHIPMENT_ACTS.DESTINATION_POINT_ID));

        if (searchCriteria.getSincePeriod() != null && searchCriteria.getTillPeriod() != null) {
            LocalDate dateSince = searchCriteria.getSincePeriod().atDay(1);
            LocalDate dateTill = searchCriteria.getTillPeriod().atEndOfMonth();

            condition = condition.and(TRANSSHIPMENT_ACTS.DATE.between(dateSince, dateTill));
        }

        if (!CollectionUtils.isEmpty(searchCriteria.getSalesPlacesIds())) {
            condition = condition.and(PLAN_BATCHES.SALES_PLACE_ID.in(searchCriteria.getSalesPlacesIds()));
        }

        if (searchCriteria.getOilTypeId() != null) {
            condition = condition.and(PLAN_BATCHES.OIL_TYPE_ID.eq(searchCriteria.getOilTypeId()));
        }

        if (!CollectionUtils.isEmpty(searchCriteria.getProducerIds())) {
            condition = condition.and(PLAN_BATCHES.PRODUCER_ID.in(searchCriteria.getProducerIds()));
        }

        if (!CollectionUtils.isEmpty(searchCriteria.getTankerIds())) {
            condition = condition.and(TRANSSHIPMENT_ACTS.TANKER_ID.in(searchCriteria.getTankerIds()));
        }

        var routeTelegramNumbers = searchCriteria.getRouteTelegramNumbers();
        if (!CollectionUtils.isEmpty(routeTelegramNumbers)) {
            val shipmentVehicleNumbers = routeTelegramNumbers
                    .stream()
                    .map(String::toLowerCase)
                    .distinct()
                    .collect(Collectors.toList());

            condition = condition.and(lower(SHIPPING_DOCUMENTS.ROUTE_TELEGRAM_NUMBER).in(shipmentVehicleNumbers));
        }

        return condition;
    }

    private FullRegisterShipmentsPrintedForm convert(SelectConditionStep<Record> query,
                                                     CustomCargoDeclarations temporaryCustomDeclaration,
                                                     CustomCargoDeclarations fullCustomDeclaration,
                                                     Contracts salesContract,
                                                     String fromTemplate,
                                                     String incotermsDefault,
                                                     Select<? extends Record> additionalVolumes,
                                                     Select<? extends Record> licenseAreaNames,
                                                     MarketConverter marketConverter,
                                                     PlanBatchTypeConverter planBatchTypeConverter,
                                                     FullRegisterShipmentsDataSearchCriteria searchCriteria) {
        List<FullRegisterShipmentsPrintedForm.FullRegisterShipmentsDataPrintedForm> data = query.fetch(r -> {
            String temporaryExternalNumber = r.get(temporaryCustomDeclaration.EXTERNAL_NUMBER);
            String fullExternalNumber = r.get(fullCustomDeclaration.EXTERNAL_NUMBER);

            String temporaryDeclaration = temporaryExternalNumber == null
                    ? null
                    : String.format(fromTemplate, temporaryExternalNumber,
                    getDateFormatter().format(r.get(temporaryCustomDeclaration.REGISTRATION_DATE)));

            String fullDeclaration = fullExternalNumber == null
                    ? null
                    : String.format(fromTemplate, fullExternalNumber,
                    getDateFormatter().format(r.get(fullCustomDeclaration.REGISTRATION_DATE)));

            return FullRegisterShipmentsPrintedForm.FullRegisterShipmentsDataPrintedForm.builder()
                    .date(convertToDate(r.get(TRANSSHIPMENT_ACTS.DATE)))
                    .producer(r.get(PRODUCER))
                    .salesPlace(r.get(SALES_PLACE))
                    .tankerName(r.get(TANKER_NAME_ENGLISH))
                    .amountGross(r.get(additionalVolumes.field(MASS_GROSS)))
                    .amount(r.get(TRANSSHIPMENT_ACT_POSITIONS.VALUE))
                    .amountGost(r.get(additionalVolumes.field(MASS_GOST)))
                    .fullTelegramNumber(r.get(SHIPPING_DOCUMENTS.ROUTE_TELEGRAM_NUMBER))
                    .paymentAssigmentNumber(r.get(SHIPPING_DOCUMENTS.PAYMENT_ASSIGNMENT_NUMBER))
                    .salesContract(r.get(salesContract.FULL_NUMBER))
                    .purchaseContract(r.get(PURCHASE_CONTRACT_FULL_NUMBER))
                    .temporaryDeclaration(temporaryDeclaration)
                    .fullDeclaration(fullDeclaration)
                    .countryForAgentOil(r.get(COUNTRY_FOR_AGENT))
                    .customerCountry(r.get(CUSTOMER_COUNTRY))
                    .market(r.get(PLAN_BATCHES.MARKET, marketConverter))
                    .mtr(r.get(MATERIAL_TECHNICAL_RESOURCES.NAME))
                    .departurePoint(r.get(ROUTE_NODE))
                    .route(r.get(ROUTE))
                    .planBatchType(r.get(BUSINESS_OPERATIONS.PLAN_BATCH_TYPE, planBatchTypeConverter))
                    .incoterms(r.get(SUPPLY_DIRECTION))
                    .defaultIncoterms(incotermsDefault)
                    .unloadPoint(r.get(UNLOAD_POINTS.DESTINATION))
                    .customer(r.get(CUSTOMER))
                    .note(r.get(PLAN_BATCHES.NOTE))
                    .oilType(r.get(OIL_TYPE))
                    .licenseAreas(r.get(licenseAreaNames.field(NAME)))
                    .build();
        });

        return FullRegisterShipmentsPrintedForm.builder()
                .data(data)
                .sinceDate(searchCriteria.getSincePeriod())
                .tillDate(searchCriteria.getTillPeriod())
                .build();
    }
}
