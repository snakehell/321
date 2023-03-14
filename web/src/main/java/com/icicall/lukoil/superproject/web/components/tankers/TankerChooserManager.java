package com.icicall.lukoil.superproject.web.components.tankers;

import com.icicall.ideal.idealfaces.util.Toasts;
import com.icicall.lukoil.superproject.application.tankers.TankerService;
import com.icicall.lukoil.superproject.common.tankers.SearchCriteria;
import com.icicall.lukoil.superproject.common.tankers.TankerDto;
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
    ResourceBundle applicationBundle;
    ResourceBundle messagesBundle;
    ResourceBundle portalBundle;

    public List<TankerDto> search(@NonNull SearchCriteria searchCriteria) {
        String searchTemplate = searchCriteria.getTemplate();

        if (!StringUtils.hasText(searchTemplate) || searchTemplate.length() < 3) {
            Toasts.showError(messagesBundle.getString("needAtLeastThreeSymbolForSearch"));
            return Collections.emptyList();
        }
        return service.getAll(searchCriteria);
    }

    public String getItemDescription(TankerDto tanker) {
        String imoNumberLabel = applicationBundle.getString("imo");
        Integer imoNumber = tanker.getImo();

        String typeLabel = portalBundle.getString("type");
        String type = tanker.getType();

        return String.format("%s: %d, %s: %s", imoNumberLabel, imoNumber, typeLabel, type);
    }
}
