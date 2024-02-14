package com.icicall.lukoil.superproject.common.uploads.filescontent.tn;

import com.icicall.lukoil.superproject.common.uploads.FieldType;
import com.icicall.lukoil.superproject.common.uploads.TemplateField;
import com.icicall.lukoil.superproject.common.uploads.filescontent.UploadDocumentContentDto;
import lombok.AccessLevel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.FieldDefaults;
import lombok.experimental.FieldNameConstants;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Заказ на транспорт.
 * Содержит стоимость поставки и тариф по каждой транспортной услуге для каждого исполнителя (ОАО МН) на маршруте.
 */
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@FieldNameConstants
public class ServiceDto implements UploadDocumentContentDto {
    /**
     * ID.
     */
    @EqualsAndHashCode.Include
    UUID id = UUID.randomUUID();

    /**
     * Номер строки в файле.
     */
    Integer lineNumber;

    /**
     * Статус обработки.
     */
    Status processingStatus;

    /**
     * Время обработки.
     */
    LocalDateTime processingTimestamp;

    /**
     * Описание результата обработки.
     */
    String processingDescription;

    /**
     * ID заказа.
     * Поле ORDERID.
     */
    @TemplateField(Fields.orderId)
    String orderId;

    /**
     * Период транспортировки.
     * Поле DATEPER.
     */
    @TemplateField(value = Fields.period, type = FieldType.LOCAL_DATE)
    String period;

    /**
     * ID исполнителя на маршруте.
     * Поле AOMNID.
     */
    @TemplateField(Fields.serviceProviderId)
    String serviceProviderId;

    /**
     * Исполнитель на маршруте.
     * Поле AOMNNAME.
     */
    @TemplateField(Fields.serviceProvider)
    String serviceProvider;

    /**
     * Номер исполнителя на маршруте.
     * Поле AOMNORD.
     */
    @TemplateField(Fields.serviceProviderOrderNumber)
    String serviceProviderOrderNumber;

    /**
     * Номер услуги.
     * Поле SERVORD.
     */
    @TemplateField(Fields.serviceOrderNumber)
    String serviceOrderNumber;

    /**
     * ID транспортной услуги.
     * Поле SERVTYPEID.
     */
    @TemplateField(Fields.serviceTypeId)
    String serviceTypeId;

    /**
     * Транспортная услуга.
     * Поле SERVTYPE.
     */
    @TemplateField(Fields.serviceType)
    String serviceType;

    /**
     * Объем на приеме.
     * Поле INPUT.
     */
    @TemplateField(Fields.input)
    String input;

    /**
     * Объем на сдаче.
     * Поле OUTPUT.
     */
    @TemplateField(Fields.output)
    String output;

    /**
     * Потери на транспортной услуге.
     * Поле LOST.
     */
    @TemplateField(Fields.serviceLoss)
    String serviceLoss;

    /**
     * Норма потерь на транспортной услуге.
     * Поле LOSTNORM.
     */
    @TemplateField(Fields.serviceLossRate)
    String serviceLossRate;
}
