package com.icicall.lukoil.superproject.web.transshipmentacts.processing.uploads;

import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.Optional;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
class UploadUtils {
    static boolean extractBoolean(String value, boolean defaultValue) {
        return Optional.ofNullable(value)
                .map(StringUtils::strip)
                .map(Boolean::parseBoolean)
                .orElse(defaultValue);
    }
}
