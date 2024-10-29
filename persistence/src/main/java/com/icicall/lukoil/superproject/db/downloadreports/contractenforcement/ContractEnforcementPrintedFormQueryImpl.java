package com.icicall.lukoil.superproject.db.downloadreports.contractenforcement;

import com.icicall.lukoil.superproject.application.downloadreports.contractenforcement.ContractEnforcementPrintedFormQuery;
import com.icicall.lukoil.superproject.common.web.downloadreports.contractenforcement.ContractEnforcementPrintedForm;
import com.icicall.lukoil.superproject.common.web.downloadreports.contractenforcement.ContractEnforcementSearchCriteria;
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
import org.jooq.Select;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

import static com.icicall.lukoil.superproject.common.KsssCodeConstants.ShipmentCondition.SEA;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.KG;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.TON;
import static com.icicall.lukoil.superproject.common.utils.UomUtils.getConversionRate;
import static com.icicall.lukoil.superproject.common.web.cargomovement.ActionType.COMMISSION_ACCEPTANCE;
import static com.icicall.lukoil.superproject.common.web.cargomovement.ActionType.DISPATCH;
import static com.icicall.lukoil.superproject.common.web.cargomovement.CargoType.OIL;
import static com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryBelonging.MINENERGO;
import static com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryDocumentType.ROUTE_NODE;
import static com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryDocumentType.SHIPMENT_CONDITION;
import static com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchType.COMMISSION_OIL_WITHOUT_TRANSPORTATION;
import static com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchType.COMMISSION_OIL_WITH_TRANSPORTATION;
import static com.icicall.lukoil.superproject.common.web.utils.BigDecimalUtils.divide;
import static com.icicall.lukoil.superproject.db.Tables.BUSINESS_OPERATIONS;
import static com.icicall.lukoil.superproject.db.Tables.COUNTERPARTIES;
import static com.icicall.lukoil.superproject.db.Tables.COUNTRIES;
import static com.icicall.lukoil.superproject.db.Tables.EXTERNAL_ENCODING_DICTIONARIES;
import static com.icicall.lukoil.superproject.db.Tables.PLAN_BATCHES;
import static com.icicall.lukoil.superproject.db.Tables.ROUTE_NODES;
import static com.icicall.lukoil.superproject.db.Tables.SHIPMENT_CONDITIONS;
import static com.icicall.lukoil.superproject.db.Tables.SUPPLY_CONDITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_TYPES;
import static com.icicall.lukoil.superproject.db.Tables.UOMS;
import static com.icicall.lukoil.superproject.db.tables.ContractEnforcementReportSettings.CONTRACT_ENFORCEMENT_REPORT_SETTINGS;
import static com.icicall.lukoil.superproject.db.transshipmentacts.LinkedNextTransshipmentActPositionsView.buildActInPreviousActNumber;
import static com.icicall.lukoil.superproject.db.views.CargoTypeRestrictionsViews.buildUniqueUserCargoTypeRestrictions;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CARGO_TYPE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CODE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.NET_MASS_IN_TONS;
import static com.icicall.lukoil.superproject.db.views.RouteNodeRestrictionConditionBuilder.permittedRouteNodeCondition;
import static com.icicall.lukoil.superproject.db.views.UserRestrictionConditionBuilder.buildUserRestrictionCondition;
import static com.icicall.lukoil.superproject.domain.main.settings.reportsettings.ContractEnforcementReportSettings.Type.MISSING_MINENERGO_PORT_DESCRIPTION;
import static com.icicall.lukoil.superproject.domain.main.settings.reportsettings.ContractEnforcementReportSettings.Type.MISSING_MINENERGO_PORT_EXTERNAL_CODE;
import static com.icicall.lukoil.superproject.domain.main.settings.reportsettings.ContractEnforcementReportSettings.Type.OUTSIDE_BILL_OF_LADING_COUNTRY_CODE;
import static org.jooq.impl.DSL.coalesce;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.not;
import static org.jooq.impl.DSL.notExists;
import static org.jooq.impl.DSL.select;
import static org.jooq.impl.DSL.sum;
import static org.jooq.impl.DSL.when;

