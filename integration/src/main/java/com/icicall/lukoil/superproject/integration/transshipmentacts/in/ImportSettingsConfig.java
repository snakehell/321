package com.icicall.lukoil.superproject.integration.transshipmentacts.in;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActIntegrationImportSettings;
import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Collection;

@Configuration
@RequiredArgsConstructor
public class ImportSettingsConfig {
    private final TransshipmentActIntegrationImportSettings integrationImportSettings;
    private final ObjectMapper objectMapper;

    @Bean("postingDocumentsImportSettings")
    public Collection<ImportSetting> postingDocumentsImportSettings() {
        return integrationImportSettings.find(ActionType.RECEIPT)
                .stream()
                .map(s -> {
                    try {
                        return new ImportSetting(s, objectMapper);
                    } catch (JsonProcessingException e) {
                        throw new RuntimeException(e);
                    }
                })
                .toList();
    }

    @Bean("loadingActsImportSettings")
    public Collection<ImportSetting> loadingActsImportSettings() {
        return integrationImportSettings.find(ActionType.DISPATCH)
                .stream()
                .map(s -> {
                    try {
                        return new ImportSetting(s, objectMapper);
                    } catch (JsonProcessingException e) {
                        throw new RuntimeException(e);
                    }
                })
                .toList();
    }
}
