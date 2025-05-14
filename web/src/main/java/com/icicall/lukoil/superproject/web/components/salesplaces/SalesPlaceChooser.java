package com.icicall.lukoil.superproject.web.components.salesplaces;

import com.icicall.lukoil.superproject.common.web.salesplaces.SalesPlaceSearchCriteria;

import javax.faces.component.FacesComponent;
import javax.faces.component.UINamingContainer;

import static com.icicall.lukoil.superproject.common.web.utils.StringUtils.strip;

@FacesComponent(SalesPlaceChooser.COMPONENT_TYPE)
public class SalesPlaceChooser extends UINamingContainer {
    static final String COMPONENT_TYPE =
            "com.icicall.lukoil.superproject.web.components.salesplaces.SalesPlaceChooser";

    public void init() {
        setOnlyActive(true);
    }

    public SalesPlaceSearchCriteria getSearchCriteria(String username) {
        return SalesPlaceSearchCriteria.builder()
                .nameTemplate(strip(getNameTemplate()))
                .code(strip(getCode()))
                .countryNameTemplate(strip(getCountryNameTemplate()))
                .username(username)
                .restricted(isRestricted())
                .onlyActive(getOnlyActive())
                .build();
    }

    public String getNameTemplate() {
        return (String) getStateHelper().get(PropertyKeys.nameTemplate);
    }

    public void setNameTemplate(String nameOrKsssCodeTemplate) {
        getStateHelper().put(PropertyKeys.nameTemplate, nameOrKsssCodeTemplate);
    }

    public String getCode() {
        return (String) getStateHelper().get(PropertyKeys.code);
    }

    public void setCode(String code) {
        getStateHelper().put(PropertyKeys.code, code);
    }

    public String getCountryNameTemplate() {
        return (String) getStateHelper().get(PropertyKeys.countryNameTemplate);
    }

    public void setCountryNameTemplate(String countryNameTemplate) {
        getStateHelper().put(PropertyKeys.countryNameTemplate, countryNameTemplate);
    }

    public boolean getOnlyActive() {
        return (boolean) getStateHelper().eval(PropertyKeys.onlyActive, true);
    }

    public void setOnlyActive(boolean onlyActive) {
        getStateHelper().put(PropertyKeys.onlyActive, onlyActive);
    }

    private boolean isRestricted() {
        return (boolean) getAttributes().get("restricted");
    }

    private enum PropertyKeys {
        nameTemplate,
        code,
        countryNameTemplate,
        onlyActive
    }
}
