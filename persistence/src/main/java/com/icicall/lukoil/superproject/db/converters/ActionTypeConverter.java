package com.icicall.lukoil.superproject.db.converters;

import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import org.jooq.impl.EnumConverter;

public class ActionTypeConverter extends EnumConverter<String, ActionType> {
    public ActionTypeConverter() {
        super(String.class, ActionType.class);
    }
}
