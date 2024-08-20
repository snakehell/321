package com.icicall.lukoil.superproject.integration.paymentassignmentstatuses;

import com.icicall.ideal.integrator.importer.api.EntitySearchStrategy;
import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.lukoil.superproject.application.paymentassignmentstatuses.PaymentAssignmentStatusService;
import com.icicall.lukoil.superproject.domain.main.paymentassignmentstatuses.PaymentAssignmentStatus;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.ResourceBundle;

import static com.icicall.lukoil.superproject.integration.utils.MessageKeys.INCORRECT_PLAN_BATCH_NUMBER_FORMAT;
import static java.text.MessageFormat.format;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PaymentAssignmentStatusSearchStrategy
        implements EntitySearchStrategy<PaymentAssignmentStatusDto, PaymentAssignmentStatus> {
    PaymentAssignmentStatusService service;
    ResourceBundle messagesBundle;

    @Override
    public PaymentAssignmentStatus findCorrespondingEntity(PaymentAssignmentStatusDto dto,
                                                           Status.Builder<PaymentAssignmentStatus> status) {
        return Optional.ofNullable(parsePlanBatchNumber(dto.getPlanBatchNumber(), status))
                .flatMap(service::findByPlanBatchNumber)
                .orElse(null);
    }

    private Integer parsePlanBatchNumber(String planBatchNumber, Status.Builder<PaymentAssignmentStatus> status) {
        try {
            return Integer.parseInt(planBatchNumber);
        } catch (NumberFormatException nfe) {
            status.addValidationError(PaymentAssignmentStatusDto.Fields.planBatchNumber,
                    format(messagesBundle.getString(INCORRECT_PLAN_BATCH_NUMBER_FORMAT),
                            planBatchNumber)
            );

            return null;
        }
    }
}
