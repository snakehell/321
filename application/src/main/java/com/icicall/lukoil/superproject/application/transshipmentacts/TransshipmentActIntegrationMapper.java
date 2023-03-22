package com.icicall.lukoil.superproject.application.transshipmentacts;

import com.icicall.lukoil.superproject.common.integration.transshipmentacts.AdditionalUom;
import com.icicall.lukoil.superproject.common.integration.transshipmentacts.TransshipmentAct;
import com.icicall.lukoil.superproject.common.integration.transshipmentacts.TransshipmentActPosition;
import com.icicall.lukoil.superproject.common.integration.transshipmentacts.VolumeWeightRecalculationParam;
import com.icicall.lukoil.superproject.domain.main.materialtechnicalresources.MaterialTechnicalResource;
import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;
import com.icicall.lukoil.superproject.domain.main.shipmentconditions.ShipmentCondition;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.integration.StAdditionalUom;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.integration.StTransshipmentAct;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.integration.StTransshipmentActPosition;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.integration.StVolumeWeightRecalculationParam;
import com.icicall.lukoil.superproject.domain.main.uoms.Uom;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.Collection;

@Mapper
public abstract class TransshipmentActIntegrationMapper {
    @Mapping(target = "transshipmentPointCode",
            source = "entity.transshipmentPoint",
            qualifiedByName = "extractRouteNodeCode")
    @Mapping(target = "destinationPointCode",
            source = "entity.destinationPoint",
            qualifiedByName = "extractRouteNodeCode")
    @Mapping(target = "transportationTypeCode",
            source = "entity.shipmentCondition",
            qualifiedByName = "extractShipmentConditionCode")
    @Mapping(target = "positions", source = "groupedPositions")
    abstract TransshipmentAct mapToDto(
            StTransshipmentAct entity,
            Collection<StTransshipmentActPosition> groupedPositions);

    @Mapping(target = "value", source = "value", numberFormat = "#.######")
    @Mapping(target = "uomCode", source = "uom", qualifiedByName = "extractUomCode")
    abstract VolumeWeightRecalculationParam mapToDto(
            StVolumeWeightRecalculationParam entity);

    @Mapping(target = "ticket", source = "externalCode")
    @Mapping(target = "materialCode", source = "material", qualifiedByName = "extractMaterialCode")
    @Mapping(target = "deleted", source = "deleted", qualifiedByName = "resolveDeletedSign")
    @Mapping(target = "uomCode", source = "uom", qualifiedByName = "extractUomCode")
    abstract TransshipmentActPosition mapToDto(
            StTransshipmentActPosition entity);

    @Mapping(target = "uomCode", source = "uom", qualifiedByName = "extractUomCode")
    abstract AdditionalUom mapToDto(
            StAdditionalUom entity);

    @Named("extractRouteNodeCode")
    String extractRouteNodeCode(RouteNode routeNode) {
        if (routeNode != null) {
            return routeNode.getCode();
        }
        return null;
    }

    @Named("extractShipmentConditionCode")
    String extractShipmentConditionCode(ShipmentCondition shipmentCondition) {
        if (shipmentCondition != null) {
            return shipmentCondition.getCode();
        }
        return null;
    }

    @Named("extractUomCode")
    String extractUomCode(Uom uom) {
        if (uom != null) {
            return uom.getCode();
        }
        return null;
    }

    @Named("extractMaterialCode")
    String extractMaterialCode(MaterialTechnicalResource material) {
        if (material != null) {
            return material.getCode();
        }
        return null;
    }

    @Named("resolveDeletedSign")
    Boolean resolveDeletedSign(boolean deleted) {
        return Boolean.TRUE.equals(deleted)
                ? true
                : null;
    }
}
