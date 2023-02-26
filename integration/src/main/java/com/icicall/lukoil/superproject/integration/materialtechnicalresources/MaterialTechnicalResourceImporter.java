package com.icicall.lukoil.superproject.integration.materialtechnicalresources;

import com.icicall.ideal.integrator.importer.api.Config;
import com.icicall.ideal.integrator.importer.api.Importer;
import com.icicall.lukoil.superproject.domain.main.materialtechnicalresources.MaterialTechnicalResource;
import com.icicall.lukoil.superproject.integration.config.RabbitConfig;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Transactional
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class MaterialTechnicalResourceImporter {
    Config<MaterialTechnicalResourceDto, MaterialTechnicalResource> importConfiguration;
    @com.icicall.ideal.integrator.importer.impl.Transactional
    Importer importer;

    @RabbitListener(queues = RabbitConfig.KSSS_PRODUCTS_QUEUE)
    public void doImport(MaterialTechnicalResourceDto dto) {
        importer.importData(dto, importConfiguration);
    }
}
