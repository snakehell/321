package com.icicall.lukoil.superproject.common.web.responsiblepersons.authorities;

import com.icicall.lukoil.superproject.common.responsiblepersons.DocumentType;
import com.icicall.lukoil.superproject.common.responsiblepersons.PrintedFormAuthority;
import lombok.Builder;
import lombok.Value;

import java.time.LocalDate;
import java.util.UUID;

@Value
@Builder
public class AuthorityDocumentSearchCriteria {
    UUID counterpartyId;
    PrintedFormAuthority printedFormAuthority;
    LocalDate date;
    UUID responsiblePersonId;
    DocumentType documentType;
}
