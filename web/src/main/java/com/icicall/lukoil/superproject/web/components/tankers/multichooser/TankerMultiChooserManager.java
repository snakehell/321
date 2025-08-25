package com.icicall.lukoil.superproject.web.components.tankers.multichooser;

import com.icicall.lukoil.superproject.application.tankers.TankerService;
import com.icicall.lukoil.superproject.common.tankers.TankerDto;
import com.icicall.lukoil.superproject.web.components.tankers.AbstractTankerChooserManager;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import javax.faces.view.ViewScoped;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

import static com.icicall.lukoil.superproject.web.utils.Constants.SEMICOLON;

@Component
@ViewScoped
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TankerMultiChooserManager extends AbstractTankerChooserManager {
    ResourceBundle portalBundle;

    public TankerMultiChooserManager(ResourceBundle applicationBundle,
                                     TankerService service,
                                     ResourceBundle messagesBundle,
                                     ResourceBundle portalBundle) {
        super(applicationBundle, service, messagesBundle);
        this.portalBundle = portalBundle;
    }

    /**
     * Отображает наименование танкера в списке "Выбрано".
     */
    public String getSelectedItemDisplayName(TankerDto tanker) {
        if (tanker == null) {
            return "";
        }

        return buildOutput(tanker.getEnglishName(), tanker);
    }

    /**
     * Отображает наименование танкера в списке "Доступно для выбора".
     */
    public String getAvailableItemDisplayName(TankerDto tanker) {
        String englishName = buildDisplayName(tanker, nameTemplate);
        return buildOutput(englishName, tanker);
    }

    private String buildOutput(String englishName, TankerDto tanker) {
        if (!StringUtils.hasText(englishName)) {
            return "";
        }

        List<String> values = new ArrayList<>();
        String russianName = StringUtils.hasText(tanker.getName())
                ? tanker.getName()
                : "";

        values.add(englishName);
        values.add(russianName);
        if (tanker.getImo() != null) {
            String imo = String.format("%s: %d", applicationBundle.getString("imo"), tanker.getImo());
            values.add(imo);
        }

        String type = String.format("%s: %s", portalBundle.getString("type"), tanker.getType().getName());
        values.add(type);

        return String.join(SEMICOLON, values);
    }
}
