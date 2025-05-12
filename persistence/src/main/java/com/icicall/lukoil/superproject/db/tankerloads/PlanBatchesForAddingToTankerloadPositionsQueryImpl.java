package com.icicall.lukoil.superproject.db.tankerloads;

import com.icicall.lukoil.superproject.application.tankerloads.PlanBatchesForAddingToTankerloadPositionsQuery;
import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingInstructionDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadDto;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.enums.PlanBatchType;
import com.icicall.lukoil.superproject.domain.main.planbatches.PlanBatch;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Condition;
import org.jooq.Field;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.web.cargomovement.ActionType.DISPATCH;
import static com.icicall.lukoil.superproject.db.Tables.BUSINESS_OPERATIONS;
import static com.icicall.lukoil.superproject.db.Tables.PLAN_BATCHES;
import static com.icicall.lukoil.superproject.db.Tables.SHIPMENT_CONDITIONS;
import static com.icicall.lukoil.superproject.db.Tables.SHIPPING_DOCUMENTS;
import static com.icicall.lukoil.superproject.db.planbatches.PipeTransportationValuesView.TAIL_VALUE;
import static com.icicall.lukoil.superproject.db.planbatches.PipeTransportationValuesView.buildPipeTransportationValues;
import static com.icicall.lukoil.superproject.db.planbatches.PlanBatchesGeneralInfoView.buildGostVolumeQuery;
import static com.icicall.lukoil.superproject.db.views.JooqFields.MASS_GOST;
import static com.icicall.lukoil.superproject.domain.main.enums.ReadinessStatus.COMPLETE;
import static org.jooq.impl.DSL.falseCondition;
import static org.jooq.impl.DSL.when;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlanBatchesForAddingToTankerloadPositionsQueryImpl
        implements PlanBatchesForAddingToTankerloadPositionsQuery {

    Jooq jooq;

    /**
     * Метод выполняет следующие шаги:
     * <ol>
     *   <li>Строит запрос для получения подходящих плановых партий</li>
     *   <li>Если партии не найдены - возвращает пустую мапу</li>
     *   <li>Для найденных партий получает актуальные объемы "Отгружено нетто Гост" отдельным запросом</li>
     *   <li>Формирует итоговую мапу соответствия партий и их объемов</li>
     * </ol>
     *
     * <p>Разделение на два запроса необходимо из-за проблем с конвертацией в JOOQ.
     *
     * @param loadingInstruction погрузочная инструкция для фильтрации партий.
     * @return Мапа партий и их объемов "Отгружено нетто Гост".
     *         Если объем для партии не найден, заполняется нулем.
     */
    @Override
    public Map<PlanBatch, BigDecimal> perform(LoadingInstructionDto loadingInstruction) {
        val pipeTransportationValues = buildPipeTransportationValues(SHIPPING_DOCUMENTS.ID);
        val gostVolumeSubquery = buildGostVolumeQuery(DISPATCH, PLAN_BATCHES.ID);
        val context = jooq.create();

        List<PlanBatch> planBatches = jooq.fetch(context
                .select(PLAN_BATCHES.asterisk())
                .from(PLAN_BATCHES)
                .join(SHIPPING_DOCUMENTS)
                    .on(PLAN_BATCHES.SHIPPING_DOCUMENT_ID.eq(SHIPPING_DOCUMENTS.ID))
                .join(BUSINESS_OPERATIONS)
                    .on(PLAN_BATCHES.BUSINESS_OPERATION_ID.eq(BUSINESS_OPERATIONS.ID))
                .join(SHIPMENT_CONDITIONS)
                    .on(SHIPMENT_CONDITIONS.ID.eq(BUSINESS_OPERATIONS.SHIPMENT_CONDITION_ID))
                .outerApply(pipeTransportationValues)
                .outerApply(gostVolumeSubquery)
                .where(buildCondition(loadingInstruction,
                        pipeTransportationValues.field(TAIL_VALUE),
                        gostVolumeSubquery.field(MASS_GOST))), PlanBatch.class);

        if (planBatches.isEmpty()) {
            return Collections.emptyMap();
        }

        List<Integer> planBatchIds = planBatches.stream()
                .map(PlanBatch::getId)
                .toList();

        Map<Integer, BigDecimal> volumes = context
                .select(PLAN_BATCHES.ID, gostVolumeSubquery.field(MASS_GOST))
                .from(PLAN_BATCHES)
                .outerApply(gostVolumeSubquery)
                .where(PLAN_BATCHES.ID.in(planBatchIds))
                .fetchMap(PLAN_BATCHES.ID, gostVolumeSubquery.field(MASS_GOST));

        return planBatches.stream()
                .collect(Collectors.toMap(
                        p -> p,
                        p -> volumes.get(p.getId())
                ));
    }

    private Condition buildCondition(LoadingInstructionDto loadingInstruction,
                                     Field<BigDecimal> tailValue,
                                     Field<BigDecimal> massGost) {
        TankerloadDto tankerload = loadingInstruction.getTankerload();
        RouteNodeDto loadingInstructionPort = tankerload.getDeparturePoint();

        LocalDate dateSince = tankerload.isTransferring()
                ? tankerload.getPlanBatchSince().atDay(1)
                : tankerload.getShippingDateSince();

        LocalDate dateTill = tankerload.isTransferring()
                ? tankerload.getPlanBatchTill().atEndOfMonth()
                : tankerload.getShippingDateTill();

        if (loadingInstructionPort == null || dateSince == null || dateTill == null) {
            return falseCondition();
        }

        Condition condition = PLAN_BATCHES.CUSTOMER_ID.eq(loadingInstruction.getCustomer().getId())
                .and(PLAN_BATCHES.READINESS_STATUS.eq(COMPLETE.name()))
                .and(SHIPPING_DOCUMENTS.ROUTE_TELEGRAM_NUMBER.isNotNull())
                .andNot(PLAN_BATCHES.DELETED);

        LocalDate startRange = dateSince.withDayOfMonth(1).minusMonths(2);
        LocalDate endRange = YearMonth.from(dateTill).atEndOfMonth();

        condition = condition.and(PLAN_BATCHES.SHIPPING_PERIOD.between(startRange, endRange));

        condition = condition.and((BUSINESS_OPERATIONS.TRANSPORTABLE.eq(Boolean.TRUE)
                        .and(SHIPMENT_CONDITIONS.CODE.eq(KsssCodeConstants.ShipmentCondition.SEA))
                        .and(PLAN_BATCHES.DEPARTURE_PORT_ID.eq(loadingInstructionPort.getId())))
                .or(BUSINESS_OPERATIONS.TRANSPORTABLE.eq(Boolean.FALSE)
                        .and(SHIPMENT_CONDITIONS.CODE.eq(KsssCodeConstants.ShipmentCondition.SEA))
                        .and(PLAN_BATCHES.DEPARTURE_POINT_ID.eq(loadingInstructionPort.getId())))
                .or(BUSINESS_OPERATIONS.PLAN_BATCH_TYPE.eq(PlanBatchType.PURCHASING_BATCH.name())
                        .and(SHIPMENT_CONDITIONS.CODE.eq(KsssCodeConstants.ShipmentCondition.RIVER))
                        .and(PLAN_BATCHES.DESTINATION_POINT_ID.eq(loadingInstructionPort.getId()))));

        condition = condition.and(buildVolumeCondition(tailValue, massGost));

        return condition;
    }

    private Condition buildVolumeCondition(Field<BigDecimal> tailValue,
                                           Field<BigDecimal> massGost) {

        return when(BUSINESS_OPERATIONS.TRANSPORTABLE.isTrue().and(tailValue.isNotNull()), tailValue)
                .otherwise(PLAN_BATCHES.QUANTITY_NET).gt(massGost);
    }
}
