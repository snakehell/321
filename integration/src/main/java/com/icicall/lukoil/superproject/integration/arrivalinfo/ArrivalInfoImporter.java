package com.icicall.lukoil.superproject.integration.arrivalinfo;

import com.icicall.ideal.integrator.importer.api.Config;
import com.icicall.ideal.integrator.importer.api.Importer;
import com.icicall.lukoil.superproject.application.arrivalinfo.ArrivalInfoContent;
import com.icicall.lukoil.superproject.integration.config.RabbitConfig;
import com.icicall.lukoil.superproject.integration.importer.IntegrationDataFlow;
import com.icicall.lukoil.superproject.integration.importer.Monitored;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;

import static com.icicall.lukoil.superproject.integration.monitoring.IntegrationDataFlowCode.SUPER_ARRIVALS_INFO;

@Component
@Transactional
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@IntegrationDataFlow(SUPER_ARRIVALS_INFO)
public class ArrivalInfoImporter {
    Config<ArrivalInfoDto, Collection<ArrivalInfoContent>> importConfiguration;
    @Monitored
    Importer importer;

    @RabbitListener(queues = RabbitConfig.ARRIVALS_INFO_QUEUE)
    public void processArrivalInfoList(Collection<ArrivalInfoDto> items) {
        items.forEach(item -> importer.importData(item, importConfiguration));
    }
}
