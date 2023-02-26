package com.icicall.lukoil.superproject.application.contracts;

import com.icicall.lukoil.superproject.common.contracts.ContractPositionDto;
import com.icicall.lukoil.superproject.domain.main.contracts.ContractPosition;
import com.icicall.lukoil.superproject.domain.main.materialtechnicalresources.MaterialTechnicalResource;
import com.icicall.lukoil.superproject.domain.main.supplyconditions.SupplyCondition;
import com.icicall.lukoil.superproject.domain.main.supplydirections.SupplyDirection;
import com.icicall.lukoil.superproject.domain.main.uoms.Uom;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

@Mapper
public abstract class ContractPositionMapper {
    @Mapping(target = "material", source = "material", qualifiedByName = "extractMaterialName")
    @Mapping(target = "uom", source = "uom", qualifiedByName = "extractUomName")
    @Mapping(target = "supplyCondition", source = "supplyCondition", qualifiedByName = "extractSupplyConditionName")
    @Mapping(target = "supplyDirection", source = "supplyDirection", qualifiedByName = "extractSupplyDirectionName")
    abstract ContractPositionDto mapToDto(ContractPosition entity);

    @Named("extractMaterialName")
    String extractMaterialName(MaterialTechnicalResource material) {
        if (material == null) {
            return null;
        }
        return material.getName();
    }

    @Named("extractUomName")
    String extractUomName(Uom uom) {
        if (uom == null) {
            return null;
        }
        return uom.getName();
    }

    @Named("extractSupplyConditionName")
    String extractSupplyConditionName(SupplyCondition supplyCondition) {
        if (supplyCondition == null) {
            return null;
        }
        return supplyCondition.getName();
    }

    @Named("extractSupplyDirectionName")
    String extractSupplyDirectionName(SupplyDirection supplyDirection) {
        if (supplyDirection == null) {
            return null;
        }
        return supplyDirection.getName();
    }
}
