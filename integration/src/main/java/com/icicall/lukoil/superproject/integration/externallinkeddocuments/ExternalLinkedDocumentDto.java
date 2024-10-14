package com.icicall.lukoil.superproject.integration.externallinkeddocuments;

import lombok.Value;
import lombok.experimental.FieldNameConstants;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;

/**
 * Последующий документ.
 */
@Value
@FieldNameConstants
public class ExternalLinkedDocumentDto {
    /**
     * Системный номер документа (SAP S/4), для которого передается поток.
     */
    @NotBlank(message = "Системный номер документа, для которого передается поток, не указан")
    String documentNumberPrev;

    /**
     * Системный номер документа (SAP S/4).
     */
    @NotBlank(message = "Системный номер документа не указан")
    String documentNumber;

    /**
     * Системный номер позиции документа (SAP S/4).
     */
    String documentNumberPos;

    /**
     * ID последующего документа (СУПер-Т).
     */
    String documentId;

    /**
     * Внешний номер документа.
     */
    @NotBlank(message = "Внешний номер документа не указан")
    String documentExtNumber;

    /**
     * Тип документа.
     */
    @NotBlank(message = "Тип документа не указан")
    String documentType;

    /**
     * Дата документа.
     */
    LocalDate documentDate;

    /**
     * Дата ввода документа.
     */
    @NotNull(message = "Дата ввода документа не указана")
    LocalDate documentCreationDate;

    /**
     * ФИО пользователя, создавшего документ.
     */
    @NotBlank(message = "ФИО пользователя, создавшего документ, не указан")
    String documentAuthor;
}
