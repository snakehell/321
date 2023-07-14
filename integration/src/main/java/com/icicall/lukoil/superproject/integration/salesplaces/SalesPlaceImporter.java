package com.icicall.lukoil.superproject.integration.salesplaces;

import com.icicall.ideal.integrator.importer.api.Config;
import com.icicall.ideal.integrator.importer.api.Importer;
import com.icicall.lukoil.superproject.domain.main.salesplaces.SalesPlace;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import static com.icicall.lukoil.superproject.integration.config.RabbitConfig.KSSS_SALES_PLACES_QUEUE;

@Slf4j
@Component
@Transactional
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SalesPlaceImporter {
    Config<SalesPlaceDto, SalesPlace> importConfiguration;
    @com.icicall.ideal.integrator.importer.impl.Transactional
    Importer importer;

    @RabbitListener(queues = KSSS_SALES_PLACES_QUEUE)
    public void doImport(SalesPlaceDto salesPlace) {
        importer.importData(salesPlace, importConfiguration);
    }
}
