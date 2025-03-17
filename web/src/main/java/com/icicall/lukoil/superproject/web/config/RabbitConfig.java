package com.icicall.lukoil.superproject.web.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessagePostProcessor;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.RemoteInvocationAwareMessageConverterAdapter;
import org.springframework.boot.autoconfigure.amqp.SimpleRabbitListenerContainerFactoryConfigurer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Configuration
public class RabbitConfig {
    public static final String SHIPPING_DOCUMENT_NOTIFICATION_EVENT_QUEUE =
            "super.shipping_document_notification_event_queue";
    public static final String SHIPPING_DOCUMENT_FILE_UPLOAD_FAILED_NOTIFICATION_EVENT_QUEUE =
            "super.shipping_document_file_upload_failed_notification_event_queue";
    public static final String SHIPMENT_DELETION_NOTIFICATION_EVENT_QUEUE =
            "super.shipment_deletion_notification_event_queue";
    public static final String ROUTE_TELEGRAM_RECONCILIATION_FILE_UPLOAD_FAILED_NOTIFICATION_EVENT_QUEUE =
            "super.route_telegram_reconciliation_file_upload_failed_notification_event_queue";
    public static final String ROUTE_TELEGRAM_RECEIPTS_FILE_UPLOAD_FAILED_NOTIFICATION_EVENT_QUEUE =
            "super.route_telegram_receipts_file_upload_failed_notification_event_queue";

    public static final String EMPTY_TANKER_SHIPMENT_CREATION_NOTIFICATION_EVENT_QUEUE =
            "super.empty_tanker_shipment_creation_notification_event_queue";

    @Bean
    public Queue shippingDocumentNotificationEventQueue() {
        return new Queue(SHIPPING_DOCUMENT_NOTIFICATION_EVENT_QUEUE);
    }

    @Bean
    public Queue shippingDocumentFileUploadFailedNotificationEventQueue() {
        return new Queue(SHIPPING_DOCUMENT_FILE_UPLOAD_FAILED_NOTIFICATION_EVENT_QUEUE);
    }

    @Bean
    public Queue shipmentDeletionNotificationEventQueue() {
        return new Queue(SHIPMENT_DELETION_NOTIFICATION_EVENT_QUEUE);
    }

    @Bean
    public Queue routeTelegramReconciliationFileUploadFailedNotificationEventQueue() {
        return new Queue(ROUTE_TELEGRAM_RECONCILIATION_FILE_UPLOAD_FAILED_NOTIFICATION_EVENT_QUEUE);
    }

    @Bean
    public Queue routeTelegramReceiptsFileUploadFailedNotificationEventQueue() {
        return new Queue(ROUTE_TELEGRAM_RECEIPTS_FILE_UPLOAD_FAILED_NOTIFICATION_EVENT_QUEUE);
    }

    @Bean
    public Queue emptyTankerCreationNotificationEventQueue() {
        return new Queue(EMPTY_TANKER_SHIPMENT_CREATION_NOTIFICATION_EVENT_QUEUE);
    }


    @Bean(name = "rabbitListenerContainerFactory")
    public SimpleRabbitListenerContainerFactory simpleRabbitListenerContainerFactory(
            SimpleRabbitListenerContainerFactoryConfigurer configurer,
            ConnectionFactory connectionFactory,
            ObjectMapper objectMapper) {
        var containerFactory = new SimpleRabbitListenerContainerFactory();
        configurer.configure(containerFactory, connectionFactory);

        containerFactory.setAfterReceivePostProcessors(new LoggingMessagePostProcessor("Inbound message {}"));
        containerFactory.setBeforeSendReplyPostProcessors(new LoggingMessagePostProcessor("Outbound message {}"));
        containerFactory.setMessageConverter(buildMessageConverter(objectMapper));

        return containerFactory;
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory,
                                         ObjectMapper objectMapper) {
        var rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(new Jackson2JsonMessageConverter(objectMapper));
        rabbitTemplate.setReplyTimeout(Duration.ofMinutes(3).toMillis());

        return rabbitTemplate;
    }

    private RemoteInvocationAwareMessageConverterAdapter buildMessageConverter(ObjectMapper objectMapper) {
        return new RemoteInvocationAwareMessageConverterAdapter(new Jackson2JsonMessageConverter(objectMapper));
    }

    @Slf4j
    @RequiredArgsConstructor
    private static class LoggingMessagePostProcessor implements MessagePostProcessor {
        private final String format;

        @Override
        public Message postProcessMessage(Message message) throws AmqpException {
            if (log.isDebugEnabled()) {
                log.debug(format, message);
            }
            return message;
        }
    }
}
