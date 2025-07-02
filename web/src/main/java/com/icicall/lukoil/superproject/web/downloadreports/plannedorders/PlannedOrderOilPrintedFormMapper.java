package com.icicall.lukoil.superproject.web.downloadreports.plannedorders;

import com.icicall.lukoil.superproject.common.externalencoding.ExternalDescriptionsMatchingHelper;
import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryDocumentType;
import com.icicall.lukoil.superproject.common.web.plannedorders.OrderItem;
import com.icicall.lukoil.superproject.common.web.plannedorders.OrderItemData;
import com.icicall.lukoil.superproject.common.web.plannedorders.PlannedOrderDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.PlannedOrderItemDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.SalesPlaceDirection;
import com.icicall.lukoil.superproject.common.web.responsiblepersons.ResponsiblePersonDto;
import com.icicall.lukoil.superproject.common.web.responsiblepersons.authorities.AuthorityDocumentDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.salesplaces.SalesPlaceDto;
import com.icicall.lukoil.superproject.common.web.utils.FullNameFormatUtils;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import com.icicall.lukoil.superproject.web.plannedorders.PlannedOrderReportDto;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;
import org.mapstruct.NullValueMappingStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.web.downloadreports.plannedorders.PlannedOrderOilPrintedFormMapper.MethodNames.BUILD_PRODUCERS;
import static com.icicall.lukoil.superproject.web.downloadreports.plannedorders.PlannedOrderOilPrintedFormMapper.MethodNames.BUILD_SALES_PLACES;
import static com.icicall.lukoil.superproject.web.downloadreports.plannedorders.PlannedOrderOilPrintedFormMapper.MethodNames.BUILD_TRANSPORTATION_CONTRACT;
import static com.icicall.lukoil.superproject.web.downloadreports.plannedorders.PlannedOrderOilPrintedFormMapper.MethodNames.EXTRACT_EXECUTORS;
import static com.icicall.lukoil.superproject.web.downloadreports.plannedorders.PlannedOrderOilPrintedFormMapper.MethodNames.EXTRACT_SIGNATORY;
import static com.icicall.lukoil.superproject.web.plannedorders.PlannedOrderUtils.createSalesPlaceComparator;
import static com.icicall.lukoil.superproject.web.utils.Constants.COMMA;
import static com.icicall.lukoil.superproject.web.utils.Constants.SEMICOLON;

@Mapper(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        nullValueMappingStrategy = NullValueMappingStrategy.RETURN_DEFAULT)
public abstract class PlannedOrderOilPrintedFormMapper {

    @Mapping(target = "outgoingNumber", source = "plannedOrder.outgoingNumber")
    @Mapping(target = "letterDate", source = "plannedOrder.letterDate")
    @Mapping(target = "changeNumber", source = "plannedOrder.changeNumber")
    @Mapping(target = "correction", expression = "java(!holder.getPlannedOrder().isFirstVersion())")
    @Mapping(target = "addressee", source = "plannedOrder.addressee")
    @Mapping(target = "period", source = "plannedOrder.period")
    @Mapping(target = "consignor", source = "plannedOrder.consignor.name")
    @Mapping(target = "transportationContract", source = "plannedOrder",
            qualifiedByName = BUILD_TRANSPORTATION_CONTRACT)
    @Mapping(target = "authorityDocumentNumber", source = "plannedOrder.authorityDocument.number")
    @Mapping(target = "authorityDocumentDate", source = "plannedOrder.authorityDocument.sinceDate")
    @Mapping(target = "signatory", source = "plannedOrder.authorityDocument", qualifiedByName = EXTRACT_SIGNATORY)
    @Mapping(target = "executors", source = "plannedOrder.executors", qualifiedByName = EXTRACT_EXECUTORS)
    @Mapping(target = "producers", source = "holder", qualifiedByName = BUILD_PRODUCERS)
    @Mapping(target = "salesPlaces", source = "holder", qualifiedByName = BUILD_SALES_PLACES)
    public abstract PlannedOrderOilPrintedForm mapToPrintedForm(PlannedOrderPrintedFormValuesHolder holder);

    @Named(EXTRACT_SIGNATORY)
    protected String extractSignatory(AuthorityDocumentDto authorityDocument) {
        ResponsiblePersonDto signatory = authorityDocument.getAuthority().getResponsiblePerson();

        return FullNameFormatUtils.formatStartingWithInitials(signatory.getName(),
                signatory.getMiddleName(),
                signatory.getLastName()).toUpperCase();
    }

