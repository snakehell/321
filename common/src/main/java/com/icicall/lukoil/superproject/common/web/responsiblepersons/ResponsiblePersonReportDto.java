package com.icicall.lukoil.superproject.common.web.responsiblepersons;

import com.icicall.lukoil.superproject.common.Identifiable;
import com.icicall.lukoil.superproject.common.responsiblepersons.PrintedFormAuthority;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.FieldDefaults;

import java.io.Serializable;
import java.util.UUID;

@Data
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class ResponsiblePersonReportDto implements Serializable, Identifiable<UUID> {
    @EqualsAndHashCode.Include
    UUID id;
    String login;
    String lastName;
    String name;
    String middleName;
    String companyName;
    String phone;
    String email;
    Boolean authorityByDefault;
    PrintedFormAuthority printedFormAuthority;
}
