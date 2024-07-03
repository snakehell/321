package com.icicall.lukoil.superproject.common.web.utils;

import lombok.experimental.UtilityClass;

import java.util.Arrays;
import java.util.List;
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

    public String formatEndingWithInitials(String fullName) {
        if (StringUtils.isBlank(fullName)) {
            return "";
        }

        List<String> separateWords = Arrays.asList(fullName.split(" "));

        if (separateWords.size() == 1) {
            return separateWords.get(0);
        }

        String lastName = separateWords.get(0);
        String initials = extractInitials(separateWords.stream().skip(1));

        return String.format("%s %s", lastName, initials);
    }

    private String format(String firstName, String middleName, String lastName, boolean startWithInitials) {

        if (StringUtils.isBlank(firstName) && StringUtils.isBlank(middleName) && StringUtils.isBlank(lastName)) {
            return "";
        }

        String initials = extractInitials(Stream.of(firstName, middleName));

        return startWithInitials
                ? String.format("%s %s", initials, lastName)
                : String.format("%s %s", lastName, initials);
    }

    private String extractInitials(Stream<String> nameParts) {
        return nameParts.filter(s -> !StringUtils.isBlank(s))
                .map(u -> u.charAt(0))
                .map(Objects::toString)
                .collect(joining(".", "", "."));
    }
}
