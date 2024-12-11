package com.icicall.lukoil.superproject.application.transshipmentacts;

import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import lombok.NonNull;

import java.time.YearMonth;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface RouteTelegramReceiptDraftsFindQuery {
    List<UUID> perform(@NonNull CargoType cargoType, @NonNull YearMonth month, @NonNull Collection<UUID> excludeActs);
}
