package com.icicall.lukoil.superproject.db.downloadreports.contractenforcement;

import com.icicall.lukoil.superproject.application.downloadreports.contractenforcement.ContractEnforcementPrintedFormQuery;
import com.icicall.lukoil.superproject.common.web.downloadreports.contractenforcement.ContractEnforcementPrintedForm;
import com.icicall.lukoil.superproject.common.web.downloadreports.contractenforcement.ContractEnforcementSearchCriteria;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.Routines;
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
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.KsssCodeConstants.ShipmentCondition.PIPE;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.ShipmentCondition.SEA;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.KG;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.TON;
import static com.icicall.lukoil.superproject.common.utils.Constants.THOUSAND;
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
import static com.icicall.lukoil.superproject.db.Tables.CONTRACTS;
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
import static com.icicall.lukoil.superproject.db.views.ProducerSalesPlaceRestrictionConditionBuilder.buildProducerSalesPlaceRestriction;
import static com.icicall.lukoil.superproject.db.views.RouteNodeRestrictionConditionBuilder.permittedRouteNodeCondition;
import static com.icicall.lukoil.superproject.db.views.UserRestrictionConditionBuilder.buildUserRestrictionCondition;
import static com.icicall.lukoil.superproject.domain.main.settings.reportsettings.ContractEnforcementReportSettings.Type.DAF_CODE;
import static com.icicall.lukoil.superproject.domain.main.settings.reportsettings.ContractEnforcementReportSettings.Type.MISSING_MINENERGO_PORT_DESCRIPTION;
import static com.icicall.lukoil.superproject.domain.main.settings.reportsettings.ContractEnforcementReportSettings.Type.MISSING_MINENERGO_PORT_EXTERNAL_CODE;
import static com.icicall.lukoil.superproject.domain.main.settings.reportsettings.ContractEnforcementReportSettings.Type.OUTSIDE_BILL_OF_LADING_COUNTRY_CODE;
import static org.jooq.impl.DSL.any;
import static org.jooq.impl.DSL.arrayAggDistinct;
import static org.jooq.impl.DSL.asterisk;
import static org.jooq.impl.DSL.coalesce;
import static org.jooq.impl.DSL.count;
import static org.jooq.impl.DSL.countDistinct;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.inline;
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

    private static final Field<Integer> UNIQUE_CONTRACTS_COUNT = field("unique_contracts_count", Integer.class);

    private static final Field<String[]> SAME_CONTRACT_GROUP = field("same_contract_group", String[].class);

    private static final Field<Integer> SAME_CONTRACTS_COUNT = field("same_contracts_count", Integer.class);

    private static final Field<String> CONTRACT_NUMBER = field("contract_number", String.class);

    private static final Field<Boolean> IS_DAF = field("is_daf", Boolean.class);

    private static final int SCALE = 9;

    Jooq jooq;

    @Override
    public ContractEnforcementPrintedForm perform(@NonNull ContractEnforcementSearchCriteria searchCriteria) {
        val counterpartyHistorySearchDate = searchCriteria.getPeriod().atEndOfMonth();

        val externalEncodingDictionariesForShipmentCondition =
                EXTERNAL_ENCODING_DICTIONARIES.as("external_encoding_dictionaries_for_shipment_condition");

        val externalEncodingDictionariesForRouteNode =
                EXTERNAL_ENCODING_DICTIONARIES.as("external_encoding_dictionaries_for_route_node");

        val otherPortExternalCode = CONTRACT_ENFORCEMENT_REPORT_SETTINGS.as("other_port_external_code");

        val otherPortDescription = CONTRACT_ENFORCEMENT_REPORT_SETTINGS.as("other_port_description");

        val unitedArabEmirates = CONTRACT_ENFORCEMENT_REPORT_SETTINGS.as("united_arab_emirates");

        val pipeSupplyConditionCode = CONTRACT_ENFORCEMENT_REPORT_SETTINGS.as("pipe_supply_condition_code");

        val customerNames =
                Routines.getCounterpartyData(PLAN_BATCHES.CUSTOMER_ID, inline(counterpartyHistorySearchDate))
                        .as("customer_names");

        val availableCargoTypes = buildUniqueUserCargoTypeRestrictions(searchCriteria.getUsername());
        val convertedNetAmount =
                when(UOMS.CODE.eq(KG), TRANSSHIPMENT_ACT_POSITIONS.VALUE.multiply(getConversionRate(KG, TON)))
                        .otherwise(TRANSSHIPMENT_ACT_POSITIONS.VALUE);

        val actsInfo = select(SUPPLY_CONDITIONS.NAME.as(SUPPLY_CONDITION_NAME),
                        field(SUPPLY_CONDITIONS.CODE.eq(pipeSupplyConditionCode.VALUE)).as(IS_DAF),
                        convertedNetAmount.as(NET_MASS_IN_TONS),
                        externalEncodingDictionariesForShipmentCondition.DESCRIPTION
                                .as(SHIPMENT_CONDITION_DESCRIPTION),
                        externalEncodingDictionariesForShipmentCondition.EXTERNAL_CODE
                                .as(SHIPMENT_CONDITION_EXTERNAL_CODE),
                        COUNTRIES.NAME.as(COUNTRY_NAME),
                        COUNTRIES.ISO_ALPHA_3_CODE.as(COUNTRY_CODE),
                        customerNames.ENGLISH_NAME.as(COUNTERPARTY_NAME),
                        coalesce(externalEncodingDictionariesForRouteNode.DESCRIPTION, otherPortDescription.VALUE)
                                .as(ROUTE_NODE_DESCRIPTION),
                        coalesce(externalEncodingDictionariesForRouteNode.EXTERNAL_CODE, otherPortExternalCode.VALUE)
                                .as(ROUTE_NODE_EXTERNAL_CODE),
                        TRANSSHIPMENT_ACT_TYPES.OUTSIDE.as(IS_OUTSIDE),
                        TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE.as(ACTION_TYPE),
                        SHIPMENT_CONDITIONS.CODE.as(CODE),
                        coalesce(CONTRACTS.PARENT_CONTRACT_NUMBER, CONTRACTS.FULL_NUMBER).as(CONTRACT_NUMBER))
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
                .join(pipeSupplyConditionCode)
                    .on(pipeSupplyConditionCode.TYPE.eq(DAF_CODE.name()))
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
                .leftJoin(externalEncodingDictionariesForRouteNode)
                    .on(externalEncodingDictionariesForRouteNode.DICTIONARY_CODE.eq(ROUTE_NODES.CODE)
                            .and(externalEncodingDictionariesForRouteNode.DOCUMENT_TYPE.eq(ROUTE_NODE.name()))
                            .and(externalEncodingDictionariesForRouteNode.BELONGING.eq(MINENERGO.name())))
                .leftJoin(CONTRACTS)
                    .on(PLAN_BATCHES.SALES_CONTRACT_ID.eq(CONTRACTS.ID))
                .outerApply(customerNames)
                .where(buildCondition(searchCriteria)
                        .and(buildRestrictionsCondition(searchCriteria)));

        val sameContractGroupsQuery = jooq.create()
                .select(actsInfo.field(CONTRACT_NUMBER),
                        arrayAggDistinct(actsInfo.field(SUPPLY_CONDITION_NAME))
                                .orderBy(actsInfo.field(SUPPLY_CONDITION_NAME)).as(SAME_CONTRACT_GROUP))
                .from(actsInfo)
                .where(not(IS_OUTSIDE))
                .groupBy(actsInfo.field(CONTRACT_NUMBER))
                .having(countDistinct(actsInfo.field(SUPPLY_CONDITION_NAME)).gt(1));

        val noteInfoQuery = jooq.create()
                .select(sameContractGroupsQuery.field(SAME_CONTRACT_GROUP),
                        count().as(SAME_CONTRACTS_COUNT))
                .from(sameContractGroupsQuery)
                .groupBy(sameContractGroupsQuery.field(SAME_CONTRACT_GROUP));

        val contractPartialInfoQuery = jooq.create()
                .select(actsInfo.field(SUPPLY_CONDITION_NAME),
                        countDistinct(actsInfo.field(CONTRACT_NUMBER)).as(UNIQUE_CONTRACTS_COUNT),
                        sum(actsInfo.field(NET_MASS_IN_TONS)).as(NET_MASS_IN_TONS))
                .from(actsInfo)
                .where(not(IS_OUTSIDE))
                .groupBy(actsInfo.field(SUPPLY_CONDITION_NAME))
                .orderBy(actsInfo.field(SUPPLY_CONDITION_NAME));

        val contractInfoQuery = jooq.create()
                .select(asterisk())
                .from(contractPartialInfoQuery)
                .leftJoin(noteInfoQuery)
                    .on(contractPartialInfoQuery.field(SUPPLY_CONDITION_NAME)
                            .eq(any(noteInfoQuery.field(SAME_CONTRACT_GROUP))));

        val transportTypeInfoQuery = jooq.create()
                .select(actsInfo.field(SHIPMENT_CONDITION_DESCRIPTION),
                        actsInfo.field(SHIPMENT_CONDITION_EXTERNAL_CODE),
                        sum(when(not(IS_OUTSIDE), actsInfo.field(NET_MASS_IN_TONS))).as(MASS_BEFORE),
                        sum(when(CODE.eq(SEA).and(ACTION_TYPE.eq(DISPATCH.name()))
                                        .or(CODE.eq(PIPE).and(IS_DAF)),
                                actsInfo.field(NET_MASS_IN_TONS))).as(MASS_AFTER))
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

        val respondentName =
                Routines.getCounterpartyData(searchCriteria.getRespondentId(), counterpartyHistorySearchDate)
                        .as("respondent_name");
        val respondentNameQuery = jooq.create()
                .select(respondentName.NAME.as(COUNTERPARTY_NAME))
                .from(respondentName);

        return convert(contractInfoQuery,
                transportTypeInfoQuery,
                countryCustomerComplianceQuery,
                portCountryComplianceQuery,
                respondentNameQuery,
                searchCriteria.getPeriod());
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
                .and(buildProducerSalesPlaceRestriction(searchCriteria.getUsername(),
                        PLAN_BATCHES.PRODUCER_ID,
                        PLAN_BATCHES.SALES_PLACE_ID));
    }

    private ContractEnforcementPrintedForm convert(Select<? extends Record> contractInfoQuery,
                                                   Select<? extends Record> transportTypeInfoQuery,
                                                   Select<? extends Record> countryCustomerComplianceQuery,
                                                   Select<? extends Record> portCountryComplianceQuery,
                                                   Select<? extends Record> respondentNameQuery,
                                                   YearMonth period) {
        return ContractEnforcementPrintedForm.builder()
                .period(period)
                .respondentName(respondentNameQuery.fetchOne(COUNTERPARTY_NAME))
                .contracts(convertContractInfo(contractInfoQuery))
                .transportTypes(convertTransportTypeInfo(transportTypeInfoQuery))
                .countryCustomerCompliance(convertCountryCustomerCompliance(countryCustomerComplianceQuery))
                .portCountryCompliance(convertPortCountryCompliance(portCountryComplianceQuery))
                .build();
    }

    private List<ContractEnforcementPrintedForm.ContractInfo> convertContractInfo(Select<? extends Record> query) {
        List<? extends Record> fetchedQuery = query.fetch();

        Map<String, List<ContractEnforcementPrintedForm.ContractInfo.DescriptionGroup>> groupedIntersections =
                fetchedQuery.stream()
                        .collect(Collectors.groupingBy(
                                r -> r.get(SUPPLY_CONDITION_NAME),
                                Collectors.mapping(r -> {
                                    if (r.get(SAME_CONTRACT_GROUP) == null) {
                                        return null;
                                    }
                                    Set<String> groupedConditions = new HashSet<>(
                                            Arrays.asList(r.get(SAME_CONTRACT_GROUP))
                                    );
                                    Integer contractCount = r.get(SAME_CONTRACTS_COUNT);
                                    return new ContractEnforcementPrintedForm.ContractInfo.DescriptionGroup(
                                            contractCount, groupedConditions);
                                }, Collectors.toList())
                        ));

        return new ArrayList<>(fetchedQuery.stream()
                .collect(Collectors.toMap(
                        r -> r.get(SUPPLY_CONDITION_NAME),
                        r -> ContractEnforcementPrintedForm.ContractInfo.builder()
                                .supplyConditionName(r.get(SUPPLY_CONDITION_NAME))
                                .shipmentsCount(r.get(UNIQUE_CONTRACTS_COUNT))
                                .mass(divide(r.get(NET_MASS_IN_TONS), THOUSAND, SCALE))
                                .descriptionGroups(groupedIntersections.get(r.get(SUPPLY_CONDITION_NAME)))
                                .build(),
                        (a, b) -> a
                ))
                .values());
    }

    private List<ContractEnforcementPrintedForm.TransportTypeInfo> convertTransportTypeInfo(
            Select<? extends Record> query) {
        return query.fetch(r -> {
            BigDecimal massAfter = r.get(MASS_AFTER);
            BigDecimal massBefore = r.get(MASS_BEFORE);
            return ContractEnforcementPrintedForm.TransportTypeInfo.builder()
                    .transportType(r.get(SHIPMENT_CONDITION_DESCRIPTION))
                    .externalCode(r.get(SHIPMENT_CONDITION_EXTERNAL_CODE))
                    .massAfter(divide(massAfter, THOUSAND, SCALE))
                    .massBefore(divide(massBefore, THOUSAND, SCALE))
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
                    .mass(divide(mass, THOUSAND, SCALE))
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
                    .mass(divide(mass, THOUSAND, SCALE))
                    .build();
        });
    }
}
