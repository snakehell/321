package com.icicall.lukoil.superproject.web.config;

import com.icicall.ideal.portal.spring.core.mail.TemplatingEngine;
import com.icicall.ideal.portal.spring.core.mailingnotifications.processors.DefaultMailingNotificationProcessor;
import com.icicall.ideal.portal.spring.core.mailingnotifications.processors.MailingNotificationProcessor;
import com.icicall.ideal.portal.spring.core.mailingnotifications.publishers.MailingNotificationPublisher;
import com.icicall.ideal.portal.spring.core.mailings.MailingConfigProperty;
import com.icicall.ideal.portal.spring.core.mailings.MailingConfigPropertyHolder;
import com.icicall.ideal.portal.spring.core.mailings.MailingNotificationProperties;
import com.icicall.ideal.portal.spring.core.mailings.MailingService;
import com.icicall.ideal.portal.spring.core.user.UserRepresentationService;
import com.icicall.lukoil.superproject.application.administration.userrestrictions.UserRestrictionService;
import com.icicall.lukoil.superproject.web.converters.filterconverters.CounterpartiesFilterConverter;
import com.icicall.lukoil.superproject.web.mailings.CustomSubjectMailingNotificationProcessor;
import com.icicall.lukoil.superproject.web.mailings.ProducerMailingNotificationProcessor;
import com.icicall.lukoil.superproject.web.mailings.UserRestrictionMailingNotificationProcessor;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import static com.icicall.lukoil.superproject.common.NotifyTypeConstants.EMPTY_TANKER_SHIPMENT_CREATION;
import static com.icicall.lukoil.superproject.common.NotifyTypeConstants.EMPTY_TANKER_SHIPMENT_CREATION_SUBJECT;
import static com.icicall.lukoil.superproject.common.NotifyTypeConstants.PAYMENT_ASSIGNMENT_RECEIVED;
import static com.icicall.lukoil.superproject.common.NotifyTypeConstants.PAYMENT_ASSIGNMENT_RECEIVED_SUBJECT;
import static com.icicall.lukoil.superproject.common.NotifyTypeConstants.PAYMENT_ASSIGNMENT_TARIFF_CHANGED;
import static com.icicall.lukoil.superproject.common.NotifyTypeConstants.PAYMENT_ASSIGNMENT_TARIFF_CHANGED_SUBJECT;
import static com.icicall.lukoil.superproject.common.NotifyTypeConstants.ROUTE_TELEGRAM_CORRECTION_RECEIVED;
import static com.icicall.lukoil.superproject.common.NotifyTypeConstants.ROUTE_TELEGRAM_CORRECTION_RECEIVED_SUBJECT;
import static com.icicall.lukoil.superproject.common.NotifyTypeConstants.ROUTE_TELEGRAM_RECEIPTS_FILE_UPLOAD_FAILED;
import static com.icicall.lukoil.superproject.common.NotifyTypeConstants.ROUTE_TELEGRAM_RECEIPTS_FILE_UPLOAD_FAILED_SUBJECT;
import static com.icicall.lukoil.superproject.common.NotifyTypeConstants.ROUTE_TELEGRAM_RECEIVED;
import static com.icicall.lukoil.superproject.common.NotifyTypeConstants.ROUTE_TELEGRAM_RECEIVED_SUBJECT;
import static com.icicall.lukoil.superproject.common.NotifyTypeConstants.ROUTE_TELEGRAM_RECONCILIATION_FILE_UPLOAD_FAILED;
import static com.icicall.lukoil.superproject.common.NotifyTypeConstants.ROUTE_TELEGRAM_RECONCILIATION_FILE_UPLOAD_FAILED_SUBJECT;
import static com.icicall.lukoil.superproject.common.NotifyTypeConstants.SHIPMENT_DELETED;
import static com.icicall.lukoil.superproject.common.NotifyTypeConstants.SHIPMENT_DELETED_SUBJECT;
import static com.icicall.lukoil.superproject.common.NotifyTypeConstants.SHIPPING_DOCUMENT_DATA_REMOVAL;
import static com.icicall.lukoil.superproject.common.NotifyTypeConstants.SHIPPING_DOCUMENT_DATA_REMOVAL_SUBJECT;
import static com.icicall.lukoil.superproject.common.NotifyTypeConstants.SHIPPING_DOCUMENT_FILE_UPLOAD_FAILED;
import static com.icicall.lukoil.superproject.common.NotifyTypeConstants.SHIPPING_DOCUMENT_FILE_UPLOAD_FAILED_SUBJECT;
import static com.icicall.lukoil.superproject.common.NotifyTypeConstants.TANKER_UPDATED;
import static com.icicall.lukoil.superproject.common.NotifyTypeConstants.TANKER_UPDATED_SUBJECT;
import static com.icicall.lukoil.superproject.common.NotifyTypeConstants.TRANSSHIPMENT_ACTS_FILE_UPLOAD;
import static com.icicall.lukoil.superproject.common.NotifyTypeConstants.TRANSSHIPMENT_ACTS_FILE_UPLOAD_SUBJECT;
import static com.icicall.lukoil.superproject.common.NotifyTypeConstants.TRANSSHIPMENT_ACT_DEVIATION;
import static com.icicall.lukoil.superproject.common.NotifyTypeConstants.TRANSSHIPMENT_ACT_DEVIATION_SUBJECT;

