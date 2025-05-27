package com.icicall.lukoil.superproject.application.plannedorders;

import com.icicall.lukoil.superproject.application.common.RequestResult;
import com.icicall.lukoil.superproject.common.web.plannedorders.PlannedOrderDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.PlannedOrdersSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.plannedorders.PlannedOrder;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlannedOrderService {
    PlannedOrders plannedOrders;
    PlannedOrderMapper mapper;

    PlannedOrderAlreadyExistsInTheSamePeriodQuery plannedOrderAlreadyExistsInTheSamePeriodQuery;

    public Optional<PlannedOrderDto> find(@NonNull PlannedOrdersSearchCriteria searchCriteria) {
        return plannedOrders.find(searchCriteria)
                .map(mapper::mapToDto);
    }

    @Transactional
    public RequestResult<PlannedOrderDto> save(PlannedOrderDto plannedOrder) {
        val searchCriteria = PlannedOrdersSearchCriteria.builder()
                .period(plannedOrder.getPeriod())
                .version(plannedOrder.getChangeNumber())
                .cargoType(plannedOrder.getCargoType())
                .type(plannedOrder.getType())
                .idToExclude(plannedOrder.getId())
                .build();

        boolean sameVersionExists = plannedOrderAlreadyExistsInTheSamePeriodQuery.perform(searchCriteria);

        if (sameVersionExists) {
            return RequestResult.buildFailureRequestResult(
                    plannedOrder, "recordWithSuchVersionAndPeriodAlreadyChanged");
        }

        if (plannedOrder.getId() != null) {
            PlannedOrder order = plannedOrders.get(plannedOrder.getId());

            if (order != null
                    && order.getLastChangeTimestamp() != null
                    &&  !order.getLastChangeTimestamp().equals(plannedOrder.getLastChangeTimestamp())) {
                return RequestResult.buildFailureRequestResult(plannedOrder, "recordAlreadyChanged");
            }
        }

        plannedOrders.add(mapper.mapToEntity(plannedOrder));

        return RequestResult.buildSuccessRequestResult(plannedOrder);
    }
}
