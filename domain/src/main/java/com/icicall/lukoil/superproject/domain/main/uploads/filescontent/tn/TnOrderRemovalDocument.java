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
 * Удаление заказа, задания на платеж.
 * Содержит тексты документов «Удаление заказа», «Удаление задания на платеж».
 */
@Entity
@Table(name = "tn_order_removal_documents")
@DiscriminatorValue(TnOrderRemovalDocument.TYPE)
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)
@ToString
public class TnOrderRemovalDocument extends UploadDocumentContent {
    //TODO: refactor type
    static final String TYPE = "TN_REMOV";

    /**
     * Номер.
     */
    @Column(name = "number")
    String number;

    /**
     * Текст документа.
     * Данные txt.
     */
    @Column(name = "document_text")
    String text;
}
