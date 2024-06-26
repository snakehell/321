package com.icicall.lukoil.superproject.common.web.responsiblepersons;

import com.icicall.lukoil.superproject.common.responsiblepersons.PrintedFormAuthority;
import lombok.Builder;
import lombok.Singular;
import lombok.Value;

import java.util.List;
import java.util.UUID;

@Value
@Builder
public class ResponsiblePersonsSearchCriteria {
    String template;
    UUID counterpartyId;
    @Singular(ignoreNullCollections = true)
    List<PrintedFormAuthority> printedFormAuthorities;
}
