package com.icicall.lukoil.superproject.integration.paymentassignmentstatuses;

import com.icicall.ideal.integrator.importer.api.DtoMergeStrategy;
import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.lukoil.superproject.application.planbatches.PlanBatchService;
import com.icicall.lukoil.superproject.domain.main.paymentassignmentstatuses.PaymentAssignmentStatus;
import com.icicall.lukoil.superproject.domain.main.paymentassignmentstatuses.PaymentOrderStatus;
import com.icicall.lukoil.superproject.domain.main.planbatches.PlanBatch;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocument;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.ResourceBundle;

import static com.icicall.lukoil.superproject.integration.utils.MessageKeys.INCORRECT_PLAN_BATCH_NUMBER_FORMAT;
import static com.icicall.lukoil.superproject.integration.utils.MessageKeys.MISSING_PAYMENT_ASSIGNMENT;
import static com.icicall.lukoil.superproject.integration.utils.MessageKeys.MISSING_PAYMENT_ASSIGNMENT_DATE;
import static com.icicall.lukoil.superproject.integration.utils.MessageKeys.MISSING_PAYMENT_ASSIGNMENT_NUMBER;
import static com.icicall.lukoil.superproject.integration.utils.MessageKeys.MISSING_PLAN_BATCH;
import static com.icicall.lukoil.superproject.integration.utils.MessageKeys.PAYMENT_ASSIGNMENT_DELETED;
import static com.icicall.lukoil.superproject.integration.utils.MessageKeys.PLAN_BATCH_DELETED;
import static java.text.MessageFormat.format;

@Component
@Transactional
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PaymentAssignmentStatusMergeStrategy
        implements DtoMergeStrategy<PaymentAssignmentStatusDto, PaymentAssignmentStatus> {
    PlanBatchService planBatchService;
    ResourceBundle messagesBundle;

    @Override
    public void merge(PaymentAssignmentStatusDto dto,
                      PaymentAssignmentStatus entity,
                      Status.Builder<PaymentAssignmentStatus> status) {
        entity.setPaymentOrderStatus(convertToPaymentOrderStatus(dto.getPaymentOrderStatus()));

        Integer parsedPlanBatchNumber = parsePlanBatchNumber(dto.getPlanBatchNumber(), status);

        if (parsedPlanBatchNumber == null) {
            return;
        }

        Optional<PlanBatch> planBatchOpt = planBatchService.find(parsedPlanBatchNumber);
        if (planBatchOpt.isEmpty()) {
            status.addValidationError(PaymentAssignmentStatusDto.Fields.planBatchNumber,
                    format(messagesBundle.getString(MISSING_PLAN_BATCH),
                            dto.getPlanBatchNumber())
            );

            return;
        }

        var shippingDocument = planBatchOpt.get().getShippingDocument();
        if (shippingDocument == null) {
            status.addValidationError(PaymentAssignmentStatusDto.Fields.paymentOrderNumber,
                    format(messagesBundle.getString(MISSING_PAYMENT_ASSIGNMENT),
                            dto.getPlanBatchNumber()));
            return;
        }

        if (!isMatchedPaymentAssignment(dto, shippingDocument, status)) {
            return;
        }

        entity.setShippingDocument(shippingDocument);

        addWarningMessages(dto, shippingDocument, status);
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

    private boolean isMatchedPaymentAssignment(PaymentAssignmentStatusDto dto,
                                               ShippingDocument sd,
                                               Status.Builder<PaymentAssignmentStatus> status) {
        if (!dto.getPaymentOrderNumber().equals(sd.getPaymentAssignmentNumber())) {
            status.addValidationError(PaymentAssignmentStatusDto.Fields.paymentOrderNumber,
                    format(messagesBundle.getString(MISSING_PAYMENT_ASSIGNMENT_NUMBER),
                            dto.getPaymentOrderNumber(),
                            dto.getPlanBatchNumber()));
            return false;
        }

        if (!dto.getPaymentOrderDate().equals(sd.getPaymentAssignmentDate())) {
            status.addValidationError(PaymentAssignmentStatusDto.Fields.paymentOrderDate,
                    format(messagesBundle.getString(MISSING_PAYMENT_ASSIGNMENT_DATE),
                            dto.getPaymentOrderDate(),
                            dto.getPlanBatchNumber()));
            return false;
        }

        return true;
    }

    private void addWarningMessages(PaymentAssignmentStatusDto dto,
                                    ShippingDocument shippingDocument,
                                    Status.Builder<PaymentAssignmentStatus> status) {
        if (shippingDocument.isDeleted()) {
            status.addWarning(format(messagesBundle.getString(PLAN_BATCH_DELETED),
                    dto.getPlanBatchNumber()));
        }

        if (shippingDocument.getPlanBatch().isDeleted()) {
            status.addWarning(format(messagesBundle.getString(PAYMENT_ASSIGNMENT_DELETED),
                    dto.getPaymentOrderNumber()));
        }
    }

    private PaymentOrderStatus convertToPaymentOrderStatus(String paymentOrderStatus) {
        switch (paymentOrderStatus) {
            case "C" : {
                return PaymentOrderStatus.PAID;
            }
            case "S" : {
                return PaymentOrderStatus.REJECTED;
            }
            default:
                throw new IllegalArgumentException("Unexpected payment order status: " + paymentOrderStatus);
        }
    }
}
