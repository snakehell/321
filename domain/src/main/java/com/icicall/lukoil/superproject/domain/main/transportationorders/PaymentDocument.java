package com.icicall.lukoil.superproject.domain.main.transportationorders;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Задание на платеж (текст и атрибуты документа «Задание на платеж»).
 */
@Entity
@Table(name = "payment_documents")
@Audited
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class PaymentDocument {
    /**
     * ID.
     */
    @Id
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    @EqualsAndHashCode.Include
    UUID id = UUID.randomUUID();

    /**
     * Заказ на транспортировку (ТН).
     */
    @ManyToOne
    @JoinColumn(name = "transportation_order_id", nullable = false)
    @NotNull
    TransportationOrder transportationOrder;

    /**
     * Тип документа.
     */
    @Column(name = "document_type")
    String documentType;

    /**
     * ID типа документа.
     */
    @Column(name = "document_type_id")
    Integer documentTypeId;

    /**
     * Дата начала действия тарифа.
     */
    @Column(name = "create_date")
    LocalDate createDate;

    /**
     * Дата начала действия тарифа.
     */
    @Column(name = "modified_date")
    LocalDate modifiedDate;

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
     * Поле с текстом документа.
     */
    @Column(name = "document_field")
    String documentField;

    /**
     * Текст документа.
     */
    @Column(name = "document_header_id", columnDefinition = "uuid")
    UUID documentHeaderId;
}
