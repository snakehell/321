package com.icicall.lukoil.superproject.db.converters;

import com.icicall.lukoil.superproject.common.web.enums.PaymentOrderStatus;
import org.jooq.impl.EnumConverter;

public class PaymentOrderStatusConverter extends EnumConverter<String, PaymentOrderStatus> {

    public PaymentOrderStatusConverter() {
        super(String.class, PaymentOrderStatus.class);
    }
}
