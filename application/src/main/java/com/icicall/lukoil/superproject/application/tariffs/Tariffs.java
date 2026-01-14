package com.icicall.lukoil.superproject.application.tariffs;

import com.icicall.lukoil.superproject.domain.main.tariffs.Tariff;
import lombok.NonNull;

import java.time.LocalDate;
import java.util.Collection;
import java.util.UUID;

public interface Tariffs {
    Collection<Tariff> findTariffsOnDate(@NonNull Collection<UUID> tariffSectionIds, @NonNull LocalDate onDate);
}
