package com.icicall.lukoil.superproject.integration.notifications;

import com.icicall.lukoil.superproject.integration.common.DocumentStatus;
import com.icicall.lukoil.superproject.integration.common.TransferDto;
import com.icicall.lukoil.superproject.integration.config.RabbitConfig;

import java.util.Collection;

public class ContractProcessingStatusEvent extends TransferQueueMessage<Collection<DocumentStatus>> {

    public ContractProcessingStatusEvent(TransferDto<Collection<DocumentStatus>> transferDto) {
        super(transferDto);
    }

    @Override
    public String getQueueName() {
        return RabbitConfig.CONTRACT_PROCESSING_STATUSES_QUEUE;
    }
}
