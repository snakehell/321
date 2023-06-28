package com.icicall.lukoil.superproject.web.components.customcargodeclarations;

import com.icicall.lukoil.superproject.common.customcargodeclarations.CustomCargoDeclarationSearchCriteria;

import javax.faces.component.FacesComponent;
import javax.faces.component.UINamingContainer;

@FacesComponent(CustomCargoDeclarationChooser.COMPONENT_TYPE)
public class CustomCargoDeclarationChooser extends UINamingContainer {
    static final String COMPONENT_TYPE =
            "com.icicall.lukoil.superproject.web.components.customcargodeclarations.CustomCargoDeclarationChooser";

    public CustomCargoDeclarationSearchCriteria getSearchCriteria() {
        return CustomCargoDeclarationSearchCriteria.builder()
                .template(getNumberTemplate())
                .recipientTemplate(getRecipientTemplate())
                .supplyDirectionTemplate(getSupplyDirectionTemplate())
                .supplyConditionTemplate(getSupplyConditionTemplate())
                .build();
    }

    public String getNumberTemplate() {
        return (String) getStateHelper().get(PropertyKeys.numberTemplate);
    }

    public void setNumberTemplate(String template) {
        getStateHelper().put(PropertyKeys.numberTemplate, template);
    }

    public String getRecipientTemplate() {
        return (String) getStateHelper().get(PropertyKeys.recipientTemplate);
    }

    public void setRecipientTemplate(String recipientTemplate) {
        getStateHelper().put(PropertyKeys.recipientTemplate, recipientTemplate);
    }

    public String getSupplyDirectionTemplate() {
        return (String) getStateHelper().get(PropertyKeys.supplyDirectionTemplate);
    }

    public void setSupplyDirectionTemplate(String supplyDirectionTemplate) {
        getStateHelper().put(PropertyKeys.supplyDirectionTemplate, supplyDirectionTemplate);
    }

    public String getSupplyConditionTemplate() {
        return (String) getStateHelper().get(PropertyKeys.supplyConditionTemplate);
    }

    public void setSupplyConditionTemplate(String supplyConditionTemplate) {
        getStateHelper().put(PropertyKeys.supplyConditionTemplate, supplyConditionTemplate);
    }

    private enum PropertyKeys {
        numberTemplate,
        recipientTemplate,
        supplyDirectionTemplate,
        supplyConditionTemplate
    }
}
