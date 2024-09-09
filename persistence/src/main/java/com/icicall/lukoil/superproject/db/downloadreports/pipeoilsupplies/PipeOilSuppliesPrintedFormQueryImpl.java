package com.icicall.lukoil.superproject.db.downloadreports.pipeoilsupplies;

import com.icicall.lukoil.superproject.application.downloadreports.pipeoilsupplies.PipeOilSuppliesPrintedFormQuery;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.downloadreports.pipeoilsupplies.PipeOilSuppliesPrintedForm;
import com.icicall.lukoil.superproject.common.web.downloadreports.pipeoilsupplies.PipeOilSuppliesSearchCriteria;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.converters.PlanBatchTypeConverter;
import com.icicall.lukoil.superproject.db.utils.QueryUtils;
import com.icicall.lukoil.superproject.domain.main.userrestrictions.UserRestrictionType;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.NonNull;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Condition;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.BUSINESS_OPERATIONS;
import static com.icicall.lukoil.superproject.db.Tables.CONTRACTS;
import static com.icicall.lukoil.superproject.db.Tables.COUNTERPARTIES;
import static com.icicall.lukoil.superproject.db.Tables.ENLARGED_DIRECTIONS;
import static com.icicall.lukoil.superproject.db.Tables.PLAN_BATCHES;
import static com.icicall.lukoil.superproject.db.Tables.ROUTES;
import static com.icicall.lukoil.superproject.db.Tables.ROUTE_NODES;
import static com.icicall.lukoil.superproject.db.Tables.SALES_PLACES;
import static com.icicall.lukoil.superproject.db.Tables.SHIPPING_DOCUMENTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSPORTATION_ORDERS;
import static com.icicall.lukoil.superproject.db.planbatches.PipeTransportationValuesView.HEAD_VALUE;
import static com.icicall.lukoil.superproject.db.planbatches.PipeTransportationValuesView.TAIL_VALUE;
import static com.icicall.lukoil.superproject.db.planbatches.PipeTransportationValuesView.buildPipeTransportationValues;
import static com.icicall.lukoil.superproject.db.subsoiltracts.SubsoilTractsView.buildLicenseAreaNames;
import static com.icicall.lukoil.superproject.db.transportationorders.LastUnloadedTransportationOrdersView.MAX_CHANGE_NUMBER;
import static com.icicall.lukoil.superproject.db.transportationorders.LastUnloadedTransportationOrdersView.getLastUnloadedOrder;
import static com.icicall.lukoil.superproject.db.views.CargoTypeRestrictionsViews.buildUniqueUserCargoTypeRestrictions;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CARGO_TYPE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.NAME;
import static com.icicall.lukoil.superproject.db.views.UserRestrictionConditionBuilder.buildUserRestrictionCondition;

