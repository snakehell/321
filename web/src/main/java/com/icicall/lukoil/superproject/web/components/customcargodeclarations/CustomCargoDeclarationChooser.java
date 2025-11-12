package com.icicall.lukoil.superproject.web.components.customcargodeclarations;

import com.icicall.lukoil.superproject.common.customcargodeclarations.CustomCargoDeclarationSearchCriteria;
import com.icicall.lukoil.superproject.common.customcargodeclarations.types.DeclarationTermType;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import lombok.val;

import javax.faces.component.FacesComponent;
import javax.faces.component.UINamingContainer;
import javax.faces.context.FacesContext;
import javax.validation.constraints.NotBlank;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.UUID;

import static com.icicall.lukoil.superproject.common.web.utils.StringUtils.strip;
import static com.icicall.lukoil.superproject.web.utils.Constants.CUSTOM_DECLARATION_DEADLINE_IN_MONTHS;

@FacesComponent(CustomCargoDeclarationChooser.COMPONENT_TYPE)
public class CustomCargoDeclarationChooser extends UINamingContainer {
    static final String COMPONENT_TYPE =
            "com.icicall.lukoil.superproject.web.components.customcargodeclarations.CustomCargoDeclarationChooser";

    public CustomCargoDeclarationSearchCriteria getSearchCriteria(@NotBlank String username) {
        CounterpartyDto recipient = getRecipient();
        CounterpartyDto producer = getProducer();
        LocalDate startDate = getSubmissionMonth() != null
                ? getSubmissionMonth().minusMonths(CUSTOM_DECLARATION_DEADLINE_IN_MONTHS).atDay(1)
                : null;

        return CustomCargoDeclarationSearchCriteria.builder()
                .template(strip(getNumberTemplate()))
                .termType(getTermType())
                .recipientId(recipient != null
                        ? recipient.getId()
                        : null)
                .recipientNameTemplate(recipient == null
                        ? strip(getRecipientName())
                        : null)
                .salesContractNumber(strip(getSalesContractNumberFilter()))
                .commissionContractNumber(strip(getCommissionContractNumberFilter()))
                .producerId(producer != null
                        ? producer.getId()
                        : null)
                .producerNameTemplate(producer == null
                        ? strip(getProducerName())
                        : null)
                .supplyConditionId(getSupplyConditionId())
                .startDate(startDate)
                .username(username)
                .restricted(isRestricted())
                .build();
    }

    public String getNumberTemplate() {
        return (String) getStateHelper().get(PropertyKeys.numberTemplate);
    }

    public void setNumberTemplate(String template) {
        getStateHelper().put(PropertyKeys.numberTemplate, template);
    }

    public String getRecipientName() {
        val recipient = getRecipient();
        val locale = FacesContext.getCurrentInstance().getViewRoot().getLocale();

        return recipient != null
                ? recipient.getLocalizedName(locale)
                : (String) getStateHelper().get(PropertyKeys.recipientName);
    }

    public void setRecipientName(String template) {
        getStateHelper().put(PropertyKeys.recipientName, template);
    }

    public String getSalesContractNumberFilter() {
        if (getAttributes().get("salesContractNumber") != null) {
            return (String) getAttributes().get("salesContractNumber");
        }

        return (String) getStateHelper().get(PropertyKeys.salesContractNumberFilter);
    }

    public void setSalesContractNumberFilter(String template) {
        getStateHelper().put(PropertyKeys.salesContractNumberFilter, template);
    }

    public String getProducerName() {
        val producer = getProducer();
        val locale = FacesContext.getCurrentInstance().getViewRoot().getLocale();

        return producer != null
                ? producer.getLocalizedName(locale)
                : (String) getStateHelper().get(PropertyKeys.producerName);
    }

    public void setProducerName(String template) {
        getStateHelper().put(PropertyKeys.producerName, template);
    }

    private CounterpartyDto getProducer() {
        return (CounterpartyDto) getStateHelper().eval(PropertyKeys.producer.name());
    }

    public String getCommissionContractNumberFilter() {
        if (getAttributes().get("commissionContractNumber") != null) {
            return (String) getAttributes().get("commissionContractNumber");
        }

        return (String) getStateHelper().get(PropertyKeys.commissionContractNumberFilter);
    }

    public void setCommissionContractNumberFilter(String template) {
        getStateHelper().put(PropertyKeys.commissionContractNumberFilter, template);
    }

    private DeclarationTermType getTermType() {
        return (DeclarationTermType) getStateHelper().eval(PropertyKeys.termType);
    }

    private CounterpartyDto getRecipient() {
        return (CounterpartyDto) getStateHelper().eval(PropertyKeys.recipient.name());
    }

    private UUID getSupplyConditionId() {
        return (UUID) getStateHelper().eval(PropertyKeys.supplyConditionId);
    }

    private YearMonth getSubmissionMonth() {
        return (YearMonth) getStateHelper().eval(PropertyKeys.submissionMonth);
    }

    private boolean isRestricted() {
        return (boolean) getAttributes().get("restricted");
    }

    private enum PropertyKeys {
        numberTemplate,
        termType,
        recipient,
        supplyConditionId,
        submissionMonth,
        recipientName,
        salesContractNumberFilter,
        producerName,
        producer,
        commissionContractNumberFilter,
    }
}
