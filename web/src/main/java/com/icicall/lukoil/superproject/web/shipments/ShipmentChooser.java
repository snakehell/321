package com.icicall.lukoil.superproject.web.shipments;

import com.icicall.lukoil.superproject.common.web.shipments.ShipmentSearchCriteria;

import javax.faces.component.FacesComponent;
import javax.faces.component.UINamingContainer;

@FacesComponent(ShipmentChooser.COMPONENT_TYPE)
public class ShipmentChooser extends UINamingContainer {
    static final String COMPONENT_TYPE = "com.icicall.lukoil.superproject.web.components.shipments.ShipmentChooser";

    public ShipmentSearchCriteria getSearchCriteria() {
        return ShipmentSearchCriteria.builder()
                .code(getCode())
                .build();
    }

    public String getCode() {
        return (String) getStateHelper().get(PropertyKeys.code);
    }

    public void setCode(String code) {
        getStateHelper().put(PropertyKeys.code, code);
    }

    private enum PropertyKeys {
        code
    }
}
