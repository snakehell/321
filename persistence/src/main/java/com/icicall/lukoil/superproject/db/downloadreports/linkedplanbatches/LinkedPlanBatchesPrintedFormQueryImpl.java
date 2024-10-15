package com.icicall.lukoil.superproject.db.downloadreports.linkedplanbatches;

import com.icicall.lukoil.superproject.application.downloadreports.linkedplanbatches.LinkedPlanBatchesPrintedFormQuery;
import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.downloadreports.linkedplanbatches.LinkedPlanBatchesPrintedForm;
import com.icicall.lukoil.superproject.common.web.downloadreports.linkedplanbatches.LinkedPlanBatchesSearchCriteria;
import com.icicall.lukoil.superproject.common.web.enums.Market;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.tables.BusinessOperations;
import com.icicall.lukoil.superproject.db.tables.PlanBatches;
import com.icicall.lukoil.superproject.db.tankers.TankerNamesView;
import com.icicall.lukoil.superproject.domain.main.enums.PlanBatchType;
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
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.KG;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.TON;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.TON_GROSS;
import static com.icicall.lukoil.superproject.common.utils.DateUtils.convertToDate;
import static com.icicall.lukoil.superproject.common.utils.UomUtils.getConversionRate;
import static com.icicall.lukoil.superproject.db.Tables.BUSINESS_OPERATIONS;
import static com.icicall.lukoil.superproject.db.Tables.COUNTERPARTIES;
import static com.icicall.lukoil.superproject.db.Tables.CURRENCIES;
import static com.icicall.lukoil.superproject.db.Tables.CUSTOM_CARGO_DECLARATIONS;
import static com.icicall.lukoil.superproject.db.Tables.LINKED_PLAN_BATCHES_REPORT_SETTINGS;
import static com.icicall.lukoil.superproject.db.Tables.MATERIAL_TECHNICAL_RESOURCES;
import static com.icicall.lukoil.superproject.db.Tables.ORDER_SERVICES;
import static com.icicall.lukoil.superproject.db.Tables.PLAN_BATCHES;
import static com.icicall.lukoil.superproject.db.Tables.RELATED_PLAN_BATCHES;
import static com.icicall.lukoil.superproject.db.Tables.ROUTES;
import static com.icicall.lukoil.superproject.db.Tables.SALES_PLACES;
import static com.icicall.lukoil.superproject.db.Tables.SERVICE_PAYMENTS;
import static com.icicall.lukoil.superproject.db.Tables.SHIPPING_DOCUMENTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_AMOUNTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_TYPES;
import static com.icicall.lukoil.superproject.db.Tables.UOMS;
import static com.icicall.lukoil.superproject.db.transshipmentacts.LinkedNextTransshipmentActPositionsView.buildActInPreviousActNumber;
import static com.icicall.lukoil.superproject.db.views.CargoTypeRestrictionsViews.buildUniqueUserCargoTypeRestrictions;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CARGO_TYPE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.DOCUMENT_DATE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.DOCUMENT_NUMBER;
import static com.icicall.lukoil.superproject.db.views.JooqFields.MASS_GOST;
import static com.icicall.lukoil.superproject.db.views.JooqFields.MASS_GROSS;
import static com.icicall.lukoil.superproject.db.views.JooqFields.TANKER_NAME_ENGLISH;
import static com.icicall.lukoil.superproject.db.views.UserRestrictionConditionBuilder.buildUserRestrictionCondition;
import static com.icicall.lukoil.superproject.domain.main.settings.reportsettings.LinkedPlanBatchesReportSettings.Type.DISPATCHING;
import static com.icicall.lukoil.superproject.domain.main.settings.reportsettings.LinkedPlanBatchesReportSettings.Type.EURO_TRANSPORTATION;
import static com.icicall.lukoil.superproject.domain.main.settings.reportsettings.LinkedPlanBatchesReportSettings.Type.TRANSPORTATION;
import static org.jooq.impl.DSL.arrayAggDistinct;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.notExists;
import static org.jooq.impl.DSL.select;
import static org.jooq.impl.DSL.sum;
import static org.jooq.impl.DSL.when;

