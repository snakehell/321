package com.icicall.lukoil.superproject.integration.common;

import lombok.Builder;
import lombok.Value;

import java.time.Instant;
import java.util.Collection;

@Value
@Builder
public class TransferDto<T> {
    /**
     * Идентификатор системы-получателя.
     */
    Collection<String> systemReceivers;

    /**
     * Идентификатор системы-отправителя.
     */
    String systemSender;

    /**
     * GUID сообщения.
     */
    String messageGuid;

    /**
     * Метка времени отправки сообщения.
     */
    Instant messageTimestamp;

    T exportObject;
}
