package com.icicall.lukoil.superproject.web.plannedorders.uploading;

import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.common.uploads.UploadResult;
import com.icicall.lukoil.superproject.common.uploads.filescontent.planning.PlannedOrderUploadDto;
import com.icicall.lukoil.superproject.common.utils.Cache;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.ItemType;
import com.icicall.lukoil.superproject.common.web.plannedorders.PlannedOrderDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.SalesPlaceDirection;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.salesplaces.SalesPlaceDto;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import com.icicall.lukoil.superproject.upload.files.importer.utils.ConversionUtils;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.stream.Stream;

import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.SALES_PLACE_DIRECTION_NOT_FOUND;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.UNKNOWN_OBJECT_CODE;
import static java.text.MessageFormat.format;

@FieldDefaults(level = AccessLevel.PRIVATE)
@Slf4j
class PlannedOrderUploadStateTracker {

    final Cache<String, MaterialTechnicalResourceNodeDto> materials;
    final Cache<String, CounterpartyDto> producers;
    final Cache<String, RouteNodeDto> routeNodes;
    final Cache<String, SalesPlaceDto> salesPlaces;
    final ResourceBundle filesImporterMessagesBundle;

    @Getter
    CargoType cargoType;
    @Getter
    MaterialTechnicalResourceNodeDto product;
    @Getter
    CounterpartyDto producer;
    @Getter
    RouteNodeDto departurePoint;
    @Getter
    SalesPlaceDto salesPlace;
    @Getter
    ItemType itemType;
    @Getter
    SalesPlaceDirection direction;
    @Getter
    List<Optional<BigDecimal>> amounts = new ArrayList<>();
    @Getter
    boolean processable;
    @Getter
    boolean processingFinished;
    @Getter
    UploadResult.Builder<Collection<PlannedOrderDto>> status;

    PlannedOrderUploadStateTracker(ResourceBundle filesImporterMessagesBundle,
                                   Cache<String, MaterialTechnicalResourceNodeDto> materials,
                                   Cache<String, CounterpartyDto> producers,
                                   Cache<String, RouteNodeDto> routeNodes,
                                   Cache<String, SalesPlaceDto> salesPlaces) {

        this.filesImporterMessagesBundle = filesImporterMessagesBundle;
        this.materials = materials;
        this.producers = producers;
        this.routeNodes = routeNodes;
        this.salesPlaces = salesPlaces;

        status = UploadResult.builder();

        cargoType = CargoType.OIL;
        itemType = ItemType.ORDINARY;
        product = materials.find(KsssCodeConstants.MaterialTechnicalResources.OIL)
                .orElseThrow(() -> new IllegalStateException("Missing material for oil cargo type"));

        processable = false;
        processingFinished = false;
    }

