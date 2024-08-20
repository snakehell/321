package com.icicall.lukoil.superproject.application.paymentassignmentstatuses;

import com.icicall.lukoil.superproject.domain.main.paymentassignmentstatuses.PaymentAssignmentStatus;
import lombok.NonNull;

import java.util.Optional;

public interface PaymentAssignmentStatuses {
    PaymentAssignmentStatus add(PaymentAssignmentStatus paymentAssignmentStatus);

    Optional<PaymentAssignmentStatus> findByPlanBatchNumber(@NonNull Integer planBatchNumber);
}
