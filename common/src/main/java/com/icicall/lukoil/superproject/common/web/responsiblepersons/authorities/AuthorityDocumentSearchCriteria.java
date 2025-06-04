package com.icicall.lukoil.superproject.common.web.responsiblepersons.authorities;

import com.icicall.lukoil.superproject.common.responsiblepersons.DocumentType;
import com.icicall.lukoil.superproject.common.responsiblepersons.PrintedFormAuthority;
import com.icicall.lukoil.superproject.common.web.counterparties.Role;
import lombok.Builder;
import lombok.Value;

import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;

@Value
@Builder
public class AuthorityDocumentSearchCriteria {
    UUID authorityDocumentId;
    UUID counterpartyId;
    PrintedFormAuthority printedFormAuthority;
    LocalDate date;
    Set<UUID> responsiblePersonsIds;
    DocumentType documentType;
    Role counterpartyRole;
}