    public void updateFrom(PlannedOrderUploadDto uploadDto) {
        processable = false;

        if (StringUtils.isBlank(uploadDto.getName())) {
            processingFinished = true;
            return;
        }

        boolean productFilled = !StringUtils.isBlank(uploadDto.getProductCode());
        boolean producerFilled = !StringUtils.isBlank(uploadDto.getProducerCode());
        boolean departurePointFilled = !StringUtils.isBlank(uploadDto.getDeparturePointCode());
        boolean salesPlaceFilled = !StringUtils.isBlank(uploadDto.getSalesPlaceCode());
        boolean groupFilled = !StringUtils.isBlank(uploadDto.getGroup());

        if (!productFilled && !producerFilled && !departurePointFilled && !salesPlaceFilled && groupFilled) {
            GroupMapping groupMapping = GroupMapping.fromGroupName(uploadDto.getGroup());
            itemType = groupMapping.getItemType();
            Optional.ofNullable(groupMapping.getCargoType())
                    .ifPresent(c -> {
                        cargoType = c;
                        product = null;
                    });

            producer = null;
            departurePoint = null;
            salesPlace = null;
            direction = null;
            amounts = Collections.emptyList();

            return;
        }

        if (productFilled) {
            String productCode = StringUtils.strip(uploadDto.getProductCode());
            materials.find(productCode)
                    .ifPresentOrElse(p -> product = p,
                            () -> {
                                product = null;
                                status.addError(UploadResult.Category.MISSING_ENTITY,
                                        PlannedOrderUploadDto.Fields.productCode,
                                        productCode,
                                        format(filesImporterMessagesBundle.getString(UNKNOWN_OBJECT_CODE),
                                                productCode));
                            });

            producer = null;
            departurePoint = null;
            salesPlace = null;
            direction = null;
            amounts = Collections.emptyList();

            return;
        }

        if (producerFilled) {
            String producerCode = StringUtils.strip(uploadDto.getProducerCode());
            producers.find(producerCode)
                    .ifPresentOrElse(p -> producer = p,
                            () -> {
                                producer = null;
                                status.addError(UploadResult.Category.MISSING_ENTITY,
                                        PlannedOrderUploadDto.Fields.producerCode,
                                        producerCode,
                                        format(filesImporterMessagesBundle.getString(UNKNOWN_OBJECT_CODE),
                                                producerCode));
                            });

            departurePoint = null;
            salesPlace = null;
            direction = null;
            amounts = Collections.emptyList();

            return;
        }

        if (departurePointFilled) {
            String departurePointCode = StringUtils.strip(uploadDto.getDeparturePointCode());
            routeNodes.find(departurePointCode)
                    .ifPresentOrElse(dp -> departurePoint = dp,
                            () -> {
                                departurePoint = null;
                                status.addError(UploadResult.Category.MISSING_ENTITY,
                                        PlannedOrderUploadDto.Fields.departurePointCode,
                                        departurePointCode,
                                        format(filesImporterMessagesBundle.getString(UNKNOWN_OBJECT_CODE),
                                                departurePointCode));
                            });

            salesPlace = null;
            direction = null;
            amounts = Collections.emptyList();

            if (itemType != ItemType.EXCHANGE_RESOURCE) {
                return;
            }
        }

        if (salesPlaceFilled) {
            String salesPlaceCode = StringUtils.strip(uploadDto.getSalesPlaceCode());
            salesPlaces.find(salesPlaceCode)
                    .ifPresentOrElse(sp -> salesPlace = sp,
                            () -> {
                                salesPlace = null;
                                status.addError(UploadResult.Category.MISSING_REQUIRED_FIELDS,
                                        PlannedOrderUploadDto.Fields.salesPlaceCode,
                                        salesPlaceCode,
                                        format(filesImporterMessagesBundle.getString(UNKNOWN_OBJECT_CODE),
                                                salesPlaceCode));
                            });

            direction = Optional.ofNullable(uploadDto.getGroup())
                    .map(StringUtils::strip)
                    .map(String::toUpperCase)
                    .flatMap(d -> Arrays.stream(SalesPlaceDirection.values())
                            .filter(e -> e.name().equals(d))
                            .findFirst())
                    .orElse(null);

            if (direction == null) {
                status.addError(UploadResult.Category.MISSING_REQUIRED_FIELDS,
                        PlannedOrderUploadDto.Fields.group,
                        uploadDto.getGroup(),
                        format(filesImporterMessagesBundle.getString(SALES_PLACE_DIRECTION_NOT_FOUND),
                                extractField(salesPlace, SalesPlaceDto::getName, salesPlaceCode)));
            }
        }

        amounts = extractAmounts(uploadDto);
        if (!hasPositiveAmount(amounts)) {
            log.debug("Skipping row {}: no positive amounts", uploadDto.getLineNumber());
        } else {
            processable = true;
        }
    }

    private List<Optional<BigDecimal>> extractAmounts(PlannedOrderUploadDto dto) {
        return Stream.of(dto.getAmount1(), dto.getAmount2(), dto.getAmount3(), dto.getAmount4())
                .map(ConversionUtils::convertToBigDecimal)
                .toList();
    }

    private boolean hasPositiveAmount(List<Optional<BigDecimal>> amounts) {
        return amounts.stream()
                .flatMap(Optional::stream)
                .anyMatch(amount -> amount.signum() > 0);
    }

    @AllArgsConstructor(access = AccessLevel.PRIVATE)
    @Getter(value = AccessLevel.PRIVATE)
    @FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
    private enum GroupMapping {
        THIRD_PARTY_RESOURCE("third_party_resource", ItemType.THIRD_PARTY_RESOURCE, null),
        EXCHANGE_RESOURCE("exchange_resource", ItemType.EXCHANGE_RESOURCE, null),
        OIL_PRODUCT("oil_product", ItemType.ORDINARY, CargoType.OIL_PRODUCT);

        String groupName;
        ItemType itemType;
        CargoType cargoType;

        static GroupMapping fromGroupName(String groupName) {
            String normalized = StringUtils.strip(groupName);
            return Arrays.stream(values())
                    .filter(mapping -> mapping.groupName.equals(normalized))
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("Unknown group: " + groupName));
        }
    }
}
