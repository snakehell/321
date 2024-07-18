package com.icicall.lukoil.superproject.web.transshipmentacts.processing;

import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Value;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Value
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class ProcessedAct {
    Boolean importFailed;
    Action action;
    @EqualsAndHashCode.Include
    UUID id;
    String number;
    LocalDate date;
    @Builder.Default
    List<String> messages = new ArrayList<>();

    public String getMessage() {
        return String.join(", ", messages);
    }
}
