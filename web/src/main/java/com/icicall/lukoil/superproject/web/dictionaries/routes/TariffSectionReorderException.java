package com.icicall.lukoil.superproject.web.dictionaries.routes;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TariffSectionReorderException extends Exception {

    @Getter
    String message;

    public TariffSectionReorderException(String message) {
        super();
        this.message = message;
    }
}