/**
 * Конфигурация рассылки.
 */
@Configuration
@RequiredArgsConstructor
public class MailingConfig {
    @Bean
    MailingConfigProperty tankerUpdatedEvent() {
        return MailingConfigProperty.builder()
                .notifyType(TANKER_UPDATED)
                .subject(TANKER_UPDATED_SUBJECT)
                .ftlTemplatePath("/META-INF/resources/templates/ftl/tankerUpdated.ftl")
                .build();
    }

    @Bean
    MailingConfigProperty transshipmentActDeviationEvent() {
        return MailingConfigProperty.builder()
                .notifyType(TRANSSHIPMENT_ACT_DEVIATION)
                .subject(TRANSSHIPMENT_ACT_DEVIATION_SUBJECT)
                .ftlTemplatePath("/META-INF/resources/templates/ftl/transshipmentActDeviation.ftl")
                .build();
    }

    @Bean
    MailingConfigProperty transshipmentActsFileUploadEvent() {
        return MailingConfigProperty.builder()
                .notifyType(TRANSSHIPMENT_ACTS_FILE_UPLOAD)
                .subject(TRANSSHIPMENT_ACTS_FILE_UPLOAD_SUBJECT)
                .ftlTemplatePath("/META-INF/resources/templates/ftl/transshipmentActsFileUpload.ftl")
                .build();
    }

    @Bean
    MailingConfigProperty paymentAssignmentReceivedEvent() {
        return MailingConfigProperty.builder()
                .notifyType(PAYMENT_ASSIGNMENT_RECEIVED)
                .subject(PAYMENT_ASSIGNMENT_RECEIVED_SUBJECT)
                .ftlTemplatePath("/META-INF/resources/templates/ftl/paymentAssignmentReceived.ftl")
                .build();
    }

    @Bean
    MailingConfigProperty routeTelegramReceivedEvent() {
        return MailingConfigProperty.builder()
                .notifyType(ROUTE_TELEGRAM_RECEIVED)
                .subject(ROUTE_TELEGRAM_RECEIVED_SUBJECT)
                .ftlTemplatePath("/META-INF/resources/templates/ftl/routeTelegramReceived.ftl")
                .build();
    }

    @Bean
    MailingConfigProperty paymentAssignmentTariffChangedEvent() {
        return MailingConfigProperty.builder()
                .notifyType(PAYMENT_ASSIGNMENT_TARIFF_CHANGED)
                .subject(PAYMENT_ASSIGNMENT_TARIFF_CHANGED_SUBJECT)
                .ftlTemplatePath("/META-INF/resources/templates/ftl/paymentAssignmentTariffChanged.ftl")
                .build();
    }

    @Bean
    MailingConfigProperty routeTelegramCorrectionReceivedEvent() {
        return MailingConfigProperty.builder()
                .notifyType(ROUTE_TELEGRAM_CORRECTION_RECEIVED)
                .subject(ROUTE_TELEGRAM_CORRECTION_RECEIVED_SUBJECT)
                .ftlTemplatePath("/META-INF/resources/templates/ftl/routeTelegramCorrectionReceived.ftl")
                .build();
    }

    @Bean
    MailingConfigProperty shippingDocumentDataRemovalEvent() {
        return MailingConfigProperty.builder()
                .notifyType(SHIPPING_DOCUMENT_DATA_REMOVAL)
                .subject(SHIPPING_DOCUMENT_DATA_REMOVAL_SUBJECT)
                .ftlTemplatePath("/META-INF/resources/templates/ftl/shippingDocumentDataRemoval.ftl")
                .build();
    }

    @Bean
    MailingConfigProperty shippingDocumentFileUploadFailedEvent() {
        return MailingConfigProperty.builder()
                .notifyType(SHIPPING_DOCUMENT_FILE_UPLOAD_FAILED)
                .subject(SHIPPING_DOCUMENT_FILE_UPLOAD_FAILED_SUBJECT)
                .ftlTemplatePath("/META-INF/resources/templates/ftl/shippingDocumentFileUploadFailed.ftl")
                .build();
    }

