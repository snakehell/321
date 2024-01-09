package com.icicall.lukoil.superproject.web.components.tankers;

import com.icicall.ideal.idealfaces.util.Toasts;
import com.icicall.lukoil.superproject.application.tankers.TankerService;
import com.icicall.lukoil.superproject.common.tankers.TankerDto;
import com.icicall.lukoil.superproject.common.tankers.TankerSearchCriteria;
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
public class TankerChooserManager {
    TankerService service;
    ResourceBundle messagesBundle;

    public List<TankerDto> search(@NonNull TankerSearchCriteria searchCriteria) {
        String name = searchCriteria.getName();
        String imo = searchCriteria.getImo();
        String mmsi = searchCriteria.getMmsi();

        if ((!StringUtils.hasText(name) || name.length() < 3)
                && (!StringUtils.hasText(imo) || imo.length() < 3)
                && (!StringUtils.hasText(mmsi) || mmsi.length() < 3)) {

            Toasts.showError(messagesBundle.getString("needAtLeastThreeSymbolForSearch"));
            return Collections.emptyList();
        }
        return service.getAll(searchCriteria);
    }
}
