package com.icicall.lukoil.superproject.web.plannedorders.uploading;

import com.icicall.lukoil.superproject.application.common.RequestResult;
import com.icicall.lukoil.superproject.application.counterparties.CounterpartyService;
import com.icicall.lukoil.superproject.application.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeService;
import com.icicall.lukoil.superproject.application.plannedorders.PlannedOrderService;
import com.icicall.lukoil.superproject.application.routenodes.RouteNodeService;
import com.icicall.lukoil.superproject.application.salesplaces.SalesPlaceService;
import com.icicall.lukoil.superproject.common.uploads.UploadResult;
import com.icicall.lukoil.superproject.common.uploads.UploadStatus;
import com.icicall.lukoil.superproject.common.uploads.filescontent.planning.PlannedOrderUploadDto;
import com.icicall.lukoil.superproject.common.utils.Cache;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.PartitionAmountDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.PlannedOrderDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.PlannedOrderItemDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.ProducerRouteNodeDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.SettingDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.SettingSalesPlaceDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.salesplaces.SalesPlaceDto;
import com.icicall.lukoil.superproject.web.plannedorders.PlanningPeriod;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import javax.faces.view.ViewScoped;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static com.icicall.ideal.idealfaces.el.Functions.getEnumDescriptionFromBundle;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.PROCESSED_ROWS_COUNT_BY_CARGO_TYPE;
import static java.text.MessageFormat.format;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class PlannedOrderUploadImporter {

    MaterialTechnicalResourceNodeService materialTechnicalResourceNodeService;
    CounterpartyService counterpartyService;
    RouteNodeService routeNodeService;
    SalesPlaceService salesPlaceService;
    PlannedOrderService plannedOrderService;
    ResourceBundle filesImporterMessagesBundle;
    ResourceBundle messagesBundle;
    ResourceBundle enumsBundle;

    @Transactional
    public UploadResult<Collection<PlannedOrderDto>> process(Collection<PlannedOrderUploadDto> plannedOrderUploads,
                                                             PlannedOrderUploadContext context) {

        Cache<String, MaterialTechnicalResourceNodeDto> materials =
                new Cache<>(code -> materialTechnicalResourceNodeService.findByCode(code).orElse(null));
        Cache<String, CounterpartyDto> producers = new Cache<>(
                code -> counterpartyService.findDtoByCode(code).orElse(null));
        Cache<String, RouteNodeDto> routeNodes =
                new Cache<>(code -> routeNodeService.findDtoByCode(code).orElse(null));
        Cache<String, SalesPlaceDto> salesPlaces =
                new Cache<>(code -> salesPlaceService.findDtoByCode(code).orElse(null));

        PlannedOrderUploadStateTracker stateTracker = new PlannedOrderUploadStateTracker(filesImporterMessagesBundle,
                materials,
                producers,
                routeNodes,
                salesPlaces);

        Map<CargoType, List<PlannedOrderItemDto>> itemsByCargoType = context.getAvailableCargoTypes()
                .stream()
                .collect(Collectors.toMap(
                        Function.identity(),
                        cargoType -> new ArrayList<>(),
                        (existing, replacement) -> existing,
                        () -> new EnumMap<>(CargoType.class)));

        for (PlannedOrderUploadDto uploadDto : plannedOrderUploads) {
            stateTracker.updateFrom(uploadDto);

            if (stateTracker.isProcessingFinished()) {
                log.debug("Processing completed. Name is empty. Line number: {}", uploadDto.getLineNumber());
                break;
            }

            if (!stateTracker.isProcessable()) {
                continue;
            }

            List<PartitionAmountDto> partitionAmounts = buildPartitionAmounts(stateTracker.getAmounts(),
                    context.getPlanningPeriod());

            var totalAmount = partitionAmounts.stream()
                    .map(PartitionAmountDto::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            PlannedOrderItemDto item = PlannedOrderItemDto.builder()
                    .product(stateTracker.getProduct())
                    .producer(stateTracker.getProducer())
                    .departurePoint(stateTracker.getDeparturePoint())
                    .salesPlace(stateTracker.getSalesPlace())
                    .amount(totalAmount)
                    .amounts(partitionAmounts)
                    .type(stateTracker.getItemType())
                    .direction(stateTracker.getDirection())
                    .build();

            itemsByCargoType.get(stateTracker.getCargoType()).add(item);
        }

        UploadResult.Builder<Collection<PlannedOrderDto>> status = stateTracker.getStatus();

        if (status.hasErrors()) {
            status.withStatus(UploadStatus.PROCESSING_ERROR);
            return status.build();
        }

        List<PlannedOrderDto> plannedOrders = buildPlannedOrders(itemsByCargoType, context);

        plannedOrders.forEach(po -> {
            RequestResult<PlannedOrderDto> result = plannedOrderService.saveForecast(po);
            if (result.isFailure()) {
                Objects.requireNonNullElse(result.getMessages(), List.<String>of())
                        .stream()
                        .filter(StringUtils::hasText)
                        .map(messagesBundle::getString)
                        .forEach(status::addError);
            }
        });

        if (status.hasErrors()) {
            status.withStatus(UploadStatus.ERROR_ON_SAVE);
            return status.build();
        }

        plannedOrders.forEach(plannedOrder -> {
            int processedItemsCount = plannedOrder.getPlannedOrderItems().size();
            CargoType cargoType = plannedOrder.getCargoType();

            log.debug("Processed {} rows for cargo type: {}", processedItemsCount, cargoType.name());
            status.addInfo(format(filesImporterMessagesBundle.getString(PROCESSED_ROWS_COUNT_BY_CARGO_TYPE),
                    getEnumDescriptionFromBundle(enumsBundle, cargoType),
                    processedItemsCount));
        });

        status.withStatus(UploadStatus.SUCCESS);
        status.withObject(plannedOrders);

        return status.build();
    }

    private List<PartitionAmountDto> buildPartitionAmounts(List<Optional<BigDecimal>> amounts,
                                                           PlanningPeriod period) {

        val partitions = period.getPartitions();
        return IntStream.range(0, period.getType().partitionsCount())
                .mapToObj(i -> PartitionAmountDto.builder()
                        .partitionStart(partitions.get(i).getStart())
                        .amount(amounts.get(i).orElse(BigDecimal.ZERO))
                        .build())
                .toList();
    }

    private List<PlannedOrderDto> buildPlannedOrders(Map<CargoType, List<PlannedOrderItemDto>> itemsByCargoType,
                                                     PlannedOrderUploadContext context) {
        return itemsByCargoType.entrySet()
                .stream()
                .map(entry -> {
                    CargoType cargoType = entry.getKey();
                    List<PlannedOrderItemDto> items = entry.getValue();

                    if (items.isEmpty()) {
                        log.debug("No order items found for cargo type: {}", cargoType.name());
                    }

                    return PlannedOrderDto.builder()
                            .id(UUID.randomUUID())
                            .period(context.getPlanningPeriod().getStart())
                            .type(context.getPlanningPeriod().getType())
                            .cargoType(cargoType)
                            .changeNumber(context.getVersion())
                            .plannedOrderItems(items)
                            .settings(buildSettings(items))
                            .build();
                })
                .toList();
    }

    private List<SettingDto> buildSettings(List<PlannedOrderItemDto> items) {
        Map<MaterialTechnicalResourceNodeDto, List<PlannedOrderItemDto>> itemsByProduct = items.stream()
                .collect(Collectors.groupingBy(
                        PlannedOrderItemDto::getProduct,
                        LinkedHashMap::new,
                        Collectors.toList()));

        List<SettingDto> settings = new ArrayList<>();
        int productSortNumber = 0;

        for (var productEntry : itemsByProduct.entrySet()) {
            MaterialTechnicalResourceNodeDto product = productEntry.getKey();

            List<ProducerRouteNodeDto> producerRouteNodes = buildProducerRouteNodes(productEntry.getValue());
            List<SettingSalesPlaceDto> groupedSalesPlaces
                    = buildGroupedSalesPlaces(productEntry.getValue(), producerRouteNodes);

            SettingDto setting = SettingDto.builder()
                    .product(product)
                    .producerRouteNodes(producerRouteNodes)
                    .groupedSalesPlaces(groupedSalesPlaces)
                    .sortNumber(productSortNumber++)
                    .build();

            settings.add(setting);
        }

        return settings;
    }

    private List<ProducerRouteNodeDto> buildProducerRouteNodes(List<PlannedOrderItemDto> items) {
        Set<ProducerRouteNodeDto> uniqueRouteNodes = new LinkedHashSet<>();
        int sortNumber = 0;

        for (PlannedOrderItemDto item : items) {
            ProducerRouteNodeDto producerRouteNode = ProducerRouteNodeDto.builder()
                    .id(UUID.randomUUID())
                    .producer(item.getProducer())
                    .departurePoint(item.getDeparturePoint())
                    .build();

            if (uniqueRouteNodes.add(producerRouteNode)) {
                producerRouteNode.setSortNumber(sortNumber++);
            }
        }

        return new ArrayList<>(uniqueRouteNodes);
    }

    private List<SettingSalesPlaceDto> buildGroupedSalesPlaces(List<PlannedOrderItemDto> items,
                                                               List<ProducerRouteNodeDto> producerRouteNodes) {

        return IntStream.range(0, items.size())
                .mapToObj(i -> buildSettingSalesPlace(items.get(i), producerRouteNodes, i))
                .toList();
    }

    private SettingSalesPlaceDto buildSettingSalesPlace(PlannedOrderItemDto item,
                                                        List<ProducerRouteNodeDto> producerRouteNodes,
                                                        int sortNumber) {

        ProducerRouteNodeDto producerRouteNode = producerRouteNodes.stream()
                .filter(p -> Objects.equals(p.getProducer(), item.getProducer()))
                .filter(p -> Objects.equals(p.getDeparturePoint(), item.getDeparturePoint()))
                .findFirst()
                .orElse(null);

        return SettingSalesPlaceDto.builder()
                .salesPlace(item.getSalesPlace())
                .direction(item.getDirection())
                .producerRouteNode(producerRouteNode)
                .sortNumber(sortNumber)
                .build();
    }
}
