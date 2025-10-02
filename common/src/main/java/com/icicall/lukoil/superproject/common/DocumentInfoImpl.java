package com.icicall.lukoil.superproject.common;

import java.time.LocalDate;

public record DocumentInfoImpl(String number, LocalDate date) implements DocumentInfo {
    @Override
    public String getNumber() {
        return number;
    }

    @Override
    public LocalDate getDate() {
        return date;
    }
}
