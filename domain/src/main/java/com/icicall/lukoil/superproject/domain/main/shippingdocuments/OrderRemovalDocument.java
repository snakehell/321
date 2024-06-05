package com.icicall.lukoil.superproject.domain.main.shippingdocuments;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

import javax.persistence.Column;
import javax.persistence.DiscriminatorValue;
import javax.persistence.Entity;

/**
 * Удаление заказа (текст и атрибуты документа «Удаление заказа»).
 */
@Entity
@Audited
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@DiscriminatorValue("ORDER_REMOVAL")
public class OrderRemovalDocument extends DocumentText {

    /**
     * Номер.
     */
    @Column(name = "number")
    String number;

    @Override
    public Type getType() {
        return Type.ORDER_REMOVAL;
    }

    @Override
    public String getName() {
        return number;
    }
}
