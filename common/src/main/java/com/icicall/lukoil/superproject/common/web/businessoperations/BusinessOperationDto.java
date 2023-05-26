package com.icicall.lukoil.superproject.common.web.businessoperations;

import com.icicall.lukoil.superproject.common.Identifiable;
import lombok.Builder;
import lombok.Value;

import java.io.Serializable;
import java.util.UUID;

@Value
@Builder
public class BusinessOperationDto implements Serializable, Identifiable<UUID> {
    UUID id;
    String code;
    String name;
    String description;
}
