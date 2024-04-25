package com.icicall.lukoil.superproject.web.components.materialtechnicalresources;

import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;

import javax.faces.component.FacesComponent;
import javax.faces.component.UINamingContainer;

import static com.icicall.lukoil.superproject.common.web.utils.StringUtils.strip;

@FacesComponent(MaterialTechnicalResourceNodeTreeSingleChooser.TYPE)
public class MaterialTechnicalResourceNodeTreeSingleChooser extends UINamingContainer {
    static final String TYPE = "com.icicall.lukoil.superproject.web.components.materialtechnicalresources."
            + "MaterialTechnicalResourceNodeTreeSingleChooser";

    public String getNameSearchTemplate() {
        return (String) getStateHelper().get(PropertyKeys.nameSearchTemplate);
    }

    public void setNameSearchTemplate(String nameSearchTemplate) {
        getStateHelper().put(PropertyKeys.nameSearchTemplate, nameSearchTemplate);
    }

    public String getFullKsssCode() {
        return (String) getStateHelper().get(PropertyKeys.fullKsssCode);
    }

    public void setFullKsssCode(String fullKsssCode) {
        getStateHelper().put(PropertyKeys.fullKsssCode, fullKsssCode);
    }

    private CargoType getCargoType() {
        return (CargoType) getStateHelper().eval(PropertyKeys.cargoType);
    }

    private boolean isNeedToRestriction() {
        return (boolean) getAttributes().get("restricted");
    }

    public MaterialTechnicalResourceNodeTreeSingleChooserManager.Filters getFilters() {
        return MaterialTechnicalResourceNodeTreeSingleChooserManager.Filters.builder()
                .nameTemplate(strip(getNameSearchTemplate()))
                .code(strip(getFullKsssCode()))
                .cargoType(getCargoType())
                .needToRestriction(isNeedToRestriction())
                .build();
    }

    public void cleanup() {
        setNameSearchTemplate(null);
        setFullKsssCode(null);
    }

    private enum PropertyKeys {
        nameSearchTemplate,
        fullKsssCode,
        cargoType
    }
}
