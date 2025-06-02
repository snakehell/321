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
 * Сверка МП.
 * Содержит данные по заявленным и отгруженным объемам МП накопленным итогом на дату.
 */
@Entity
@Table(name = "tn_route_telegram_reconciliations")
@DiscriminatorValue(TnRouteTelegramReconciliation.TYPE)
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)
@ToString
public class TnRouteTelegramReconciliation extends UploadDocumentContent {

    static final String TYPE = "TN_ROUTE_TELEGRAM_RECONCILIATION";

    /**
     * Дата отчета.
     * Поле в заголовочной части.
     */
    @Column(name = "report_date")
    String reportDate;

    /**
     * Номер МП.
     * Поле Номер_МП/НП_Номер_МП.
     */
    @Column(name = "route_telegram")
    String routeTelegram;

    /**
     * Статус МП.
     * Поле Сост_МП/ЗП.
     */
    @Column(name = "route_telegram_status")
    String routeTelegramStatus;

    /**
     * Дата МП.
     * Поле ДТ_Созд_МП.
     */
    @Column(name = "route_telegram_date")
    String routeTelegramDate;

    /**
     * Оформленный объем МП.
     * Поле С_Оф_МП.
     */
    @Column(name = "allocated_mass")
    String allocatedMass;

    /**
     * Отгруженный объем МП.
     * Поле С_Факт_МП/НП_Масса_Акт.
     */
    @Column(name = "actual_mass")
    String actualMass;

    /**
     * Номер акта приема.
     * Поле НП_Номер_акта.
     */
    @Column(name = "receipt_act_number")
    String receiptActNumber;

    /**
     * Дата акта приема.
     * Поле НП_Дата_акта.
     */
    @Column(name = "receipt_act_date")
    String receiptActDate;

    /**
     * Остаток.
     * Поле С_Ост.
     */
    @Column(name = "remain")
    String remain;
}
