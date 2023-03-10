package com.icicall.lukoil.superproject.web.components.materialtechnicalresources;

import javax.faces.component.FacesComponent;
import javax.faces.component.UINamingContainer;

@FacesComponent(MaterialTechnicalResourceNodeTreeSingleChooser.TYPE)
public class MaterialTechnicalResourceNodeTreeSingleChooser extends UINamingContainer {
    static final String TYPE = "com.icicall.lukoil.superproject.web.components.materialtechnicalresources."
            + "MaterialTechnicalResourceNodeTreeSingleChooser";

    public String getNameSearchTemplate() {
        return (String) getStateHelper().get(Property.NAME_SEARCH_TEMPLATE);
    }

    public void setNameSearchTemplate(String ksssSearchTemplate) {
        getStateHelper().put(Property.NAME_SEARCH_TEMPLATE, ksssSearchTemplate);
    }

    public String getFullKsssCode() {
        return (String) getStateHelper().get(Property.FULL_KSSS_CODE);
    }

    public void setFullKsssCode(String fullKsssCode) {
        getStateHelper().put(Property.FULL_KSSS_CODE, fullKsssCode);
    }

    public MaterialTechnicalResourceNodeTreeSingleChooserManager.Filters getFilters() {
        return MaterialTechnicalResourceNodeTreeSingleChooserManager.Filters.builder()
                .nameTemplate(getNameSearchTemplate())
                .code(getFullKsssCode())
                .build();
    }

    public void cleanup() {
        setNameSearchTemplate(null);
        setFullKsssCode(null);
    }

    private enum Property {
        NAME_SEARCH_TEMPLATE,
        FULL_KSSS_CODE
    }
}
