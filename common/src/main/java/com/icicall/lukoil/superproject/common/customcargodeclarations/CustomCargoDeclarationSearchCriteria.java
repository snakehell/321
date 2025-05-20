package com.icicall.lukoil.superproject.common.customcargodeclarations;

import com.icicall.lukoil.superproject.common.customcargodeclarations.types.DeclarationTermType;
import lombok.Builder;
import lombok.Value;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Value
@Builder
public class CustomCargoDeclarationSearchCriteria {
    List<UUID> ids;
    String template;
    UUID contractId;
    DeclarationTermType termType;
    UUID recipientId;
    UUID supplyConditionId;
    LocalDate startDate;
    String username;
    boolean restricted;
}
