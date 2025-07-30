package com.icicall.lukoil.superproject.integration.messages;

import lombok.Value;
import lombok.experimental.FieldNameConstants;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.Instant;

/**
 * Возвращаемые статусы обработки передаваемых данных.
 */
@Value
@FieldNameConstants
public class ProcessingStatusMessageDto {
    /**
     * Идентификатор системы-получателя.
     */
    @NotBlank
    String systemReceiver;

    /**
     * Идентификатор системы-отправителя.
     */
    @NotBlank
    String systemSender;

    /**
     * GUID сообщения.
     */
    @NotBlank
    String messageGuid;

    /**
     * Метка времени отправки сообщения.
     */
    @NotNull
    Instant messageTimestamp;

    @NotNull
    DataFlow dataFlow;

    /**
     * Уникальный идентификатор документа.
     */
    @NotBlank
    String documentId;

    /**
     * Статус обработки документа (0 - успешно, иначе - код ошибки).
     */
    @NotNull
    Integer status;

    /**
     * Номер документа.
     */
    String documentNumber;

    /**
     * Cообщения об ошибках обработки в сериализованном виде (JSON).
     */
    String serializedErrorMessages;

    public enum DataFlow {
        /**
         * Справочник Танкеры.
         */
        TANKERS,

        /**
         * Акты слива, отгрузки и перевалки.
         */
        ACTS,

        /**
         * Акты инвентаризации.
         */
        INVENTORY_ACTS,

        /**
         * Дополнительные документы к актам слива, отгрузки и перевалки.
         */
        ACT_ADDITIONAL_DOCUMENTS,

        /**
         * Плановые партии.
         */
        PLAN_BATCHES,

        /**
         * Задания на платеж.
         */
        PAYMENT_ASSIGNMENTS,

        /**
         * Маршрутные поручения.
         */
        ROUTE_TELEGRAMS,

        /**
         * Фрахтовые расходы.
         */
        FREIGHT_COSTS,

        /**
         * Связь плановых партий.
         */
        PLAN_BATCHES_LINKS,

        /**
         * Тарифные участки.
         */
        TARIFF_SECTIONS,

        /**
         * Даты транспортных событий для отгрузок/актов отгрузки.
         */
        TRANSPORT_EVENT_DATES
    }
}
