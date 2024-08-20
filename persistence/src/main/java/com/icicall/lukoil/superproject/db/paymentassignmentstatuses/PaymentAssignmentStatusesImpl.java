package com.icicall.lukoil.superproject.db.paymentassignmentstatuses;

import com.icicall.lukoil.superproject.application.paymentassignmentstatuses.PaymentAssignmentStatuses;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.paymentassignmentstatuses.PaymentAssignmentStatus;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import java.util.Optional;

import static com.icicall.lukoil.superproject.db.Tables.PAYMENT_ASSIGNMENT_STATUSES;
import static com.icicall.lukoil.superproject.db.Tables.SHIPPING_DOCUMENTS;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PaymentAssignmentStatusesImpl implements PaymentAssignmentStatuses {
    Jooq jooq;
    EntityManager entityManager;

    @Override
    public PaymentAssignmentStatus add(PaymentAssignmentStatus paymentAssignmentStatus) {
        return entityManager.merge(paymentAssignmentStatus);
    }

    @Override
    public Optional<PaymentAssignmentStatus> findByPlanBatchNumber(@NonNull Integer planBatchNumber) {
        var query = jooq.create()
                .select(PAYMENT_ASSIGNMENT_STATUSES.asterisk())
                .from(PAYMENT_ASSIGNMENT_STATUSES)
                .join(SHIPPING_DOCUMENTS)
                    .on(SHIPPING_DOCUMENTS.ID.eq(PAYMENT_ASSIGNMENT_STATUSES.SHIPPING_DOCUMENT_ID))
                .where(SHIPPING_DOCUMENTS.PLAN_BATCH_ID.eq(planBatchNumber));

        return jooq.fetchOptional(query, PaymentAssignmentStatus.class);
    }
}
