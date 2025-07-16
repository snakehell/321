package com.icicall.lukoil.superproject.web.components.tankers.multichooser;

import com.icicall.lukoil.superproject.common.tankers.TankerSearchCriteria;

import javax.faces.component.FacesComponent;
import javax.faces.component.UINamingContainer;

import static com.icicall.lukoil.superproject.common.web.utils.StringUtils.strip;

@FacesComponent(TankerMultiChooser.COMPONENT_TYPE)
public class TankerMultiChooser extends UINamingContainer {
    static final String COMPONENT_TYPE =
            "com.icicall.lukoil.superproject.web.components.tankers.multichooser.TankerMultiChooser";

    public void init() {
        setActiveNameSign(true);
    }

    public TankerSearchCriteria getSearchCriteria() {
        return TankerSearchCriteria.builder()
                .name(strip(getNameTemplate()))
                .imo(strip(getImo()))
                .mmsi(strip(getMmsi()))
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
        activeName
    }
}
