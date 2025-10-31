package com.icicall.lukoil.superproject.common.web.utils;

/**
 * Используется для хранения и доступа к английским/русским наименованиям объектов.
 */
public record NameHolder(String name, String englishName) implements LocalizedNameProvider {

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String getEnglishName() {
        return englishName;
    }
}
