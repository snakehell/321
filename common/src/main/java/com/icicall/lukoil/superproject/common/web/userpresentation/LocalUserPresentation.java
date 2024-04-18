package com.icicall.lukoil.superproject.common.web.userpresentation;

import com.icicall.lukoil.superproject.common.web.utils.FullNameFormatUtils;
import lombok.Builder;
import lombok.Value;

import java.util.Objects;
import java.util.stream.Stream;

import static java.util.stream.Collectors.joining;

@Value
@Builder
public class LocalUserPresentation {
    String firstName;
    String lastName;
    String middleName;
    String email;
    String phoneNumber;
    String companyName;
    String additionalInfo;

    public String getFullName() {
        return Stream.of(getLastName(), getFirstName(), getMiddleName())
                .filter(Objects::nonNull)
                .collect(joining(" "));
    }

    public String getLastNameWithInitials() {
        return FullNameFormatUtils.formatEndingWithInitials(firstName, middleName, lastName);
    }
}
