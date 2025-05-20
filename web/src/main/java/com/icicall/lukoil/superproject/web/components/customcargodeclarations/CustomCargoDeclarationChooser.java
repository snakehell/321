package com.icicall.lukoil.superproject.web.components.customcargodeclarations;

import com.icicall.lukoil.superproject.common.contracts.ContractDto;
import com.icicall.lukoil.superproject.common.customcargodeclarations.CustomCargoDeclarationSearchCriteria;
import com.icicall.lukoil.superproject.common.customcargodeclarations.types.DeclarationTermType;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;

import javax.faces.component.FacesComponent;
import javax.faces.component.UINamingContainer;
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
        ContractDto contract = getContract();
        CounterpartyDto recipient = getRecipient();
        LocalDate startDate = getSubmissionMonth() != null
                ? getSubmissionMonth().minusMonths(CUSTOM_DECLARATION_DEADLINE_IN_MONTHS).atDay(1)
                : null;

        return CustomCargoDeclarationSearchCriteria.builder()
                .template(strip(getNumberTemplate()))
                .contractId(contract != null
                        ? contract.getId()
                        : null)
                .termType(getTermType())
                .recipientId(recipient != null
                        ? recipient.getId()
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

    private ContractDto getContract() {
        return (ContractDto) getStateHelper().eval(PropertyKeys.contract);
    }

    private DeclarationTermType getTermType() {
        return (DeclarationTermType) getStateHelper().eval(PropertyKeys.termType);
    }

    private CounterpartyDto getRecipient() {
        return (CounterpartyDto) getStateHelper().eval(PropertyKeys.recipient);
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
        contract,
        termType,
        recipient,
        supplyConditionId,
        submissionMonth
    }
}
