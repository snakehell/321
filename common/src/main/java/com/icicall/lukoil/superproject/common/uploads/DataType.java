package com.icicall.lukoil.superproject.common.uploads;

import com.icicall.lukoil.superproject.common.uploads.filescontent.ServicePaymentDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.UploadDocumentContentDto;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public enum DataType {
    /**
     * Заказ на транспорт.
     * Содержит описание электронной карточки заказа.
     */
    TN_ORDERS(UploadDocumentContentDto.class),

    /**
     * Тарифные участки маршрута к МП.
     * Содержит описание тарифных участков маршрута.
     */
    TN_TARIFF_SECTIONS(UploadDocumentContentDto.class),

    /**
     * Раскладка по сервисным участкам, плановый объем.
     * Содержит описание маршрута поставки с перечнем исполнителей (ОАО МН) на маршруте, плановыми объемами
     * транспортировки по каждому исполнителю в разрезе транспортных услуг.
     */
    TN_SERVICE(UploadDocumentContentDto.class),

    /**
     * Платежи по сервисным участкам, плановая тарифная выручка.
     * Содержит стоимость поставки и тариф по каждой транспортной услуге для каждого исполнителя (ОАО МН) на маршруте.
     */
    TN_SERVICE_PAYMENTS(ServicePaymentDto.class),

    /**
     * Задание на платеж.
     * Содержит текст документа «Задание на платеж» в формате ASCII и атрибуты документа.
     */
    TN_PAYMENT_DOCUMENT(UploadDocumentContentDto.class),

    /**
     * Маршрутное поручение.
     * Содержит текст документа «Маршрутное поручение» в формате ASCII и атрибуты документа.
     */
    TN_MPDOC(UploadDocumentContentDto.class),

    /**
     * Полный перечень всех участков маршрута с тарифами транспортировки нефти.
     */
    TN_TARIFF_CATALOG(UploadDocumentContentDto.class);

    Class<? extends UploadDocumentContentDto> clazz;
}
