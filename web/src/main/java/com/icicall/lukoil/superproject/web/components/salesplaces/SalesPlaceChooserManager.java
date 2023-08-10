package com.icicall.lukoil.superproject.web.components.salesplaces;

import com.icicall.ideal.idealfaces.util.Toasts;
import com.icicall.lukoil.superproject.application.salesplaces.SalesPlaceService;
import com.icicall.lukoil.superproject.common.web.salesplaces.SalesPlaceDto;
import com.icicall.lukoil.superproject.common.web.salesplaces.SalesPlaceSearchCriteria;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import javax.faces.view.ViewScoped;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SalesPlaceChooserManager {
    SalesPlaceService service;
    ResourceBundle messagesBundle;

    public List<SalesPlaceDto> search(SalesPlaceSearchCriteria searchCriteria) {
        if (!StringUtils.hasText(searchCriteria.getNameTemplate())
                && !StringUtils.hasText(searchCriteria.getCode())
                && !StringUtils.hasText(searchCriteria.getCountryNameTemplate())) {

            Toasts.showError(messagesBundle.getString("needAtLeastThreeSymbolForSearch"));
            return new ArrayList<>();
        }
        return service.getAll(searchCriteria);
    }
}
