package com.icicall.lukoil.superproject.integration.counterparties;

import com.icicall.ideal.integrator.importer.api.Config;
import com.icicall.ideal.integrator.importer.api.Importer;
import com.icicall.lukoil.superproject.domain.main.counterparties.Counterparty;
import com.icicall.lukoil.superproject.integration.config.RabbitConfig;
import com.icicall.lukoil.superproject.integration.importer.IntegrationDataFlow;
import com.icicall.lukoil.superproject.integration.importer.Monitored;
import com.icicall.lukoil.superproject.integration.utils.EntityUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import static com.icicall.lukoil.superproject.integration.monitoring.IntegrationDataFlowCode.SUPER_KSSS_COUNTERPARTIES;

@Component
@Transactional
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@IntegrationDataFlow(SUPER_KSSS_COUNTERPARTIES)
public class CounterpartyImporter {
    @Qualifier("counterpartyImportConfiguration")
    Config<CounterpartyDto, Counterparty> counterpartyImportConfiguration;
    @Qualifier("counterpartyBlockingConfiguration")
    Config<CounterpartyDto, Counterparty> counterpartyBlockingConfiguration;
    @Monitored
    Importer importer;

    @RabbitListener(queues = RabbitConfig.KSSS_COUNTERPARTIES_QUEUE)
    public void doImport(CounterpartyDto dto) {
        Config<CounterpartyDto, Counterparty> importConfiguration = EntityUtils.isActive(dto.getActive())
                ? counterpartyImportConfiguration
                : counterpartyBlockingConfiguration;

        importer.importData(dto, importConfiguration);
    }
}
