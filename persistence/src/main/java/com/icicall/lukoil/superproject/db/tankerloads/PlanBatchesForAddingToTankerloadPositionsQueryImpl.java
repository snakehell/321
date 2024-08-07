package com.icicall.lukoil.superproject.db.tankerloads;

import com.icicall.lukoil.superproject.application.tankerloads.PlanBatchesForAddingToTankerloadPositionsQuery;
import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingInstructionDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadDto;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.enums.PlanBatchType;
import com.icicall.lukoil.superproject.domain.main.planbatches.PlanBatch;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.jooq.Condition;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import static com.icicall.lukoil.superproject.db.Tables.BUSINESS_OPERATIONS;
import static com.icicall.lukoil.superproject.db.Tables.PLAN_BATCHES;
import static com.icicall.lukoil.superproject.db.Tables.SHIPMENT_CONDITIONS;
import static com.icicall.lukoil.superproject.db.Tables.SHIPPING_DOCUMENTS;
import static com.icicall.lukoil.superproject.domain.main.enums.ReadinessStatus.COMPLETE;
import static org.jooq.impl.DSL.falseCondition;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlanBatchesForAddingToTankerloadPositionsQueryImpl
        implements PlanBatchesForAddingToTankerloadPositionsQuery {

    Jooq jooq;

    @Override
    public List<PlanBatch> perform(LoadingInstructionDto loadingInstruction) {
        var query = jooq.create()
                .select(PLAN_BATCHES.asterisk())
                .from(PLAN_BATCHES)
                .join(SHIPPING_DOCUMENTS)
                    .on(PLAN_BATCHES.SHIPPING_DOCUMENT_ID.eq(SHIPPING_DOCUMENTS.ID))
                .join(BUSINESS_OPERATIONS)
                    .on(PLAN_BATCHES.BUSINESS_OPERATION_ID.eq(BUSINESS_OPERATIONS.ID))
                .leftJoin(SHIPMENT_CONDITIONS)
                    .on(SHIPMENT_CONDITIONS.ID.eq(BUSINESS_OPERATIONS.SHIPMENT_CONDITION_ID))
                .where(buildCondition(loadingInstruction));
        return jooq.fetch(query, PlanBatch.class);
    }

    private Condition buildCondition(LoadingInstructionDto loadingInstruction) {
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
                .and(SHIPPING_DOCUMENTS.ROUTE_TELEGRAM_NUMBER.isNotNull());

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

        if (tankerload.getCargoType() == CargoType.OIL) {
            if (loadingInstruction.getOilType() == null) {
                return falseCondition();
            }
            condition = condition.and(PLAN_BATCHES.OIL_TYPE_ID.eq(loadingInstruction.getOilType().getId()));
        }

        return condition;
    }
}
