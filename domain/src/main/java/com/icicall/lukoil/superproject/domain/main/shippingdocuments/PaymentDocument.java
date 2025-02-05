package com.icicall.lukoil.superproject.domain.main.shippingdocuments;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

import javax.persistence.Column;
import javax.persistence.DiscriminatorValue;
import javax.persistence.Entity;

/**
 * Задание на платеж (текст и атрибуты документа «Задание на платеж»).
 */
@Entity
@Audited
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@DiscriminatorValue("PAYMENT_ASSIGNMENT")
public class PaymentDocument extends DocumentText {
    /**
     * Код платежа Транснефти (внешний код).
     */
    @Column(name = "payment_code")
    String paymentCode;

    /**
     * Номер задания на платеж.
     */
    @Column(name = "payment_assignment_number")
    String paymentAssignmentNumber;

    /**
     * Порядковый номер задания на платеж.
     */
    @Column(name = "payment_assignment_order_number")
    Integer paymentAssignmentOrderNumber;

    /**
     * Порядковый номер листа задания на платеж.
     */
    @Column(name = "document_postfix")
    String documentPostfix;

    /**
     * Расчётный счёт.
     */
    @Column(name = "bank_account")
    String bankAccount;

    /**
     * Корреспондентский счёт.
     */
    @Column(name = "correspondent_account")
    String correspondentAccount;

    /**
     * Банковский идентификационный код (БИК).
     */
    @Column(name = "bic")
    String bic;

    /**
     * Признак изменения тарифов.
     */
    @Column(name = "tariff_changes")
    Boolean tariffChanges = false;

    @Override
    public Type getType() {
        return Type.PAYMENT_ASSIGNMENT;
    }

    @Override
    public String getName() {
        return String.format("%s/%s", paymentAssignmentNumber, documentPostfix);
    }
}
