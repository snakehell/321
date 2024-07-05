package com.icicall.lukoil.superproject.integration.notifications;

import com.icicall.lukoil.superproject.integration.common.DocumentStatus;
import com.icicall.lukoil.superproject.integration.common.TransferDto;
import com.icicall.lukoil.superproject.integration.config.RabbitConfig;

import java.util.Collection;

public class PaymentAssignmentStatusProcessingStatusEvent extends TransferQueueMessage<Collection<DocumentStatus>> {

    public PaymentAssignmentStatusProcessingStatusEvent(TransferDto<Collection<DocumentStatus>> transferDto) {
        super(transferDto);
    }

    @Override
    String getQueueName() {
        return RabbitConfig.PAYMENT_ASSIGNMENT_STATUSES_PROCESSING_STATUSES_QUEUE;
    }
}
