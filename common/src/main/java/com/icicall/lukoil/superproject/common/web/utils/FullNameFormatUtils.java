package com.icicall.lukoil.superproject.common.web.utils;

import lombok.experimental.UtilityClass;

import java.util.Objects;
import java.util.stream.Stream;

import static java.util.stream.Collectors.joining;

@UtilityClass
public class FullNameFormatUtils {

    public String formatStartingWithInitials(String firstName, String middleName, String lastName) {
        return format(firstName, middleName, lastName, true);
    }

    public String formatEndingWithInitials(String firstName, String middleName, String lastName) {
        return format(firstName, middleName, lastName, false);
    }

    private String format(String firstName, String middleName, String lastName, boolean startWithInitials) {

        if (StringUtils.isBlank(firstName) && StringUtils.isBlank(middleName) && StringUtils.isBlank(lastName)) {
            return "";
        }

        String initials = extractInitials(firstName, middleName);

        return startWithInitials
                ? String.format("%s %s", initials, lastName)
                : String.format("%s %s", lastName, initials);
    }

    private String extractInitials(String firstName, String middleName) {
        return Stream.of(firstName, middleName)
                .filter(s -> !StringUtils.isBlank(s))
                .map(u -> u.charAt(0))
                .map(Objects::toString)
                .collect(joining(".", "", "."));
    }
}
