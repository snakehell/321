package com.icicall.lukoil.superproject.integration.inventoryacts;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.icicall.lukoil.superproject.domain.main.Approval;
import com.icicall.lukoil.superproject.domain.main.counterparties.CounterpartyCode;
import com.icicall.lukoil.superproject.domain.main.inventories.Inventory;
import com.icicall.lukoil.superproject.domain.main.inventories.InventoryPosition;
import com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequestBody;
import com.icicall.lukoil.superproject.integration.exporter.ConvertEntityToRequestDtoStrategy;
import com.icicall.lukoil.superproject.integration.exporter.ExportResult;
import com.icicall.lukoil.superproject.integration.utils.EntityUtils;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;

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

                    return dto;
                })
                .collect(Collectors.toList());
    }
}
