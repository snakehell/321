package com.icicall.lukoil.superproject.integration.inventoryacts;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActService;
import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.domain.main.Approval;
import com.icicall.lukoil.superproject.domain.main.counterparties.CounterpartyCode;
import com.icicall.lukoil.superproject.domain.main.inventories.Inventory;
import com.icicall.lukoil.superproject.domain.main.inventories.InventoryPosition;
import com.icicall.lukoil.superproject.domain.main.inventories.ShortageAllocation;
import com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequestBody;
import com.icicall.lukoil.superproject.integration.exporter.ConvertEntityToRequestDtoStrategy;
import com.icicall.lukoil.superproject.integration.exporter.ExportResult;
import com.icicall.lukoil.superproject.integration.transshipmentacts.out.PositionGroupData;
import com.icicall.lukoil.superproject.integration.utils.EntityUtils;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;

@Component
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class ConvertInventoryToInventoryDtoStrategy implements
        ConvertEntityToRequestDtoStrategy<Inventory, InventoryActDto> {
    TransshipmentActService transshipmentActService;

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

                    PositionGroupData positionData = PositionGroupData.of(sa.getTransshipmentActPosition(),
                            transshipmentActService.findPreviousStageActData(sa.getTransshipmentActPosition().getId()));

                    dto.setNumber(positionData.getActNumberPrevious());
                    dto.setDate(positionData.getActDatePrevious());
                    dto.setVehicleId(positionData.getVehicleCodePrevious());
                    dto.setVehicleNumber(positionData.getVehicleNumberPrevious());
                    dto.setVehicleNameId(positionData.getVehicleNameIdPrevious());

                    val transportationTypeCode = sa.getTransshipmentActPosition()
                            .getTransshipmentAct()
                            .getShipmentCondition()
                            .getCode();

                    dto.setTransportationTypeCode(transportationTypeCode);
                    dto.setQuantityNet(sa.getValue());
                    dto.setUomCode(KsssCodeConstants.Uom.TON);

                    return dto;
                })
                .collect(Collectors.toList());
    }
}
