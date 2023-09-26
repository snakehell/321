package com.icicall.lukoil.superproject.common.web.tankerloads;

import com.icicall.lukoil.superproject.common.Identifiable;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.FieldDefaults;

import java.io.Serializable;
import java.util.UUID;

@Data
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class LoadingInstructionDocumentDto implements Serializable, Identifiable<UUID> {
    @EqualsAndHashCode.Include
    UUID id;
    Short ordinalNumber;
    LoadingInstructionDocumentTypeDto loadingInstructionDocumentType;
    String copiesNumber;
    String originalsNumber;
    Boolean independentInspectorsCountersign;
}
