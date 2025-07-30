package com.icicall.lukoil.superproject.db.transshipmentacts;

import com.icicall.lukoil.superproject.application.transshipmentacts.PlanBatchReceiptVolumeCalculationQuery;
import com.icicall.lukoil.superproject.common.web.planbatches.TransshipmentActsFreightCostInfo;
import com.icicall.lukoil.superproject.db.Jooq;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static com.icicall.lukoil.superproject.db.Tables.PLAN_BATCHES;
import static com.icicall.lukoil.superproject.db.Tables.SHIPPING_DOCUMENTS;
import static com.icicall.lukoil.superproject.db.planbatches.PipeTransportationValuesView.TAIL_VALUE;
import static com.icicall.lukoil.superproject.db.planbatches.PipeTransportationValuesView.buildPipeTransportationValues;
import static com.icicall.lukoil.superproject.db.shippingdocuments.freightcosts.PlanBatchReceiptView.buildReceiptVolume;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.inline;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlanBatchReceiptVolumeCalculationQueryImpl implements PlanBatchReceiptVolumeCalculationQuery {

    Jooq jooq;

    @Override
    public TransshipmentActsFreightCostInfo perform(Integer planBatchId, boolean preliminaryCalc) {
        final var receiptVolume = field("receipt_volume", BigDecimal.class);
        final var draftActsExist = field("draft_acts_exist", Boolean.class);
        final var receiptSuccessfullyTransferred = preliminaryCalc
                ? null
                : field("receipt_successfully_transferred", Boolean.class);
        final var receiptVolumeValues = buildReceiptVolume(
                receiptVolume, PLAN_BATCHES.ID, receiptSuccessfullyTransferred, draftActsExist);
        final var pipeTransportationValues = buildPipeTransportationValues(SHIPPING_DOCUMENTS.ID);

        final var routeTelegramNumber = preliminaryCalc
                ? SHIPPING_DOCUMENTS.ROUTE_TELEGRAM_NUMBER
                : inline(null, String.class);

        final var routeTelegramQuantityOut = preliminaryCalc
                ? pipeTransportationValues.field(TAIL_VALUE)
                : inline(null, BigDecimal.class);

        var query = jooq.create()
                .select(receiptVolume,
                        draftActsExist,
                        routeTelegramNumber,
                        routeTelegramQuantityOut)
                .from(PLAN_BATCHES)
                .outerApply(receiptVolumeValues);
        if (preliminaryCalc) {
            query = query
                    .leftJoin(SHIPPING_DOCUMENTS).on(PLAN_BATCHES.SHIPPING_DOCUMENT_ID.eq(SHIPPING_DOCUMENTS.ID))
                    .outerApply(pipeTransportationValues);
        }

        return query.where(PLAN_BATCHES.ID.eq(planBatchId))
                .fetchOne(r -> new TransshipmentActsFreightCostInfo(r.get(receiptVolume),
                        r.get(draftActsExist),
                        r.get(routeTelegramNumber),
                        r.get(routeTelegramQuantityOut)));
    }
}
