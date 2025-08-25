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
import com.icicall.lukoil.superproject.domain.main.plannedorders.PlannedOrderItem;
import com.icicall.lukoil.superproject.domain.main.plannedorders.ProducerRouteNode;
import com.icicall.lukoil.superproject.domain.main.plannedorders.Setting;
import com.icicall.lukoil.superproject.domain.main.plannedorders.SettingSalesPlace;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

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

    @Transactional(readOnly = true)
    public Optional<PlannedOrderDto> find(@NonNull PlannedOrdersSearchCriteria searchCriteria) {
        return plannedOrders.find(searchCriteria)
                .map(plannedOrder -> searchCriteria.isReadOnly()
                        ? convertToRestrictedDto(plannedOrder, searchCriteria.getUsername())
                        : mapper.mapToDto(plannedOrder));
    }

    private PlannedOrderDto convertToRestrictedDto(PlannedOrder plannedOrder, String username) {
        List<PlannedOrderItem> items = plannedOrders.getItems(plannedOrder.getId(), username);
        List<Setting> settings = plannedOrders.getSettings(plannedOrder.getId());

        Map<Setting, List<ProducerRouteNode>> producerRouteNodes =
                plannedOrders.getProducerRouteNodes(plannedOrder.getId(), username)
                        .stream()
                        .collect(Collectors.groupingBy(ProducerRouteNode::getSetting));

        Map<Setting, List<SettingSalesPlace>> settingSalesPlaces =
                plannedOrders.getSettingSalesPlaces(plannedOrder.getId(), username)
                        .stream()
                        .collect(Collectors.groupingBy(SettingSalesPlace::getSetting));

        settings.forEach(setting -> {
            setting.setProducerRouteNodes(producerRouteNodes.getOrDefault(setting, Collections.emptyList()));
            setting.setGroupedSalesPlaces(settingSalesPlaces.getOrDefault(setting, Collections.emptyList()));
        });

        return mapper.mapToDto(plannedOrder, items, settings);
    }

    public Collection<Integer> getVersions(@NonNull PlannedOrdersSearchCriteria searchCriteria) {
        return plannedOrders.getVersions(searchCriteria);
    }

    public Collection<CargoFlowDto> getCargoFlowsForDestinationPointsMatching(
            @NonNull List<CargoFlowsForDestinationPointsMatchingParam> params) {

        return cargoFlowsForPlannedOrderDestinationPointsMatchingQuery.perform(params);
    }

    @Transactional
    public RequestResult<PlannedOrderDto> saveForecast(PlannedOrderDto plannedOrder) {
        return save(plannedOrder, false, false, false, true);
    }

    @Transactional
    public RequestResult<PlannedOrderDto> save(PlannedOrderDto plannedOrder) {
        return save(plannedOrder, true, true, true, false);
    }

    private RequestResult<PlannedOrderDto> save(PlannedOrderDto plannedOrder,
                                                boolean checkSameVersion,
                                                boolean checkConcurrency,
                                                boolean checkPrintedFormValues,
                                                boolean needToOverwrite) {

        if (isNextVersionExists(plannedOrder)) {
            return RequestResult.buildFailureRequestResult(plannedOrder,
                    "recordWithNewerVersionForPeriodAlreadyExists");
        }

        PlannedOrdersSearchCriteria currentOrderSearchCriteria = PlannedOrdersSearchCriteria.builder()
                .period(plannedOrder.getPeriod())
                .version(plannedOrder.getChangeNumber())
                .cargoType(plannedOrder.getCargoType())
                .type(plannedOrder.getType())
                .idToExclude(plannedOrder.getId())
                .build();

        if (checkSameVersion && isExistsInTheSamePeriodQuery(currentOrderSearchCriteria)) {
            return RequestResult.buildFailureRequestResult(plannedOrder, "recordWithSuchVersionAndPeriodAlreadyExists");
        }

        if (checkConcurrency && plannedOrder.getId() != null) {
            PlannedOrder order = plannedOrders.get(plannedOrder.getId());

            if (order != null
                    && order.getLastChangeTimestamp() != null
                    && !order.getLastChangeTimestamp().equals(plannedOrder.getLastChangeTimestamp())) {
                return RequestResult.buildFailureRequestResult(plannedOrder, "recordAlreadyChanged");
            }
        }

        if (checkPrintedFormValues) {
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
        }

        if (needToOverwrite) {
            plannedOrders.find(currentOrderSearchCriteria)
                    .ifPresent(plannedOrders::remove);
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

        return isExistsInTheSamePeriodQuery(searchCriteria);
    }

    public boolean isExistsInTheSamePeriodQuery(@NonNull PlannedOrdersSearchCriteria searchCriteria) {
        return plannedOrderAlreadyExistsInTheSamePeriodQuery.perform(searchCriteria);
    }
}
