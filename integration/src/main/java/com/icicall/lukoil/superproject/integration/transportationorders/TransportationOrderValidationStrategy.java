package com.icicall.lukoil.superproject.integration.transportationorders;

import com.icicall.lukoil.superproject.application.transportationorders.TransportationOrderFieldMapper;
import com.icicall.lukoil.superproject.domain.main.transportationorders.TransportationOrder;
import com.icicall.lukoil.superproject.integration.exporter.EntityValidationStrategy;
import com.icicall.lukoil.superproject.integration.exporter.ExportResult;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public abstract class TransportationOrderValidationStrategy implements EntityValidationStrategy<TransportationOrder> {
    protected final TransportationOrderFieldMapper fieldMapper;

    @Override
    public void validate(TransportationOrder entity, ExportResult.Builder exportResult) {
        //TODO: implement
        validateSpecific(entity, exportResult);
    }

    protected abstract void validateSpecific(TransportationOrder entity, ExportResult.Builder exportResult);
}
