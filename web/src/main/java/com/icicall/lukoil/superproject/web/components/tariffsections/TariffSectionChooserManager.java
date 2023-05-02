package com.icicall.lukoil.superproject.web.components.tariffsections;

import com.icicall.ideal.idealfaces.el.Functions;
import com.icicall.lukoil.superproject.application.tariffsections.TariffSectionService;
import com.icicall.lukoil.superproject.common.web.tariffs.TariffDto;
import com.icicall.lukoil.superproject.common.web.tariffsections.TariffSectionChooserSearchCriteria;
import com.icicall.lukoil.superproject.common.web.tariffsections.TariffSectionDto;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.util.Comparator;
import java.util.List;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TariffSectionChooserManager {
    final TariffSectionService service;
    final ResourceBundle enumsBundle;
    final ResourceBundle applicationBundle;

    public List<TariffSectionDto> search(TariffSectionChooserSearchCriteria searchCriteria) {
        return service.getForChooser(searchCriteria);
    }

    public String getDescriptionForTariffs(TariffSectionDto tariffSection) {
        return tariffSection.getTariffs()
                .stream()
                .sorted(Comparator.comparing(TariffDto::getStartDate, Comparator.reverseOrder()))
                .map(this::getTariffDescription)
                .collect(Collectors.joining(";"));

    }

    private String getTariffDescription(TariffDto tariff) {
        StringBuilder descriptionBuilder = new StringBuilder();

        descriptionBuilder.append(tariff.getServiceType().getName());
        descriptionBuilder.append(" ");
        descriptionBuilder.append(applicationBundle.getString("from"));
        descriptionBuilder.append(" ");
        descriptionBuilder.append(tariff.getStartDate());
        descriptionBuilder.append(": ");
        descriptionBuilder.append(tariff.getPrice());
        descriptionBuilder.append(" ");
        descriptionBuilder.append(tariff.getCurrency().getFullName());
        descriptionBuilder.append(" ");
        descriptionBuilder.append(Functions.getEnumDescriptionFromBundle(enumsBundle, tariff.getUnit()));

        return descriptionBuilder.toString();
    }
}
