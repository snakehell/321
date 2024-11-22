package com.icicall.lukoil.superproject.application.transportationorders.placements;

import com.icicall.lukoil.superproject.common.web.counterparties.Role;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderDto;
import org.springframework.stereotype.Component;

import java.util.Objects;

import static com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchType.AGENT_OIL;

//TODO: Analyze usage of this class. Remove component annotation.
@Component
public class TransportationOrderRefineryConfirmationHelper {

    /**
     * Метод позволяет проверить, возможно ли сформировать Подтверждение НПЗ.
     */
    public boolean canBeFormed(PlanBatchDto planBatch, TransportationOrderDto transportationOrder) {
        return planBatch != null
                && planBatch.getPlanBatchType() == AGENT_OIL
                && transportationOrder != null
                && transportationOrder.getSubConsignee() != null
                && transportationOrder.getSubConsignee().hasRole(Role.NPZ);
    }

    /**
     * Метод позволяет проверить, изменились ли поля, связанные с Подтверждением НПЗ.
     */
    public boolean isFieldsChanged(PlanBatchDto planBatch, TransportationOrderDto lastTransportationOrder) {
        return planBatch.getAmount().getValue().compareTo(lastTransportationOrder.getQuantity()) != 0
                || !Objects.equals(planBatch.getSubConsignee(), lastTransportationOrder.getSubConsignee())
                || !Objects.equals(planBatch.getShippingPeriod(), lastTransportationOrder.getShippingPeriod())
                || !Objects.equals(planBatch.getProducer(), lastTransportationOrder.getProducer())
                || !Objects.equals(planBatch.getConsignee(), lastTransportationOrder.getConsignee());
    }
}
