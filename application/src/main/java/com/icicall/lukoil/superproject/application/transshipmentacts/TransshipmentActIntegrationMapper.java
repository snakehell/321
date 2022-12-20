package com.icicall.lukoil.superproject.application.transshipmentacts;

import com.icicall.lukoil.superproject.common.integration.transshipmentacts.AdditionalUom;
import com.icicall.lukoil.superproject.common.integration.transshipmentacts.TransshipmentAct;
import com.icicall.lukoil.superproject.common.integration.transshipmentacts.VolumeWeightRecalculationParam;
import com.icicall.lukoil.superproject.domain.materialtechnicalresources.MaterialTechnicalResource;
import com.icicall.lukoil.superproject.domain.routenodes.RouteNode;
import com.icicall.lukoil.superproject.domain.shipmentconditions.ShipmentCondition;
import com.icicall.lukoil.superproject.domain.transshipmentacts.TransshipmentActPosition;
import com.icicall.lukoil.superproject.domain.uoms.Uom;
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
            com.icicall.lukoil.superproject.domain.transshipmentacts.TransshipmentAct entity,
            Collection<TransshipmentActPosition> groupedPositions);

    @Mapping(target = "value", source = "value", numberFormat = "#.######")
    @Mapping(target = "uomCode", source = "uom", qualifiedByName = "extractUomCode")
    abstract VolumeWeightRecalculationParam mapToDto(
            com.icicall.lukoil.superproject.domain.transshipmentacts.VolumeWeightRecalculationParam entity);

    @Mapping(target = "ticket", source = "externalCode")
    @Mapping(target = "materialCode", source = "material", qualifiedByName = "extractMaterialCode")
    @Mapping(target = "deleted", source = "deleted", qualifiedByName = "resolveDeletedSign")
    @Mapping(target = "uomCode", source = "uom", qualifiedByName = "extractUomCode")
    abstract com.icicall.lukoil.superproject.common.integration.transshipmentacts.TransshipmentActPosition mapToDto(
            com.icicall.lukoil.superproject.domain.transshipmentacts.TransshipmentActPosition entity);

    @Mapping(target = "uomCode", source = "uom", qualifiedByName = "extractUomCode")
    abstract AdditionalUom mapToDto(
            com.icicall.lukoil.superproject.domain.transshipmentacts.AdditionalUom entity);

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
