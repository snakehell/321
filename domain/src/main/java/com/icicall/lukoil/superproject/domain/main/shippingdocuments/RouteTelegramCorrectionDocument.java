package com.icicall.lukoil.superproject.domain.main.shippingdocuments;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

import javax.persistence.Column;
import javax.persistence.DiscriminatorValue;
import javax.persistence.Entity;

/**
 * Доп. МП (текст и атрибуты документа «Доп. МП»).
 */
@Entity
@Audited
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@DiscriminatorValue("ROUTE_TELEGRAM_CORRECTION")
public class RouteTelegramCorrectionDocument extends DocumentText {

    /**
     * Номер.
     */
    @Column(name = "number")
    String number;

    @Override
    public Type getType() {
        return Type.ROUTE_TELEGRAM_CORRECTION;
    }

    @Override
    public String getName() {
        return number;
    }
}
