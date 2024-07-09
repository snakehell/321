package com.icicall.lukoil.superproject.common.web.enums;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

@AllArgsConstructor(access = AccessLevel.PRIVATE)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Getter
public enum InstructionType {
    BILLS_OF_LADING(InstructionPart.BILLS_OF_LADING),
    CERTIFICATES(InstructionPart.CERTIFICATES),
    CERTIFICATE_OF_ORIGIN(InstructionPart.CERTIFICATES),
    CARGO_MANIFEST(InstructionPart.CARGO_MANIFEST),
    OTHERS(InstructionPart.OTHERS);

    InstructionPart instructionPart;
}
