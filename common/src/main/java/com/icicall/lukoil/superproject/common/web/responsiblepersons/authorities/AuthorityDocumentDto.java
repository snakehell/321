package com.icicall.lukoil.superproject.common.web.responsiblepersons.authorities;

import com.icicall.lukoil.superproject.common.Identifiable;
import com.icicall.lukoil.superproject.common.responsiblepersons.DocumentType;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import lombok.experimental.FieldDefaults;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class AuthorityDocumentDto implements Serializable, Identifiable<UUID> {
    @EqualsAndHashCode.Include
    UUID id;
    DocumentType documentType;
    String number;
    LocalDate sinceDate;
    LocalDate tillDate;
    @Builder.Default
    @ToString.Exclude
    List<CounterpartyDto> counterparties = new ArrayList<>();
    @ToString.Exclude
    AuthorityDto authority;
}
