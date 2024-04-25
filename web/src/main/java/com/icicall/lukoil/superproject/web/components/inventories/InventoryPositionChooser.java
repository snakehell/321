package com.icicall.lukoil.superproject.web.components.inventories;

import com.icicall.lukoil.superproject.common.web.inventories.InventorySearchCriteria;

import javax.faces.component.FacesComponent;
import javax.faces.component.UINamingContainer;
import java.time.LocalDate;

import static com.icicall.lukoil.superproject.common.web.utils.StringUtils.strip;

@FacesComponent(InventoryPositionChooser.COMPONENT_TYPE)
public class InventoryPositionChooser extends UINamingContainer {
    static final String COMPONENT_TYPE =
            "com.icicall.lukoil.superproject.web.components.inventories.InventoryPositionChooser";

    public InventorySearchCriteria getSearchCriteria(String username) {
        return InventorySearchCriteria.builder()
                .username(username)
                .numberTemplate(strip(getNumberTemplate()))
                .transshipmentPointTemplate(strip(getTransshipmentPointTemplate()))
                .mtrNodeTemplate(strip(getMtrTemplate()))
                .sinceDate(getSinceDate())
                .tillDate(getChosenTillDate())
                .shortageIndicator(getChosenType())
                .build();
    }

    public String getNumberTemplate() {
        return (String) getStateHelper().get(PropertyKeys.numberTemplate);
    }

    public void setNumberTemplate(String number) {
        getStateHelper().put(PropertyKeys.numberTemplate, number);
    }

    public String getTransshipmentPointTemplate() {
        return (String) getStateHelper().get(PropertyKeys.transshipmentPointTemplate);
    }

    public void setTransshipmentPointTemplate(String transshipmentPoint) {
        getStateHelper().put(PropertyKeys.transshipmentPointTemplate, transshipmentPoint);
    }

    public String getMtrTemplate() {
        return (String) getStateHelper().get(PropertyKeys.mtrTemplate);
    }

    public void setMtrTemplate(String mtr) {
        getStateHelper().put(PropertyKeys.mtrTemplate, mtr);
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

    private enum PropertyKeys {
        numberTemplate,
        transshipmentPointTemplate,
        mtrTemplate,
        sinceDate,
        tillDate,
        chosenTillDate,
        shortage,
        chosenType
    }
}
