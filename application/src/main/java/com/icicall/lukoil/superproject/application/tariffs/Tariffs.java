package com.icicall.lukoil.superproject.application.tariffs;

import com.icicall.lukoil.superproject.domain.main.tariffs.Tariff;
import lombok.NonNull;

import java.util.UUID;

public interface Tariffs {
    Tariff get(@NonNull UUID id);

    Tariff add(Tariff tariff);
}
