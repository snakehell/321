package com.icicall.lukoil.superproject.integration.transshipmentacts;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActService;
import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.common.integration.transshipmentacts.PreviousStageTransshipmentActData;
import com.icicall.lukoil.superproject.domain.main.Amount;
import com.icicall.lukoil.superproject.domain.main.Approval;
import com.icicall.lukoil.superproject.domain.main.EntityCodeType;
import com.icicall.lukoil.superproject.domain.main.enums.CargoType;
import com.icicall.lukoil.superproject.domain.main.enums.SalesMarket;
import com.icicall.lukoil.superproject.domain.main.enums.TransportationType;
import com.icicall.lukoil.superproject.domain.main.inventories.Inventory;
import com.icicall.lukoil.superproject.domain.main.inventories.InventoryPosition;
import com.icicall.lukoil.superproject.domain.main.materialtechnicalresources.MaterialTechnicalResource;
import com.icicall.lukoil.superproject.domain.main.planbatches.PlanBatch;
import com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequestBody;
import com.icicall.lukoil.superproject.domain.main.shipments.Shipment;
import com.icicall.lukoil.superproject.domain.main.tankers.Tanker;
import com.icicall.lukoil.superproject.domain.main.tankers.TankerName;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.ActionType;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.OilQualityIndicator;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentAct;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentActPosition;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentActPositionCode;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.VolumeWeightRecalculationParam;
import com.icicall.lukoil.superproject.integration.exporter.ConvertEntityToRequestDtoStrategy;
import com.icicall.lukoil.superproject.integration.exporter.ExportResult;
import com.icicall.lukoil.superproject.integration.utils.EntityUtils;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.RequiredArgsConstructor;
import lombok.Value;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.data.util.Optionals;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.icicall.lukoil.superproject.common.tankers.TankerNameByDateMatcher.findByDate;
import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;
import static com.icicall.lukoil.superproject.domain.main.EntityCodeType.EXTERNAL;
import static com.icicall.lukoil.superproject.domain.main.EntityCodeType.OUTBOUND;
import static com.icicall.lukoil.superproject.integration.utils.Constants.PIPE_VEHICLE_NUMBER;
import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.reducing;
import static java.util.stream.Collectors.toList;

