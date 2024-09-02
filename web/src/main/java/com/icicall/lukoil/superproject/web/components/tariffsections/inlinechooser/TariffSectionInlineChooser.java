package com.icicall.lukoil.superproject.web.components.tariffsections.inlinechooser;

import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.tariffsections.TariffSectionDto;
import com.icicall.lukoil.superproject.common.web.tariffsections.TariffSectionSearchCriteria;
import org.springframework.util.CollectionUtils;

import javax.faces.component.FacesComponent;
import javax.faces.component.UINamingContainer;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.web.utils.StringUtils.strip;

@FacesComponent(TariffSectionInlineChooser.COMPONENT_TYPE)
public class TariffSectionInlineChooser extends UINamingContainer {
    static final String COMPONENT_TYPE =
            "com.icicall.lukoil.superproject.web.components.tariffSections.inlinechooser.TariffSectionInlineChooser";

    public TariffSectionSearchCriteria getSearchCriteria() {
        List<TariffSectionDto> existingTariffSections = getExistingTariffSections();

        TariffSectionSearchCriteria.TariffSectionSearchCriteriaBuilder builder = TariffSectionSearchCriteria.builder();

        if (!CollectionUtils.isEmpty(existingTariffSections)) {
            List<UUID> existingIds = existingTariffSections
                    .stream()
                    .map(TariffSectionDto::getId)
                    .collect(Collectors.toList());
            builder.excludedTariffSections(existingIds);
        }

        return builder
                .tariffSectionName(strip(getTariffSectionNameTemplate()))
                .code(strip(getCodeTemplate()))
                .serviceProviderName(strip(getServiceProviderNameTemplate()))
                .active(getActive())
                .cargoType(getCargoType())
                .build();
    }

    public String getTariffSectionNameTemplate() {
        return (String) getStateHelper().get(TariffSectionInlineChooser.PropertyKeys.tariffSectionNameTemplate);
    }

    public void setTariffSectionNameTemplate(String tariffSectionNameTemplate) {
        getStateHelper().put(
                TariffSectionInlineChooser.PropertyKeys.tariffSectionNameTemplate, tariffSectionNameTemplate);
    }

    public String getCodeTemplate() {
        return (String) getStateHelper().get(TariffSectionInlineChooser.PropertyKeys.codeTemplate);
    }

    public void setCodeTemplate(String codeTemplate) {
        getStateHelper().put(TariffSectionInlineChooser.PropertyKeys.codeTemplate, codeTemplate);
    }

    public String getServiceProviderNameTemplate() {
        return (String) getStateHelper().get(TariffSectionInlineChooser.PropertyKeys.serviceProviderNameTemplate);
    }

    public void setServiceProviderNameTemplate(String serviceProviderNameTemplate) {
        getStateHelper().put(TariffSectionInlineChooser.PropertyKeys.serviceProviderNameTemplate,
                serviceProviderNameTemplate);
    }

    public boolean getActive() {
        return (boolean) getStateHelper().eval(TariffSectionInlineChooser.PropertyKeys.active, true);
    }

    public void setActive(boolean active) {
        getStateHelper().put(TariffSectionInlineChooser.PropertyKeys.active, active);
    }

    private CargoType getCargoType() {
        return (CargoType) getStateHelper().eval(TariffSectionInlineChooser.PropertyKeys.cargoType);
    }

    @SuppressWarnings("unchecked")
    private List<TariffSectionDto> getExistingTariffSections() {
        return getStateHelper().eval(PropertyKeys.existingTariffSections) != null
                ? (List<TariffSectionDto>) getStateHelper().eval(PropertyKeys.existingTariffSections)
                : null;
    }

    private enum PropertyKeys {
        tariffSectionNameTemplate,
        codeTemplate,
        serviceProviderNameTemplate,
        active,
        cargoType,
        existingTariffSections
    }
}
