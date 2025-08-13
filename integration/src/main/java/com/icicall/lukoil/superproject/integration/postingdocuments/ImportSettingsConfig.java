package com.icicall.lukoil.superproject.integration.postingdocuments;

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

    @Bean("postingDocumentsImportSettings")
    public Collection<ImportSetting> loadingInstructionSignatories() {
        return integrationImportSettings.find(ActionType.RECEIPT)
                .stream()
                .map(ImportSetting::new)
                .toList();
    }
}
