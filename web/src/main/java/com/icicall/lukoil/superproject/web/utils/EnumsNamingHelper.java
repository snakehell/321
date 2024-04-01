package com.icicall.lukoil.superproject.web.utils;

import com.icicall.ideal.portal.spring.web.layout.LocaleController;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import javax.validation.constraints.NotBlank;
import java.util.Locale;
import java.util.Optional;
import java.util.ResourceBundle;

import static com.icicall.ideal.idealfaces.el.Functions.getEnumDescriptionFromBundle;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class EnumsNamingHelper {

    LocaleController localeController;

    @SuppressWarnings("unused")
    public String translateEnum(Enum<?> enumValue) {
        return translateEnum(enumValue, localeController.getLocale());
    }

    @SuppressWarnings("unused")
    public String translateEnum(Enum<?> enumValue, @NotBlank String language) {
        return translateEnum(enumValue, new Locale(language));
    }

    private String translateEnum(Enum<?> enumValue, Locale locale) {
        final String enumsBundleName = "com.icicall.lukoil.superproject.web.Enums";
        return Optional.ofNullable(enumValue)
                .map(ev -> getEnumDescriptionFromBundle(ResourceBundle.getBundle(enumsBundleName, locale), ev))
                .orElse(null);
    }
}
