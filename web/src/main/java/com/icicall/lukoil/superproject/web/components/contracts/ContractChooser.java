package com.icicall.lukoil.superproject.web.components.contracts;

import com.icicall.lukoil.superproject.common.contracts.ContractSearchCriteria;
import com.icicall.lukoil.superproject.common.contracts.ContractType;
import com.icicall.lukoil.superproject.common.contracts.ContractVersion;
import com.icicall.lukoil.superproject.common.contracts.Division;
import com.icicall.lukoil.superproject.common.contracts.TradeDocumentType;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import lombok.val;
import org.springframework.util.CollectionUtils;

import javax.faces.component.FacesComponent;
import javax.faces.component.UINamingContainer;
import javax.faces.context.FacesContext;
import java.time.YearMonth;
import java.util.List;

import static com.icicall.lukoil.superproject.common.web.utils.StringUtils.strip;

@FacesComponent(ContractChooser.COMPONENT_TYPE)
public class ContractChooser extends UINamingContainer {
    static final String COMPONENT_TYPE = "com.icicall.lukoil.superproject.web.components.contracts.ContractChooser";

    public void init() {
        setOnlyActiveSign(true);
        setContractVersion(getInitContractVersion());
    }

    public ContractSearchCriteria getSearchCriteria() {
        CounterpartyDto customer = getCustomer();

        var contractSearchCriteriaBuilder = ContractSearchCriteria.builder()
                .numberTemplate(strip(getNumberTemplate()))
                .customerId(customer == null
                        ? null
                        : customer.getId())
                .customerNameTemplate(customer == null
                        ? strip(getCustomerNameTemplateValue())
                        : null)
                .contractType(getType())
                .tradeDocumentTypes(getDocumentTypes())
                .division(getDivision())
                .skipDeleted(isSkipDeletedPositions())
                .contractVersion(getContractVersion())
                .onlyActive(getOnlyActiveSign());

        YearMonth period = getPeriod();
        if (period != null) {
            contractSearchCriteriaBuilder
                    .startDate(period.atDay(1))
                    .endDate(period.atEndOfMonth());
        }

        return contractSearchCriteriaBuilder.build();
    }

    private ContractVersion getInitContractVersion() {
        return (ContractVersion) getStateHelper().eval(
            PropertyKeys.initContractVersion, ContractVersion.LATEST_AGREEMENT);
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

    public void setDocumentTypes(List<TradeDocumentType> documentTypes) {
        getStateHelper().put(PropertyKeys.documentTypes, documentTypes);
    }

    public List<TradeDocumentType> getDocumentTypes() {
        List<TradeDocumentType> tradeDocumentTypes = getTradeDocumentTypes();

        if (!CollectionUtils.isEmpty(tradeDocumentTypes)) {
            return tradeDocumentTypes;
        }

        //noinspection unchecked
        return getStateHelper().eval(PropertyKeys.documentTypes) != null
                ? (List<TradeDocumentType>) getStateHelper().eval(PropertyKeys.documentTypes)
                : null;
    }

    public void setType(ContractType type) {
        getStateHelper().put(PropertyKeys.type, type);
    }

    public String getCustomerNameTemplate() {
        CounterpartyDto customer = getCustomer();
        if (customer != null) {
            val locale = FacesContext.getCurrentInstance().getViewRoot().getLocale();
            return customer.getLocalizedName(locale);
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

    @SuppressWarnings("unchecked")
    private List<TradeDocumentType> getTradeDocumentTypes() {
        return getStateHelper().eval(PropertyKeys.tradeDocumentTypes) != null
                ? (List<TradeDocumentType>) getStateHelper().eval(PropertyKeys.tradeDocumentTypes)
                : null;
    }

    private Division getDivision() {
        return (Division) getStateHelper().eval(PropertyKeys.division);
    }

    private YearMonth getPeriod() {
        return (YearMonth) getStateHelper().eval(PropertyKeys.period);
    }

    private boolean isSkipDeletedPositions() {
        return (boolean) getAttributes().get("skipDeletedPositions");
    }

    public ContractVersion getContractVersion() {
        return (ContractVersion) getStateHelper().eval(PropertyKeys.contractVersion);
    }

    public void setContractVersion(ContractVersion contractVersion) {
        getStateHelper().put(PropertyKeys.contractVersion, contractVersion);
    }

    public boolean getOnlyActiveSign() {
        return (boolean) getStateHelper().eval(PropertyKeys.onlyActive, true);
    }

    public void setOnlyActiveSign(boolean onlyActive) {
        getStateHelper().put(PropertyKeys.onlyActive, onlyActive);
    }

    private enum PropertyKeys {
        numberTemplate,
        customer,
        customerNameTemplate,
        contractType,
        type,
        tradeDocumentTypes,
        documentTypes,
        division,
        period,
        contractVersion,
        initContractVersion,
        onlyActive
    }
}
