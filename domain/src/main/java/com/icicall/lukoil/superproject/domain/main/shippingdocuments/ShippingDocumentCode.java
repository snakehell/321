package com.icicall.lukoil.superproject.domain.main.shippingdocuments;

import com.icicall.lukoil.superproject.domain.main.utils.AudClass;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.UUID;

/**
 * Коды для документов на транспортировку.
 */
@Entity
@Table(name = "shipping_document_codes")
@Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
@AudClass(technical = true)
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class ShippingDocumentCode {
    /**
     * ID.
     */
    @Id
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    @EqualsAndHashCode.Include
    UUID id = UUID.randomUUID();

    /**
     * Документ на транспортировку.
     */
    @ManyToOne
    @JoinColumn(name = "shipping_document_id", nullable = false)
    @NotNull
    ShippingDocument shippingDocument;

    /**
     * Тип кода.
     */
    @Column(name = "code_type", nullable = false)
    @Enumerated(EnumType.STRING)
    @NotNull
    EntityCodeType codeType;

    /**
     * Атрибут/доп.идентификатор.
     */
    @Column(name = "property")
    String property;

    /**
     * Значение кода.
     */
    @Column(name = "value", nullable = false)
    @NotBlank
    String value;

    public enum EntityCodeType {
        PAYMENT_ASSIGNMENT
    }
}