@Repository
@Transactional(readOnly = true)
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PipeOilSuppliesPrintedFormQueryImpl implements PipeOilSuppliesPrintedFormQuery {

    Jooq jooq;

    @Override
    public PipeOilSuppliesPrintedForm perform(@NonNull PipeOilSuppliesSearchCriteria searchCriteria) {
        val planBatchItems = getPlanBatchItems(searchCriteria);

        return new PipeOilSuppliesPrintedForm(
                searchCriteria.getMonthSince(), searchCriteria.getMonthTill(), planBatchItems);
    }


    private List<PipeOilSuppliesPrintedForm.PlanBatchItem> getPlanBatchItems(
            @NonNull PipeOilSuppliesSearchCriteria searchCriteria) {
        val producers = COUNTERPARTIES.as("producers");
        val customers = COUNTERPARTIES.as("customers");
        val purchaseContracts = CONTRACTS.as("purchase_contracts");
        val salesContracts = CONTRACTS.as("sales_contracts");
        val departurePoint = ROUTE_NODES.as("departure_point");

        val availableCargoTypes = buildUniqueUserCargoTypeRestrictions(searchCriteria.getUsername());
        val lastUnloadedOrdersTable = getLastUnloadedOrder(PLAN_BATCHES.ID);
        val licenseAreaNames = buildLicenseAreaNames(PLAN_BATCHES.ID);
        val pipeTransportationValues = buildPipeTransportationValues(SHIPPING_DOCUMENTS.ID);

        var query = jooq.create()
                .select(PLAN_BATCHES.SHIPPING_PERIOD,
                        SALES_PLACES.NAME,
                        producers.NAME,
                        PLAN_BATCHES.QUANTITY_NET,
                        purchaseContracts.FULL_NUMBER,
                        salesContracts.FULL_NUMBER,
                        SHIPPING_DOCUMENTS.PAYMENT_ASSIGNMENT_NUMBER,
                        SHIPPING_DOCUMENTS.ROUTE_TELEGRAM_NUMBER,
                        departurePoint.NAME,
                        BUSINESS_OPERATIONS.PLAN_BATCH_TYPE,
                        customers.NAME,
                        ENLARGED_DIRECTIONS.NAME,
                        ROUTES.NAME,
                        licenseAreaNames.field(NAME),
                        lastUnloadedOrdersTable.field(TRANSPORTATION_ORDERS.NUMBER),
                        lastUnloadedOrdersTable.field(MAX_CHANGE_NUMBER),
                        pipeTransportationValues.field(HEAD_VALUE),
                        pipeTransportationValues.field(TAIL_VALUE))
                .from(PLAN_BATCHES)
                .join(BUSINESS_OPERATIONS)
                    .on(PLAN_BATCHES.BUSINESS_OPERATION_ID.eq(BUSINESS_OPERATIONS.ID))
                .join(availableCargoTypes)
                    .on(PLAN_BATCHES.CARGO_TYPE.eq(availableCargoTypes.field(CARGO_TYPE)))
                .leftJoin(producers)
                    .on(PLAN_BATCHES.PRODUCER_ID.eq(producers.ID))
                .leftJoin(customers)
                    .on(PLAN_BATCHES.CUSTOMER_ID.eq(customers.ID))
                .leftJoin(purchaseContracts)
                    .on(PLAN_BATCHES.PURCHASE_CONTRACT_ID.eq(purchaseContracts.ID))
                .leftJoin(salesContracts)
                    .on(PLAN_BATCHES.SALES_CONTRACT_ID.eq(salesContracts.ID))
                .leftJoin(departurePoint)
                    .on(PLAN_BATCHES.DEPARTURE_POINT_ID.eq(departurePoint.ID))
                .leftJoin(SALES_PLACES)
                    .on(PLAN_BATCHES.SALES_PLACE_ID.eq(SALES_PLACES.ID))
                .leftJoin(ENLARGED_DIRECTIONS)
                    .on(SALES_PLACES.ENLARGED_DIRECTION_ID.eq(ENLARGED_DIRECTIONS.ID))
                .leftJoin(SHIPPING_DOCUMENTS)
                    .on(SHIPPING_DOCUMENTS.ID.eq(PLAN_BATCHES.SHIPPING_DOCUMENT_ID))
                .leftJoin(ROUTES)
                    .on(SHIPPING_DOCUMENTS.ROUTE_ID.eq(ROUTES.ID))
                .outerApply(licenseAreaNames)
                .outerApply(lastUnloadedOrdersTable)
                .outerApply(pipeTransportationValues)
                .where(buildCondition(searchCriteria))
                .orderBy(PLAN_BATCHES.SHIPPING_PERIOD, lastUnloadedOrdersTable.field(TRANSPORTATION_ORDERS.NUMBER));

        val planBatchTypeConverter = new PlanBatchTypeConverter();

        return query.fetch(r -> PipeOilSuppliesPrintedForm.PlanBatchItem.builder()
                .shippingPeriod(YearMonth.from(r.get(PLAN_BATCHES.SHIPPING_PERIOD)))
                .salesPlaceName(r.get(SALES_PLACES.NAME))
                .producerName(r.get(producers.NAME))
                .volumeTon(r.get(PLAN_BATCHES.QUANTITY_NET))
                .salesContractFullNumber(r.get(salesContracts.FULL_NUMBER))
                .purchaseContractFullNumber(r.get(purchaseContracts.FULL_NUMBER))
                .paymentAssignmentNumber(r.get(SHIPPING_DOCUMENTS.PAYMENT_ASSIGNMENT_NUMBER))
                .routeTelegramNumber(r.get(SHIPPING_DOCUMENTS.ROUTE_TELEGRAM_NUMBER))
                .quantityIn(r.get(pipeTransportationValues.field(HEAD_VALUE)))
                .quantityOut(r.get(pipeTransportationValues.field(TAIL_VALUE)))
                .departurePointName(r.get(departurePoint.NAME))
                .planBatchType(r.get(BUSINESS_OPERATIONS.PLAN_BATCH_TYPE, planBatchTypeConverter))
                .customerName(r.get(customers.NAME))
                .enlargedDirectionName(r.get(ENLARGED_DIRECTIONS.NAME))
                .route(r.get(ROUTES.NAME))
                .licenseAreaNames(r.get(licenseAreaNames.field(NAME)))
                .transportationOrderNumber(r.get(lastUnloadedOrdersTable.field(TRANSPORTATION_ORDERS.NUMBER)))
                .transportationOrderChangeNumber(r.get(lastUnloadedOrdersTable.field(MAX_CHANGE_NUMBER)))
                .build());
    }

    private Condition buildCondition(PipeOilSuppliesSearchCriteria searchCriteria) {
        Condition condition = PLAN_BATCHES.CARGO_TYPE.eq(CargoType.OIL.name())
                .and(PLAN_BATCHES.DELETED.isFalse())
                .and(BUSINESS_OPERATIONS.TRANSPORTABLE.isTrue())
                .and(PLAN_BATCHES.SHIPPING_PERIOD.between(searchCriteria.getMonthSince().atDay(1),
                                searchCriteria.getMonthTill().atDay(1)));

        if (searchCriteria.getProducerId() != null) {
            condition = condition.and(PLAN_BATCHES.PRODUCER_ID.eq(searchCriteria.getProducerId()));
        }

        if (searchCriteria.getMarket() != null) {
            condition = condition.and(PLAN_BATCHES.MARKET.eq(searchCriteria.getMarket().name()));
        }

        if (searchCriteria.getSalesPlaceId() != null) {
            condition = condition.and(PLAN_BATCHES.SALES_PLACE_ID.eq(searchCriteria.getSalesPlaceId()));
        }

        if (StringUtils.hasText(searchCriteria.getEnlargedDirectionNameTemplate())) {
            val template = QueryUtils.getPatternToLikeCondition(searchCriteria.getEnlargedDirectionNameTemplate());

            condition = condition.and(ENLARGED_DIRECTIONS.NAME.likeIgnoreCase(template));
        }

        if (StringUtils.hasText(searchCriteria.getUsername())) {
            val producerRestriction = buildUserRestrictionCondition(searchCriteria.getUsername(),
                    PLAN_BATCHES.PRODUCER_ID,
                    UUID.class,
                    UserRestrictionType.PRODUCER);

            condition = condition.and(producerRestriction);
        }

        return condition;
    }
}
