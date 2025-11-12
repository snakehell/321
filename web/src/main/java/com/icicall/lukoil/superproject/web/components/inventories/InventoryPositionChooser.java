package com.icicall.lukoil.superproject.web.components.inventories;

import com.icicall.lukoil.superproject.common.web.inventories.InventorySearchCriteria;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;

import javax.faces.component.FacesComponent;
import javax.faces.component.UINamingContainer;
import javax.faces.context.FacesContext;
import java.time.LocalDate;
import java.util.Locale;

import static com.icicall.lukoil.superproject.common.web.utils.StringUtils.strip;

@FacesComponent(InventoryPositionChooser.COMPONENT_TYPE)
public class InventoryPositionChooser extends UINamingContainer {
    static final String COMPONENT_TYPE =
            "com.icicall.lukoil.superproject.web.components.inventories.InventoryPositionChooser";

    public InventorySearchCriteria getSearchCriteria(String username) {
        RouteNodeDto transshipmentPoint = getTransshipmentPoint();
        MaterialTechnicalResourceNodeDto mtrNode = getMaterialTechnicalResource();

        return InventorySearchCriteria.builder()
                .username(username)
                .numberTemplate(strip(getNumberTemplate()))
                .transshipmentPointId(transshipmentPoint == null
                        ? null
                        : transshipmentPoint.getId())
                .transshipmentPointTemplate(transshipmentPoint == null
                        ? strip(getTransshipmentPointTemplateValue())
                        : null)
                .materialTechnicalResourceId(mtrNode == null
                        ? null
                        : mtrNode.getId())
                .materialTechnicalResourceTemplate(mtrNode == null
                        ? strip(getMaterialTechnicalResourceTemplateValue())
                        : null)
                .sinceDate(getSinceDate())
                .tillDate(getChosenTillDate())
                .shortageIndicator(getChosenType())
                .restricted(isRestricted())
                .build();
    }

    public String getNumberTemplate() {
        return (String) getStateHelper().get(PropertyKeys.numberTemplate);
    }

    public void setNumberTemplate(String number) {
        getStateHelper().put(PropertyKeys.numberTemplate, number);
    }

    public String getTransshipmentPointTemplate() {
        RouteNodeDto transshipmentPoint = getTransshipmentPoint();
        Locale locale = FacesContext.getCurrentInstance().getViewRoot().getLocale();

        if (transshipmentPoint != null) {
            return transshipmentPoint.getLocalizedName(locale);
        }

        return getTransshipmentPointTemplateValue();
    }

    private String getTransshipmentPointTemplateValue() {
        return (String) getStateHelper().get(PropertyKeys.transshipmentPointTemplate);
    }

    public void setTransshipmentPointTemplate(String transshipmentPointTemplate) {
        getStateHelper().put(PropertyKeys.transshipmentPointTemplate, transshipmentPointTemplate);
    }

    private RouteNodeDto getTransshipmentPoint() {
        return (RouteNodeDto) getStateHelper().eval(PropertyKeys.transshipmentPoint);
    }

    public String getMaterialTechnicalResourceTemplate() {
        MaterialTechnicalResourceNodeDto mtrNode = getMaterialTechnicalResource();
        Locale locale = FacesContext.getCurrentInstance().getViewRoot().getLocale();

        if (mtrNode != null) {
            return mtrNode.getLocalizedName(locale);
        }

        return getMaterialTechnicalResourceTemplateValue();
    }

    private String getMaterialTechnicalResourceTemplateValue() {
        return (String) getStateHelper().get(PropertyKeys.materialTechnicalResourceTemplate);
    }

    public void setMaterialTechnicalResourceTemplate(String materialTechnicalResourceTemplate) {
        getStateHelper().put(PropertyKeys.materialTechnicalResourceTemplate, materialTechnicalResourceTemplate);
    }

    private MaterialTechnicalResourceNodeDto getMaterialTechnicalResource() {
        return (MaterialTechnicalResourceNodeDto) getStateHelper().eval(PropertyKeys.materialTechnicalResource);
    }

    public LocalDate getSinceDate() {
        return (LocalDate) getStateHelper().get(PropertyKeys.sinceDate);
    }

    public void setSinceDate(LocalDate sinceDate) {
        getStateHelper().put(PropertyKeys.sinceDate, sinceDate);
    }

    public LocalDate getChosenTillDate() {
        LocalDate tillDate = (LocalDate) getStateHelper().get(PropertyKeys.chosenTillDate);

        return tillDate == null
                ? getTillDate()
                : tillDate;
    }

    public void setChosenTillDate(LocalDate dateTill) {
        getStateHelper().put(PropertyKeys.chosenTillDate, dateTill);
    }

    private LocalDate getTillDate() {
        return (LocalDate) getStateHelper().eval(PropertyKeys.tillDate);
    }

    public Boolean getChosenType() {
        Boolean type = (Boolean) getStateHelper().get(PropertyKeys.chosenType);

        return type == null
                ? isShortage()
                : type;
    }

    public void setChosenType(Boolean type) {
        getStateHelper().put(PropertyKeys.chosenType, type);
    }

    private Boolean isShortage() {
        return (Boolean) getStateHelper().eval(PropertyKeys.shortage);
    }

    private boolean isRestricted() {
        return (boolean) getAttributes().get("restricted");
    }

    private enum PropertyKeys {
        numberTemplate,
        transshipmentPoint,
        transshipmentPointTemplate,
        materialTechnicalResource,
        materialTechnicalResourceTemplate,
        sinceDate,
        tillDate,
        chosenTillDate,
        shortage,
        chosenType
    }
}
