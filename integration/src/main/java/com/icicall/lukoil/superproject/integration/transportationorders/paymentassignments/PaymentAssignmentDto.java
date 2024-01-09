package com.icicall.lukoil.superproject.integration.transportationorders.paymentassignments;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collection;

/**
 * Задания на платеж (СУПер).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentAssignmentDto {
    /**
     * Уникальный идентификатор задания на платеж.
     */
    String id;

    /**
     * Номер задания на платеж.
     */
    String number;

    /**
     * Дата задания на платеж.
     */
    LocalDate date;

    /**
     * Номер маршрутного поручения.
     */
    String routeTelegram;

    /**
     * Дата маршрутного поручения.
     */
    LocalDate routeTelegramDate;

    /**
     * Идентификатор плановой партии.
     */
    String planBatchCode;

    /**
     * Код материала (код продукта справочника КССС «Продукты»).
     */
    String materialCode;

    /**
     * Количество в конце трубы (сдача).
     */
    BigDecimal quantityOut;

    /**
     * Количество в начале трубы (прием).
     */
    BigDecimal quantityIn;

    /**
     * Единица измерения (код единицы измерения справочника КССС «Единицы измерения»).
     */
    String uomCode;

    /**
     * Код маршрута.
     */
    String routeCode;

    /**
     * Период транспортировки (последнее число месяца).
     */
    LocalDate shippingPeriod;

    /**
     * Реестровый номер MM-контракта (договор с поставщиком услуг транспортировки,
     * код контракта справочника ИСУ Лукойл «Контракты»).
     */
    String purchaseContractRegistryNumber;

    /**
     * Заказ в АК Транснефть (внешний номер).
     */
    String transportationOrderExternalCode;

    /**
     * Признак компаундирование.
     * true - компаундирование
     */
    Boolean compoundSign;

    /**
     * Узел места отправки.
     */
    String departurePointCode;

    /**
     * Узел места назначения.
     */
    String destinationPointCode;

    /**
     * Позиции задания на платеж.
     */
    Collection<PaymentAssignmentPositionDto> positions;

    /**
     * Тексты листов задания на платеж.
     */
    Collection<PaymentDocumentDto> paymentDocuments;
}
