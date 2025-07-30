package com.icicall.lukoil.superproject.db.planbatches;

import com.icicall.lukoil.superproject.domain.main.enums.CargoType;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Value;
import lombok.val;
import org.jooq.Condition;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Select;

import javax.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Routines.getCounterpartyData;
import static com.icicall.lukoil.superproject.db.Tables.CUSTOM_CARGO_DECLARATIONS;
import static com.icicall.lukoil.superproject.db.Tables.PLAN_BATCHES;
import static com.icicall.lukoil.superproject.db.Tables.TANKERLOADS;
import static com.icicall.lukoil.superproject.db.Tables.TANKERLOAD_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSPORTATION_ORDERS;
import static org.jooq.impl.DSL.cast;
import static org.jooq.impl.DSL.noCondition;
import static org.jooq.impl.DSL.not;
import static org.jooq.impl.DSL.select;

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

        val pbProducer = getCounterpartyData(PLAN_BATCHES.PRODUCER_ID, TRANSPORTATION_ORDERS.CREATION_DATE)
                .as("pb_producer");
        val pbConsignor = getCounterpartyData(PLAN_BATCHES.CONSIGNOR_ID, TRANSPORTATION_ORDERS.CREATION_DATE)
                .as("pb_consignor");
        val pbTariffPayer = getCounterpartyData(PLAN_BATCHES.TRANSPORTATION_TARIFF_PAYER_ID,
                TRANSPORTATION_ORDERS.CREATION_DATE)
                .as("pb_tariff_payer");
        val pbExporter = getCounterpartyData(PLAN_BATCHES.EXPORTER_ID, TRANSPORTATION_ORDERS.CREATION_DATE)
                .as("pb_exporter");
        val pbScheduleOwner = getCounterpartyData(PLAN_BATCHES.SCHEDULE_OWNER_ID, TRANSPORTATION_ORDERS.CREATION_DATE)
                .as("pb_schedule_owner");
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

        return select(PLAN_BATCHES.ID)
                .from(PLAN_BATCHES)
                .join(TRANSPORTATION_ORDERS)
                    .on(TRANSPORTATION_ORDERS.PLAN_BATCH_ID.eq(PLAN_BATCHES.ID))
                .leftJoin(CUSTOM_CARGO_DECLARATIONS)
                    .on(CUSTOM_CARGO_DECLARATIONS.ID.eq(PLAN_BATCHES.TEMPORARY_CUSTOM_DECLARATION_ID))
                .leftJoin(TANKERLOAD_POSITIONS)
                    .on(TANKERLOAD_POSITIONS.INITIAL.isTrue()
                            .and(TANKERLOAD_POSITIONS.PLAN_BATCH_ID.eq(PLAN_BATCHES.ID)))
                .leftJoin(TANKERLOADS)
                    .on(TANKERLOADS.ID.eq(TANKERLOAD_POSITIONS.TANKERLOAD_ID))
                .outerApply(pbProducer)
                .outerApply(pbConsignor)
                .outerApply(pbTariffPayer)
                .outerApply(pbExporter)
                .outerApply(pbScheduleOwner)
                .outerApply(toProducer)
                .outerApply(toConsignor)
                .outerApply(toTariffPayer)
                .outerApply(toExporter)
                .outerApply(toScheduleOwner)
                .where(PLAN_BATCHES.ID.eq(planBatchId)
                        .and(TRANSPORTATION_ORDERS.ID.eq(lastUnloadedOrderId))
                        .and(not(buildEqualCondition(routeTelegramNumber,
                            routeTelegramDate,
                            ComparedFields.of(TRANSPORTATION_ORDERS.PRODUCER_NAME, pbProducer.NAME, toProducer.NAME),
                            ComparedFields.of(TRANSPORTATION_ORDERS.CONSIGNOR_NAME, pbConsignor.NAME, toConsignor.NAME),
                            ComparedFields.of(TRANSPORTATION_ORDERS.TARIFF_PAYER_NAME,
                                    pbTariffPayer.NAME, toTariffPayer.NAME),
                            ComparedFields.of(TRANSPORTATION_ORDERS.EXPORTER_NAME, pbExporter.NAME, toExporter.NAME),
                            ComparedFields.of(TRANSPORTATION_ORDERS.SCHEDULE_OWNER_NAME,
                                    pbScheduleOwner.NAME, pbScheduleOwner.NAME))))
                )
                .limit(1);
    }

    public static Condition buildEqualCondition(@NotNull Field<String> routeTelegramNumber,
                                                @NotNull Field<LocalDate> routeTelegramDate) {
        return buildEqualCondition(routeTelegramNumber, routeTelegramDate, null,
                null,
                null,
                null,
                null);
    }

    private static Condition buildEqualCondition(@NotNull Field<String> routeTelegramNumber,
                                                 @NotNull Field<LocalDate> routeTelegramDate,
                                                 ComparedFields<String> producerNames,
                                                 ComparedFields<String> consignorNames,
                                                 ComparedFields<String> tariffPayerNames,
                                                 ComparedFields<String> exporterNames,
                                                 ComparedFields<String> scheduleOwnerNames) {

        Condition routeTelegramExists = routeTelegramNumber.isNotNull().or(routeTelegramDate.isNotNull());

        return nullableEquals(PLAN_BATCHES.MARKET, TRANSPORTATION_ORDERS.MARKET)
                .and(nullableEquals(PLAN_BATCHES.QUANTITY_NET, TRANSPORTATION_ORDERS.QUANTITY))
                .and(nullableEquals(PLAN_BATCHES.SHIPPING_PERIOD, TRANSPORTATION_ORDERS.SHIPPING_PERIOD))
                .and(nullableEquals(PLAN_BATCHES.MATERIAL_ID, TRANSPORTATION_ORDERS.MATERIAL_ID))
                .and(nullableEquals(PLAN_BATCHES.DEPARTURE_POINT_ID, TRANSPORTATION_ORDERS.DEPARTURE_POINT_ID))
                .and(nullableEquals(PLAN_BATCHES.SALES_PLACE_ID, TRANSPORTATION_ORDERS.SALES_PLACE_ID))
                .and(nullableEquals(PLAN_BATCHES.PRODUCER_ID, TRANSPORTATION_ORDERS.PRODUCER_ID)
                        .and(build(routeTelegramExists, producerNames)))
                .and(nullableEquals(PLAN_BATCHES.CONSIGNEE_ID, TRANSPORTATION_ORDERS.CONSIGNEE_ID))
                .and(nullableEquals(PLAN_BATCHES.SUB_CONSIGNEE_ID, TRANSPORTATION_ORDERS.SUB_CONSIGNEE_ID))
                .and(nullableEquals(PLAN_BATCHES.CARGO_TYPE, cast(CargoType.OIL.name(), String.class))
                        .or(nullableEquals(PLAN_BATCHES.CONSIGNOR_ID, TRANSPORTATION_ORDERS.CONSIGNOR_ID)
                                .and(build(routeTelegramExists, consignorNames))))
                .and(nullableEquals(PLAN_BATCHES.TRANSPORTATION_TARIFF_PAYER_ID, TRANSPORTATION_ORDERS.TARIFF_PAYER_ID)
                        .and(build(routeTelegramExists, tariffPayerNames)))
                .and(nullableEquals(PLAN_BATCHES.EXPORTER_ID, TRANSPORTATION_ORDERS.EXPORTER_ID)
                        .and(build(routeTelegramExists, exporterNames)))
                .and(nullableEquals(PLAN_BATCHES.SCHEDULE_OWNER_ID, TRANSPORTATION_ORDERS.SCHEDULE_OWNER_ID)
                        .and(build(routeTelegramExists, scheduleOwnerNames)))
                .and(nullableEquals(PLAN_BATCHES.HEAD_LOSS_CALCULATED, TRANSPORTATION_ORDERS.HEAD_LOSS_CALCULATED))
                .and(nullableEquals(CUSTOM_CARGO_DECLARATIONS.EXTERNAL_NUMBER, TRANSPORTATION_ORDERS.CCD))
                .and(nullableEquals(TANKERLOADS.LOADING_ORDER_POSITION, TRANSPORTATION_ORDERS.PORT_POSITION_NUMBER))
                .and(nullableEquals(TANKERLOADS.SHIPPING_DATE_SINCE, TRANSPORTATION_ORDERS.SHIPPING_DATE_SINCE))
                .and(nullableEquals(TANKERLOADS.SHIPPING_DATE_TILL, TRANSPORTATION_ORDERS.SHIPPING_DATE_TILL))
                .and(nullableEquals(PLAN_BATCHES.NOTE, TRANSPORTATION_ORDERS.NOTES))
                .and(nullableEquals(PLAN_BATCHES.COMPOUND_TYPE, TRANSPORTATION_ORDERS.COMPOUND_TYPE))
                .and(nullableEquals(PLAN_BATCHES.MONTHLY_REQUEST_NUMBER, TRANSPORTATION_ORDERS.MONTHLY_REQUEST_NUMBER))
                .and(nullableEquals(PLAN_BATCHES.EXPORT_SCHEDULE_CHANGE_DATE,
                        TRANSPORTATION_ORDERS.EXPORT_SCHEDULE_CHANGE_DATE))
                .and(nullableEquals(PLAN_BATCHES.EXPORT_SCHEDULE_CHANGE_NUMBER,
                        TRANSPORTATION_ORDERS.EXPORT_SCHEDULE_CHANGE_NUMBER));
    }

    private static <T> Condition build(Condition routeTelegramExists, ComparedFields<T> fields) {
        if (fields == null) {
            return noCondition();
        }
        return routeTelegramExists.or(fields.buildCondition());
    }

    private static <T> Condition nullableEquals(Field<T> field1, Field<T> field2) {
        return field1.isNotDistinctFrom(field2);
    }

    @Value
    @AllArgsConstructor(access = AccessLevel.PRIVATE, staticName = "of")
    private static class ComparedFields<T> {
        Field<T> field1;
        Field<T> field2;
        Field<T> field3;

        Condition buildCondition() {
            return field1.isNotDistinctFrom(field2)
                    .and(field1.isNotDistinctFrom(field3));
        }
    }
}
