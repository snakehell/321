package com.icicall.lukoil.superproject.web.components.tankers;

import com.icicall.lukoil.superproject.common.tankers.TankerSearchCriteria;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;

import javax.faces.component.FacesComponent;
import javax.faces.component.UINamingContainer;

import static com.icicall.lukoil.superproject.common.web.utils.StringUtils.strip;

@FacesComponent(TankerChooser.COMPONENT_TYPE)
public class TankerChooser extends UINamingContainer {
    static final String COMPONENT_TYPE = "com.icicall.lukoil.superproject.web.components.tankers.TankerChooser";

    public void init() {
        setActiveNameSign(true);
    }

    public TankerSearchCriteria getSearchCriteria() {
        return TankerSearchCriteria.builder()
                .name(strip(getNameTemplate()))
                .imo(strip(getImo()))
                .mmsi(strip(getMmsi()))
                .draft(isDraft())
                .typeCargoType(getTypeCargoType())
                .searchByActiveName(getActiveNameSign())
                .build();
    }

    public String getNameTemplate() {
        return (String) getStateHelper().get(PropertyKeys.nameTemplate);
    }

    public void setNameTemplate(String nameTemplate) {
        getStateHelper().put(PropertyKeys.nameTemplate, nameTemplate);
    }

    public String getImo() {
        return (String) getStateHelper().get(PropertyKeys.imo);
    }

    public void setImo(String imo) {
        getStateHelper().put(PropertyKeys.imo, imo);
    }

    public String getMmsi() {
        return (String) getStateHelper().get(PropertyKeys.mmsi);
    }

    public void setMmsi(String mmsi) {
        getStateHelper().put(PropertyKeys.mmsi, mmsi);
    }

    private Boolean isDraft() {
        return (Boolean) getStateHelper().eval(PropertyKeys.draft);
    }

    private CargoType getTypeCargoType() {
        return (CargoType) getStateHelper().eval(PropertyKeys.typeCargoType);
    }

    public boolean getActiveNameSign() {
        return (boolean) getStateHelper().eval(PropertyKeys.activeName, true);
    }

    public void setActiveNameSign(boolean onlyActive) {
        getStateHelper().put(PropertyKeys.activeName, onlyActive);
    }

    private enum PropertyKeys {
        nameTemplate,
        imo,
        mmsi,
        draft,
        typeCargoType,
        activeName
    }
}
