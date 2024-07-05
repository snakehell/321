package com.icicall.lukoil.superproject.db.paymentassignmentstatuses;

import com.icicall.lukoil.superproject.application.paymentassignmentstatuses.PaymentAssignmentStatuses;
import com.icicall.lukoil.superproject.domain.main.paymentassignmentstatuses.PaymentAssignmentStatus;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PaymentAssignmentStatusesImpl implements PaymentAssignmentStatuses {
    EntityManager entityManager;

    @Override
    public PaymentAssignmentStatus add(PaymentAssignmentStatus paymentAssignmentStatus) {
        return entityManager.merge(paymentAssignmentStatus);
    }
}
