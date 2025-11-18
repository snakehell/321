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
 * Доп. МП.
 * Содержит текст документа «Доп. МП».
 */
@Entity
@Table(name = "tn_route_telegram_correction_documents")
@DiscriminatorValue(TnRouteTelegramCorrectionDocument.TYPE)
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)
@ToString
public class TnRouteTelegramCorrectionDocument extends UploadDocumentContent {

    static final String TYPE = "TN_DOP_MP";

    /**
     * Номер.
     */
    @Column(name = "number")
    String number;

    /**
     * Дата создания.
     */
    @Column(name = "create_date")
    String createDate;

    /**
     * Номер МП.
     */
    @Column(name = "route_telegram_number")
    String routeTelegramNumber;

    /**
     * Дата МП.
     */
    @Column(name = "route_telegram_date")
    String routeTelegramDate;

    /**
     * Текст документа.
     * Данные txt.
     */
    @Column(name = "document_text")
    String text;
}
