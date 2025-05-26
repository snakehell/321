package com.icicall.lukoil.superproject.integration.inventoryacts;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.common.tankers.TankerNameByDateMatcher;
import com.icicall.lukoil.superproject.domain.main.Approval;
import com.icicall.lukoil.superproject.domain.main.counterparties.CounterpartyCode;
import com.icicall.lukoil.superproject.domain.main.enums.TransportationType;
import com.icicall.lukoil.superproject.domain.main.inventories.Inventory;
import com.icicall.lukoil.superproject.domain.main.inventories.InventoryPosition;
import com.icicall.lukoil.superproject.domain.main.inventories.ShortageAllocation;
import com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequestBody;
import com.icicall.lukoil.superproject.domain.main.tankers.TankerName;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentAct;
import com.icicall.lukoil.superproject.integration.exporter.ConvertEntityToRequestDtoStrategy;
import com.icicall.lukoil.superproject.integration.exporter.ExportResult;
import com.icicall.lukoil.superproject.integration.utils.EntityUtils;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;
import static com.icicall.lukoil.superproject.integration.utils.Constants.PIPE_VEHICLE_NUMBER;

public class ConvertInventoryToInventoryDtoStrategy implements
        ConvertEntityToRequestDtoStrategy<Inventory, InventoryActDto> {
    @Override
    public InventoryActDto convert(Inventory inventory, ExportResult.Builder exportResult) {
        InventoryActDto dto = new InventoryActDto();

        dto.setId(inventory.getId().toString());
        dto.setNumber(inventory.getNumber());
        dto.setDate(inventory.getDate());
        dto.setOriginPointCode(inventory.getTransshipmentPoint().getCode());
        dto.setPositions(buildPositions(inventory.getPositions()));

        return dto;
    }

    @Override
    public Collection<IntegrationRequestBody> convert(Inventory entity,
                                                      InventoryActDto requestDto,
                                                      ObjectMapper objectMapper) throws JsonProcessingException {
        IntegrationRequestBody integrationRequestBody = new IntegrationRequestBody();
        integrationRequestBody.setEntityId(entity.getId().toString());
        integrationRequestBody.setEntityIntegrationVersion(extractField(entity.getApproval(), Approval::getTimestamp));
        integrationRequestBody.setSerializedBody(objectMapper.writeValueAsString(requestDto));

        return List.of(integrationRequestBody);
    }

    private Collection<InventoryActPositionDto> buildPositions(Collection<InventoryPosition> positions) {
        return positions.stream()
                .map(p -> {
                    InventoryActPositionDto dto = new InventoryActPositionDto();

                    dto.setId(p.getId().toString());
                    dto.setMaterialCode(p.getMaterial().getCode());
                    dto.setQuantityNet(p.getAmount().getValue());
                    dto.setUomCode(p.getAmount().getUom().getCode());
                    dto.setRefineryCode(p.getRefinery().getCode(CounterpartyCode.EntityCodeType.KSSS_REFINERY));
                    dto.setContractCode(p.getSalesContract().getCode());
                    dto.setResourceOwnerCode(p.getResourceOwner().getCode());
                    dto.setLoss(EntityUtils.resolveDeletedSign(p.isShortage()));
                    dto.setDeleted(EntityUtils.resolveDeletedSign(p.isDeleted()));
                    dto.setShortageAllocations(buildShortageAllocations(p.getShortageAllocations()));

                    return dto;
                })
                .collect(Collectors.toList());
    }

    private Collection<ShortageAllocationDto> buildShortageAllocations(
            Collection<ShortageAllocation> shortageAllocations) {

        return shortageAllocations.stream()
                .map(sa -> {
                    ShortageAllocationDto dto = new ShortageAllocationDto();

                    TransshipmentAct act = sa.getTransshipmentActPosition().getTransshipmentAct();
                    TransportationType transportationType = act.getShipmentCondition().getTransportationType();

                    dto.setNumber(act.getNumber());
                    dto.setDate(act.getDate());

                    if (transportationType == TransportationType.WATER) {
                        Optional.ofNullable(act.getTanker())
                                .ifPresent(tanker -> {
                                    dto.setVehicleId(tanker.getId().toString());
                                    TankerNameByDateMatcher.findByDate(tanker.getTankerNames(),
                                                    TankerName::getSinceDate,
                                                    TankerName::getTillDate,
                                                    act.getDate())
                                            .ifPresent(tankerName -> {
                                                dto.setVehicleNumber(tankerName.getName());
                                                dto.setVehicleNameId(tankerName.getId().toString());
                                            });
                                });
                    } else if (transportationType == TransportationType.PIPE) {
                        dto.setVehicleNumber(PIPE_VEHICLE_NUMBER);
                    } else {
                        dto.setVehicleNumber(act.getVehicleNumber());
                    }

                    dto.setTransportationTypeCode(act.getShipmentCondition().getCode());
                    dto.setQuantityNet(sa.getValue());
                    dto.setUomCode(KsssCodeConstants.Uom.TON);

                    return dto;
                })
                .collect(Collectors.toList());
    }
}
