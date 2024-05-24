package com.icicall.lukoil.superproject.web.dictionaries.salesplaces;

import com.icicall.lukoil.superproject.application.salesplaces.SalesPlaceService;
import com.icicall.lukoil.superproject.common.web.countries.CountryDto;
import com.icicall.lukoil.superproject.common.web.salesplaces.SalesPlaceDto;
import com.icicall.lukoil.superproject.common.web.salesplaces.SalesPlaceSearchCriteria;
import com.icicall.lukoil.superproject.web.utils.ToastAssistant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import javax.faces.view.ViewScoped;
import java.io.Serializable;
import java.util.Collections;
import java.util.List;
import java.util.ResourceBundle;
import java.util.UUID;

import static com.icicall.lukoil.superproject.common.web.utils.StringUtils.strip;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SalesPlacesManager implements Serializable {

    final SalesPlaceService salesPlaceService;
    final ResourceBundle messagesBundle;

    @Getter
    final Filters filters;

    @Getter
    List<SalesPlaceDto> items = Collections.emptyList();

    public void update() {
        SalesPlaceSearchCriteria searchCriteria = filters.toSearchCriteria();

        if (!StringUtils.hasText(searchCriteria.getNameTemplate())
                && !StringUtils.hasText(searchCriteria.getCode())
                && searchCriteria.getCountry() == null) {
            ToastAssistant.showError(messagesBundle.getString("needAtLeastOneFieldForSearch"));
            return;
        }

        items = salesPlaceService.getAll(filters.toSearchCriteria());
    }

    public SalesPlaceDto get(@NonNull UUID id) {
        return salesPlaceService.get(id);
    }

    @Component
    @ViewScoped
    @Getter
    @Setter
    @NoArgsConstructor
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class Filters implements Serializable {
        String template;
        String code;
        CountryDto country;
        Boolean active = true;

        public SalesPlaceSearchCriteria toSearchCriteria() {
            return SalesPlaceSearchCriteria.builder()
                    .nameTemplate(strip(template))
                    .code(strip(code))
                    .country(country)
                    .active(active)
                    .build();
        }
    }
}
