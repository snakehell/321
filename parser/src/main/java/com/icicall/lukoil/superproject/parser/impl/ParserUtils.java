package com.icicall.lukoil.superproject.parser.impl;

import lombok.experimental.UtilityClass;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Collection;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@UtilityClass
@Slf4j
class ParserUtils {
    Optional<String> extractText(String pattern, int group, String text) {
        return Optional.of(pattern)
                .map(p -> findInText(pattern, group, text))
                .filter(StringUtils::hasText)
                .map(StringUtils::trimWhitespace);
    }

    String findInText(String pattern, int group, String text) {
        Pattern p = Pattern.compile(pattern);
        Matcher m = p.matcher(text);
        if (m.find()) {
            return m.group(group);
        }
        return null;
    }

    String tryFormatDate(String text, Collection<String> datePatterns, Locale locale) {
        if (StringUtils.hasText(text)) {
            for (String datePattern : datePatterns) {
                try {
                    LocalDate converted = LocalDate.parse(text.strip().toLowerCase(),
                            DateTimeFormatter.ofPattern(datePattern).withLocale(locale));
                    if (converted != null) {
                        return converted.toString();
                    }
                } catch (Exception e) {
                    log.debug("Wrong date format {} for text {}", datePattern, text);
                }
            }
        }
        return text;
    }

    String cleanUp(String source) {
        if (StringUtils.hasText(source)) {
            return source.strip()
                    .replaceAll("\u0000", "");
        } else {
            return null;
        }
    }
}
