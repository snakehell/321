package com.icicall.lukoil.superproject.common.web.utils;

import java.util.Locale;
import java.util.Map;
import java.util.function.Function;

public interface LocalizedNameProvider {

    String getName();

    String getEnglishName();

    Map<String, Function<LocalizedNameProvider, String>> NAME_RESOLUTION_RULES = Map.of(
            "en", resolveEnglishName(),
            "ru", resolveRussianName());

    default String getLocalizedName(Locale locale) {
        return NAME_RESOLUTION_RULES
                .getOrDefault(locale.getLanguage(), LocalizedNameProvider.resolveRussianName())
                .apply(this);
    }

    private static Function<LocalizedNameProvider, String> resolveEnglishName() {
        return np -> firstNonBlank(np.getEnglishName(), np.getName());
    }

    private static Function<LocalizedNameProvider, String> resolveRussianName() {
        return np -> firstNonBlank(np.getName(), np.getEnglishName());
    }

    private static String firstNonBlank(String primary, String fallback) {
        return !StringUtils.isBlank(primary)
                ? primary
                : fallback;
    }
}
