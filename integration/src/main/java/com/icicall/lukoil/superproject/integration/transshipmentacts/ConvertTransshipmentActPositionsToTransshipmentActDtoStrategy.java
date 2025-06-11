package com.icicall.lukoil.superproject.integration.transshipmentacts;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActService;
import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.domain.main.Amount;
import com.icicall.lukoil.superproject.domain.main.Approval;
import com.icicall.lukoil.superproject.domain.main.EntityCodeType;
import com.icicall.lukoil.superproject.domain.main.enums.CargoType;
import com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequestBody;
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
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;
import static com.icicall.lukoil.superproject.domain.main.EntityCodeType.EXTERNAL;
import static com.icicall.lukoil.superproject.domain.main.EntityCodeType.OUTBOUND;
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
        actDto.setOilProduct(act.getCargoType().equals(CargoType.OIL_PRODUCT));
        actDto.setRemoteTerminal(transshipmentActService.checkIfActFromRemoteTerminal(act.getId()));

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
                                PositionGroupData.of(p, transshipmentActService.findPreviousStageActData(p.getId())))))
                .entrySet()
                .stream()
                .flatMap(e -> buildPosition(e.getKey(), externalCode, e.getValue(), changedPositionsRemains))
                .collect(Collectors.toCollection(ArrayList::new));

        if (!changedPositionsRemains.isEmpty()) {
            dtos.addAll(changedPositionsRemains.stream()
                    .collect(groupingBy(p ->
                                    extractField(p.getCode(OUTBOUND), TransshipmentActPositionCode::getValue, ""),
                            groupingBy(p -> PositionGroupData.of(p,
                                    transshipmentActService.findPreviousStageActData(p.getId())))))
                    .entrySet()
                    .stream()
                    .flatMap(e -> buildPosition(e.getKey(), externalCode, e.getValue(), changedPositionsRemains))
                    .toList());
        }

        actDto.setPositions(dtos);
    }

    private Stream<TransshipmentActPositionDto> buildPosition(String positionId,
                                                      String externalCode,
                                                      Map<PositionGroupData, List<TransshipmentActPosition>> positions,
                                                      List<TransshipmentActPosition> changedPositions) {
        PositionIdResolveHelper positionIdResolveHelper = new PositionIdResolveHelper(positionId, positions.size());

        return positions.entrySet()
                .stream()
                .map(e -> {
                    final PositionGroupData positionGroup = e.getKey();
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
                    dto.setVehicleImo(positionGroup.getVehicleImo());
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
