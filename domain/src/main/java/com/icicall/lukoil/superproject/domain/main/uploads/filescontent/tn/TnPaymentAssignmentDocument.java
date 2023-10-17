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
 * Задание на платеж.
 * Содержит текст документа «Задание на платеж» в формате ASCII и атрибуты документа.
 */
@Entity
@Table(name = "tn_payment_assignment_documents")
@DiscriminatorValue(TnPaymentAssignmentDocument.TYPE)
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)
@ToString
public class TnPaymentAssignmentDocument extends UploadDocumentContent {

    static final String TYPE = "TN_PAYMENT_DOCUMENT";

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

    /**
     * Код задания на платеж.
     * Поле ZPCODE.
     */
    @Column(name = "ZPCODE")
    String paymentAssignmentCode;

    /**
     * Номер задания на платеж.
     * Поле ZPPAYNUM.
     */
    @Column(name = "ZPPAYNUM")
    String paymentAssignmentNumber;

    /**
     * Порядковый номер ЗП.
     * Поле ZPORDNUM.
     */
    @Column(name = "ZPORDNUM")
    String paymentAssignmentOrderNumber;

    /**
     * Поле с текстом документа.
     */
    @Column(name = "document_text")
    String text;
}
