package com.icicall.lukoil.superproject.web.utils;

import com.icicall.lukoil.superproject.common.web.cargomovement.MassComparisonStatus;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.util.Optional;
import java.util.ResourceBundle;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class MassComparisonNamingHelper {

    ResourceBundle applicationBundle;

    public String getName(MassComparisonStatus status) {
        return Optional.ofNullable(status)
                .map(s -> switch (s) {
                    case MATCHES -> applicationBundle.getString("matches");
                    case MISMATCHES -> applicationBundle.getString("mismatches");
                    default -> "";
                })
                .orElse(null);
    }
}
