package com.icicall.lukoil.superproject.web.components.counterparties.multichooser;

import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartySearchCriteria;
import com.icicall.lukoil.superproject.common.web.counterparties.Role;

import javax.faces.component.FacesComponent;
import javax.faces.component.UINamingContainer;
import javax.validation.constraints.NotBlank;
import java.util.List;

import static com.icicall.lukoil.superproject.common.web.utils.StringUtils.strip;

@FacesComponent(CounterpartyMultiChooser.COMPONENT_TYPE)
public class CounterpartyMultiChooser extends UINamingContainer {
    static final String COMPONENT_TYPE =
            "com.icicall.lukoil.superproject.web.components.counterparties.multichooser.CounterpartyMultiChooser";

    public CounterpartySearchCriteria getSearchCriteria(@NotBlank String username) {
        return CounterpartySearchCriteria.builder()
                .nameTemplate(strip(getNameTemplate()))
                .code(strip(getCode()))
                .roles(getRoleList())
                .username(username)
                .restricted(isRestricted())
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

    private boolean isRestricted() {
        return (boolean) getAttributes().get("restricted");
    }

    private enum PropertyKeys {
        nameTemplate,
        code,
        roleList
    }
}