    @Bean
    MailingConfigProperty shipmentDeletedEvent() {
        return MailingConfigProperty.builder()
                .notifyType(SHIPMENT_DELETED)
                .subject(SHIPMENT_DELETED_SUBJECT)
                .ftlTemplatePath("/META-INF/resources/templates/ftl/shipmentDeleted.ftl")
                .build();
    }

    @Bean
    MailingConfigProperty emptyTankerShipmentCreationEvent() {
        return MailingConfigProperty.builder()
                .notifyType(EMPTY_TANKER_SHIPMENT_CREATION)
                .subject(EMPTY_TANKER_SHIPMENT_CREATION_SUBJECT)
                .ftlTemplatePath("/META-INF/resources/templates/ftl/emptyTankerShipmentCreated.ftl")
                .subscriberEditorPath("/administration/mailings/subscriberEditorCardWithProducer.xhtml")
                .build();
    }

    @Bean
    MailingConfigProperty routeTelegramReconciliationFileUploadFailedEvent() {
        return MailingConfigProperty.builder()
                .notifyType(ROUTE_TELEGRAM_RECONCILIATION_FILE_UPLOAD_FAILED)
                .subject(ROUTE_TELEGRAM_RECONCILIATION_FILE_UPLOAD_FAILED_SUBJECT)
                .ftlTemplatePath("/META-INF/resources/templates/ftl/routeTelegramSummaryFileUploadFailed.ftl")
                .build();
    }

    @Bean
    MailingConfigProperty routeTelegramReceiptsFileUploadFailedEvent() {
        return MailingConfigProperty.builder()
                .notifyType(ROUTE_TELEGRAM_RECEIPTS_FILE_UPLOAD_FAILED)
                .subject(ROUTE_TELEGRAM_RECEIPTS_FILE_UPLOAD_FAILED_SUBJECT)
                .ftlTemplatePath("/META-INF/resources/templates/ftl/routeTelegramSummaryFileUploadFailed.ftl")
                .build();
    }

    @Bean
    public MailingNotificationProcessor defaultMailingNotificationProcessor(
            MailingService mailingService,
            TemplatingEngine templatingEngine,
            MailingNotificationProperties mailingNotificationProperties,
            MailingConfigPropertyHolder mailingConfigPropertyHolder,
            MailingNotificationPublisher mailingNotificationPublisher) {
        return new DefaultMailingNotificationProcessor(
                mailingService,
                templatingEngine,
                mailingNotificationProperties,
                mailingConfigPropertyHolder,
                mailingNotificationPublisher);
    }

    @Bean
    public MailingNotificationProcessor producerMailingNotificationProcessor(
            MailingService mailingService,
            TemplatingEngine templatingEngine,
            MailingNotificationProperties mailingNotificationProperties,
            MailingConfigPropertyHolder mailingConfigPropertyHolder,
            MailingNotificationPublisher mailingNotificationPublisher,
            UserRepresentationService userRepresentationService,
            UserRestrictionService userRestrictionService) {
        return new ProducerMailingNotificationProcessor(
                mailingService,
                templatingEngine,
                mailingNotificationProperties,
                mailingConfigPropertyHolder,
                mailingNotificationPublisher,
                userRepresentationService,
                userRestrictionService);
    }

    @Bean
    public MailingNotificationProcessor customSubjectMailingNotificationProcessor(
            MailingService mailingService,
            TemplatingEngine templatingEngine,
            MailingNotificationProperties mailingNotificationProperties,
            MailingConfigPropertyHolder mailingConfigPropertyHolder,
            MailingNotificationPublisher mailingNotificationPublisher) {
        return new CustomSubjectMailingNotificationProcessor(
                mailingService,
                templatingEngine,
                mailingNotificationProperties,
                mailingConfigPropertyHolder,
                mailingNotificationPublisher);
    }

    @Bean
    public MailingNotificationProcessor userRestrictionMailingNotificationProcessor(
            MailingService mailingService,
            TemplatingEngine templatingEngine,
            MailingNotificationProperties mailingNotificationProperties,
            MailingConfigPropertyHolder mailingConfigPropertyHolder,
            MailingNotificationPublisher mailingNotificationPublisher,
            UserRestrictionService userRestrictionService,
            CounterpartiesFilterConverter counterpartiesConverter) {
        return new UserRestrictionMailingNotificationProcessor(
                mailingService,
                templatingEngine,
                mailingNotificationProperties,
                mailingConfigPropertyHolder,
                mailingNotificationPublisher,
                userRestrictionService,
                counterpartiesConverter);
    }
}
