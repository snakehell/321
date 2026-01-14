package com.icicall.lukoil.superproject.web.components.tariffsections;

import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.tariffsections.TariffSectionDto;
import com.icicall.lukoil.superproject.common.web.tariffsections.TariffSectionSearchCriteria;
import org.springframework.util.CollectionUtils;

import javax.faces.component.FacesComponent;
import javax.faces.component.UINamingContainer;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.web.utils.StringUtils.strip;

@FacesComponent(TariffSectionChooser.COMPONENT_TYPE)
public class TariffSectionChooser extends UINamingContainer {

    static final String COMPONENT_TYPE =
            "com.icicall.lukoil.superproject.web.components.tariffsections.TariffSectionChooser";

    public TariffSectionSearchCriteria getSearchCriteria() {
        TariffSectionSearchCriteria.TariffSectionSearchCriteriaBuilder builder = TariffSectionSearchCriteria.builder()
                .tariffSectionName(strip(getTariffSectionNameTemplate()))
                .code(strip(getCodeTemplate()))
                .serviceProviderName(strip(getServiceProviderNameTemplate()))
                .active(isActive())
                .cargoType(getCargoType())
                .tariffsFilterDate(getTariffsFilterDate());

        List<TariffSectionDto> excludedTariffSections = getExcludedTariffSections();

        if (!CollectionUtils.isEmpty(excludedTariffSections)) {
            List<UUID> existingIds = excludedTariffSections
                    .stream()
                    .map(TariffSectionDto::getId)
                    .collect(Collectors.toList());
            builder.excludedTariffSections(existingIds);
        }

        return builder.build();
    }

    public String getTariffSectionNameTemplate() {
        return (String) getStateHelper().get(PropertyKeys.tariffSectionNameTemplate);
    }

    public void setTariffSectionNameTemplate(String tariffSectionNameTemplate) {
        getStateHelper().put(PropertyKeys.tariffSectionNameTemplate, tariffSectionNameTemplate);
    }

    public String getCodeTemplate() {
        return (String) getStateHelper().get(PropertyKeys.codeTemplate);
    }

    public void setCodeTemplate(String codeTemplate) {
        getStateHelper().put(PropertyKeys.codeTemplate, codeTemplate);
    }

    public String getServiceProviderNameTemplate() {
        return (String) getStateHelper().get(PropertyKeys.serviceProviderNameTemplate);
    }

    public void setServiceProviderNameTemplate(String serviceProviderNameTemplate) {
        getStateHelper().put(PropertyKeys.serviceProviderNameTemplate,
                serviceProviderNameTemplate);
    }

    public boolean isActive() {
        return (boolean) getStateHelper().eval(PropertyKeys.active, true);
    }

    public void setActive(boolean active) {
        getStateHelper().put(PropertyKeys.active, active);
    }

    private CargoType getCargoType() {
        return (CargoType) getStateHelper().eval(PropertyKeys.cargoType);
    }

    @SuppressWarnings("unchecked")
    private List<TariffSectionDto> getExcludedTariffSections() {
        return (List<TariffSectionDto>) getStateHelper().eval(PropertyKeys.excludedTariffSections);
    }

    private LocalDate getTariffsFilterDate() {
        boolean showTariffs = (boolean) getAttributes().getOrDefault(PropertyKeys.showTariffs.name(), false);

        if (showTariffs) {
            return (LocalDate) getStateHelper().eval(PropertyKeys.tariffsFilterDate, LocalDate.now());
        } else {
            return null;
        }
    }

    private enum PropertyKeys {
        tariffSectionNameTemplate,
        codeTemplate,
        serviceProviderNameTemplate,
        active,
        cargoType,
        excludedTariffSections,
        tariffsFilterDate,
        showTariffs
    }
}
