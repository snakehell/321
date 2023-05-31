package com.icicall.lukoil.superproject.integration.notifications;

import com.icicall.lukoil.superproject.integration.common.DocumentStatus;
import com.icicall.lukoil.superproject.integration.common.TransferDto;
import com.icicall.lukoil.superproject.integration.config.RabbitConfig;

import java.util.Collection;

public class CustomCargoDeclarationProcessingStatusEvent extends TransferQueueMessage<Collection<DocumentStatus>> {

    public CustomCargoDeclarationProcessingStatusEvent(TransferDto<Collection<DocumentStatus>> transferDto) {
        super(transferDto);
    }

    @Override
    String getQueueName() {
        return RabbitConfig.CUSTOM_CARGO_DECLARATION_PROCESSING_STATUSES_QUEUE;
    }
}
