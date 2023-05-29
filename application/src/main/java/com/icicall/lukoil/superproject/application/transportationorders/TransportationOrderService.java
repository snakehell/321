package com.icicall.lukoil.superproject.application.transportationorders;

import com.icicall.lukoil.superproject.application.planbatches.PlanBatchMapper;
import com.icicall.lukoil.superproject.application.planbatches.PlanBatchService;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderDto;
import com.icicall.lukoil.superproject.domain.main.transportationorders.TransportationOrder;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransportationOrderService {
    TransportationOrders transportationOrders;
    TransportationOrderMapper transportationOrderMapper;
    PlanBatchService planBatchService;
    PlanBatchMapper planBatchMapper;

    @Transactional
    public void save(TransportationOrderDto transportationOrder) {
        PlanBatchDto planBatch = transportationOrder.getPlanBatch();

        var transportationOrderEntity = transportationOrderMapper.mapToEntity(transportationOrder);
        var planBatchEntity = planBatchMapper.mapToEntity(planBatch);

        transportationOrderEntity.setPlanBatch(planBatchEntity);

        var savedTransportationOrder = save(transportationOrderEntity);

        planBatchEntity.setTransportationOrder(savedTransportationOrder);
        planBatchService.save(planBatchEntity);
    }

    @Transactional
    public TransportationOrder save(TransportationOrder entity) {
        return transportationOrders.add(entity);
    }

    public int getNextSerialNumber(UUID transportationContractId) {
        return transportationOrders.getNextSerialNumber(transportationContractId);
    }
}
