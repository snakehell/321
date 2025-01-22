package com.icicall.lukoil.superproject.integration.transshipmentactsadditionalinfo;

import lombok.Value;

import java.time.LocalDate;

/**
 * Документ к акту слива, отгрузки и перевалки (СУПер).
 */
@Value
public class Document {
    /**
     * Тип.
     */
    String type;

    /**
     * Номер.
     */
    String number;

    /**
     * Дата.
     */
    LocalDate date;

    /**
     * Дата штампа.
     */
    LocalDate stampDate;

    /**
     * Количество документов.
     */
    Integer numberOfDocuments;
}
