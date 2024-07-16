package com.icicall.lukoil.superproject.web.converters;

import com.icicall.ideal.portal.spring.core.account.converters.WorkplaceFilterConverter;
import com.icicall.lukoil.superproject.common.web.enums.PaymentOrderStatus;
import org.springframework.stereotype.Component;

@Component
public class PaymentOrderStatusFilterConverter implements WorkplaceFilterConverter<PaymentOrderStatus> {
    @Override
    public String convertToRaw(PaymentOrderStatus status) {
        return status != null
                ? status.name()
                : null;
    }

    @Override
    public PaymentOrderStatus convertToValue(String name) {
        return name != null
                ? PaymentOrderStatus.valueOf(name)
                : null;
    }
}
