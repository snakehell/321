package com.icicall.lukoil.superproject.web.components.tariffsections;

import com.icicall.ideal.idealfaces.el.Functions;
import com.icicall.ideal.portal.spring.web.layout.LocaleController;
import com.icicall.lukoil.superproject.application.tariffsections.TariffSectionService;
import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.tariffs.TariffDto;
import com.icicall.lukoil.superproject.common.web.tariffsections.TariffSectionDto;
import com.icicall.lukoil.superproject.common.web.tariffsections.TariffSectionSearchCriteria;
import com.icicall.lukoil.superproject.web.utils.FormatUtils;
import com.icicall.lukoil.superproject.web.utils.TariffHelper;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.web.utils.Constants.LINE_BREAK;
import static com.icicall.lukoil.superproject.web.utils.Constants.PRICE_PATTERN;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TariffSectionChooserManager {
    TariffSectionService service;
    ResourceBundle tariffsBundle;
    ResourceBundle applicationBundle;
    LocaleController localeController;

    public List<TariffSectionDto> search(TariffSectionSearchCriteria searchCriteria) {
        return service.getForChooser(searchCriteria);
    }

    public String getDescriptionForTariffs(TariffSectionDto tariffSection) {
        return TariffHelper.getTariffsFilteredByDate(tariffSection.getTariffs(), LocalDate.now())
                .stream()
                .sorted(Comparator.comparing(TariffDto::getStartDate, Comparator.reverseOrder()))
                .map(this::getTariffDescription)
                .collect(Collectors.joining(LINE_BREAK));
    }

    private String getTariffDescription(TariffDto tariff) {
        StringBuilder descriptionBuilder = new StringBuilder();

        descriptionBuilder.append(tariff.getServiceType().getLocalizedName(localeController.getLocale()));
        descriptionBuilder.append(" ");
        descriptionBuilder.append(applicationBundle.getString("fromLowerCase"));
        descriptionBuilder.append(" ");
        descriptionBuilder.append(DateUtils.getDateFormatter().format(tariff.getStartDate()));
        descriptionBuilder.append(": ");
        descriptionBuilder.append(FormatUtils.formatDecimalValue(PRICE_PATTERN, tariff.getPrice()));
        descriptionBuilder.append(" ");
        descriptionBuilder.append(tariff.getCurrency().getName());
        descriptionBuilder.append(" ");
        descriptionBuilder.append(Functions.getEnumDescriptionFromBundle(tariffsBundle, tariff.getUnit()));

        return descriptionBuilder.toString();
    }
}
