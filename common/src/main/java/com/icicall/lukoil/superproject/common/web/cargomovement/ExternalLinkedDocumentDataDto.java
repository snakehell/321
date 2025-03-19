package com.icicall.lukoil.superproject.common.web.cargomovement;

import lombok.Builder;
import lombok.Value;

import java.time.LocalDateTime;

@Value
@Builder
public class ExternalLinkedDocumentDataDto {

    /**
     * Дата и время получения последующих документов.
     */
    LocalDateTime documentsReceivedTimestamp;

    /**
     * Код документа.
     */
    String documentNumber;

    /**
     * Код позиции документа.
     */
    String documentPositionNumber;

    /**
     * Тип документа.
     */
    String documentType;

    /**
     * Автор.
     */
    String documentAuthor;
}
