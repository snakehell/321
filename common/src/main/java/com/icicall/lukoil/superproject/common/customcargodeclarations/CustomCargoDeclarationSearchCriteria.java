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
    DeclarationTermType termType;
    UUID recipientId;
    String recipientNameTemplate;
    UUID producerId;
    String producerNameTemplate;
    String salesContractNumber;
    String commissionContractNumber;
    UUID supplyConditionId;
    LocalDate startDate;
    String username;
    boolean restricted;
}
