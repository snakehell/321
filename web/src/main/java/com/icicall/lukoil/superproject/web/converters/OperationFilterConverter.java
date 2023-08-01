package com.icicall.lukoil.superproject.web.converters;

import com.icicall.ideal.portal.spring.core.account.converters.WorkplaceFilterConverter;
import com.icicall.lukoil.superproject.common.web.cargomovement.Operation;
import org.springframework.stereotype.Component;

@Component
public class OperationFilterConverter implements WorkplaceFilterConverter<Operation> {

    @Override
    public String convertToRaw(Operation type) {
        return type != null
                ? type.name()
                : null;
    }

    @Override
    public Operation convertToValue(String name) {
        return name != null
                ? Operation.valueOf(name)
                : null;
    }
}
