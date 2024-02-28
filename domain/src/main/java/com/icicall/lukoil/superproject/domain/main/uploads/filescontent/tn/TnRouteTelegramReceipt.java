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
 * Справка по поставке нефтепродуктов в пункты назначения по МП.
 * Содержит сводку с актами слива из трубы в конечных пунктах транспортировки.
 */
@Entity
@Table(name = "tn_route_telegram_receipts")
@DiscriminatorValue(TnRouteTelegramReceipt.TYPE)
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)
@ToString
public class TnRouteTelegramReceipt extends UploadDocumentContent {

    static final String TYPE = "TN_ROUTE_TELEGRAM_RECEIPTS";

    /**
     * НПЗ-производитель.
     * Поле НП_НПЗ.
     */
    @Column(name = "producer")
    String producer;

    /**
     * Пункт отправления.
     * Поле НП_П_Псп.
     */
    @Column(name = "departure_point")
    String departurePoint;

    /**
     * Пункт назначения.
     * Поле НП_С_ПСП.
     */
    @Column(name = "destination_point")
    String destinationPoint;

    /**
     * Номер МП.
     * Поле НП_Номер_МП.
     */
    @Column(name = "route_telegram")
    String routeTelegram;

    /**
     * Номер акта.
     * Поле НП_Номер_акта.
     */
    @Column(name = "receipt_act_number")
    String receiptActNumber;

    /**
     * Дата акта.
     * Поле НП_Дата_акта.
     */
    @Column(name = "receipt_act_date")
    String receiptActDate;

    /**
     * Марка НП.
     * Поле НП_Нефтепродукт.
     */
    @Column(name = "material_technical_resource")
    String materialTechnicalResource;

    /**
     * Сдано в Пункте назначения (Масса, кг).
     * Поле НП_Масса_Акт.
     */
    @Column(name = "value")
    String value;

    /**
     * Грузоотправитель.
     * Поле НП_Гро.
     */
    @Column(name = "consignor")
    String consignor;

    /**
     * Дата отчета.
     * Поле в заголовочной части.
     */
    @Column(name = "report_date")
    String reportDate;
}
