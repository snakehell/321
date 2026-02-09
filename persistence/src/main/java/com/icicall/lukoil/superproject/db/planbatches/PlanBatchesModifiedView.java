package com.icicall.lukoil.superproject.db.planbatches;

import com.icicall.lukoil.superproject.db.tables.MaterialTechnicalResources;
import com.icicall.lukoil.superproject.db.tables.PlanBatches;
import com.icicall.lukoil.superproject.db.tables.RouteNodes;
import com.icicall.lukoil.superproject.db.tables.SalesPlaces;
import com.icicall.lukoil.superproject.domain.main.enums.CargoType;
import com.icicall.lukoil.superproject.domain.main.externalencodingdictionaries.ExternalEncodingDictionaryBelonging;
import com.icicall.lukoil.superproject.domain.main.externalencodingdictionaries.ExternalEncodingDictionaryDocumentType;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.val;
import org.jooq.Condition;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Select;

import javax.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Routines.findFindExternalDictionaryData;
import static com.icicall.lukoil.superproject.db.Routines.getCounterpartyData;
import static com.icicall.lukoil.superproject.db.Tables.CUSTOM_CARGO_DECLARATIONS;
import static com.icicall.lukoil.superproject.db.Tables.MATERIAL_TECHNICAL_RESOURCES;
import static com.icicall.lukoil.superproject.db.Tables.PLAN_BATCHES;
import static com.icicall.lukoil.superproject.db.Tables.ROUTE_NODES;
import static com.icicall.lukoil.superproject.db.Tables.SALES_PLACES;
import static com.icicall.lukoil.superproject.db.Tables.TANKERLOADS;
import static com.icicall.lukoil.superproject.db.Tables.TANKERLOAD_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSPORTATION_ORDERS;
import static org.jooq.impl.DSL.cast;
import static org.jooq.impl.DSL.coalesce;
import static org.jooq.impl.DSL.noCondition;
import static org.jooq.impl.DSL.not;
import static org.jooq.impl.DSL.selectOne;

