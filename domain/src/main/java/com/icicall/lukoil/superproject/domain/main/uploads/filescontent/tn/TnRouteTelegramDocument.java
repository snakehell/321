package com.icicall.lukoil.superproject.domain.main.uploads.filescontent.tn;

import com.icicall.lukoil.superproject.domain.main.uploads.filescontent.UploadDocumentContent;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.FieldDefaults;

import javax.persistence.Column;
import javax.persistence.DiscriminatorValue;
import javax.persistence.Entity;
import javax.persistence.Table;

/**
 * Маршрутное поручение.
 * Содержит текст документа «Маршрутное поручение» в формате ASCII и атрибуты документа.
 */
@Entity
@Table(name = "tn_route_telegram_documents")
@DiscriminatorValue(TnRouteTelegramDocument.TYPE)
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)
@ToString
public class TnRouteTelegramDocument extends UploadDocumentContent {

    static final String TYPE = "TN_MPDOC";

    /**
     * ID заказа.
     * Поле ORDERID.
     */
    @Column(name = "ORDERID")
    String orderId;

    /**
     * ID типа документа.
     * Поле TYPEDOCID.
     */
    @Column(name = "TYPEDOCID")
    String documentTypeId;

    /**
     * Тип документа.
     * Поле TYPEDOC.
     */
    @Column(name = "TYPEDOC")
    String documentType;

    /**
     * Поле с текстом документа.
     * Поле DOCUMENT.
     */
    @Column(name = "DOCUMENT")
    String documentField;

    /**
     * Текст документа.
     * Данные FPT.
     */
    @Column(name = "document_text")
    String text;

    /**
     * Дата создания.
     * Поле CREADATE.
     */
    @Column(name = "CREADATE")
    String createDate;

    /**
     * Дата изменения.
     * Поле MODIDATE.
     */
    @Column(name = "MODIDATE")
    String changeDate;
}
