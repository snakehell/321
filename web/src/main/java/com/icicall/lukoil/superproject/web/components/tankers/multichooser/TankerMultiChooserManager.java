package com.icicall.lukoil.superproject.web.components.tankers.multichooser;

import com.icicall.lukoil.superproject.application.tankers.TankerService;
import com.icicall.lukoil.superproject.common.tankers.TankerDto;
import com.icicall.lukoil.superproject.common.tankers.TankerSearchCriteria;
import com.icicall.lukoil.superproject.web.components.tankers.TankerChooserNameHelper;
import com.icicall.lukoil.superproject.web.utils.ToastAssistant;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import javax.faces.view.ViewScoped;
import java.util.Collection;
import java.util.Collections;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TankerMultiChooserManager {
    TankerService service;
    ResourceBundle messagesBundle;

    public Collection<TankerDto> search(TankerSearchCriteria searchCriteria) {
        String name = searchCriteria.getName();
        String imo = searchCriteria.getImo();
        String mmsi = searchCriteria.getMmsi();

        if ((!StringUtils.hasText(name) || name.length() < 3)
                && (!StringUtils.hasText(imo) || imo.length() < 3)
                && (!StringUtils.hasText(mmsi) || mmsi.length() < 3)) {

            ToastAssistant.showError(messagesBundle.getString("needAtLeastThreeSymbolForSearch"));
            return Collections.emptyList();
        }

        return service.getAll(searchCriteria)
                .stream()
                .sorted(TankerChooserNameHelper.getTankerComparator(name))
                .collect(Collectors.toList());
    }
}
