package com.icicall.lukoil.superproject.integration.contracts;

import com.icicall.lukoil.superproject.integration.config.RabbitConfig;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

import java.util.Collection;

@Service
@Slf4j
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ContractRpcListener {
    ContractImporter importer;

    @RabbitListener(queues = RabbitConfig.CONTRACTS_QUEUE)
    public void updateCounterparty(Collection<ContractDto> dtos) {
        importer.doImport(dtos);
    }
}
