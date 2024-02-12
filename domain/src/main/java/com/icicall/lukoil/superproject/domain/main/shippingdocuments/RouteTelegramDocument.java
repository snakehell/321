package com.icicall.lukoil.superproject.domain.main.shippingdocuments;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

import javax.persistence.Column;
import javax.persistence.DiscriminatorValue;
import javax.persistence.Entity;

/**
 * Маршрутное поручение (текст и атрибуты документа «Маршрутное поручение»).
 */
@Entity
@Audited
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@DiscriminatorValue("ROUTE_TELEGRAM")
public class RouteTelegramDocument extends DocumentText {

    /**
     * Номер маршрутного поручения.
     */
    @Column(name = "route_telegram_number")
    String routeTelegramNumber;

    /**
     * Признак компаундирования.
     */
    @Column(name = "compounding")
    Boolean compounding;

    @Override
    public Type getType() {
        return Type.ROUTE_TELEGRAM;
    }

    @Override
    public String getName() {
        return routeTelegramNumber;
    }
}
