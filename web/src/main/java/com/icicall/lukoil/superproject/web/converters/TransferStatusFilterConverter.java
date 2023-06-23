package com.icicall.lukoil.superproject.web.converters;

import com.icicall.ideal.portal.spring.core.account.converters.WorkplaceFilterConverter;
import com.icicall.lukoil.superproject.common.web.cargomovement.TransferStatus;
import org.springframework.stereotype.Component;

@Component
public class TransferStatusFilterConverter implements WorkplaceFilterConverter<TransferStatus> {

    @Override
    public String convertToRaw(TransferStatus status) {
        return status != null
                ? status.name()
                : null;
    }

    @Override
    public TransferStatus convertToValue(String name) {
        return name != null
                ? TransferStatus.valueOf(name)
                : null;
    }
}
