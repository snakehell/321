package com.icicall.lukoil.superproject.web.components.tariffsections;

import com.icicall.ideal.idealfaces.el.Functions;
import com.icicall.lukoil.superproject.application.tariffsections.TariffSectionService;
import com.icicall.lukoil.superproject.common.web.tariffs.TariffDto;
import com.icicall.lukoil.superproject.common.web.tariffsections.TariffSectionDto;
import com.icicall.lukoil.superproject.common.web.tariffsections.TariffSectionSearchCriteria;
import com.icicall.lukoil.superproject.web.utils.FormatUtils;
import com.icicall.lukoil.superproject.web.utils.TariffSectionHelper;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TariffSectionChooserManager {
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    TariffSectionService service;
    ResourceBundle tariffsBundle;
    ResourceBundle applicationBundle;

    public List<TariffSectionDto> search(TariffSectionSearchCriteria searchCriteria) {
        return service.getForChooser(searchCriteria);
    }

    public String getDescriptionForTariffs(TariffSectionDto tariffSection) {
        return TariffSectionHelper.getTariffsFilteredByDate(tariffSection, LocalDate.now())
                .stream()
                .sorted(Comparator.comparing(TariffDto::getStartDate, Comparator.reverseOrder()))
                .map(this::getTariffDescription)
                .collect(Collectors.joining("<br/>"));
    }

    private String getTariffDescription(TariffDto tariff) {
        final String pricePattern = "#,##0.##";

        StringBuilder descriptionBuilder = new StringBuilder();

        descriptionBuilder.append(tariff.getServiceType().getName());
        descriptionBuilder.append(" ");
        descriptionBuilder.append(applicationBundle.getString("fromLowerCase"));
        descriptionBuilder.append(" ");
        descriptionBuilder.append(DATE_FORMATTER.format(tariff.getStartDate()));
        descriptionBuilder.append(": ");
        descriptionBuilder.append(FormatUtils.formatDecimalValue(pricePattern, tariff.getPrice()));
        descriptionBuilder.append(" ");
        descriptionBuilder.append(tariff.getCurrency().getName());
        descriptionBuilder.append(" ");
        descriptionBuilder.append(Functions.getEnumDescriptionFromBundle(tariffsBundle, tariff.getUnit()));

        return descriptionBuilder.toString();
    }
}
