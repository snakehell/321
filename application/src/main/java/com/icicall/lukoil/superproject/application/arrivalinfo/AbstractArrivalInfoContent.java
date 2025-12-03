package com.icicall.lukoil.superproject.application.arrivalinfo;

import java.util.Objects;
import java.util.UUID;
import java.util.function.Consumer;

public abstract class AbstractArrivalInfoContent implements ArrivalInfoContent {

    protected boolean transportEventDatesExportRequested = false;

    protected <T> boolean update(T model, T compared, Consumer<T> updater) {
        if (!Objects.equals(model, compared)) {
            updater.accept(compared);
            return true;
        }
        return false;
    }

    @Override
    public void requestTransportEventDatesExport() {
        if (canBeTransportEventDatesExported()) {
            transportEventDatesExportRequested = true;
        }
    }

    @Override
    public UUID getExportEntityId() {
        return transportEventDatesExportRequested
                ? getId()
                : null;
    }

    protected abstract boolean canBeTransportEventDatesExported();

    protected abstract UUID getId();
}
