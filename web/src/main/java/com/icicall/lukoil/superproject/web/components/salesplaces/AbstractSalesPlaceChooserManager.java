package com.icicall.lukoil.superproject.web.components.salesplaces;

import com.icicall.ideal.portal.spring.web.layout.LocaleController;
import com.icicall.lukoil.superproject.application.salesplaces.SalesPlaceService;
import com.icicall.lukoil.superproject.common.web.salesplaces.SalesPlaceDto;
import com.icicall.lukoil.superproject.common.web.salesplaces.SalesPlaceSearchCriteria;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import com.icicall.lukoil.superproject.web.utils.ToastAssistant;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.omnifaces.util.Messages;

import javax.faces.component.UINamingContainer;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

import static com.icicall.lukoil.superproject.web.utils.Constants.COLON;
import static com.icicall.lukoil.superproject.web.utils.Constants.SEMICOLON;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AbstractSalesPlaceChooserManager extends UINamingContainer {

    SalesPlaceService service;
    ResourceBundle messagesBundle;
    ResourceBundle applicationBundle;
    protected LocaleController localeController;

    public List<SalesPlaceDto> search(SalesPlaceSearchCriteria searchCriteria) {
        val nameTemplate = searchCriteria.getNameTemplate();
        val countryNameTemplate = searchCriteria.getCountryNameTemplate();

        if ((StringUtils.isBlank(nameTemplate) || nameTemplate.length() < 3)
                && StringUtils.isBlank(searchCriteria.getCode())
                && (StringUtils.isBlank(countryNameTemplate) || countryNameTemplate.length() < 3)) {

            String message = messagesBundle.getString("needAtLeastThreeSymbolForSearch");
            ToastAssistant.showError(message);
            Messages.addGlobalError(message);
            return new ArrayList<>();
        }
        return service.getAll(searchCriteria);
    }

    /**
     * Формирует строку с КССС кодом и названием страны (при наличии).
     */
    public String buildDetailsInfo(SalesPlaceDto salesPlace) {
        List<String> details = new ArrayList<>();

        details.add(formatDetailPart(applicationBundle.getString("ksssCode"), salesPlace.getCode()));

        if (salesPlace.getCountry() != null) {
            String countryName = salesPlace.getCountry().getLocalizedName(localeController.getLocale());
            details.add(formatDetailPart(applicationBundle.getString("country"), countryName));
        }

        return StringUtils.join(SEMICOLON, details);
    }

    private String formatDetailPart(String key, String value) {
        if (StringUtils.isBlank(value)) {
            return "";
        }

        return key + COLON + value;
    }
}
