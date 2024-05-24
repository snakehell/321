package com.icicall.lukoil.superproject.web.components.transshipmentacts;

import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActService;
import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActSearchCriteria;
import com.icicall.lukoil.superproject.common.web.transshipmentacts.TransshipmentActChooserDto;
import com.icicall.lukoil.superproject.web.utils.ToastAssistant;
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

import static java.lang.String.format;


@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransshipmentActChooserManager {
    TransshipmentActService service;
    ResourceBundle messagesBundle;
    ResourceBundle transshipmentActsBundle;

    public List<TransshipmentActChooserDto> search(@NonNull TransshipmentActSearchCriteria searchCriteria) {
        if (searchCriteria.getCargoType() == null
                && searchCriteria.getDateSince() == null
                && searchCriteria.getDateTill() == null
                && searchCriteria.getActTypeId() == null
                && searchCriteria.getShipmentConditionId() == null
                && !StringUtils.hasText(searchCriteria.getNumber())) {

            ToastAssistant.showError(messagesBundle.getString("needAtLeastOneSymbolForSearch"));
            return Collections.emptyList();
        }

        return service.getChooserActs(searchCriteria);
    }

    public String getFormatValue(TransshipmentActChooserDto transshipmentAct) {
        if (transshipmentAct == null) {
            return "";
        }

        String number = transshipmentAct.getNumber();
        String date = DateUtils.getDateFormatter().format(transshipmentAct.getDate());

        return format(transshipmentActsBundle.getString("chooserValueFormat"), number, date);
    }
}
