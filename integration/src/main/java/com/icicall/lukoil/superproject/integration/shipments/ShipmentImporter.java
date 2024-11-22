package com.icicall.lukoil.superproject.integration.shipments;

import com.icicall.ideal.integrator.importer.api.Config;
import com.icicall.ideal.integrator.importer.api.Importer;
import com.icicall.lukoil.superproject.application.shipments.ShipmentService;
import com.icicall.lukoil.superproject.domain.main.shipments.Shipment;
import com.icicall.lukoil.superproject.integration.config.RabbitConfig;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Slf4j
@Component
@Transactional
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ShipmentImporter {
    ShipmentService service;
    Config<ShipmentDto, Shipment> importConfiguration;
    @com.icicall.ideal.integrator.importer.impl.Transactional
    Importer importer;

    @RabbitListener(queues = RabbitConfig.SHIPMENTS_QUEUE)
    public void doImport(ShipmentDto dto) {
        if (dto.getAction() == null) {
            log.error("Не указано действие");
            return;
        }

        switch (dto.getAction()) {
            case MERGE:
                importer.importData(dto, importConfiguration);
                break;
            case DELETE:
                markDeleted(dto);
                break;
            default:
                break;
        }
    }

    private void markDeleted(ShipmentDto dto) {
        if (StringUtils.hasText(dto.getCode())) {
            service.markDeletedByCode(dto.getCode());
            return;
        }

        if (StringUtils.hasText(dto.getTicketCode())) {
            service.markDeletedByTicketCode(dto.getTicketCode());
        }
    }
}