    @Named(EXTRACT_EXECUTORS)
    protected String extractExecutors(Collection<ResponsiblePersonDto> executors) {
        return executors.stream()
                .map(e -> {
                    String fullName = e.getFullName().toUpperCase();
                    String phone = e.getPhone();

                    return StringUtils.isBlank(phone)
                            ? fullName
                            : fullName + COMMA + phone;
                })
                .collect(Collectors.joining(SEMICOLON));
    }

    @Named(BUILD_TRANSPORTATION_CONTRACT)
    protected PlannedOrderOilPrintedForm.TransportationContract buildTransportationContract(
            PlannedOrderDto plannedOrder) {

        return PlannedOrderOilPrintedForm.TransportationContract.builder()
                .registryNumber(plannedOrder.getTransportationContract().getRegistryNumber())
                .fullNumber(plannedOrder.getTransportationContract().getFullNumber())
                .additionalAgreementNumber(plannedOrder.getTransportationContract().getAdditionalAgreementNumber())
                .creationDate(plannedOrder.getTransportationContract().getCreationDate())
                .build();
    }

    @Named(BUILD_PRODUCERS)
    protected List<PlannedOrderOilPrintedForm.Producer> buildProducers(PlannedOrderPrintedFormValuesHolder holder) {
        return holder.getReports()
                .stream()
                .sorted(Comparator.comparing(PlannedOrderReportDto::getProducerRouteNode))
                .collect(Collectors.groupingBy(
                        report -> report.getProducerRouteNode().getProducer(),
                        LinkedHashMap::new,
                        Collectors.mapping(r -> buildRouteNode(r, holder.getMatchingHelper()), Collectors.toList())
                ))
                .entrySet().stream()
                .map(entry -> PlannedOrderOilPrintedForm.Producer.builder()
                        .id(entry.getKey().getId())
                        .name(entry.getKey().getName().toUpperCase())
                        .thirdParty(entry.getKey().isThirdParty())
                        .routeNodes(entry.getValue())
                        .build())
                .toList();
    }

    private PlannedOrderOilPrintedForm.RouteNode buildRouteNode(PlannedOrderReportDto report,
                                                                ExternalDescriptionsMatchingHelper matchingHelper) {

        Map<PlannedOrderOilPrintedForm.SalesPlace, OrderItemData> salesPlaceValues
                = new LinkedHashMap<>();

        report.getItemsBySalesPlaceGroup().forEach((direction, items) ->
                items.forEach(item -> {
                    PlannedOrderOilPrintedForm.SalesPlace salesPlace = PlannedOrderOilPrintedForm.SalesPlace.builder()
                            .id(item.getSalesPlace().getId())
                            .build();
                    salesPlaceValues.put(salesPlace, buildVolumeItem(item));
                })
        );

        return PlannedOrderOilPrintedForm.RouteNode.builder()
                .id(report.getProducerRouteNode().getId())
                .name(matchingHelper.getDescription(report.getProducerRouteNode().getDeparturePoint(),
                                RouteNodeDto::getCode,
                                ExternalEncodingDictionaryDocumentType.ROUTE_NODE)
                        .orElseGet(() -> report.getProducerRouteNode().getDeparturePoint().getName())
                        .toUpperCase())
                .startOfThePeriodRemains(buildVolumeItem(report.getStartOfThePeriodRemains()))
                .delivery(buildVolumeItem(report.getDelivery()))
                .endOfThePeriodRemains(buildEndOfThePeriodRemains(report))
                .distributed(buildDistributed(report))
                .salesPlaceValues(salesPlaceValues)
                .build();
    }

    private OrderItemData buildVolumeItem(PlannedOrderItemDto plannedOrderItem) {
        OrderItemData previousItem = null;
        if (plannedOrderItem.getPreviousItem() != null) {
            previousItem = OrderItemData.builder()
                    .amount(plannedOrderItem.getPreviousItem().getAmount())
                    .direction(plannedOrderItem.getPreviousItem().getDirection())
                    .salesPlace(plannedOrderItem.getSalesPlace())
                    .build();
        }

        return OrderItemData.builder()
                .amount(plannedOrderItem.getAmount())
                .direction(plannedOrderItem.getDirection())
                .previousItem(previousItem)
                .salesPlace(plannedOrderItem.getSalesPlace())
                .build();
    }

