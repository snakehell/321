package com.icicall.lukoil.superproject.application.paymentassignmentstatuses;

import com.icicall.lukoil.superproject.domain.main.paymentassignmentstatuses.PaymentAssignmentStatus;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PaymentAssignmentStatusService {
    PaymentAssignmentStatuses paymentAssignmentStatuses;

    public PaymentAssignmentStatus save(PaymentAssignmentStatus paymentAssignmentStatus) {
        return paymentAssignmentStatuses.add(paymentAssignmentStatus);
    }

    public Optional<PaymentAssignmentStatus> findByPlanBatchNumber(@NonNull Integer planBatchNumber) {
        return paymentAssignmentStatuses.findByPlanBatchNumber(planBatchNumber);
    }
}
