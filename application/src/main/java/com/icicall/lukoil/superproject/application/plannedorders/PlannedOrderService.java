package com.icicall.lukoil.superproject.application.plannedorders;

import com.icicall.lukoil.superproject.application.common.RequestResult;
import com.icicall.lukoil.superproject.application.responsiblepersons.ResponsiblePersonsService;
import com.icicall.lukoil.superproject.application.responsiblepersons.authorities.AuthorityDocuments;
import com.icicall.lukoil.superproject.common.responsiblepersons.DocumentType;
import com.icicall.lukoil.superproject.common.responsiblepersons.PrintedFormAuthority;
import com.icicall.lukoil.superproject.common.web.cargoflows.CargoFlowDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.CargoFlowsForDestinationPointsMatchingParam;
import com.icicall.lukoil.superproject.common.web.plannedorders.PlannedOrderDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.PlannedOrdersSearchCriteria;
import com.icicall.lukoil.superproject.common.web.responsiblepersons.authorities.AuthorityDocumentSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.plannedorders.PlannedOrder;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlannedOrderService {
    PlannedOrders plannedOrders;
    ResponsiblePersonsService responsiblePersonsService;
    AuthorityDocuments authorityDocuments;
    CargoFlowsForPlannedOrderDestinationPointsMatchingQuery cargoFlowsForPlannedOrderDestinationPointsMatchingQuery;
    PlannedOrderMapper mapper;

    PlannedOrderAlreadyExistsInTheSamePeriodQuery plannedOrderAlreadyExistsInTheSamePeriodQuery;

    public Optional<PlannedOrderDto> find(@NonNull PlannedOrdersSearchCriteria searchCriteria) {
        return plannedOrders.find(searchCriteria)
                .map(mapper::mapToDto);
    }

    public Collection<Integer> getVersions(@NonNull PlannedOrdersSearchCriteria searchCriteria) {
        return plannedOrders.getVersions(searchCriteria);
    }

    public Collection<CargoFlowDto> getCargoFlowsForDestinationPointsMatching(
            @NonNull List<CargoFlowsForDestinationPointsMatchingParam> params) {

        return cargoFlowsForPlannedOrderDestinationPointsMatchingQuery.perform(params);
    }

    @Transactional
    public RequestResult<PlannedOrderDto> save(PlannedOrderDto plannedOrder) {
        if (isNextVersionExists(plannedOrder)) {
            return RequestResult.buildFailureRequestResult(plannedOrder,
                    "recordWithNewerVersionForPeriodAlreadyExists");
        }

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
                    plannedOrder, "recordWithSuchVersionAndPeriodAlreadyExists");
        }

        if (plannedOrder.getId() != null) {
            PlannedOrder order = plannedOrders.get(plannedOrder.getId());

            if (order != null
                    && order.getLastChangeTimestamp() != null
                    &&  !order.getLastChangeTimestamp().equals(plannedOrder.getLastChangeTimestamp())) {
                return RequestResult.buildFailureRequestResult(plannedOrder, "recordAlreadyChanged");
            }
        }

        val authoritySearchCriteria = AuthorityDocumentSearchCriteria.builder()
                .authorityDocumentId(plannedOrder.getAuthorityDocument().getId())
                .printedFormAuthority(PrintedFormAuthority.PLANNED_ORDER_SIGNATORY)
                .date(plannedOrder.getLetterDate())
                .responsiblePersonsIds(
                        Set.of(plannedOrder.getAuthorityDocument().getAuthority().getResponsiblePerson().getId()))
                .documentType(DocumentType.POWER_OF_ATTORNEY)
                .build();

        if (!authorityDocuments.isAuthorityExists(authoritySearchCriteria)) {
            return RequestResult.buildFailureRequestResult(plannedOrder, "authorityDocumentDataWasChanged");
        }

        boolean executorsValid = responsiblePersonsService.isAllResponsiblePersonsMatchCriteria(
                plannedOrder.getExecutors(),
                PrintedFormAuthority.PLANNED_ORDER_EXECUTIVE,
                true);

        if (!executorsValid) {
            return RequestResult.buildFailureRequestResult(plannedOrder, "executorsDataWasChanged");
        }

        plannedOrders.add(mapper.mapToEntity(plannedOrder));

        return RequestResult.buildSuccessRequestResult(plannedOrder);
    }

    public boolean isNextVersionExists(@NonNull PlannedOrderDto plannedOrder) {
        val searchCriteria = PlannedOrdersSearchCriteria.builder()
                .period(plannedOrder.getPeriod())
                .version(plannedOrder.getChangeNumber() + 1)
                .cargoType(plannedOrder.getCargoType())
                .type(plannedOrder.getType())
                .build();

        return plannedOrderAlreadyExistsInTheSamePeriodQuery.perform(searchCriteria);
    }
}