    private OrderItemData buildEndOfThePeriodRemains(PlannedOrderReportDto report) {
        OrderItemData previousItem = OrderItemData.builder()
                .amount(report.getEndOfThePeriodRemains(OrderItem::getPreviousItem))
                .build();

        return OrderItemData.builder()
                .amount(report.getEndOfThePeriodRemains())
                .previousItem(previousItem)
                .build();
    }

    private OrderItemData buildDistributed(PlannedOrderReportDto report) {
        OrderItemData previousItem = OrderItemData.builder()
                .amount(report.getDistributed(OrderItem::getPreviousItem))
                .build();

        return OrderItemData.builder()
                .amount(report.getDistributed())
                .previousItem(previousItem)
                .build();
    }

    @Named(BUILD_SALES_PLACES)
    protected EnumMap<SalesPlaceDirection, List<PlannedOrderOilPrintedForm.SalesPlace>> buildSalesPlaces(
            PlannedOrderPrintedFormValuesHolder holder) {

        Collection<PlannedOrderReportDto> reports = holder.getReports();
        Set<UUID> thirdPartySalesPlacesIds = reports.stream()
                .filter(report -> report.getProducerRouteNode().getProducer().isThirdParty())
                .flatMap(report -> report.getItemsBySalesPlaceGroup().values().stream())
                .flatMap(List::stream)
                .filter(item -> item.getAmount() != null)
                .map(PlannedOrderItemDto::getSalesPlace)
                .map(SalesPlaceDto::getId)
                .collect(Collectors.toSet());

        // Берем первый отчет, чтобы получить эталонный порядок
        EnumMap<SalesPlaceDirection, List<PlannedOrderItemDto>> referenceMap
                = new EnumMap<>(reports.iterator().next().getItemsBySalesPlaceGroup());

        Comparator<PlannedOrderItemDto> comparator = createSalesPlaceComparator(PlannedOrderItemDto::getSalesPlace,
                holder.getMatchingHelper());

        EnumMap<SalesPlaceDirection, List<PlannedOrderOilPrintedForm.SalesPlace>> result
                = new EnumMap<>(SalesPlaceDirection.class);

        int starCounter = 1;
        for (Map.Entry<SalesPlaceDirection, List<PlannedOrderItemDto>> entry : referenceMap.entrySet()) {
            List<PlannedOrderOilPrintedForm.SalesPlace> salesPlaces = new ArrayList<>();
            List<PlannedOrderItemDto> sortedItems = new ArrayList<>(entry.getValue());
            sortedItems.sort(comparator);

            for (PlannedOrderItemDto item : sortedItems) {
                UUID salesPlaceId = item.getSalesPlace().getId();

                salesPlaces.add(PlannedOrderOilPrintedForm.SalesPlace.builder()
                        .id(salesPlaceId)
                        .name(holder.getMatchingHelper().getDescription(item.getSalesPlace(),
                                        SalesPlaceDto::getCode,
                                        ExternalEncodingDictionaryDocumentType.SALES_PLACE)
                                .orElseGet(() -> item.getSalesPlace().getName())
                                .toUpperCase())
                        .starCount(thirdPartySalesPlacesIds.contains(salesPlaceId)
                                ? starCounter++
                                : 0)
                        .build());
            }

            result.put(entry.getKey(), salesPlaces);
        }

        return result;
    }

    @AfterMapping
    protected PlannedOrderOilPrintedForm bind(@MappingTarget PlannedOrderOilPrintedForm printedForm) {
        int shiftSize = printedForm.getSalesPlaces().values()
                .stream()
                .mapToInt(List::size)
                .sum() + printedForm.getSalesPlaces().size();

        printedForm.getShiftAmountSizedList()
                .addAll(Collections.nCopies(shiftSize, 0));

        return printedForm;
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    static final class MethodNames {
        static final String EXTRACT_SIGNATORY = "extractSignatory";
        static final String EXTRACT_EXECUTORS = "extractExecutors";
        static final String BUILD_TRANSPORTATION_CONTRACT = "buildTransportationContract";
        static final String BUILD_PRODUCERS = "buildProducers";
        static final String BUILD_SALES_PLACES = "buildSalesPlaces";
    }
}
