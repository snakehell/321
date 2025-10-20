package com.icicall.lukoil.superproject.web.components.counterparties;

import com.icicall.lukoil.superproject.common.web.cargoflows.CargoFlowRestriction;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartySearchCriteria;
import com.icicall.lukoil.superproject.common.web.counterparties.Role;

import javax.faces.component.FacesComponent;
import javax.faces.component.UINamingContainer;
import javax.validation.constraints.NotBlank;
import java.util.List;

import static com.icicall.lukoil.superproject.common.web.utils.StringUtils.strip;

@FacesComponent(CounterpartyChooser.COMPONENT_TYPE)
public class CounterpartyChooser extends UINamingContainer {
    static final String COMPONENT_TYPE =
            "com.icicall.lukoil.superproject.web.components.counterparties.CounterpartyChooser";

    public void init() {
        setOnlyUsedSign(true);
    }

    public CounterpartySearchCriteria getSearchCriteria(@NotBlank String username) {
        return CounterpartySearchCriteria.builder()
                .nameTemplate(strip(getNameTemplate()))
                .searchByActiveName(getActiveNameSign())
                .code(strip(getCode()))
                .roles(getRoleList())
                .username(username)
                .restricted(isRestricted())
                .onlyUsedSign(getOnlyUsedSign())
                .cargoFlowRestriction(getCargoFlowRestriction())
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

    public void setRoleList(List<Role> roles) {
        getStateHelper().put(PropertyKeys.roleList, roles);
    }

    @SuppressWarnings("unchecked")
    public List<Role> getRoleList() {
        if (getAttributes().get("roles") != null) {
            return (List<Role>) getAttributes().get("roles");
        }

        return (List<Role>) getStateHelper().eval(PropertyKeys.roleList);
    }

    public boolean getOnlyUsedSign() {
        return (boolean) getStateHelper().eval(PropertyKeys.onlyUsed, true);
    }

    public void setOnlyUsedSign(boolean onlyUsed) {
        getStateHelper().put(PropertyKeys.onlyUsed, onlyUsed);
    }

    public boolean getActiveNameSign() {
        return (boolean) getStateHelper().eval(PropertyKeys.activeName, true);
    }

    public void setActiveNameSign(boolean onlyActive) {
        getStateHelper().put(PropertyKeys.activeName, onlyActive);
    }

    private boolean isRestricted() {
        return (boolean) getAttributes().get("restricted");
    }

    private CargoFlowRestriction getCargoFlowRestriction() {
        return (CargoFlowRestriction) getStateHelper().eval(PropertyKeys.cargoFlowRestriction);
    }

    private enum PropertyKeys {
        nameTemplate,
        code,
        roleList,
        onlyUsed,
        activeName,
        cargoFlowRestriction
    }
}