@Repository
@Transactional(readOnly = true)
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ContractEnforcementPrintedFormQueryImpl implements ContractEnforcementPrintedFormQuery {

    private static final Field<BigDecimal> MASS_AFTER = field("mass_after", BigDecimal.class);

    private static final Field<BigDecimal> MASS_BEFORE = field("mass_before", BigDecimal.class);

    private static final Field<String> ROUTE_NODE_EXTERNAL_CODE = field("route_node_external_code", String.class);

    private static final Field<String> ROUTE_NODE_DESCRIPTION = field("route_node_description", String.class);

    private static final Field<String> SHIPMENT_CONDITION_EXTERNAL_CODE =
            field("shipment_condition_external_code", String.class);

    private static final Field<String> SHIPMENT_CONDITION_DESCRIPTION =
            field("shipment_condition_description", String.class);

    private static final Field<String> SUPPLY_CONDITION_NAME = field("supply_condition_name", String.class);

    private static final Field<String> COUNTRY_NAME = field("country_name", String.class);

    private static final Field<String> COUNTRY_CODE = field("country_code", String.class);

    private static final Field<String> COUNTERPARTY_NAME = field("counterparty_name", String.class);

    private static final Field<String> ACTION_TYPE = field("action_type", String.class);

    private static final Field<Boolean> IS_OUTSIDE = field("is_outside", Boolean.class);

    private static final int SCALE = 9;

    private static final BigDecimal DIVISOR = BigDecimal.valueOf(1000);

    Jooq jooq;

    @Override
    public ContractEnforcementPrintedForm perform(@NonNull ContractEnforcementSearchCriteria searchCriteria) {
        val externalEncodingDictionariesForShipmentCondition =
                EXTERNAL_ENCODING_DICTIONARIES.as("external_encoding_dictionaries_for_shipment_condition");

        val externalEncodingDictionariesForRouteNode =
                EXTERNAL_ENCODING_DICTIONARIES.as("external_encoding_dictionaries_for_route_node");

        val otherPortExternalCode = CONTRACT_ENFORCEMENT_REPORT_SETTINGS.as("other_port_external_code");

        val otherPortDescription = CONTRACT_ENFORCEMENT_REPORT_SETTINGS.as("other_port_description");

        val unitedArabEmirates = CONTRACT_ENFORCEMENT_REPORT_SETTINGS.as("united_arab_emirates");

        val availableCargoTypes = buildUniqueUserCargoTypeRestrictions(searchCriteria.getUsername());
        val convertedNetAmount =
                when(UOMS.CODE.eq(KG), TRANSSHIPMENT_ACT_POSITIONS.VALUE.multiply(getConversionRate(KG, TON)))
                        .otherwise(TRANSSHIPMENT_ACT_POSITIONS.VALUE);

        val actsInfo = select(SUPPLY_CONDITIONS.NAME.as(SUPPLY_CONDITION_NAME),
                        convertedNetAmount.as(NET_MASS_IN_TONS),
                        externalEncodingDictionariesForShipmentCondition.DESCRIPTION
                                .as(SHIPMENT_CONDITION_DESCRIPTION),
                        externalEncodingDictionariesForShipmentCondition.EXTERNAL_CODE
                                .as(SHIPMENT_CONDITION_EXTERNAL_CODE),
                        COUNTRIES.NAME.as(COUNTRY_NAME),
                        COUNTRIES.ISO_ALPHA_3_CODE.as(COUNTRY_CODE),
                        COUNTERPARTIES.ENGLISH_NAME.as(COUNTERPARTY_NAME),
                        coalesce(externalEncodingDictionariesForRouteNode.DESCRIPTION, otherPortDescription.VALUE)
                                .as(ROUTE_NODE_DESCRIPTION),
                        coalesce(externalEncodingDictionariesForRouteNode.EXTERNAL_CODE, otherPortExternalCode.VALUE)
                                .as(ROUTE_NODE_EXTERNAL_CODE),
                        TRANSSHIPMENT_ACT_TYPES.OUTSIDE.as(IS_OUTSIDE),
                        TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE.as(ACTION_TYPE),
                        SHIPMENT_CONDITIONS.CODE.as(CODE))
                .from(TRANSSHIPMENT_ACTS)
                .join(TRANSSHIPMENT_ACT_POSITIONS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(TRANSSHIPMENT_ACTS.ID)
                            .andNot(TRANSSHIPMENT_ACT_POSITIONS.DELETED))
                .join(UOMS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.UOM_ID.eq(UOMS.ID))
                .join(TRANSSHIPMENT_ACT_TYPES)
                    .on(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_ACT_TYPE_ID.eq(TRANSSHIPMENT_ACT_TYPES.ID))
                .join(SHIPMENT_CONDITIONS)
                    .on(SHIPMENT_CONDITIONS.ID.eq(TRANSSHIPMENT_ACTS.SHIPMENT_CONDITION_ID))
                .join(ROUTE_NODES)
                    .on(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_POINT_ID.eq(ROUTE_NODES.ID))
                .join(availableCargoTypes)
                    .on(availableCargoTypes.field(CARGO_TYPE).eq(OIL.name()))
                .join(otherPortExternalCode)
                    .on(otherPortExternalCode.TYPE.eq(MISSING_MINENERGO_PORT_EXTERNAL_CODE.name()))
                .join(otherPortDescription)
                    .on(otherPortDescription.TYPE.eq(MISSING_MINENERGO_PORT_DESCRIPTION.name()))
                .join(unitedArabEmirates)
                    .on(unitedArabEmirates.TYPE.eq(OUTSIDE_BILL_OF_LADING_COUNTRY_CODE.name()))
                .leftJoin(PLAN_BATCHES)
                    .on(PLAN_BATCHES.ID.eq(TRANSSHIPMENT_ACT_POSITIONS.PLAN_BATCH_ID))
                .leftJoin(BUSINESS_OPERATIONS)
                    .on(PLAN_BATCHES.BUSINESS_OPERATION_ID.eq(BUSINESS_OPERATIONS.ID))
                .leftJoin(SUPPLY_CONDITIONS)
                    .on(SUPPLY_CONDITIONS.ID.eq(PLAN_BATCHES.SUPPLY_CONDITION_ID))
                .leftJoin(externalEncodingDictionariesForShipmentCondition)
                    .on(externalEncodingDictionariesForShipmentCondition.DICTIONARY_CODE
                            .eq(SHIPMENT_CONDITIONS.CODE)
                            .and(externalEncodingDictionariesForShipmentCondition.DOCUMENT_TYPE
                                    .eq(SHIPMENT_CONDITION.name()))
                            .and(externalEncodingDictionariesForShipmentCondition.BELONGING.eq(MINENERGO.name())))
                .leftJoin(COUNTRIES)
                    .on(COUNTRIES.ID.eq(PLAN_BATCHES.DESTINATION_COUNTRY_ID)
                            .or((COUNTRIES.CODE.eq(unitedArabEmirates.VALUE))
                                    .and(TRANSSHIPMENT_ACT_TYPES.OUTSIDE)))
                .leftJoin(COUNTERPARTIES)
                    .on(PLAN_BATCHES.CUSTOMER_ID.eq(COUNTERPARTIES.ID))
                .leftJoin(externalEncodingDictionariesForRouteNode)
                    .on(externalEncodingDictionariesForRouteNode.DICTIONARY_CODE.eq(ROUTE_NODES.CODE)
                            .and(externalEncodingDictionariesForRouteNode.DOCUMENT_TYPE.eq(ROUTE_NODE.name()))
                            .and(externalEncodingDictionariesForRouteNode.BELONGING.eq(MINENERGO.name())))
                .where(buildCondition(searchCriteria)
                        .and(buildRestrictionsCondition(searchCriteria)));

        val contractInfoQuery = jooq.create()
                .select(actsInfo.field(SUPPLY_CONDITION_NAME),
                        sum(actsInfo.field(NET_MASS_IN_TONS)).as(NET_MASS_IN_TONS))
                .from(actsInfo)
                .where(not(IS_OUTSIDE))
                .groupBy(actsInfo.field(SUPPLY_CONDITION_NAME))
                .orderBy(actsInfo.field(SUPPLY_CONDITION_NAME));

        val transportTypeInfoQuery = jooq.create()
                .select(actsInfo.field(SHIPMENT_CONDITION_DESCRIPTION),
                        actsInfo.field(SHIPMENT_CONDITION_EXTERNAL_CODE),
                        sum(when(not(IS_OUTSIDE), actsInfo.field(NET_MASS_IN_TONS))).as(MASS_BEFORE),
                        sum(when(ACTION_TYPE.eq(DISPATCH.name()), actsInfo.field(NET_MASS_IN_TONS))).as(MASS_AFTER))
                .from(actsInfo)
                .groupBy(actsInfo.field(SHIPMENT_CONDITION_DESCRIPTION),
                        actsInfo.field(SHIPMENT_CONDITION_EXTERNAL_CODE))
                .orderBy(actsInfo.field(SHIPMENT_CONDITION_EXTERNAL_CODE));

        val countryCustomerComplianceQuery = jooq.create()
                .select(actsInfo.field(COUNTRY_NAME),
                        actsInfo.field(COUNTRY_CODE),
                        actsInfo.field(COUNTERPARTY_NAME),
                        sum(actsInfo.field(NET_MASS_IN_TONS)).as(NET_MASS_IN_TONS))
                .from(actsInfo)
                .where(not(IS_OUTSIDE))
                .groupBy(actsInfo.field(COUNTRY_NAME),
                        actsInfo.field(COUNTRY_CODE),
                        actsInfo.field(COUNTERPARTY_NAME))
                .orderBy(actsInfo.field(COUNTRY_CODE),
                        actsInfo.field(COUNTERPARTY_NAME));

        val portCountryComplianceQuery = jooq.create()
                .select(actsInfo.field(COUNTRY_NAME),
                        actsInfo.field(COUNTRY_CODE),
                        actsInfo.field(ROUTE_NODE_DESCRIPTION),
                        actsInfo.field(ROUTE_NODE_EXTERNAL_CODE),
                        sum(actsInfo.field(NET_MASS_IN_TONS)).as(NET_MASS_IN_TONS))
                .from(actsInfo)
                .where(ACTION_TYPE.eq(DISPATCH.name())
                        .and(CODE.eq(SEA)))
                .groupBy(actsInfo.field(ROUTE_NODE_EXTERNAL_CODE),
                        actsInfo.field(ROUTE_NODE_DESCRIPTION),
                        actsInfo.field(COUNTRY_CODE),
                        actsInfo.field(COUNTRY_NAME))
                .orderBy(actsInfo.field(ROUTE_NODE_DESCRIPTION));

        return convert(contractInfoQuery, transportTypeInfoQuery, countryCustomerComplianceQuery,
                portCountryComplianceQuery, searchCriteria.getPeriod());
    }

    private Condition buildCondition(@NonNull ContractEnforcementSearchCriteria searchCriteria) {
        YearMonth period = searchCriteria.getPeriod();

        Condition salesDocumentCondition = BUSINESS_OPERATIONS.PLAN_BATCH_TYPE.in(
                COMMISSION_OIL_WITH_TRANSPORTATION.name(), COMMISSION_OIL_WITHOUT_TRANSPORTATION.name())
                .andNot(PLAN_BATCHES.DELETED)
                .and(notExists(buildActInPreviousActNumber(TRANSSHIPMENT_ACTS.ID))
                        .and(TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE.notEqual(COMMISSION_ACCEPTANCE.name()))
                        .andNot(TRANSSHIPMENT_ACT_TYPES.OUTSIDE));

        Condition outsideBillOfLadingCondition = TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE.eq(DISPATCH.name())
                .and(SHIPMENT_CONDITIONS.CODE.eq(SEA))
                .and(TRANSSHIPMENT_ACT_TYPES.OUTSIDE);

        return TRANSSHIPMENT_ACTS.DATE.between(period.atDay(1), period.atEndOfMonth())
                .and(TRANSSHIPMENT_ACTS.CARGO_TYPE.eq(OIL.name()))
                .and(salesDocumentCondition.or(outsideBillOfLadingCondition));
    }

    private Condition buildRestrictionsCondition(@NonNull ContractEnforcementSearchCriteria searchCriteria) {
        return permittedRouteNodeCondition(
                searchCriteria.getUsername(),
                PLAN_BATCHES.DEPARTURE_POINT_ID,
                TRANSSHIPMENT_ACTS.DESTINATION_POINT_ID)
                .and(buildUserRestrictionCondition(searchCriteria.getUsername(),
                        SHIPMENT_CONDITIONS.ID,
                        UUID.class,
                        UserRestrictionType.SHIPMENT_CONDITION))
                .and(buildUserRestrictionCondition(searchCriteria.getUsername(),
                        PLAN_BATCHES.PRODUCER_ID,
                        UUID.class,
                        UserRestrictionType.PRODUCER));
    }

    private ContractEnforcementPrintedForm convert(Select<? extends Record> contractInfoQuery,
                                                   Select<? extends Record> transportTypeInfoQuery,
                                                   Select<? extends Record> countryCustomerComplianceQuery,
                                                   Select<? extends Record> portCountryComplianceQuery,
                                                   YearMonth period) {
        return ContractEnforcementPrintedForm.builder()
                .period(period)
                .contracts(convertContractInfo(contractInfoQuery))
                .transportTypes(convertTransportTypeInfo(transportTypeInfoQuery))
                .countryCustomerCompliance(convertCountryCustomerCompliance(countryCustomerComplianceQuery))
                .portCountryCompliance(convertPortCountryCompliance(portCountryComplianceQuery))
                .build();
    }

    private List<ContractEnforcementPrintedForm.ContractInfo> convertContractInfo(Select<? extends Record> query) {
        return query.fetch(r -> {
            BigDecimal mass = r.get(NET_MASS_IN_TONS);
            return ContractEnforcementPrintedForm.ContractInfo.builder()
                    .supplyConditionName(r.get(SUPPLY_CONDITION_NAME))
                    .mass(divide(mass, DIVISOR, SCALE))
                    .build();
        });
    }

    private List<ContractEnforcementPrintedForm.TransportTypeInfo> convertTransportTypeInfo(
            Select<? extends Record> query) {
        return query.fetch(r -> {
            BigDecimal massAfter = r.get(MASS_AFTER);
            BigDecimal massBefore = r.get(MASS_BEFORE);
            return ContractEnforcementPrintedForm.TransportTypeInfo.builder()
                    .transportType(r.get(SHIPMENT_CONDITION_DESCRIPTION))
                    .externalCode(r.get(SHIPMENT_CONDITION_EXTERNAL_CODE))
                    .massAfter(divide(massAfter, DIVISOR, SCALE))
                    .massBefore(divide(massBefore, DIVISOR, SCALE))
                    .build();
        });
    }

    private List<ContractEnforcementPrintedForm.CountryCustomerCompliance> convertCountryCustomerCompliance(
            Select<? extends Record> query) {
        return query.fetch(r -> {
            BigDecimal mass = r.get(NET_MASS_IN_TONS);
            return ContractEnforcementPrintedForm.CountryCustomerCompliance.builder()
                    .countryName(r.get(COUNTRY_NAME))
                    .countryCode(r.get(COUNTRY_CODE))
                    .customerName(r.get(COUNTERPARTY_NAME))
                    .mass(divide(mass, DIVISOR, SCALE))
                    .build();
        });
    }

    private List<ContractEnforcementPrintedForm.PortCountryCompliance> convertPortCountryCompliance(
            Select<? extends Record> query) {
        return query.fetch(r -> {
            BigDecimal mass = r.get(NET_MASS_IN_TONS);
            return ContractEnforcementPrintedForm.PortCountryCompliance.builder()
                    .portName(r.get(ROUTE_NODE_DESCRIPTION))
                    .portCode(r.get(ROUTE_NODE_EXTERNAL_CODE))
                    .countryName(r.get(COUNTRY_NAME))
                    .countryCode(r.get(COUNTRY_CODE))
                    .mass(divide(mass, DIVISOR, SCALE))
                    .build();
        });
    }
}
