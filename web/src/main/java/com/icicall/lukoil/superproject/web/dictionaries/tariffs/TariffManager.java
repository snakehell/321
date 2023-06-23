package com.icicall.lukoil.superproject.web.dictionaries.tariffs;

import com.icicall.ideal.portal.spring.core.user.User;
import com.icicall.lukoil.superproject.application.currencies.CurrencyService;
import com.icicall.lukoil.superproject.application.tariffs.TariffsReportQuery;
import com.icicall.lukoil.superproject.application.tariffsections.TariffSectionService;
import com.icicall.lukoil.superproject.common.oiltypes.OilTypeDto;
import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.currencies.CurrencyDto;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.tariffs.TariffReportDto;
import com.icicall.lukoil.superproject.common.web.tariffs.TariffReportSearchCriteria;
import com.icicall.lukoil.superproject.common.web.tariffsections.TariffSectionDto;
import com.icicall.lukoil.superproject.web.utils.AvailableCargoTypes;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.faces.view.ViewScoped;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import static java.util.Comparator.naturalOrder;
import static java.util.Comparator.reverseOrder;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TariffManager {

    final TariffsReportQuery tariffsReportQuery;
    final TariffSectionService tariffSectionService;
    final CurrencyService currencyService;

    @Getter
    final Filters filters;

    @Getter
    List<TariffReportDto> items;

    @PostConstruct
    public void update() {
        items = tariffsReportQuery.perform(filters.toSearchCriteria())
                .stream()
                .sorted(getTariffSectionComparator())
                .collect(Collectors.toList());
    }

    private Comparator<TariffReportDto> getTariffSectionComparator() {
        return Comparator.comparing(TariffReportDto::getName, naturalOrder())
                .thenComparing(TariffReportDto::getServiceTypeName, naturalOrder())
                .thenComparing(TariffReportDto::getStartDate, reverseOrder());
    }

    public List<CurrencyDto> getCurrencies() {
        return currencyService.getAll();
    }

    public TariffSectionDto getTariffSection(UUID id) {
        return tariffSectionService.get(id);
    }

    @Component
    @ViewScoped
    @Getter
    @Setter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class Filters implements Serializable {
        CargoType cargoType;
        LocalDate sinceDate;
        LocalDate tillDate;
        String tariffSection;
        CounterpartyDto serviceProvider;
        MaterialTechnicalResourceNodeDto mtrNode;
        OilTypeDto oilType;
        CounterpartyDto manufacturer;
        Boolean active;
        String username;

        public Filters(User currentUser, AvailableCargoTypes availableCargoTypes) {
            this.username = currentUser.getUsername();

            this.cargoType = availableCargoTypes.getValues()
                    .stream()
                    .findFirst()
                    .orElse(null);

            this.sinceDate = DateUtils.getStartOfCurrentMonth();
            this.tillDate = DateUtils.getEndOfCurrentMonth();

            this.active = true;
        }

        public TariffReportSearchCriteria toSearchCriteria() {
            return TariffReportSearchCriteria.builder()
                    .cargoType(cargoType)
                    .sinceDate(sinceDate)
                    .tillDate(tillDate)
                    .tariffSectionTemplate(tariffSection)
                    .serviceProvider(serviceProvider)
                    .active(active)
                    .username(username)
                    .build();
        }
    }
}
