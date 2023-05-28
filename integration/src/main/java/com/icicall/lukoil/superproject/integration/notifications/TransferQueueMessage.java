package com.icicall.lukoil.superproject.integration.notifications;

import com.icicall.lukoil.superproject.integration.common.TransferDto;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import javax.validation.constraints.NotNull;

/**
 * Событие о передаче статуса обработки.
 */
@AllArgsConstructor
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public abstract class TransferQueueMessage<T> {

    TransferDto<T> transferDto;

    @NotNull
    abstract String getQueueName();
}
