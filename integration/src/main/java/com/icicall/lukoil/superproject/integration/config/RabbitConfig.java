package com.icicall.lukoil.superproject.integration.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.FanoutExchange;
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
    private static final String KSSS_COUNTERPARTIES_EXCHANGE = "ksss_counterparties_exchange";
    private static final String KSSS_ROUTE_NODES_EXCHANGE = "ksss_route_nodes_exchange";
    private static final String KSSS_SUPPLY_DIRECTIONS_EXCHANGE = "ksss_supply_directions_exchange";
    private static final String KSSS_PRODUCT_CLASSES_EXCHANGE = "ksss_product_classes_exchange";
    private static final String KSSS_PRODUCTS_EXCHANGE = "ksss_products_exchange";
    private static final String KSSS_SUPPLY_CONDITIONS_EXCHANGE = "ksss_supply_conditions_exchange";
    private static final String KSSS_SALES_PLACES_EXCHANGE = "ksss_sales_places_exchange";
    private static final String CONTRACTS_EXCHANGE = "contracts_exchange";
    private static final String LOADING_ACTS_EXCHANGE = "loading_acts_exchange";

    public static final String ARRIVALS_INFO_QUEUE = "super.integration_arrivals_info_queue";
    public static final String CONTRACTS_QUEUE = "super.integration_contracts_queue";
    public static final String CONTRACT_PROCESSING_STATUSES_QUEUE =
            "super.integration_contract_processing_statuses_queue";
    public static final String CUSTOM_CARGO_DECLARATION_QUEUE =
            "super.integration_custom_cargo_declaration_queue";
    public static final String CUSTOM_CARGO_DECLARATION_PROCESSING_STATUSES_QUEUE =
            "super.integration_custom_cargo_declaration_processing_statuses_queue";
    public static final String EXTERNAL_LINKED_DOCUMENTS_QUEUE = "super.integration_external_linked_documents_queue";
    public static final String TANKERLOADS_QUEUE =
            "super.integration_tankerloads_queue";
    public static final String SHIPMENTS_QUEUE = "super.shipments_queue";
    public static final String TRANSSHIPMENT_ACTS_QUEUE = "super.integration_transshipment_acts_queue";
    public static final String TRANSSHIPMENT_ACT_ADDITIONAL_INFO_QUEUE =
            "super.integration_transshipment_act_additional_info_queue";
    public static final String EXTERNAL_LINKED_DOCUMENTS_REQUEST_QUEUE =
            "super.integration_external_linked_documents_request_queue";
    public static final String TANKERS_QUEUE = "super.integration_tankers_queue";
    public static final String PLAN_BATCHES_QUEUE = "super.integration_plan_batches_queue";
    public static final String PLAN_BATCH_LINKS_QUEUE = "super.integration_plan_batch_links_queue";
    public static final String PAYMENT_ASSIGNMENT_STATUSES_QUEUE =
            "super.integration_payment_assignment_statuses_queue";
    public static final String PAYMENT_ASSIGNMENT_STATUSES_PROCESSING_STATUSES_QUEUE =
            "super.integration_payment_assignment_statuses_processing_statuses_queue";
    public static final String PAYMENT_ASSIGNMENTS_QUEUE = "super.integration_payment_assignments_queue";
    public static final String ROUTE_TELEGRAMS_QUEUE = "super.integration_route_telegrams_queue";
    public static final String TARIFF_SECTIONS_QUEUE = "super.integration_tariff_sections_queue";
    public static final String FREIGHT_COSTS_QUEUE = "super.integration_freight_costs_queue";
    public static final String INVENTORY_ACTS_QUEUE = "super.integration_inventory_acts_queue";
    public static final String INCOMING_PROCESSING_STATUSES_QUEUE =
            "super.integration_incoming_processing_statuses_queue";
    public static final String RECONCILIATION_QUEUE = "super.integration_reconciliation_queue";
    public static final String TRANSPORT_EVENT_DATES_QUEUE = "super.integration_transport_event_dates_queue";
    public static final String POSTING_DOCUMENTS_QUEUE = "super.integration_posting_documents_queue";
    public static final String LOADING_ACTS_QUEUE = "super.integration_loading_acts_queue";

    public static final String KSSS_COUNTERPARTIES_QUEUE = "super.ksss_counterparties_queue";
    public static final String KSSS_ROUTE_NODES_QUEUE = "super.ksss_route_nodes_queue";
    public static final String KSSS_SUBSOIL_LICENCES_QUEUE = "super.ksss_subsoil_licences_queue";
    public static final String KSSS_SUBSOIL_TRACTS_QUEUE = "super.ksss_subsoil_tracts_queue";
    public static final String KSSS_SUPPLY_DIRECTIONS_QUEUE = "super.ksss_supply_directions_queue";
    public static final String KSSS_PRODUCT_CLASSES_QUEUE = "super.ksss_product_classes_queue";
    public static final String KSSS_PRODUCTS_QUEUE = "super.ksss_products_queue";
    public static final String KSSS_SUPPLY_CONDITIONS_QUEUE = "super.ksss_supply_conditions_queue";
    public static final String KSSS_SALES_PLACES_QUEUE = "super.ksss_sales_places_queue";

    public static final String MONITORING_EVENTS_QUEUE = "monitoring.monitoring_events_queue";

    public static final String SHIPMENT_DELETION_NOTIFICATION_EVENT_QUEUE =
            "super.shipment_deletion_notification_event_queue";
    public static final String EMPTY_TANKER_SHIPMENT_CREATION_NOTIFICATION_EVENT_QUEUE =
            "super.empty_tanker_shipment_creation_notification_event_queue";

    @Bean
    public FanoutExchange ksssCounterpartiesExchange() {
        return new FanoutExchange(KSSS_COUNTERPARTIES_EXCHANGE);
    }

    @Bean
    public Queue ksssCounterpartiesQueue() {
        return new Queue(KSSS_COUNTERPARTIES_QUEUE);
    }

    @Bean
    public Binding ksssCounterpartiesBinding(Queue ksssCounterpartiesQueue, FanoutExchange ksssCounterpartiesExchange) {
        return BindingBuilder.bind(ksssCounterpartiesQueue).to(ksssCounterpartiesExchange);
    }

    @Bean
    public FanoutExchange ksssRouteNodesExchange() {
        return new FanoutExchange(KSSS_ROUTE_NODES_EXCHANGE);
    }

    @Bean
    public Queue ksssRouteNodesQueue() {
        return new Queue(KSSS_ROUTE_NODES_QUEUE);
    }

    @Bean
    public Binding ksssRouteNodesBinding(Queue ksssRouteNodesQueue, FanoutExchange ksssRouteNodesExchange) {
        return BindingBuilder.bind(ksssRouteNodesQueue).to(ksssRouteNodesExchange);
    }

    @Bean
    public FanoutExchange ksssSupplyDirectionsExchange() {
        return new FanoutExchange(KSSS_SUPPLY_DIRECTIONS_EXCHANGE);
    }

    @Bean
    public Queue ksssSupplyDirectionsQueue() {
        return new Queue(KSSS_SUPPLY_DIRECTIONS_QUEUE);
    }

    @Bean
    public Binding ksssSupplyDirectionsBinding(Queue ksssSupplyDirectionsQueue,
                                               FanoutExchange ksssSupplyDirectionsExchange) {
        return BindingBuilder.bind(ksssSupplyDirectionsQueue).to(ksssSupplyDirectionsExchange);
    }

    @Bean
    public FanoutExchange ksssProductClassesExchange() {
        return new FanoutExchange(KSSS_PRODUCT_CLASSES_EXCHANGE);
    }

    @Bean
    public Queue ksssProductClassesQueue() {
        return new Queue(KSSS_PRODUCT_CLASSES_QUEUE);
    }

    @Bean
    public Binding ksssProductClassesBinding(Queue ksssProductClassesQueue, FanoutExchange ksssProductClassesExchange) {
        return BindingBuilder.bind(ksssProductClassesQueue).to(ksssProductClassesExchange);
    }

    @Bean
    public FanoutExchange ksssProductsExchange() {
        return new FanoutExchange(KSSS_PRODUCTS_EXCHANGE);
    }

    @Bean
    public Queue ksssProductsQueue() {
        return new Queue(KSSS_PRODUCTS_QUEUE);
    }

    @Bean
    public Binding ksssProductsBinding(Queue ksssProductsQueue, FanoutExchange ksssProductsExchange) {
        return BindingBuilder.bind(ksssProductsQueue).to(ksssProductsExchange);
    }

    @Bean
    public FanoutExchange ksssSupplyConditionsExchange() {
        return new FanoutExchange(KSSS_SUPPLY_CONDITIONS_EXCHANGE);
    }

    @Bean
    public Queue ksssSupplyConditionsQueue() {
        return new Queue(KSSS_SUPPLY_CONDITIONS_QUEUE);
    }

    @Bean
    public Binding ksssSupplyConditionsBinding(Queue ksssSupplyConditionsQueue,
                                               FanoutExchange ksssSupplyConditionsExchange) {
        return BindingBuilder.bind(ksssSupplyConditionsQueue).to(ksssSupplyConditionsExchange);
    }

    @Bean
    public FanoutExchange ksssSalesPlacesExchange() {
        return new FanoutExchange(KSSS_SALES_PLACES_EXCHANGE);
    }

    @Bean
    public Queue ksssSalesPlacesQueue() {
        return new Queue(KSSS_SALES_PLACES_QUEUE);
    }

    @Bean
    public Binding ksssSalesPlacesBinding(Queue ksssSalesPlacesQueue,
                                          FanoutExchange ksssSalesPlacesExchange) {
        return BindingBuilder.bind(ksssSalesPlacesQueue).to(ksssSalesPlacesExchange);
    }

    @Bean
    public FanoutExchange contractsExchange() {
        return new FanoutExchange(CONTRACTS_EXCHANGE);
    }

    @Bean
    public Queue contractsQueue() {
        return new Queue(CONTRACTS_QUEUE);
    }

    @Bean
    public Binding contractsBinding(Queue contractsQueue, FanoutExchange contractsExchange) {
        return BindingBuilder.bind(contractsQueue).to(contractsExchange);
    }

    @Bean
    public FanoutExchange loadingActsExchange() {
        return new FanoutExchange(LOADING_ACTS_EXCHANGE);
    }

    @Bean
    public Queue loadingActsQueue() {
        return new Queue(LOADING_ACTS_QUEUE);
    }

    @Bean
    public Binding loadingActsBinding(Queue loadingActsQueue, FanoutExchange loadingActsExchange) {
        return BindingBuilder.bind(loadingActsQueue).to(loadingActsExchange);
    }

    @Bean
    public Queue contractProcessingStatusesQueue() {
        return new Queue(CONTRACT_PROCESSING_STATUSES_QUEUE);
    }

    @Bean
    public Queue arrivalInfoQueue() {
        return new Queue(ARRIVALS_INFO_QUEUE);
    }

    @Bean
    public Queue customCargoDeclarationQueue() {
        return new Queue(CUSTOM_CARGO_DECLARATION_QUEUE);
    }

    @Bean
    public Queue customCargoDeclarationProcessingStatusesQueue() {
        return new Queue(CUSTOM_CARGO_DECLARATION_PROCESSING_STATUSES_QUEUE);
    }

    @Bean
    public Queue tankerloadsQueue() {
        return new Queue(TANKERLOADS_QUEUE);
    }

    @Bean
    public Queue shipmentsQueue() {
        return new Queue(SHIPMENTS_QUEUE);
    }

    @Bean
    public Queue subsoilLicencesQueue() {
        return new Queue(KSSS_SUBSOIL_LICENCES_QUEUE);
    }

    @Bean
    public Queue subsoilTractsQueue() {
        return new Queue(KSSS_SUBSOIL_TRACTS_QUEUE);
    }

    @Bean
    public Queue transshipmentActsQueue() {
        return new Queue(TRANSSHIPMENT_ACTS_QUEUE);
    }

    @Bean
    public Queue transshipmentActAdditionalInfoQueue() {
        return new Queue(TRANSSHIPMENT_ACT_ADDITIONAL_INFO_QUEUE);
    }

    @Bean
    public Queue tankersQueue() {
        return new Queue(TANKERS_QUEUE);
    }

    @Bean
    public Queue planBatchesQueue() {
        return new Queue(PLAN_BATCHES_QUEUE);
    }

    @Bean
    public Queue planBatchLinksQueue() {
        return new Queue(PLAN_BATCH_LINKS_QUEUE);
    }

    @Bean
    public Queue paymentAssignmentStatusesQueue() {
        return new Queue(PAYMENT_ASSIGNMENT_STATUSES_QUEUE);
    }

    @Bean
    public Queue paymentAssignmentStatusesProcessingStatusesQueue() {
        return new Queue(PAYMENT_ASSIGNMENT_STATUSES_PROCESSING_STATUSES_QUEUE);
    }

    @Bean
    public Queue paymentAssignmentsQueue() {
        return new Queue(PAYMENT_ASSIGNMENTS_QUEUE);
    }

    @Bean
    public Queue routeTelegramsQueue() {
        return new Queue(ROUTE_TELEGRAMS_QUEUE);
    }

    @Bean
    public Queue tariffSectionsQueue() {
        return new Queue(TARIFF_SECTIONS_QUEUE);
    }

    @Bean
    public Queue freightCostsQueue() {
        return new Queue(FREIGHT_COSTS_QUEUE);
    }

    @Bean
    public Queue inventoryActQueue() {
        return new Queue(INVENTORY_ACTS_QUEUE);
    }

    @Bean
    public Queue incomingProcessingStatusesQueue() {
        return new Queue(INCOMING_PROCESSING_STATUSES_QUEUE);
    }

    @Bean
    public Queue reconcilationQueue() {
        return new Queue(RECONCILIATION_QUEUE);
    }

    @Bean
    public Queue transportEventDatesQueue() {
        return new Queue(TRANSPORT_EVENT_DATES_QUEUE);
    }

    @Bean
    public Queue externalLinkedDocumentsRequestQueue() {
        return new Queue(EXTERNAL_LINKED_DOCUMENTS_REQUEST_QUEUE);
    }

    @Bean
    public Queue externalLinkedDocumentsQueue() {
        return new Queue(EXTERNAL_LINKED_DOCUMENTS_QUEUE);
    }

    @Bean
    public Queue postingDocumentsQueue() {
        return new Queue(POSTING_DOCUMENTS_QUEUE);
    }

    @Bean
    public Queue monitoringEventsQueue() {
        return new Queue(MONITORING_EVENTS_QUEUE);
    }

    @Bean
    public Queue shipmentDeletionNotificationEventQueue() {
        return new Queue(SHIPMENT_DELETION_NOTIFICATION_EVENT_QUEUE);
    }

    @Bean
    public Queue emptyTankerShipmentCreationNotificationEventQueue() {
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
        rabbitTemplate.setReplyTimeout(Duration.ofSeconds(30).toMillis());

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
