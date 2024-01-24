package com.icicall.lukoil.superproject.domain.main.transportationorders;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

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
public class RouteTelegramDocument extends Document {

    @Override
    public Type getType() {
        return Type.ROUTE_TELEGRAM;
    }
}
