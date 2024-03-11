package com.icicall.lukoil.superproject.web.components.countries;

import com.icicall.lukoil.superproject.common.web.countries.CountrySearchCriteria;

import javax.faces.component.FacesComponent;
import javax.faces.component.UINamingContainer;

import static com.icicall.lukoil.superproject.common.web.utils.StringUtils.strip;

@FacesComponent(CountryChooser.COMPONENT_TYPE)
public class CountryChooser extends UINamingContainer {
    static final String COMPONENT_TYPE =
            "com.icicall.lukoil.superproject.web.components.countries.CountryChooser";

    public CountrySearchCriteria getSearchCriteria() {
        return CountrySearchCriteria.builder()
                .nameTemplate(strip(getNameTemplate()))
                .code(strip(getCode()))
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

    private enum PropertyKeys {
        nameTemplate,
        code
    }
}
