package com.icicall.lukoil.superproject.common.web.utils;

import lombok.experimental.UtilityClass;

import java.util.Objects;
import java.util.StringJoiner;
import java.util.stream.Stream;

import static java.util.stream.Collectors.joining;

@UtilityClass
public class FullNameFormatUtils {

    public String formatStartingWithReferName(String referName, String firstName, String lastName) {
        if (StringUtils.isBlank(referName) && StringUtils.isBlank(firstName) && StringUtils.isBlank(lastName)) {
            return "";
        }

        StringJoiner formattedName = new StringJoiner(". ");

        if (!StringUtils.isBlank(referName)) {
            formattedName.add(referName);
        }

        if (!StringUtils.isBlank(firstName)) {
            formattedName.add(Objects.toString(firstName.charAt(0)));
        }

        if (!StringUtils.isBlank(lastName)) {
            formattedName.add(lastName);
        }

        return formattedName.toString();
    }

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
