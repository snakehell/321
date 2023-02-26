package com.icicall.lukoil.superproject.integration.supplyconditions;

import com.icicall.ideal.integrator.importer.api.Config;
import com.icicall.ideal.integrator.importer.api.Importer;
import com.icicall.lukoil.superproject.domain.main.supplyconditions.SupplyCondition;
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
public class SupplyConditionImporter {
    Config<SupplyConditionDto, SupplyCondition> importConfiguration;
    @com.icicall.ideal.integrator.importer.impl.Transactional
    Importer importer;

    @RabbitListener(queues = RabbitConfig.KSSS_SUPPLY_CONDITIONS_QUEUE)
    public void doImport(SupplyConditionDto dto) {
        importer.importData(dto, importConfiguration);
    }
}