/**
 * При внесении изменений здесь, надо также поменять логику работы класса
 * {@link com.icicall.lukoil.superproject.web.planbatches.PlanBatchToPlaceTransportationOrderModifyDeterminer
 * PlanBatchToPlaceTransportationOrderModifyDeterminer}.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class PlanBatchesModifiedView {
    private static final PlanBatches MOD_PLAN_BATCHES = PLAN_BATCHES.as("mod_plan_batches");
    private static final MaterialTechnicalResources PB_MTR = MATERIAL_TECHNICAL_RESOURCES.as("pb_mtr");
    private static final MaterialTechnicalResources TRANSP_ORDER_MTR = MATERIAL_TECHNICAL_RESOURCES.as("to_mtr");
    private static final RouteNodes PB_DEPARTURE_POINT = ROUTE_NODES.as("pb_departure_point");
    private static final RouteNodes TRANSP_ORDER_DEPARTURE_POINT = ROUTE_NODES.as("to_departure_point");
    private static final SalesPlaces PB_SALES_PLACE = SALES_PLACES.as("pb_sales_place");
    private static final SalesPlaces TRANSP_ORDER_SALES_PLACE = SALES_PLACES.as("to_sales_place");

    public static Select<? extends Record> modifiedPlanBatches(@NotNull Field<Integer> planBatchId,
                                                               @NotNull Field<UUID> lastUnloadedOrderId,
                                                               @NotNull Field<String> routeTelegramNumber,
                                                               @NotNull Field<LocalDate> routeTelegramDate) {
        val queryParameter = PlanBatchModifyDeterminerQueryParameter.builder()
                .planBatchId(planBatchId)
                .routeTelegramNumber(routeTelegramNumber)
                .routeTelegramDate(routeTelegramDate)
                .transportationOrderJoinCondition(TRANSPORTATION_ORDERS.PLAN_BATCH_ID.eq(MOD_PLAN_BATCHES.ID))
                .transportationOrderWhereCondition(TRANSPORTATION_ORDERS.ID.eq(lastUnloadedOrderId))
                .shippingDocumentsJoinBuilder((planBatches, query) -> query)
                .build();

        return buildComparisonQuery(queryParameter);
    }

    static Select<? extends Record> buildComparisonQuery(PlanBatchModifyDeterminerQueryParameter queryParameter) {
        val pbProducer = getCounterpartyData(MOD_PLAN_BATCHES.PRODUCER_ID, TRANSPORTATION_ORDERS.CREATION_DATE)
                .as("pb_producer");
        val pbConsignor = getCounterpartyData(MOD_PLAN_BATCHES.CONSIGNOR_ID, TRANSPORTATION_ORDERS.CREATION_DATE)
                .as("pb_consignor");
        val pbTariffPayer = getCounterpartyData(MOD_PLAN_BATCHES.TRANSPORTATION_TARIFF_PAYER_ID,
                TRANSPORTATION_ORDERS.CREATION_DATE)
                .as("pb_tariff_payer");
        val pbExporter = getCounterpartyData(MOD_PLAN_BATCHES.EXPORTER_ID, TRANSPORTATION_ORDERS.CREATION_DATE)
                .as("pb_exporter");
        val pbScheduleOwner = getCounterpartyData(
                MOD_PLAN_BATCHES.SCHEDULE_OWNER_ID, TRANSPORTATION_ORDERS.CREATION_DATE)
                .as("pb_schedule_owner");
        val pbConsignee = getCounterpartyData(MOD_PLAN_BATCHES.CONSIGNEE_ID, TRANSPORTATION_ORDERS.CREATION_DATE)
                .as("pb_consignee");
        val pbConsigneeExt = findFindExternalDictionaryData(ExternalEncodingDictionaryBelonging.TN,
                ExternalEncodingDictionaryDocumentType.COUNTERPARTY,
                pbConsignee.CODE)
                .as("pb_consignee_ext");
        val pbSubConsignee = getCounterpartyData(MOD_PLAN_BATCHES.SUB_CONSIGNEE_ID, TRANSPORTATION_ORDERS.CREATION_DATE)
                .as("pb_sub_consignee");
        val pbSubConsigneeExt = findFindExternalDictionaryData(ExternalEncodingDictionaryBelonging.TN,
                ExternalEncodingDictionaryDocumentType.COUNTERPARTY,
                pbSubConsignee.CODE)
                .as("pb_sub_consignee_ext");
        val toProducer = getCounterpartyData(TRANSPORTATION_ORDERS.PRODUCER_ID, TRANSPORTATION_ORDERS.CREATION_DATE)
                .as("to_producer");
        val toConsignor = getCounterpartyData(TRANSPORTATION_ORDERS.CONSIGNOR_ID, TRANSPORTATION_ORDERS.CREATION_DATE)
                .as("to_consignor");
        val toTariffPayer = getCounterpartyData(TRANSPORTATION_ORDERS.TARIFF_PAYER_ID,
                TRANSPORTATION_ORDERS.CREATION_DATE)
                .as("to_tariff_payer");
        val toExporter = getCounterpartyData(TRANSPORTATION_ORDERS.EXPORTER_ID, TRANSPORTATION_ORDERS.CREATION_DATE)
                .as("to_exporter");
        val toScheduleOwner = getCounterpartyData(TRANSPORTATION_ORDERS.SCHEDULE_OWNER_ID,
                TRANSPORTATION_ORDERS.CREATION_DATE)
                .as("to_schedule_owner");
        val toConsignee = getCounterpartyData(TRANSPORTATION_ORDERS.CONSIGNEE_ID,
                TRANSPORTATION_ORDERS.CREATION_DATE)
                .as("to_consignee");
        val toConsigneeExt = findFindExternalDictionaryData(ExternalEncodingDictionaryBelonging.TN,
                ExternalEncodingDictionaryDocumentType.COUNTERPARTY,
                toConsignee.CODE)
                .as("to_consignee_ext");
        val toSubConsignee = getCounterpartyData(TRANSPORTATION_ORDERS.SUB_CONSIGNEE_ID,
                TRANSPORTATION_ORDERS.CREATION_DATE)
                .as("to_sub_consignee");
        val toSubConsigneeExt = findFindExternalDictionaryData(ExternalEncodingDictionaryBelonging.TN,
                ExternalEncodingDictionaryDocumentType.COUNTERPARTY,
                toSubConsignee.CODE)
                .as("to_sub_consignee_ext");

        var query = selectOne()
                .from(MOD_PLAN_BATCHES)
                .join(TRANSPORTATION_ORDERS)
                    .on(queryParameter.getTransportationOrderJoinCondition())
                .join(PB_MTR)
                    .on(PB_MTR.ID.eq(MOD_PLAN_BATCHES.MATERIAL_ID))
                .join(TRANSP_ORDER_MTR)
                    .on(TRANSP_ORDER_MTR.ID.eq(TRANSPORTATION_ORDERS.MATERIAL_ID))
                .leftJoin(PB_DEPARTURE_POINT)
                    .on(PB_DEPARTURE_POINT.ID.eq(MOD_PLAN_BATCHES.DEPARTURE_POINT_ID))
                .leftJoin(TRANSP_ORDER_DEPARTURE_POINT)
                    .on(TRANSP_ORDER_DEPARTURE_POINT.ID.eq(TRANSPORTATION_ORDERS.DEPARTURE_POINT_ID))
                .leftJoin(PB_SALES_PLACE)
                    .on(PB_SALES_PLACE.ID.eq(MOD_PLAN_BATCHES.SALES_PLACE_ID))
                .leftJoin(TRANSP_ORDER_SALES_PLACE)
                    .on(TRANSP_ORDER_SALES_PLACE.ID.eq(TRANSPORTATION_ORDERS.SALES_PLACE_ID))
                .leftJoin(CUSTOM_CARGO_DECLARATIONS)
                    .on(CUSTOM_CARGO_DECLARATIONS.ID.eq(MOD_PLAN_BATCHES.TEMPORARY_CUSTOM_DECLARATION_ID))
                .leftJoin(TANKERLOAD_POSITIONS)
                    .on(TANKERLOAD_POSITIONS.INITIAL.isTrue()
                            .and(TANKERLOAD_POSITIONS.PLAN_BATCH_ID.eq(MOD_PLAN_BATCHES.ID)))
                .leftJoin(TANKERLOADS)
                    .on(TANKERLOADS.ID.eq(TANKERLOAD_POSITIONS.TANKERLOAD_ID));

        query = queryParameter.getShippingDocumentsJoinBuilder()
                .apply(MOD_PLAN_BATCHES, query);

        return query.outerApply(pbProducer)
                .outerApply(pbConsignor)
                .outerApply(pbTariffPayer)
                .outerApply(pbExporter)
                .outerApply(pbScheduleOwner)
                .outerApply(pbConsignee)
                .outerApply(pbConsigneeExt)
                .outerApply(pbSubConsignee)
                .outerApply(pbSubConsigneeExt)
                .outerApply(toProducer)
                .outerApply(toConsignor)
                .outerApply(toTariffPayer)
                .outerApply(toExporter)
                .outerApply(toScheduleOwner)
                .outerApply(toConsignee)
                .outerApply(toConsigneeExt)
                .outerApply(toSubConsignee)
                .outerApply(toSubConsigneeExt)
                .where(MOD_PLAN_BATCHES.ID.eq(queryParameter.getPlanBatchId())
                        .and(MOD_PLAN_BATCHES.DELETED.isFalse())
                        .and(queryParameter.getTransportationOrderWhereCondition())
                        .and(not(buildEqualCondition(queryParameter.getRouteTelegramNumber(),
                                queryParameter.getRouteTelegramDate(),
                                new ComparedFields<>(
                                        TRANSPORTATION_ORDERS.PRODUCER_NAME,
                                        pbProducer.NAME,
                                        toProducer.NAME),
                                new ComparedFields<>(
                                        TRANSPORTATION_ORDERS.CONSIGNOR_NAME,
                                        pbConsignor.NAME,
                                        toConsignor.NAME),
                                new ComparedFields<>(
                                        TRANSPORTATION_ORDERS.TARIFF_PAYER_NAME,
                                        pbTariffPayer.NAME,
                                        toTariffPayer.NAME),
                                new ComparedFields<>(
                                        TRANSPORTATION_ORDERS.EXPORTER_NAME,
                                        pbExporter.NAME,
                                        toExporter.NAME),
                                new ComparedFields<>(
                                        TRANSPORTATION_ORDERS.SCHEDULE_OWNER_NAME,
                                        pbScheduleOwner.NAME,
                                        toScheduleOwner.NAME),
                                new ComparedFields<>(TRANSPORTATION_ORDERS.CONSIGNEE_NAME,
                                        coalesce(pbConsigneeExt.DESCRIPTION, pbConsignee.NAME),
                                        coalesce(toConsigneeExt.DESCRIPTION, toConsignee.NAME)),
                                new ComparedFields<>(TRANSPORTATION_ORDERS.SUB_CONSIGNEE_NAME,
                                        coalesce(pbSubConsigneeExt.DESCRIPTION, pbSubConsignee.NAME),
                                        coalesce(toSubConsigneeExt.DESCRIPTION, toSubConsignee.NAME))))))
                .limit(1);
    }

    private static Condition buildEqualCondition(@NotNull Field<String> routeTelegramNumber,
                                                 @NotNull Field<LocalDate> routeTelegramDate,
                                                 ComparedFields<String> producerNames,
                                                 ComparedFields<String> consignorNames,
                                                 ComparedFields<String> tariffPayerNames,
                                                 ComparedFields<String> exporterNames,
                                                 ComparedFields<String> scheduleOwnerNames,
                                                 ComparedFields<String> consigneeNames,
                                                 ComparedFields<String> subConsigneeNames) {

        Condition routeTelegramExists = routeTelegramNumber.isNotNull().or(routeTelegramDate.isNotNull());

        return nullableEquals(MOD_PLAN_BATCHES.MARKET, TRANSPORTATION_ORDERS.MARKET)
                .and(nullableEquals(MOD_PLAN_BATCHES.QUANTITY_NET, TRANSPORTATION_ORDERS.QUANTITY))
                .and(nullableEquals(MOD_PLAN_BATCHES.SHIPPING_PERIOD, TRANSPORTATION_ORDERS.SHIPPING_PERIOD))
                .and(nullableEquals(PB_MTR.NAME, TRANSP_ORDER_MTR.NAME))
                .and(nullableEquals(PB_DEPARTURE_POINT.NAME, TRANSP_ORDER_DEPARTURE_POINT.NAME))
                .and(nullableEquals(PB_SALES_PLACE.NAME, TRANSP_ORDER_SALES_PLACE.NAME))
                .and(routeTelegramExists.or(buildFieldsCondition(producerNames)
                        .and(buildFieldsCondition(consigneeNames))
                        .and(buildFieldsCondition(subConsigneeNames))
                        .and(buildFieldsCondition(tariffPayerNames))
                        .and(buildFieldsCondition(exporterNames))
                        .and(buildFieldsCondition(scheduleOwnerNames))))
                .and(nullableEquals(MOD_PLAN_BATCHES.CARGO_TYPE, cast(CargoType.OIL.name(), String.class))
                        .or(routeTelegramExists.or(buildFieldsCondition(consignorNames))))
                .and(nullableEquals(MOD_PLAN_BATCHES.HEAD_LOSS_CALCULATED, TRANSPORTATION_ORDERS.HEAD_LOSS_CALCULATED))
                .and(nullableEquals(coalesce(CUSTOM_CARGO_DECLARATIONS.EXTERNAL_NUMBER, MOD_PLAN_BATCHES.MISS_CCD_NOTE),
                        TRANSPORTATION_ORDERS.CCD))
                .and(nullableEquals(TANKERLOADS.LOADING_ORDER_POSITION, TRANSPORTATION_ORDERS.PORT_POSITION_NUMBER))
                .and(nullableEquals(TANKERLOADS.SHIPPING_DATE_SINCE, TRANSPORTATION_ORDERS.SHIPPING_DATE_SINCE))
                .and(nullableEquals(TANKERLOADS.SHIPPING_DATE_TILL, TRANSPORTATION_ORDERS.SHIPPING_DATE_TILL))
                .and(nullableEquals(MOD_PLAN_BATCHES.NOTE, TRANSPORTATION_ORDERS.NOTES))
                .and(nullableEquals(MOD_PLAN_BATCHES.COMPOUND_TYPE, TRANSPORTATION_ORDERS.COMPOUND_TYPE))
                .and(nullableEquals(MOD_PLAN_BATCHES.EXPORT_SCHEDULE_CHANGE_DATE,
                        TRANSPORTATION_ORDERS.EXPORT_SCHEDULE_CHANGE_DATE))
                .and(nullableEquals(MOD_PLAN_BATCHES.EXPORT_SCHEDULE_CHANGE_NUMBER,
                        TRANSPORTATION_ORDERS.EXPORT_SCHEDULE_CHANGE_NUMBER));
    }

    private static <T> Condition buildFieldsCondition(ComparedFields<T> fields) {
        if (fields == null) {
            return noCondition();
        }
        return fields.buildCondition();
    }

    private static <T> Condition nullableEquals(Field<T> field1, Field<T> field2) {
        return field1.isNotDistinctFrom(field2);
    }

    private record ComparedFields<T>(Field<T> field1, Field<T> field2, Field<T> field3) {
        Condition buildCondition() {
            return field1.isNotDistinctFrom(field2)
                    .and(field1.isNotDistinctFrom(field3));
        }
    }
}
