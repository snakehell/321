package com.icicall.lukoil.superproject.integration.transportationorders.routetelegrams;

import com.icicall.lukoil.superproject.domain.main.transportationorders.TransportationOrder;
import com.icicall.lukoil.superproject.integration.exporter.ExportResult;
import com.icicall.lukoil.superproject.integration.transportationorders.TransportationOrderFieldMapper;
import com.icicall.lukoil.superproject.integration.transportationorders.TransportationOrderValidationStrategy;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

@Component
@Qualifier("transportationOrderToRouteTelegram")
public class TransportationOrderToRouteTelegramValidationStrategy extends TransportationOrderValidationStrategy {

    public TransportationOrderToRouteTelegramValidationStrategy(TransportationOrderFieldMapper fieldMapper) {
        super(fieldMapper);
    }

    @Override
    protected void validateSpecific(TransportationOrder entity, ExportResult.Builder exportResult) {
        //TODO: implement
    }
}
