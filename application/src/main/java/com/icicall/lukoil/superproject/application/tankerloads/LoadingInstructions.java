package com.icicall.lukoil.superproject.application.tankerloads;

import com.icicall.lukoil.superproject.domain.main.tankerloads.LoadingInstruction;
import lombok.NonNull;

import java.time.LocalDate;
import java.util.UUID;

public interface LoadingInstructions {
    LoadingInstruction add(@NonNull LoadingInstruction loadingInstruction);

    Integer getNextOrdinalNumberFor(@NonNull LocalDate creationDate);

    LoadingInstruction get(@NonNull UUID id);
}
