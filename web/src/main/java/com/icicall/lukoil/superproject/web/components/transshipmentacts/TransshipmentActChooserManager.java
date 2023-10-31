package com.icicall.lukoil.superproject.web.components.transshipmentacts;

import com.icicall.ideal.idealfaces.util.Toasts;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActService;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActSearchCriteria;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import javax.faces.view.ViewScoped;
import java.util.Collections;
import java.util.List;
import java.util.ResourceBundle;


@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransshipmentActChooserManager {
    TransshipmentActService service;
    ResourceBundle messagesBundle;

    public List<TransshipmentActDto> search(@NonNull TransshipmentActSearchCriteria searchCriteria) {
        if (searchCriteria.getCargoType() == null
                && searchCriteria.getDateSince() == null
                && searchCriteria.getDateTill() == null
                && searchCriteria.getActType() == null
                && searchCriteria.getShipmentCondition() == null
                && !StringUtils.hasText(searchCriteria.getNumber())) {

            Toasts.showError(messagesBundle.getString("needAtLeastOneSymbolForSearch"));
            return Collections.emptyList();
        }

        return service.getActs(searchCriteria);
    }
}
