package com.icicall.lukoil.superproject.integration.paymentassignmentstatuses;

import lombok.Value;
import lombok.experimental.FieldNameConstants;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.Instant;
import java.time.LocalDate;

/**
 * Данные по оплате ЗП.
 */
@Value
@FieldNameConstants
public class PaymentAssignmentStatusDto {
    /**
     * Идентификатор системы-получателя.
     */
    @NotBlank(message = "Идентификатор системы-получателя не указан")
    String systemReceiver;

    /**
     * Идентификатор системы-отправителя.
     */
    @NotBlank(message = "Идентификатор системы-отправителя не указан")
    String systemSender;

    /**
     * GUID сообщения.
     */
    @NotBlank(message = "GUID сообщения не указан")
    String messageGuid;

    /**
     * Метка времени отправки сообщения.
     */
    @NotNull(message = "Метка времени отправки сообщения не указана")
    Instant messageTimestamp;

    /**
     * Номер задания на платеж.
     */
    @NotNull(message = "Номер задания на платеж не указан")
    String paymentOrderNumber;

    /**
     * Дата задания на платеж.
     */
    @NotNull(message = "Дата задания на платеж не указана")
    LocalDate paymentOrderDate;

    /**
     * Статус оплаты.
     */
    @NotNull(message = "Статус оплаты не указан")
    String paymentOrderStatus;

    /**
     * Номер плановой партии.
     */
    @NotNull(message = "Номер плановой партии не указан")
    String planBatchNumber;
}
