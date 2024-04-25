package com.icicall.lukoil.superproject.web.components.routenodes;

import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.enums.RouteNodePointType;
import com.icicall.lukoil.superproject.common.web.enums.TransportationType;
import com.icicall.lukoil.superproject.common.web.routenodes.CounterpartyLinkSearchCondition;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeSearchCriteria;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;

import javax.faces.component.FacesComponent;
import javax.faces.component.UINamingContainer;
import java.util.UUID;

import static com.icicall.lukoil.superproject.common.web.utils.StringUtils.strip;

@FacesComponent(RouteNodeChooser.COMPONENT_TYPE)
public class RouteNodeChooser extends UINamingContainer {
    static final String COMPONENT_TYPE = "com.icicall.lukoil.superproject.web.components.routenodes.RouteNodeChooser";

    public RouteNodeSearchCriteria getSearchCriteria(String username) {
        return RouteNodeSearchCriteria.builder()
                .username(username)
                .counterpartyLinkSearchCondition(getCounterpartyLinkCondition())
                .nameOrKnoteTemplate(strip(getNameOrKnoteTemplate()))
                .code(strip(getCode()))
                .transportationType(convertToTransportationType())
                .cargoType(getCargoType())
                .pointType(getPointType())
                .build();
    }

    public String getNameOrKnoteTemplate() {
        return (String) getStateHelper().get(PropertyKeys.nameOrKnoteTemplate);
    }

    public void setNameOrKnoteTemplate(String nameOrKnoteTemplate) {
        getStateHelper().put(PropertyKeys.nameOrKnoteTemplate, nameOrKnoteTemplate);
    }

    public String getCode() {
        return (String) getStateHelper().get(PropertyKeys.code);
    }

    public void setCode(String code) {
        getStateHelper().put(PropertyKeys.code, code);
    }

    private CounterpartyLinkSearchCondition getCounterpartyLinkCondition() {
        UUID addableCounterpartyFilter = (UUID) getAttributes().get("addableCounterpartyFilter");

        if (addableCounterpartyFilter == null) {
            return null;
        }

        return CounterpartyLinkSearchCondition.buildIncludableCondition(addableCounterpartyFilter);
    }

    private TransportationType convertToTransportationType() {
        ShipmentConditionDto shipmentCondition = getShipmentCondition();

        if (shipmentCondition == null) {
            return null;
        }

        return shipmentCondition.getTransportationType();
    }

    public ShipmentConditionDto getShipmentCondition() {
        ShipmentConditionDto shipmentCondition = getConfiguredShipmentCondition();

        if (shipmentCondition != null) {
            return shipmentCondition;
        }

        return (ShipmentConditionDto) getStateHelper().get(PropertyKeys.chosenShipmentCondition);
    }

    public ShipmentConditionDto getConfiguredShipmentCondition() {
        return (ShipmentConditionDto) getStateHelper().eval(PropertyKeys.shipmentCondition);
    }

    public void setShipmentCondition(ShipmentConditionDto shipmentCondition) {
        getStateHelper().put(PropertyKeys.chosenShipmentCondition, shipmentCondition);
    }

    public CargoType getCargoType() {
        CargoType cargoType = getConfiguredCargoType();

        if (cargoType != null) {
            return cargoType;
        }

        return (CargoType) getStateHelper().get(PropertyKeys.chosenCargoType);
    }

    public CargoType getConfiguredCargoType() {
        return (CargoType) getStateHelper().eval(PropertyKeys.cargoType);
    }

    public void setCargoType(CargoType cargoType) {
        getStateHelper().put(PropertyKeys.chosenCargoType, cargoType);
    }

    public RouteNodePointType getPointType() {
        return (RouteNodePointType) getStateHelper().eval(PropertyKeys.pointType);
    }

    public void clearCargoType() {
        ShipmentConditionDto shipmentCondition = getShipmentCondition();

        if (shipmentCondition == null) {
            return;
        }

        if (!shipmentCondition.isPipe()) {
            setCargoType(null);
        }
    }

    private enum PropertyKeys {
        nameOrKnoteTemplate,
        code,
        shipmentCondition,
        cargoType,
        chosenShipmentCondition,
        chosenCargoType,
        pointType
    }
}
