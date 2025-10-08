package com.icicall.lukoil.superproject.integration.monitoring;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.icicall.lukoil.superproject.integration.importer.MonitoringItemHolder;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.time.Instant;
import java.util.List;
import java.util.function.Supplier;

import static com.icicall.lukoil.superproject.integration.config.RabbitConfig.MONITORING_EVENTS_QUEUE;

@Service
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
@Slf4j
public class MonitoringService {
    @Qualifier("formattedObjectMapper")
    ObjectMapper objectMapper;
    RabbitTemplate rabbitTemplate;

    public void process(Object monitoringItem,
                        IntegrationDataFlowCode dataFlowCode,
                        Supplier<ImportStatusResult> statusSupplier) {
        log.debug("Try to process monitoring event: data flow {}, item {}", dataFlowCode, monitoringItem);

        if (monitoringItem instanceof MonitoringItemHolder holder) {
            monitoringItem = holder.getMonitoringItem();
        }

        processInternal(List.of(monitoringItem), dataFlowCode, statusSupplier);
    }

    private void processInternal(List<Object> monitoringItems,
                                 IntegrationDataFlowCode dataFlowCode,
                                 Supplier<ImportStatusResult> statusSupplier) {

        String message = getJsonMessage(monitoringItems);

        try {
            ImportStatusResult result = statusSupplier.get();

            sendMonitoringEvent(dataFlowCode,
                    result.getMonitoringEventStatus(),
                    message,
                    monitoringItems.size(),
                    result.getMessage());

        } catch (Exception e) {
            sendFailureMonitoringEvent(dataFlowCode, e, message, monitoringItems.size());
            throw e;
        }
    }

    private String getJsonMessage(List<Object> monitoringItems) {
        try {
            if (monitoringItems.size() == 1) {
                return objectMapper.writeValueAsString(monitoringItems.get(0));
            } else {
                return objectMapper.writeValueAsString(monitoringItems);
            }
        } catch (JsonProcessingException e) {
            return "Error! Could not get JSON message!";
        }
    }

    private void sendFailureMonitoringEvent(IntegrationDataFlowCode dataFlowCode,
                                            Exception exception,
                                            String message,
                                            int numberOfRecords) {

        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        exception.printStackTrace(pw);
        String stackTrace = sw.toString();

        sendMonitoringEvent(dataFlowCode, MonitoringEventDto.Status.FAILURE, message, numberOfRecords, stackTrace);
    }

    private void sendMonitoringEvent(@NonNull IntegrationDataFlowCode dataFlowCode,
                                     @NonNull MonitoringEventDto.Status status,
                                     @NonNull String message,
                                     int numberOfRecords,
                                     String details) {
        val monitoringEvent = MonitoringEventDto.builder()
                .timestamp(Instant.now())
                .type(MonitoringEventDto.Type.INTEGRATION)
                .dataFlowCode(dataFlowCode)
                .status(status)
                .message(message)
                .numberOfRecords(numberOfRecords)
                .details(details)
                .build();

        rabbitTemplate.convertAndSend(MONITORING_EVENTS_QUEUE, monitoringEvent);
    }
}
