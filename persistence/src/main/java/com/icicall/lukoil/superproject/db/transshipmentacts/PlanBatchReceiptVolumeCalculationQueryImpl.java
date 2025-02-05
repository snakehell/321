package com.icicall.lukoil.superproject.db.transshipmentacts;

import com.icicall.lukoil.superproject.application.transshipmentacts.PlanBatchReceiptVolumeCalculationQuery;
import com.icicall.lukoil.superproject.db.Jooq;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;

import static com.icicall.lukoil.superproject.db.Tables.PLAN_BATCHES;
import static com.icicall.lukoil.superproject.db.shippingdocuments.freightcosts.PlanBatchReceiptView.buildReceiptVolume;
import static org.jooq.impl.DSL.field;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlanBatchReceiptVolumeCalculationQueryImpl implements PlanBatchReceiptVolumeCalculationQuery {

    Jooq jooq;

    @Override
    public Optional<BigDecimal> perform(Integer planBatchId) {
        final var receiptVolume = field("receipt_volume", BigDecimal.class);
        final var receiptSuccessfullyTransferred = field("receipt_successfully_transferred", Boolean.class);
        final var receiptVolumeValues = buildReceiptVolume(
                receiptVolume, receiptSuccessfullyTransferred, PLAN_BATCHES.ID);

        val query = jooq.create()
                .select(receiptVolumeValues.field(receiptVolume))
                .from(PLAN_BATCHES)
                .outerApply(receiptVolumeValues)
                .where(PLAN_BATCHES.ID.eq(planBatchId));

        return query.fetchOptional(receiptVolumeValues.field(receiptVolume));
    }
}
