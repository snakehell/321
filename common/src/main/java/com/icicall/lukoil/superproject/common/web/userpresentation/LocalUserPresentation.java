package com.icicall.lukoil.superproject.common.web.userpresentation;

import lombok.AccessLevel;
import lombok.Value;
import lombok.experimental.FieldDefaults;

import java.util.Objects;
import java.util.stream.Stream;

import static java.util.stream.Collectors.joining;

@Value
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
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
}
