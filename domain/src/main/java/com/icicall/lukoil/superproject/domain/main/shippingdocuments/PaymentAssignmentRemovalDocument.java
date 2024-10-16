package com.icicall.lukoil.superproject.domain.main.shippingdocuments;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

import javax.persistence.Column;
import javax.persistence.DiscriminatorValue;
import javax.persistence.Entity;

/**
 * Удаление задания на платеж (текст и атрибуты документа «Удаление задания на платеж»).
 */
@Entity
@Audited
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@DiscriminatorValue("PAYMENT_ASSIGNMENT_REMOVAL")
public class PaymentAssignmentRemovalDocument extends DocumentText {

    /**
     * Номер.
     */
    @Column(name = "number")
    String number;

    @Override
    public Type getType() {
        return Type.PAYMENT_ASSIGNMENT_REMOVAL;
    }

    @Override
    public String getName() {
        return number;
    }
}
