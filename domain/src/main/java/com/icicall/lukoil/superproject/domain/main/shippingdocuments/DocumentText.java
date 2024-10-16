package com.icicall.lukoil.superproject.domain.main.shippingdocuments;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

import javax.persistence.Column;
import javax.persistence.DiscriminatorColumn;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Inheritance;
import javax.persistence.InheritanceType;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Тексты документов (текст и атрибуты).
 */
@Entity
@Table(name = "shipping_document_texts")
@Audited
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "type")
public abstract class DocumentText {
    /**
     * ID.
     */
    @Id
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    @EqualsAndHashCode.Include
    UUID id = UUID.randomUUID();

    /**
     * Документ на транспортировку (ТН).
     */
    @ManyToOne
    @JoinColumn(name = "shipping_document_id", nullable = false)
    @NotNull
    ShippingDocument shippingDocument;

    /**
     * ID типа документа.
     */
    @Column(name = "document_type_id")
    Integer documentTypeId;

    /**
     * Тип документа.
     */
    @Column(name = "document_type")
    String documentType;

    /**
     * Поле с текстом документа.
     */
    @Column(name = "document_field")
    String documentField;

    /**
     * Дата создания.
     */
    @Column(name = "create_date")
    LocalDate createDate;

    /**
     * Дата изменения.
     */
    @Column(name = "modified_date")
    LocalDate modifiedDate;

    /**
     * Текст документа.
     */
    @Column(name = "document_header_id", columnDefinition = "uuid")
    UUID documentHeaderId;

    public abstract Type getType();

    public abstract String getName();

    public enum Type {
        /**
         * Задание на платеж.
         */
        PAYMENT_ASSIGNMENT,
        /**
         * Маршрутное поручение.
         */
        ROUTE_TELEGRAM,
        /**
         * Закрытие/корректировка маршрутного поручения.
         */
        ROUTE_TELEGRAM_CORRECTION,
        /**
         * Удаление заказа.
         */
        ORDER_REMOVAL,
        /**
         * Удаление задания на платеж.
         */
        PAYMENT_ASSIGNMENT_REMOVAL
    }
}
