package com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts;

/**
 * Типы доп.документов к актам слива, отгрузки и перевалки.
 */
public enum AdditionalDocumentType {
    /**
     * Поручение на погрузку.
     */
    LOADING_ORDER,

    /**
     * Отчет РОСИНСПЕКТОРАТА.
     */
    RU_INSPECTORATE_REPORT,

    /**
     * Сертификат качества.
     */
    QUALITY_CERTIFICATE,

    /**
     * Дата штампа для погрузочного поручения.
     */
    CARGO_MANIFEST_STAMP_DATE,

    /**
     * Сертификат происхождения.
     */
    CERTIFICATE_OF_ORIGIN
}
