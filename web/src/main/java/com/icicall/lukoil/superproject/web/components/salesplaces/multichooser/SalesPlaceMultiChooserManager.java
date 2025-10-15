package com.icicall.lukoil.superproject.web.components.salesplaces.multichooser;

import com.icicall.lukoil.superproject.application.salesplaces.SalesPlaceService;
import com.icicall.lukoil.superproject.common.web.salesplaces.SalesPlaceDto;
import com.icicall.lukoil.superproject.web.components.salesplaces.AbstractSalesPlaceChooserManager;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.util.ResourceBundle;

@Component
@ViewScoped
public class SalesPlaceMultiChooserManager extends AbstractSalesPlaceChooserManager {

    public SalesPlaceMultiChooserManager(SalesPlaceService service,
                                         ResourceBundle messagesBundle,
                                         ResourceBundle applicationBundle) {
        super(service, messagesBundle, applicationBundle);
    }

    /**
     * Отображает наименование района сбыта в списке "Выбрано" и "Доступно для выбора".
     */
    public String getDisplayName(SalesPlaceDto salesPlace) {
        if (salesPlace == null) {
            return "";
        }

        return String.format("%s (%s)", salesPlace.getName(), buildDetailsInfo(salesPlace));
    }
}
