package com.icicall.lukoil.superproject.db.planbatches;

import com.icicall.lukoil.superproject.db.tables.PlanBatches;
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
import static com.icicall.lukoil.superproject.db.Tables.PLAN_BATCHES;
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

    public static Select<? extends Record> modifiedPlanBatches(@NotNull Field<Integer> planBatchId,
                                                               @NotNull Field<UUID> lastUnloadedOrderId,
                                                               @NotNull Field<String> routeTelegramNumber,
                                                               @NotNull Field<LocalDate> routeTelegramDate) {

        val planBatches = PLAN_BATCHES.as("mod_plan_batches");
        val pbProducer = getCounterpartyData(planBatches.PRODUCER_ID, TRANSPORTATION_ORDERS.CREATION_DATE)
                .as("pb_producer");
        val pbConsignor = getCounterpartyData(planBatches.CONSIGNOR_ID, TRANSPORTATION_ORDERS.CREATION_DATE)
                .as("pb_consignor");
        val pbTariffPayer = getCounterpartyData(planBatches.TRANSPORTATION_TARIFF_PAYER_ID,
                TRANSPORTATION_ORDERS.CREATION_DATE)
                .as("pb_tariff_payer");
        val pbExporter = getCounterpartyData(planBatches.EXPORTER_ID, TRANSPORTATION_ORDERS.CREATION_DATE)
                .as("pb_exporter");
        val pbScheduleOwner = getCounterpartyData(planBatches.SCHEDULE_OWNER_ID, TRANSPORTATION_ORDERS.CREATION_DATE)
                .as("pb_schedule_owner");
        val pbConsignee = getCounterpartyData(planBatches.CONSIGNEE_ID, TRANSPORTATION_ORDERS.CREATION_DATE)
                .as("pb_consignee");
        val pbConsigneeExt = findFindExternalDictionaryData(ExternalEncodingDictionaryBelonging.TN,
                ExternalEncodingDictionaryDocumentType.COUNTERPARTY,
                pbConsignee.CODE)
                .as("pb_consignee_ext");
        val pbSubConsignee = getCounterpartyData(planBatches.SUB_CONSIGNEE_ID, TRANSPORTATION_ORDERS.CREATION_DATE)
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

        return selectOne()
                .from(planBatches)
                .join(TRANSPORTATION_ORDERS)
                    .on(TRANSPORTATION_ORDERS.PLAN_BATCH_ID.eq(planBatches.ID))
                .leftJoin(CUSTOM_CARGO_DECLARATIONS)
                    .on(CUSTOM_CARGO_DECLARATIONS.ID.eq(planBatches.TEMPORARY_CUSTOM_DECLARATION_ID))
                .leftJoin(TANKERLOAD_POSITIONS)
                    .on(TANKERLOAD_POSITIONS.INITIAL.isTrue()
                            .and(TANKERLOAD_POSITIONS.PLAN_BATCH_ID.eq(planBatches.ID)))
                .leftJoin(TANKERLOADS)
                    .on(TANKERLOADS.ID.eq(TANKERLOAD_POSITIONS.TANKERLOAD_ID))
                .outerApply(pbProducer)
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
                .where(planBatches.ID.eq(planBatchId)
                        .and(TRANSPORTATION_ORDERS.ID.eq(lastUnloadedOrderId))
                        .and(planBatches.DELETED.isFalse())
                        .and(not(buildEqualCondition(planBatches,
                            routeTelegramNumber,
                            routeTelegramDate,
                            new ComparedFields<>(TRANSPORTATION_ORDERS.PRODUCER_NAME, pbProducer.NAME, toProducer.NAME),
                            new ComparedFields<>(
                                    TRANSPORTATION_ORDERS.CONSIGNOR_NAME, pbConsignor.NAME, toConsignor.NAME),
                            new ComparedFields<>(
                                    TRANSPORTATION_ORDERS.TARIFF_PAYER_NAME, pbTariffPayer.NAME, toTariffPayer.NAME),
                            new ComparedFields<>(TRANSPORTATION_ORDERS.EXPORTER_NAME, pbExporter.NAME, toExporter.NAME),
                            new ComparedFields<>(TRANSPORTATION_ORDERS.SCHEDULE_OWNER_NAME,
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

    public static Condition buildEqualCondition(PlanBatches planBatches,
                                                @NotNull Field<String> routeTelegramNumber,
                                                @NotNull Field<LocalDate> routeTelegramDate) {
        return buildEqualCondition(planBatches,
                routeTelegramNumber,
                routeTelegramDate,
                null,
                null,
                null,
                null,
                null,
                null,
                null);
    }

    private static Condition buildEqualCondition(PlanBatches planBatches,
                                                 @NotNull Field<String> routeTelegramNumber,
                                                 @NotNull Field<LocalDate> routeTelegramDate,
                                                 ComparedFields<String> producerNames,
                                                 ComparedFields<String> consignorNames,
                                                 ComparedFields<String> tariffPayerNames,
                                                 ComparedFields<String> exporterNames,
                                                 ComparedFields<String> scheduleOwnerNames,
                                                 ComparedFields<String> consigneeNames,
                                                 ComparedFields<String> subConsigneeNames) {

        Condition routeTelegramExists = routeTelegramNumber.isNotNull().or(routeTelegramDate.isNotNull());

        return nullableEquals(planBatches.MARKET, TRANSPORTATION_ORDERS.MARKET)
                .and(nullableEquals(planBatches.QUANTITY_NET, TRANSPORTATION_ORDERS.QUANTITY))
                .and(nullableEquals(planBatches.SHIPPING_PERIOD, TRANSPORTATION_ORDERS.SHIPPING_PERIOD))
                .and(nullableEquals(planBatches.MATERIAL_ID, TRANSPORTATION_ORDERS.MATERIAL_ID))
                .and(nullableEquals(planBatches.DEPARTURE_POINT_ID, TRANSPORTATION_ORDERS.DEPARTURE_POINT_ID))
                .and(nullableEquals(planBatches.SALES_PLACE_ID, TRANSPORTATION_ORDERS.SALES_PLACE_ID))
                .and(routeTelegramExists.or(
                        nullableEquals(planBatches.PRODUCER_ID, TRANSPORTATION_ORDERS.PRODUCER_ID)
                                .and(buildFieldsCondition(producerNames))
                                .and(nullableEquals(planBatches.CONSIGNEE_ID, TRANSPORTATION_ORDERS.CONSIGNEE_ID))
                                .and(buildFieldsCondition(consigneeNames))
                                .and(nullableEquals(
                                        planBatches.SUB_CONSIGNEE_ID, TRANSPORTATION_ORDERS.SUB_CONSIGNEE_ID))
                                .and(buildFieldsCondition(subConsigneeNames))
                                .and(nullableEquals(
                                        planBatches.TRANSPORTATION_TARIFF_PAYER_ID,
                                        TRANSPORTATION_ORDERS.TARIFF_PAYER_ID))
                                .and(buildFieldsCondition(tariffPayerNames))
                                .and(nullableEquals(planBatches.EXPORTER_ID, TRANSPORTATION_ORDERS.EXPORTER_ID))
                                .and(buildFieldsCondition(exporterNames))
                                .and(nullableEquals(
                                        planBatches.SCHEDULE_OWNER_ID, TRANSPORTATION_ORDERS.SCHEDULE_OWNER_ID))
                                .and(buildFieldsCondition(scheduleOwnerNames))))
                .and(nullableEquals(planBatches.CARGO_TYPE, cast(CargoType.OIL.name(), String.class))
                        .or(routeTelegramExists.or(
                                nullableEquals(planBatches.CONSIGNOR_ID, TRANSPORTATION_ORDERS.CONSIGNOR_ID)
                                        .and(buildFieldsCondition(consignorNames)))))
                .and(nullableEquals(planBatches.HEAD_LOSS_CALCULATED, TRANSPORTATION_ORDERS.HEAD_LOSS_CALCULATED))
                .and(nullableEquals(coalesce(CUSTOM_CARGO_DECLARATIONS.EXTERNAL_NUMBER, planBatches.MISS_CCD_NOTE),
                        TRANSPORTATION_ORDERS.CCD))
                .and(nullableEquals(TANKERLOADS.LOADING_ORDER_POSITION, TRANSPORTATION_ORDERS.PORT_POSITION_NUMBER))
                .and(nullableEquals(TANKERLOADS.SHIPPING_DATE_SINCE, TRANSPORTATION_ORDERS.SHIPPING_DATE_SINCE))
                .and(nullableEquals(TANKERLOADS.SHIPPING_DATE_TILL, TRANSPORTATION_ORDERS.SHIPPING_DATE_TILL))
                .and(nullableEquals(planBatches.NOTE, TRANSPORTATION_ORDERS.NOTES))
                .and(nullableEquals(planBatches.COMPOUND_TYPE, TRANSPORTATION_ORDERS.COMPOUND_TYPE))
                .and(nullableEquals(planBatches.EXPORT_SCHEDULE_CHANGE_DATE,
                        TRANSPORTATION_ORDERS.EXPORT_SCHEDULE_CHANGE_DATE))
                .and(nullableEquals(planBatches.EXPORT_SCHEDULE_CHANGE_NUMBER,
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
