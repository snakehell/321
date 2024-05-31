package com.icicall.lukoil.superproject.application.reconciliations;

import com.icicall.lukoil.superproject.domain.main.reconciliations.Reconciliation;
import lombok.NonNull;

import java.time.LocalDate;

public interface Reconciliations {

    boolean isExistsOnDate(@NonNull LocalDate date);

    Reconciliation add(@NonNull Reconciliation reconciliation);
}
