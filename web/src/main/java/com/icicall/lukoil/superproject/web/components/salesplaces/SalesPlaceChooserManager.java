package com.icicall.lukoil.superproject.web.components.salesplaces;

import com.icicall.lukoil.superproject.application.salesplaces.SalesPlaceService;
import com.icicall.lukoil.superproject.common.web.salesplaces.SalesPlaceDto;
import com.icicall.lukoil.superproject.common.web.salesplaces.SalesPlaceSearchCriteria;
import com.icicall.lukoil.superproject.web.utils.ToastAssistant;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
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
        val nameTemplate = searchCriteria.getNameTemplate();
        val countryNameTemplate = searchCriteria.getCountryNameTemplate();

        if ((!StringUtils.hasText(nameTemplate) || nameTemplate.length() < 3)
                && !StringUtils.hasText(searchCriteria.getCode())
                && (!StringUtils.hasText(countryNameTemplate) || countryNameTemplate.length() < 3)) {

            ToastAssistant.showError(messagesBundle.getString("needAtLeastThreeSymbolForSearch"));
            return new ArrayList<>();
        }
        return service.getAll(searchCriteria);
    }
}
