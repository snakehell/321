package com.icicall.lukoil.superproject.web.components.contracts;

import com.icicall.lukoil.superproject.common.contracts.ContractSearchCriteria;
import com.icicall.lukoil.superproject.common.contracts.ContractType;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;

import javax.faces.component.FacesComponent;
import javax.faces.component.UINamingContainer;

@FacesComponent(ContractChooser.COMPONENT_TYPE)
public class ContractChooser extends UINamingContainer {
    static final String COMPONENT_TYPE = "com.icicall.lukoil.superproject.web.components.contracts.ContractChooser";

    public ContractSearchCriteria getSearchCriteria() {
        CounterpartyDto customer = getCustomer();

        return ContractSearchCriteria.builder()
                .numberTemplate(getNumberTemplate())
                .customerId(customer == null
                        ? null
                        : customer.getId())
                .customerNameTemplate(customer == null
                        ? getCustomerNameTemplateValue()
                        : null)
                .contractType(getType())
                .build();
    }

    public String getNumberTemplate() {
        return (String) getStateHelper().get(PropertyKeys.numberTemplate);
    }

    public void setNumberTemplate(String template) {
        getStateHelper().put(PropertyKeys.numberTemplate, template);
    }

    public ContractType getType() {
        ContractType contractType = getContractType();

        if (contractType != null) {
            return contractType;
        }
        return (ContractType) getStateHelper().eval(PropertyKeys.type);
    }

    public void setType(ContractType type) {
        getStateHelper().put(PropertyKeys.type, type);
    }

    public String getCustomerNameTemplate() {
        CounterpartyDto customer = getCustomer();
        if (customer != null) {
            return customer.getName();
        }

        return getCustomerNameTemplateValue();
    }

    public void setCustomerNameTemplate(String counterpartyNameTemplate) {
        getStateHelper().put(PropertyKeys.customerNameTemplate, counterpartyNameTemplate);
    }

    private String getCustomerNameTemplateValue() {
        return (String) getStateHelper().get(PropertyKeys.customerNameTemplate);
    }

    private CounterpartyDto getCustomer() {
        return (CounterpartyDto) getStateHelper().eval(PropertyKeys.customer);
    }

    private ContractType getContractType() {
        return (ContractType) getStateHelper().eval(PropertyKeys.contractType);
    }

    private enum PropertyKeys {
        numberTemplate,
        customer,
        customerNameTemplate,
        contractType,
        type
    }
}
