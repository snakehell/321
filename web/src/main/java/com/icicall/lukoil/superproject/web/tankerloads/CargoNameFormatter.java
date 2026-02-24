package com.icicall.lukoil.superproject.web.tankerloads;

import com.icicall.ideal.portal.spring.web.layout.LocaleController;
import com.icicall.lukoil.superproject.common.web.utils.NameHolder;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.faces.view.ViewScoped;
import java.util.Collection;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.web.utils.Constants.COMMA_LINE_BREAK;
import static com.icicall.lukoil.superproject.web.utils.Constants.COMMA_LINE_SEPARATOR;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CargoNameFormatter {

    LocaleController localeController;

    public String formatWeb(@NonNull Collection<NameHolder> items) {
        return format(items, COMMA_LINE_BREAK);
    }

    public String format(@NonNull Collection<NameHolder> items) {
        return format(items, COMMA_LINE_SEPARATOR);
    }

    private String format(@NonNull Collection<NameHolder> items, String separator) {
        if (CollectionUtils.isEmpty(items)) {
            return "";
        }

        return items.stream()
                .map(item -> item.getLocalizedName(localeController.getLocale()))
                .distinct()
                .collect(Collectors.joining(separator));
    }
}
