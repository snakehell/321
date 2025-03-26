package com.icicall.lukoil.superproject.common.web.utils;

import lombok.NonNull;

import java.util.Locale;

public interface LocalizedNameProvider {

    String getName();

    String getEnglishName();

    default String getLocalizedName(@NonNull Locale locale) {
        return getLocalizedName(locale.getLanguage().toLowerCase());
    }

    default String getLocalizedName(@NonNull String language) {
        return Locale.ENGLISH.getLanguage().equalsIgnoreCase(language)
                ? StringUtils.firstNonBlank(getEnglishName(), getName())
                : StringUtils.firstNonBlank(getName(), getEnglishName());
    }
}
