package com.icicall.lukoil.superproject.common.web.responsiblepersons;

import com.icicall.lukoil.superproject.common.Identifiable;
import com.icicall.lukoil.superproject.common.responsiblepersons.PrintedFormAuthority;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.responsiblepersons.authorities.AuthorityDto;
import com.icicall.lukoil.superproject.common.web.utils.FullNameFormatUtils;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.FieldDefaults;

import java.io.Serializable;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static com.icicall.lukoil.superproject.common.web.utils.StringUtils.join;

@Data
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class ResponsiblePersonDto implements Serializable, Identifiable<UUID> {
    @EqualsAndHashCode.Include
    UUID id;
    String login;
    String lastName;
    String englishLastName;
    String name;
    String englishName;
    String middleName;
    CounterpartyDto company;
    String post;
    String englishPost;
    String phone;
    String email;
    String referName;
    @Builder.Default
    Set<AuthorityDto> authorities = new HashSet<>();

    public String getFormattedNameEndingWithInitials() {
        return FullNameFormatUtils.formatEndingWithInitials(name, middleName, lastName);
    }

    public String getFormattedNameStartingWithNameInitial() {
        return FullNameFormatUtils.formatStartingWithInitials(name, null, lastName);
    }

    public String getEnglishNameWithReferName() {
        return FullNameFormatUtils.formatStartingWithReferName(referName, englishName, englishLastName);
    }

    public String getFullName() {
        return join(" ", lastName, name, middleName);
    }

    public boolean isNecessaryAuthoritiesExist(List<PrintedFormAuthority> printedFormAuthorities) {
        if (printedFormAuthorities == null || printedFormAuthorities.isEmpty()) {
            throw new IllegalArgumentException("PrintedFormAuthorities list can not be empty or null");
        }

        if (authorities.isEmpty()) {
            return false;
        }

        for (PrintedFormAuthority authority : printedFormAuthorities) {
            if (!isAuthoritiesExist(authority)) {
                return false;
            }
        }

        return true;
    }

    private boolean isAuthoritiesExist(PrintedFormAuthority authority) {
        return authorities.stream()
                .anyMatch(a -> a.getPrintedFormAuthority() == authority);
    }

}
