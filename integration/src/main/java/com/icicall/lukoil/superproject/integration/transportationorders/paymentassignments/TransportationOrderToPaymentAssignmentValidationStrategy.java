package com.icicall.lukoil.superproject.integration.transportationorders.paymentassignments;

import com.icicall.lukoil.superproject.domain.main.transportationorders.TransportationOrder;
import com.icicall.lukoil.superproject.integration.exporter.ExportResult;
import com.icicall.lukoil.superproject.integration.transportationorders.TransportationOrderFieldMapper;
import com.icicall.lukoil.superproject.integration.transportationorders.TransportationOrderValidationStrategy;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

@Component
@Qualifier("transportationOrderToPaymentAssignment")
public class TransportationOrderToPaymentAssignmentValidationStrategy extends TransportationOrderValidationStrategy {

    public TransportationOrderToPaymentAssignmentValidationStrategy(TransportationOrderFieldMapper fieldMapper) {
        super(fieldMapper);
    }

    @Override
    protected void validateSpecific(TransportationOrder entity, ExportResult.Builder exportResult) {
        //TODO: implement
    }
}