@Component
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class ConvertTransshipmentActPositionsToTransshipmentActDtoStrategy implements
        ConvertEntityToRequestDtoStrategy<Collection<TransshipmentActPosition>, Collection<TransshipmentActDto>> {
    TransshipmentActService transshipmentActService;

    @Override
    public Collection<TransshipmentActDto> convert(
            Collection<TransshipmentActPosition> transshipmentActPositions, ExportResult.Builder exportResult) {
        Map<String, List<TransshipmentActPosition>> allPositionsByExternalCodes =
                Optional.of(transshipmentActPositions)
                .map(c -> c.stream()
                        .map(p -> extractField(p.getCode(EXTERNAL), TransshipmentActPositionCode::getValue))
                        .filter(StringUtils::hasText)
                        .collect(Collectors.toList()))
                .map(c -> transshipmentActService.getActPositions(c, EXTERNAL))
                .stream()
                .flatMap(Collection::stream)
                .collect(groupingBy(p -> extractField(p.getCode(EXTERNAL), TransshipmentActPositionCode::getValue)));

        return transshipmentActPositions.stream()
                .collect(groupingBy(p -> new Group<>(p, EXTERNAL, TransshipmentActPosition::getTransshipmentAct)))
                .entrySet()
                .stream()
                .map(e -> map(e.getKey().getEntity(),
                        e.getKey().getCode(),
                        allPositionsByExternalCodes.getOrDefault(e.getKey().getCode(), Collections.emptyList()),
                        e.getValue()))
                .filter(a -> !a.getPositions().isEmpty())
                .collect(Collectors.toList());
    }

    @Override
    public Collection<IntegrationRequestBody> convert(Collection<TransshipmentActPosition> entity,
                                                      Collection<TransshipmentActDto> requestDto,
                                                      ObjectMapper objectMapper) throws JsonProcessingException {
        Collection<IntegrationRequestBody> bodies = new ArrayList<>();

        val acts = entity.stream()
                .map(TransshipmentActPosition::getTransshipmentAct)
                .distinct()
                .collect(toList());

        for (TransshipmentAct transshipmentAct : acts) {
            Collection<TransshipmentActDto> dto = find(transshipmentAct, requestDto);
            if (!dto.isEmpty()) {
                bodies.add(convert(transshipmentAct, dto, objectMapper));
            } else {
                log.error("Integration transshipment act DTOs for {} not found",
                        transshipmentAct.getId());
            }
        }

        return bodies;
    }

    private IntegrationRequestBody convert(TransshipmentAct transshipmentAct,
                                           Collection<TransshipmentActDto> dto,
                                           ObjectMapper objectMapper) throws JsonProcessingException {
        IntegrationRequestBody integrationRequestBody = new IntegrationRequestBody();
        integrationRequestBody.setEntityId(transshipmentAct.getId().toString());
        integrationRequestBody.setEntityIntegrationVersion(
                extractField(transshipmentAct.getApproval(), Approval::getTimestamp));
        integrationRequestBody.setSerializedBody(objectMapper.writeValueAsString(dto));

        return integrationRequestBody;
    }

    private TransshipmentActDto map(TransshipmentAct act,
                                    String externalCode,
                                    Collection<TransshipmentActPosition> changedPositions,
                                    Collection<TransshipmentActPosition> allPositions) {
        TransshipmentActDto actDto = new TransshipmentActDto();

        actDto.setId(act.getId().toString());
        actDto.setNumber(act.getNumber());
        actDto.setDate(act.getDate());
        actDto.setDeliveryDate(act.getDeliveryDate());
        actDto.setOperation(DataMapper.convert(act.getOperation()));
        actDto.setTransshipmentPointCode(act.getTransshipmentPoint().getCode());
        actDto.setTransportationTypeCode(act.getShipmentCondition().getCode());

        if (act.getDestinationPoint() != null) {
            actDto.setDestinationPointCode(act.getDestinationPoint().getCode());
        }

        addPositions(actDto, externalCode, changedPositions, allPositions);
        addVolumeWeightRecalculationParams(actDto, act.getVolumeWeightRecalculationParams());

        return actDto;
    }

    private void addPositions(TransshipmentActDto actDto,
                              String externalCode,
                              Collection<TransshipmentActPosition> changedPositions,
                              Collection<TransshipmentActPosition> allPositions) {
        List<TransshipmentActPosition> changedPositionsRemains = new ArrayList<>(changedPositions);

        List<TransshipmentActPositionDto> dtos = allPositions.stream()
                .collect(groupingBy(p -> extractField(p.getCode(OUTBOUND), TransshipmentActPositionCode::getValue, ""),
                        groupingBy(p ->
                                PositionGroup.of(p, transshipmentActService.findPreviousStageActData(p.getId())))))
                .entrySet()
                .stream()
                .flatMap(e -> buildPosition(e.getKey(), externalCode, e.getValue(), changedPositionsRemains))
                .collect(Collectors.toCollection(ArrayList::new));

        if (!changedPositionsRemains.isEmpty()) {
            dtos.addAll(changedPositionsRemains.stream()
                    .collect(groupingBy(p ->
                                    extractField(p.getCode(OUTBOUND), TransshipmentActPositionCode::getValue, ""),
                            groupingBy(p ->
                                    PositionGroup.of(p, transshipmentActService.findPreviousStageActData(p.getId())))))
                    .entrySet()
                    .stream()
                    .flatMap(e -> buildPosition(e.getKey(), externalCode, e.getValue(), changedPositionsRemains))
                    .collect(Collectors.toList()));
        }

        actDto.setPositions(dtos);
    }

    private Stream<TransshipmentActPositionDto> buildPosition(String positionId,
                                                          String externalCode,
                                                          Map<PositionGroup, List<TransshipmentActPosition>> positions,
                                                          List<TransshipmentActPosition> changedPositions) {
        PositionIdResolveHelper positionIdResolveHelper = new PositionIdResolveHelper(positionId, positions.size());

        return positions.entrySet()
                .stream()
                .map(e -> {
                    final PositionGroup positionGroup = e.getKey();
                    final List<TransshipmentActPosition> actPositions = e.getValue();
                    final boolean changed = actPositions.stream()
                            .anyMatch(changedPositions::contains);
                    final boolean allDeleted = actPositions.stream()
                            .allMatch(TransshipmentActPosition::isDeleted);
                    final String resolvedPositionId = positionIdResolveHelper.getPositionId(changed);

                    if ((allDeleted && !StringUtils.hasText(positionId))
                            && !changed) {
                        return null;
                    }

                    TransshipmentActPositionDto dto = new TransshipmentActPositionDto();

                    dto.setId(resolvedPositionId);
                    dto.setTicket(externalCode);
                    dto.setOrder(positionGroup.getOrder());
                    dto.setOrderPosition(positionGroup.getOrderPosition());
                    dto.setMaterialCode(positionGroup.getMaterialCode());
                    dto.setPlanBatchNumber(positionGroup.getPlanBatch());

                    dto.setDeleted(EntityUtils.resolveDeletedSign(allDeleted));

                    dto.setVehicleCode(positionGroup.getVehicleCode());
                    dto.setVehicleNumber(positionGroup.getVehicleNumber());
                    dto.setRouteChangeIndicator(positionGroup.getRouteChangeIndicator());

                    dto.setQuantityNet(actPositions.stream()
                            .filter(p -> !p.isDeleted() || (allDeleted && StringUtils.hasText(positionId)))
                            .map(TransshipmentActPosition::getAmount)
                            .map(Amount::getValue)
                            .reduce(BigDecimal.ZERO, BigDecimal::add));

                    dto.setUomCode(positionGroup.getUomCode());
                    dto.setRouteTelegramNumber(positionGroup.getRouteTelegram());
                    dto.setRouteTelegramDate(positionGroup.getRouteTelegramDate());
                    dto.setContainerNumber(positionGroup.getContainerNumber());
                    dto.setCustomsCargoDeclaration(positionGroup.getCcd());
                    dto.setActNumberPrevious(positionGroup.getActNumberPrevious());
                    dto.setActDatePrevious(positionGroup.getActDatePrevious());
                    dto.setVehicleCodePrevious(positionGroup.getVehicleCodePrevious());
                    dto.setVehicleNumberPrevious(positionGroup.getVehicleNumberPrevious());
                    dto.setVehicleNameId(positionGroup.getVehicleNameId());
                    dto.setVehicleNameIdPrevious(positionGroup.getVehicleNameIdPrevious());
                    dto.setInventoryBatchPrev(positionGroup.getInventoryCode());

                    dto.setAdditionalUoms(actPositions.stream()
                            .filter(p -> !p.isDeleted() || (allDeleted && StringUtils.hasText(positionId)))
                            .flatMap(p -> p.getAdditionalAmounts().stream())
                            .collect(groupingBy(Amount::getUom,
                                    reducing(BigDecimal.ZERO, Amount::getValue, BigDecimal::add)))
                            .entrySet()
                            .stream()
                            .map(a -> new AdditionalUomDto(a.getKey().getCode(), a.getValue()))
                            .collect(Collectors.toList()));

                    changedPositions.removeIf(p -> e.getValue().contains(p));
                    actPositions.forEach(p -> {
                        TransshipmentActPositionCode code = p.findCode(OUTBOUND)
                                        .orElseGet(() -> {
                                            TransshipmentActPositionCode created = new TransshipmentActPositionCode();
                                            created.setPosition(p);
                                            created.setType(OUTBOUND);
                                            return created;
                                        });
                        code.setValue(resolvedPositionId);
                        transshipmentActService.save(code);
                    });

                    return dto;
                })
                .filter(Objects::nonNull);
    }

    private void addVolumeWeightRecalculationParams(TransshipmentActDto actDto,
                                                    Collection<VolumeWeightRecalculationParam> params) {
        if (!CollectionUtils.isEmpty(params)) {
            DecimalFormatSymbols dfs = new DecimalFormatSymbols();
            dfs.setDecimalSeparator('.');
            DecimalFormat df = new DecimalFormat("#.######", dfs);

            List<VolumeWeightRecalculationParamDto> result = params.stream()
                    .filter(p -> p.getValue() != null || StringUtils.hasText(p.getStringValue()))
                    .map(p -> {
                        String code = DataMapper.convert(p.getQualityIndicator());
                        if (StringUtils.hasText(code)) {
                            VolumeWeightRecalculationParamDto dto = new VolumeWeightRecalculationParamDto();
                            dto.setCode(code);
                            if (StringUtils.hasText(p.getStringValue())) {
                                dto.setValue(p.getStringValue());
                            } else {
                                dto.setValue(df.format(p.getValue()));
                            }

                            if (p.getUom() != null) {
                                dto.setUomCode(p.getUom().getCode());
                            }

                            return dto;
                        } else {
                            return null;
                        }
                    })
                    .filter(Objects::nonNull)
                    .collect(Collectors.toCollection(ArrayList::new));

            Optionals.firstNonEmpty(
                    () -> params.stream()
                                    .filter(p -> p.getQualityIndicator() == OilQualityIndicator.DENSITY_20)
                                    .findFirst(),
                    () -> params.stream()
                            .filter(p -> p.getQualityIndicator() == OilQualityIndicator.DENSITY_15)
                            .findFirst())
                    .ifPresent(i -> {
                        String temperatureValue = i.getQualityIndicator() == OilQualityIndicator.DENSITY_20
                                ? "20"
                                : "15";

                        VolumeWeightRecalculationParamDto dto = new VolumeWeightRecalculationParamDto();
                        dto.setCode("MTTMP");
                        dto.setValue(temperatureValue);
                        dto.setUomCode(KsssCodeConstants.Uom.CELSIUS);
                        result.add(dto);

                        dto = new VolumeWeightRecalculationParamDto();
                        dto.setCode("TSTMP");
                        dto.setValue(temperatureValue);
                        dto.setUomCode(KsssCodeConstants.Uom.CELSIUS);
                        result.add(dto);

                        dto = new VolumeWeightRecalculationParamDto();
                        dto.setCode("TDICH");
                        dto.setValue(df.format(i.getValue().movePointRight(3)));
                        dto.setUomCode(KsssCodeConstants.Uom.KG_PER_CUBIC_METER);
                        result.add(dto);
                    });

            actDto.setVolumeWeightRecalculationParams(result);
        }
    }

    private Collection<TransshipmentActDto> find(TransshipmentAct entity,
                                                 Collection<TransshipmentActDto> requestDto) {
        val entityId = entity.getId().toString();

        return requestDto.stream()
                .filter(d -> entityId.equals(d.getId()))
                .collect(toList());
    }

    @Value
    private static class Group<T> {
        String code;
        T entity;

        Group(TransshipmentActPosition position,
                EntityCodeType entityCodeType,
                Function<TransshipmentActPosition, T> entityExtractor) {
            this.code = extractField(position.getCode(entityCodeType), TransshipmentActPositionCode::getValue);
            this.entity = entityExtractor.apply(position);
        }
    }

    @Value
    @Builder
    private static class PositionGroup {
        //TODO: get rid
        /**
         * Временное поле для корректной группировки позиций актов по нефти.
         */
        String code;
        String order;
        Integer orderPosition;
        UUID material;
        String materialCode;
        String planBatch;
        String vehicleCode;
        String vehicleNumber;
        Boolean routeChangeIndicator;
        UUID uom;
        String uomCode;
        String vehicleNameId;
        String vehicleNameIdPrevious;
        UUID shippingDocumentId;
        String routeTelegram;
        LocalDate routeTelegramDate;
        String containerNumber;
        String ccd;
        String actNumberPrevious;
        LocalDate actDatePrevious;
        String vehicleCodePrevious;
        String vehicleNumberPrevious;
        String inventoryCode;

        static PositionGroup of(TransshipmentActPosition position,
                                Optional<PreviousStageTransshipmentActData> previousActData) {
            final TransshipmentAct transshipmentAct = position.getTransshipmentAct();
            final boolean pipeTransportation =
                    transshipmentAct.getShipmentCondition().getTransportationType() == TransportationType.PIPE;
            final boolean waterShipmentCondition =
                    transshipmentAct.getShipmentCondition().getTransportationType() == TransportationType.WATER;

            PositionGroup.PositionGroupBuilder builder = PositionGroup.builder();

            if (transshipmentAct.getCargoType() == CargoType.OIL) {
                builder.code(extractField(position.getCode(OUTBOUND),
                        TransshipmentActPositionCode::getValue,
                        position.getId().toString()));
            }

            if (pipeTransportation) {
                builder.vehicleNumber(PIPE_VEHICLE_NUMBER);
            }

            boolean inventorySurplus = position.getInventoryPositionSurplus() != null
                    && position.getPreviousTransshipmentAct() == null;

            Optional<Shipment> foundShipment =
                    Optionals.firstNonEmpty(() -> Optional.ofNullable(position.getShipment()),
                            () -> Optional.ofNullable(position.getInventoryPositionSurplus())
                                    .filter(p -> inventorySurplus)
                                    .map(InventoryPosition::getShipment));

            if (foundShipment.isPresent()) {
                Shipment shipment = foundShipment.get();

                if (SalesMarket.EXPORT == shipment.getSalesMarket()) {
                    builder.order(shipment.getOrderNumberLukoil());

                    if (StringUtils.hasText(shipment.getOrderPositionLukoil())) {
                        Integer orderPosition;
                        try {
                            orderPosition = Integer.parseInt(shipment.getOrderPositionLukoil());
                        } catch (NumberFormatException e) {
                            orderPosition = null;
                        }
                        builder.orderPosition(orderPosition);
                    }
                } else {
                    builder.order(shipment.getShipmentRequest());
                }

                if (!pipeTransportation
                        && position.getPreviousTransshipmentAct() == null
                        && !inventorySurplus) {
                    builder.vehicleNumber(shipment.getVehicleNumber());
                }
            }

            previousActData.ifPresent(d -> {
                builder.actNumberPrevious(d.getActNumber())
                        .actDatePrevious(d.getActDate())
                        .vehicleNameIdPrevious(d.getVehicleNameId())
                        .vehicleNumberPrevious(d.isPipeTransportation()
                                ? PIPE_VEHICLE_NUMBER
                                : d.getVehicleNumber())
                        .vehicleCodePrevious(d.getVehicleCode());

                if (transshipmentAct.getActType().getActionType() == ActionType.RECEIPT) {
                    builder.vehicleCode(d.getVehicleCode())
                            .vehicleNumber(d.isPipeTransportation()
                                    ? PIPE_VEHICLE_NUMBER
                                    : d.getVehicleNumber())
                            .vehicleNameId(d.getVehicleNameId());
                }
            });

            if (inventorySurplus) {
                Inventory inventory = position.getInventoryPositionSurplus().getInventory();

                builder.inventoryCode(position.getInventoryPositionSurplus().getExternalCode())
                        .actNumberPrevious(inventory.getNumber())
                        .actDatePrevious(inventory.getDate())
                        .vehicleNumberPrevious(null)
                        .vehicleCodePrevious(null);
            }

            if (transshipmentAct.getMaterial() != null) {
                MaterialTechnicalResource material = transshipmentAct.getMaterial();

                builder.material(material.getId())
                        .materialCode(material.getCode());
            }

            if (position.getPlanBatch() != null) {
                PlanBatch positionPlanBatch = position.getPlanBatch();

                if (positionPlanBatch.getCargoType() == CargoType.OIL
                        || positionPlanBatch.getCargoType() == CargoType.GAS_CONDENSATE) {
                    builder.planBatch(positionPlanBatch.getId().toString());
                }

                if (pipeTransportation && positionPlanBatch.getBusinessOperation().isTransportable()) {
                    Optional.ofNullable(positionPlanBatch.getShippingDocument())
                            .ifPresent(shippingDocument -> builder.shippingDocumentId(shippingDocument.getId())
                                    .routeTelegram(shippingDocument.getRouteTelegramNumber())
                                    .routeTelegramDate(shippingDocument.getRouteTelegramDate()));
                }
            }

            if (waterShipmentCondition && transshipmentAct.getTanker() != null) {
                fillVehicleData(builder, transshipmentAct.getTanker(), transshipmentAct.getDate());
            }

            if (StringUtils.hasText(transshipmentAct.getVehicleNumber())) {
                builder.vehicleNumber(transshipmentAct.getVehicleNumber());
            }

            if (StringUtils.hasText(position.getCustomsCargoDeclaration())) {
                builder.ccd(position.getCustomsCargoDeclaration());
            }

            if (transshipmentAct.getSalesOrder() != null) {
                builder.order(transshipmentAct.getSalesOrder().getCode());

                if (transshipmentAct.getSalesOrderPosition() != null) {
                    builder.orderPosition(transshipmentAct.getSalesOrderPosition().getPositionNumber());
                }
            }

            builder.routeChangeIndicator(EntityUtils.convertSign(position.getRouteChangeIndicator()))
                    .uom(position.getAmount().getUom().getId())
                    .uomCode(position.getAmount().getUom().getCode())
                    .containerNumber(position.getContainerNumber());

            return builder.build();
        }

        private static void fillVehicleData(PositionGroup.PositionGroupBuilder builder, Tanker tanker, LocalDate date) {
            if (tanker != null) {
                builder.vehicleCode(tanker.getId().toString());

                TankerName tankerName = getTankerNameByDate(tanker, date);

                if (tankerName != null) {
                    builder.vehicleNumber(tankerName.getName())
                            .vehicleNameId(tankerName.getId().toString());
                }
            }
        }

        private static TankerName getTankerNameByDate(Tanker tanker, LocalDate date) {
            if (tanker == null) {
                return null;
            }

            List<TankerName> tankerNames = tanker.getTankerNames();

            if (tankerNames == null || tankerNames.isEmpty()) {
                return null;
            }

            TankerName lastElement = tankerNames.stream()
                    .max(Comparator.comparing(TankerName::getSinceDate))
                    .get();

            if (date == null || lastElement.getSinceDate().compareTo(date) <= 0) {
                return lastElement;
            }

            return findByDate(tankerNames, TankerName::getSinceDate, TankerName::getTillDate, date)
                    .orElse(null);
        }
    }

    @RequiredArgsConstructor
    @FieldDefaults(level = AccessLevel.PRIVATE)
    private static class PositionIdResolveHelper {
        final String positionId;
        final int total;
        boolean used = false;
        int request = 0;

        String getPositionId(boolean changedPositions) {
            request += 1;

            if (used || !StringUtils.hasText(positionId)) {
                return UUID.randomUUID().toString();
            }
            if (total == request) {
                used = true;
                return positionId;
            }
            if (changedPositions) {
                return UUID.randomUUID().toString();
            } else {
                used = true;
                return positionId;
            }
        }
    }
}
