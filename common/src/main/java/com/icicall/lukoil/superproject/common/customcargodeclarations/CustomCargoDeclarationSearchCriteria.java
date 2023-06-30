package com.icicall.lukoil.superproject.common.customcargodeclarations;

import lombok.Builder;
import lombok.Value;

import java.util.List;
import java.util.UUID;

@Value
@Builder
public class CustomCargoDeclarationSearchCriteria {
    List<UUID> ids;
    String template;
    String recipientTemplate;
    String supplyDirectionTemplate;
    String supplyConditionTemplate;
}
