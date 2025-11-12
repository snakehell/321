package com.icicall.lukoil.superproject.web.components.contracts;

import com.icicall.lukoil.superproject.common.contracts.ContractSearchCriteria;
import com.icicall.lukoil.superproject.common.contracts.ContractType;
import com.icicall.lukoil.superproject.common.contracts.ContractVersion;
import com.icicall.lukoil.superproject.common.contracts.Division;
import com.icicall.lukoil.superproject.common.contracts.TradeDocumentType;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.salesplaces.SalesPlaceDto;
import org.springframework.util.CollectionUtils;

import javax.faces.component.FacesComponent;
import javax.faces.component.UINamingContainer;
import javax.faces.context.FacesContext;
import java.time.YearMonth;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import static com.icicall.lukoil.superproject.common.web.utils.StringUtils.strip;

@FacesComponent(ContractDataChooser.COMPONENT_TYPE)
public class ContractDataChooser extends UINamingContainer {
    static final String COMPONENT_TYPE = "com.icicall.lukoil.superproject.web.components.contracts.ContractDataChooser";

    public void init() {
        setOnlyActiveSign(true);
        setContractVersion(getInitContractVersion());
    }

    public ContractSearchCriteria getSearchCriteria(String username) {
        CounterpartyDto customer = getCustomer();

        var contractSearchCriteriaBuilder = ContractSearchCriteria.builder()
                .username(username)
                .numberTemplate(strip(getNumberTemplate()))
                .customerId(customer == null
                        ? null
                        : customer.getId())
                .customerNameTemplate(customer == null
                        ? strip(getCustomerNameTemplateValue())
                        : null)
                .salesPlaceId(getSalesPlaceId())
                .contractType(getType())
                .tradeDocumentTypes(getDocumentTypes())
                .cargoType(getCargoType())
                .division(getDivision())
                .excludeDivision(getExcludeDivision())
                .skipDeleted(isSkipDeletedPositions())
                .contractVersion(getContractVersion())
                .onlyActive(getOnlyActiveSign())
                .searchBySupplyDirection(searchBySupplyDirection())
                .preferredMtrCode(getPreferredMtrCode());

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
        Locale locale = FacesContext.getCurrentInstance().getViewRoot().getLocale();
        if (customer != null) {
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

    private UUID getSalesPlaceId() {
        SalesPlaceDto salesPlace = (SalesPlaceDto) getStateHelper().eval(PropertyKeys.salesPlace);

        return salesPlace != null
                ? salesPlace.getId()
                : null;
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

    public CargoType getCargoType() {
        return (CargoType) getStateHelper().eval(PropertyKeys.cargoType);
    }

    private YearMonth getPeriod() {
        return (YearMonth) getStateHelper().eval(PropertyKeys.period);
    }

    private boolean isSkipDeletedPositions() {
        return (boolean) getAttributes().get("skipDeletedPositions");
    }

    private Division getDivision() {
        return (Division) getStateHelper().eval(PropertyKeys.division);
    }

    private Division getExcludeDivision() {
        return (Division) getStateHelper().eval(PropertyKeys.excludeDivision);
    }

    public ContractVersion getContractVersion() {
        return (ContractVersion) getStateHelper().eval(ContractDataChooser.PropertyKeys.contractVersion);
    }

    public void setContractVersion(ContractVersion contractVersion) {
        getStateHelper().put(ContractDataChooser.PropertyKeys.contractVersion, contractVersion);
    }

    public boolean getOnlyActiveSign() {
        return (boolean) getStateHelper().eval(PropertyKeys.onlyActive, true);
    }

    public void setOnlyActiveSign(boolean onlyActive) {
        getStateHelper().put(PropertyKeys.onlyActive, onlyActive);
    }

    private boolean searchBySupplyDirection() {
        var searchBySupplyDirection = (Boolean) getStateHelper().eval(PropertyKeys.searchBySupplyDirection);

        return searchBySupplyDirection != null && searchBySupplyDirection;
    }

    private String getPreferredMtrCode() {
        return (String) getStateHelper().eval(PropertyKeys.preferredMtrCode);
    }

    private enum PropertyKeys {
        numberTemplate,
        customer,
        customerNameTemplate,
        contractType,
        type,
        tradeDocumentTypes,
        documentTypes,
        cargoType,
        period,
        contractVersion,
        initContractVersion,
        division,
        excludeDivision,
        onlyActive,
        salesPlace,
        searchBySupplyDirection,
        preferredMtrCode
    }
}
