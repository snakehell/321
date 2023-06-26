package com.icicall.lukoil.superproject.web.dictionaries.routes;

public class TariffSectionReorderException extends Exception {

    String message;

    public TariffSectionReorderException(String message) {
        super(message);
    }
}