@Repository
@Transactional(readOnly = true)
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class LinkedPlanBatchesPrintedFormQueryImpl implements LinkedPlanBatchesPrintedFormQuery {

    private static final Field<String> VEHICLE_NUMBER = field("vehicle_number", String.class);
    private static final Field<BigDecimal> VOLUME_VALUE = field("volume_value", BigDecimal.class);
    private static final Field<BigDecimal> TRANSPORTATION_COST = field("transportation_cost", BigDecimal.class);
    private static final Field<BigDecimal> DISPATCHING_COST = field("dispatching_cost", BigDecimal.class);
    private static final Field<BigDecimal> EURO_TRANSPORTATION_COST = field("euro_transp_cost", BigDecimal.class);
    private static final Field<String> UNKNOWN_SERVICES = field("unknown_services", String.class);

    Jooq jooq;

    @Override
    public LinkedPlanBatchesPrintedForm perform(@NonNull LinkedPlanBatchesSearchCriteria searchCriteria) {
        val planBatches = getPlanBatchesData(searchCriteria);

        return new LinkedPlanBatchesPrintedForm(
                searchCriteria.getSincePeriod(), searchCriteria.getTillPeriod(), planBatches);
    }

    private List<LinkedPlanBatchesPrintedForm.PlanBatchData> getPlanBatchesData(
            @NonNull LinkedPlanBatchesSearchCriteria searchCriteria) {
        val agentBusinessOperations = BUSINESS_OPERATIONS.as("agent_business_operations");
        val commissionBusinessOperations = BUSINESS_OPERATIONS.as("commission_business_operations");
        val agentPlanBatches = PLAN_BATCHES.as("agent_plan_batches");
        val commissionPlanBatches = PLAN_BATCHES.as("commission_plan_batches");
        val agentSalesPlaces = SALES_PLACES.as("agent_sales_places");
        val commissionSalesPlaces = SALES_PLACES.as("commission_sales_places");

        val availableCargoTypes = buildUniqueUserCargoTypeRestrictions(searchCriteria.getUsername());
        val commissionActData = getTransshipmentActData(commissionPlanBatches.ID);
        val agentActData = getTransshipmentActData(agentPlanBatches.ID);
        val costsData = getCostsData(SHIPPING_DOCUMENTS.ID);

        val query = jooq.create()
                .select(agentPlanBatches.ID,
                        commissionPlanBatches.ID,
                        agentSalesPlaces.NAME,
                        commissionSalesPlaces.NAME,
                        COUNTERPARTIES.NAME,
                        agentActData.field(VEHICLE_NUMBER),
                        agentActData.field(DOCUMENT_DATE),
                        agentActData.field(MASS_GROSS),
                        agentActData.field(VOLUME_VALUE),
                        agentActData.field(MASS_GOST),
                        SHIPPING_DOCUMENTS.ROUTE_TELEGRAM_NUMBER,
                        SHIPPING_DOCUMENTS.PAYMENT_ASSIGNMENT_NUMBER,
                        ROUTES.NAME,
                        costsData.field(TRANSPORTATION_COST),
                        costsData.field(DISPATCHING_COST),
                        commissionActData.field(DOCUMENT_DATE),
                        commissionActData.field(DOCUMENT_NUMBER),
                        commissionActData.field(MASS_GROSS),
                        commissionActData.field(VOLUME_VALUE),
                        commissionActData.field(MASS_GOST),
                        CUSTOM_CARGO_DECLARATIONS.EXTERNAL_NUMBER,
                        CUSTOM_CARGO_DECLARATIONS.REGISTRATION_DATE,
                        costsData.field(EURO_TRANSPORTATION_COST),
                        costsData.field(UNKNOWN_SERVICES))
                .from(agentPlanBatches)
                .join(availableCargoTypes)
                    .on(agentPlanBatches.CARGO_TYPE.eq(availableCargoTypes.field(CARGO_TYPE)))
                .join(agentBusinessOperations)
                    .on(agentPlanBatches.BUSINESS_OPERATION_ID.eq(agentBusinessOperations.ID))
                .join(RELATED_PLAN_BATCHES)
                    .on(RELATED_PLAN_BATCHES.PLAN_BATCH_PARENT_ID.eq(agentPlanBatches.ID))
                .join(commissionPlanBatches)
                    .on(RELATED_PLAN_BATCHES.PLAN_BATCH_CHILD_ID.eq(commissionPlanBatches.ID))
                .join(commissionBusinessOperations)
                    .on(commissionPlanBatches.BUSINESS_OPERATION_ID.eq(commissionBusinessOperations.ID))
                .join(COUNTERPARTIES)
                    .on(COUNTERPARTIES.ID.eq(agentPlanBatches.PRODUCER_ID))
                .leftJoin(agentSalesPlaces)
                    .on(agentSalesPlaces.ID.eq(agentPlanBatches.SALES_PLACE_ID))
                .leftJoin(commissionSalesPlaces)
                    .on(commissionSalesPlaces.ID.eq(commissionPlanBatches.SALES_PLACE_ID))
                .leftJoin(SHIPPING_DOCUMENTS)
                    .on(SHIPPING_DOCUMENTS.ID.eq(agentPlanBatches.SHIPPING_DOCUMENT_ID))
                .leftJoin(ROUTES)
                    .on(SHIPPING_DOCUMENTS.ROUTE_ID.eq(ROUTES.ID))
                .leftJoin(CUSTOM_CARGO_DECLARATIONS)
                    .on(CUSTOM_CARGO_DECLARATIONS.ID.eq(commissionPlanBatches.TEMPORARY_CUSTOM_DECLARATION_ID))
                .outerApply(commissionActData)
                .outerApply(agentActData)
                .outerApply(costsData)
                .where(buildCondition(searchCriteria,
                        agentPlanBatches,
                        commissionPlanBatches,
                        agentBusinessOperations,
                        commissionBusinessOperations));

        return query.fetch(r -> {
            val unknownServicesData = r.get(costsData.field(UNKNOWN_SERVICES), String[].class);
            List<String> unknownServices = unknownServicesData != null
                    ? List.of(unknownServicesData)
                    : Collections.emptyList();

            return LinkedPlanBatchesPrintedForm.PlanBatchData.builder()
                    .agentNumber(r.get(agentPlanBatches.ID))
                    .commissionNumber(r.get(commissionPlanBatches.ID))
                    .agentSalesPlaceName(r.get(agentSalesPlaces.NAME))
                    .commissionSalesPlaceName(r.get(commissionSalesPlaces.NAME))
                    .producerName(r.get(COUNTERPARTIES.NAME))
                    .agentActTanker(r.get(agentActData.field(VEHICLE_NUMBER)))
                    .agentActDate(convertToDate(r.get(agentActData.field(DOCUMENT_DATE))))
                    .agentActGrossVolume(r.get(agentActData.field(MASS_GROSS)))
                    .agentActNetVolume(r.get(agentActData.field(VOLUME_VALUE)))
                    .agentActNetGostVolume(r.get(agentActData.field(MASS_GOST)))
                    .routeTelegramNumber(r.get(SHIPPING_DOCUMENTS.ROUTE_TELEGRAM_NUMBER))
                    .paymentAssignmentNumber(r.get(SHIPPING_DOCUMENTS.PAYMENT_ASSIGNMENT_NUMBER))
                    .route(r.get(ROUTES.NAME))
                    .transportationCost(r.get(costsData.field(TRANSPORTATION_COST)))
                    .dispatchingCost(r.get(costsData.field(DISPATCHING_COST)))
                    .commissionActNumber(r.get(commissionActData.field(DOCUMENT_NUMBER)))
                    .commissionActDate(convertToDate(r.get(commissionActData.field(DOCUMENT_DATE))))
                    .commissionActGrossVolume(r.get(commissionActData.field(MASS_GROSS)))
                    .commissionActNetVolume(r.get(commissionActData.field(VOLUME_VALUE)))
                    .commissionActNetGostVolume(r.get(commissionActData.field(MASS_GOST)))
                    .temporaryCcdNumber(r.get(CUSTOM_CARGO_DECLARATIONS.EXTERNAL_NUMBER))
                    .temporaryCcdDate(r.get(CUSTOM_CARGO_DECLARATIONS.REGISTRATION_DATE))
                    .euroCost(r.get(costsData.field(EURO_TRANSPORTATION_COST)))
                    .unknownServices(unknownServices)
                    .build();
        });
    }

    private Select<? extends Record> getTransshipmentActData(Field<Integer> planBatchId) {
        val gross = TRANSSHIPMENT_ACT_AMOUNTS.as("gross");
        val gost = TRANSSHIPMENT_ACT_AMOUNTS.as("gost");

        val tankerName = TankerNamesView.getTankerNameByDate(TRANSSHIPMENT_ACTS.TANKER_ID, TRANSSHIPMENT_ACTS.DATE);
        val linkedNextTransshipmentActPositions = buildActInPreviousActNumber(TRANSSHIPMENT_ACTS.ID);
        val convertedPositionAmount =
                when(UOMS.CODE.eq(KG), TRANSSHIPMENT_ACT_POSITIONS.VALUE.multiply(getConversionRate(KG, TON)))
                        .otherwise(TRANSSHIPMENT_ACT_POSITIONS.VALUE);

        return select(TRANSSHIPMENT_ACTS.NUMBER.as(DOCUMENT_NUMBER),
                      TRANSSHIPMENT_ACTS.DATE.as(DOCUMENT_DATE),
                      sum(gross.VALUE).as(MASS_GROSS),
                      sum(gost.VALUE).as(MASS_GOST),
                      tankerName.field(TANKER_NAME_ENGLISH).as(VEHICLE_NUMBER),
                      sum(convertedPositionAmount).as(VOLUME_VALUE))
                .from(TRANSSHIPMENT_ACT_POSITIONS)
                .join(TRANSSHIPMENT_ACTS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(TRANSSHIPMENT_ACTS.ID))
                .join(TRANSSHIPMENT_ACT_TYPES)
                    .on(TRANSSHIPMENT_ACT_TYPES.ID.eq(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_ACT_TYPE_ID))
                .join(UOMS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.UOM_ID.eq(UOMS.ID))
                .leftJoin(gross)
                .on(gross.TRANSSHIPMENT_ACT_ID.eq(TRANSSHIPMENT_ACTS.ID)
                        .and(gross.UOM_ID.eq(select(UOMS.ID)
                                .from(UOMS)
                                .where(UOMS.CODE.eq(TON_GROSS)))))
                .leftJoin(gost)
                .on(gost.TRANSSHIPMENT_ACT_ID.eq(TRANSSHIPMENT_ACTS.ID)
                        .and(gost.UOM_ID.eq(select(UOMS.ID)
                                .from(UOMS)
                                .where(UOMS.CODE.eq(TON)))))
                .outerApply(tankerName)
                .where(TRANSSHIPMENT_ACT_POSITIONS.PLAN_BATCH_ID.eq(planBatchId)
                        .and(TRANSSHIPMENT_ACT_TYPES.OUTSIDE.isFalse())
                        .and(TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE.notEqual(ActionType.COMMISSION_ACCEPTANCE.name()))
                        .and(TRANSSHIPMENT_ACT_POSITIONS.DELETED.isFalse())
                        .and(notExists(linkedNextTransshipmentActPositions)))
                .groupBy(DOCUMENT_NUMBER,
                         DOCUMENT_DATE,
                         tankerName.field(TANKER_NAME_ENGLISH));
    }

    private Select<? extends Record> getCostsData(Field<UUID> shippingDocumentId) {
        return select((sum(when(LINKED_PLAN_BATCHES_REPORT_SETTINGS.TYPE.eq(TRANSPORTATION.name()),
                        SERVICE_PAYMENTS.TOTAL_SUM))).as(TRANSPORTATION_COST),
                (sum(when(LINKED_PLAN_BATCHES_REPORT_SETTINGS.TYPE.eq(DISPATCHING.name()),
                        SERVICE_PAYMENTS.TOTAL_SUM))).as(DISPATCHING_COST),
                (sum(when(LINKED_PLAN_BATCHES_REPORT_SETTINGS.TYPE.eq(EURO_TRANSPORTATION.name()),
                        SERVICE_PAYMENTS.TOTAL_SUM))).as(EURO_TRANSPORTATION_COST),
                (arrayAggDistinct(MATERIAL_TECHNICAL_RESOURCES.CODE).filterWhere(
                                LINKED_PLAN_BATCHES_REPORT_SETTINGS.SERVICE_CODE.isNull())).as(UNKNOWN_SERVICES))
                .from(ORDER_SERVICES)
                .join(SERVICE_PAYMENTS)
                    .on(ORDER_SERVICES.ID.eq(SERVICE_PAYMENTS.ORDER_SERVICE_ID))
                .join(MATERIAL_TECHNICAL_RESOURCES)
                    .on(MATERIAL_TECHNICAL_RESOURCES.ID.eq(SERVICE_PAYMENTS.SERVICE_ID))
                .join(CURRENCIES)
                    .on(SERVICE_PAYMENTS.CURRENCY_ID.eq(CURRENCIES.ID))
                .leftJoin(LINKED_PLAN_BATCHES_REPORT_SETTINGS)
                    .on(LINKED_PLAN_BATCHES_REPORT_SETTINGS.SERVICE_CODE
                            .eq(MATERIAL_TECHNICAL_RESOURCES.CODE)
                                .and(LINKED_PLAN_BATCHES_REPORT_SETTINGS.CURRENCY_CODE.eq(CURRENCIES.CODE)))
                .where(ORDER_SERVICES.SHIPPING_DOCUMENT_ID.eq(shippingDocumentId)
                        .andNot(SERVICE_PAYMENTS.DELETED));
    }

    private Condition buildCondition(LinkedPlanBatchesSearchCriteria searchCriteria,
                                     PlanBatches agentPlanBatches,
                                     PlanBatches commissionPlanBatches,
                                     BusinessOperations agentBusinessOperations,
                                     BusinessOperations commissionBusinessOperations) {
        Condition condition = agentPlanBatches.MARKET.eq(Market.EXPORT.name())
                .and(agentPlanBatches.CARGO_TYPE.eq(CargoType.OIL.name()))
                .and(commissionPlanBatches.CARGO_TYPE.eq(CargoType.OIL.name()))
                .and(agentPlanBatches.DELETED.isFalse())
                .and(commissionPlanBatches.DELETED.isFalse())
                .and(commissionPlanBatches.MARKET.eq(Market.EXPORT.name()))
                .and(agentBusinessOperations.PLAN_BATCH_TYPE.eq(PlanBatchType.AGENT_OIL.name()))
                .and(commissionBusinessOperations.PLAN_BATCH_TYPE
                        .eq(PlanBatchType.COMMISSION_OIL_WITHOUT_TRANSPORTATION.name()))
                .and(agentPlanBatches.SHIPPING_PERIOD.between(
                        searchCriteria.getSincePeriod().atDay(1), searchCriteria.getTillPeriod().atDay(1)));

        if (StringUtils.hasText(searchCriteria.getUsername())) {
            val producerRestriction = buildUserRestrictionCondition(searchCriteria.getUsername(),
                    agentPlanBatches.PRODUCER_ID,
                    UUID.class,
                    UserRestrictionType.PRODUCER);

            condition = condition.and(producerRestriction);
        }

        return condition;
    }
}
