package com.icicall.lukoil.superproject.upload.files.importer.transshipmentacts;

import com.icicall.lukoil.superproject.application.routenodes.RouteNodeService;
import com.icicall.lukoil.superproject.application.shipmentconditions.ShipmentConditionService;
import com.icicall.lukoil.superproject.application.shippingdocuments.ShippingDocumentService;
import com.icicall.lukoil.superproject.application.transporthubs.TransportHubService;
import com.icicall.lukoil.superproject.application.transshipmentacts.RouteTelegramReceiptDraftsFindQuery;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActService;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActs;
import com.icicall.lukoil.superproject.application.uoms.UomService;
import com.icicall.lukoil.superproject.common.mailings.routetelegramsummary.MessageType;
import com.icicall.lukoil.superproject.common.uploads.UploadResult;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.RouteTelegramReceiptDto;
import com.icicall.lukoil.superproject.common.utils.RequestStatus;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentAct;
import com.icicall.lukoil.superproject.upload.files.importer.events.RouteTelegramSummaryImportCompleteEvent.RouteTelegramSummaryImportCompleteEventBuilder;
import com.icicall.lukoil.superproject.upload.files.importer.impl.Config;
import com.icicall.lukoil.superproject.upload.files.importer.impl.DtoMergeStrategy;
import com.icicall.lukoil.superproject.upload.files.importer.impl.UploadDocumentStagedImporter;
import com.icicall.lukoil.superproject.upload.files.importer.utils.ConversionUtils;
import com.icicall.lukoil.superproject.upload.files.importer.utils.ProcessingStatusUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.ResourceBundle;
import java.util.UUID;

@Slf4j
@Component
@Transactional
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RouteTelegramReceiptImporter {
    ResourceBundle filesImporterMessagesBundle;
    TransportHubService transportHubService;
    TransshipmentActs transshipmentActs;
    ShipmentConditionService shipmentConditionService;
    RouteNodeService routeNodeService;
    ShippingDocumentService shippingDocumentService;
    TransshipmentActService transshipmentActService;
    UomService uomService;
    RouteTelegramReceiptDraftsFindQuery routeTelegramReceiptDraftsFindQuery;
    UploadDocumentStagedImporter importer;
    DtoMergeStrategy<RouteTelegramReceiptDto, TransshipmentAct> transshipmentActMergeStrategy;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public Collection<UploadResult<TransshipmentAct>> doImport(
            Collection<RouteTelegramReceiptDto> dtos,
            RouteTelegramSummaryImportCompleteEventBuilder<?, ?> importCompleteEventBuilder) {
        Collection<UploadResult<TransshipmentAct>> uploadResults = new ArrayList<>();
        final Map<MessageType, List<String>> messages = new EnumMap<>(MessageType.class);

        if (!CollectionUtils.isEmpty(dtos)) {
            final Collection<UUID> processedActs = new ArrayList<>();
            Config<RouteTelegramReceiptDto, TransshipmentAct> config = buildConfig(messages);

            dtos.forEach(d -> {
                UploadResult<TransshipmentAct> status = importer.importData(d, config);
                uploadResults.add(status);

                ProcessingStatusUtils.fillProcessingStatus(d, status);

                if (status.getObject() != null) {
                    processedActs.add(status.getObject().getId());
                }
            });

            dtos.stream()
                    .map(RouteTelegramReceiptDto::getReportDate)
                    .filter(Objects::nonNull)
                    .findFirst()
                    .map(ConversionUtils::convertUploadedToDate)
                    .map(YearMonth::from)
                    .ifPresent(month -> {
                        List<UUID> unnecessaryActs = routeTelegramReceiptDraftsFindQuery.perform(
                                CargoType.OIL_PRODUCT, month, processedActs);
                        RequestStatus requestStatus = transshipmentActService.markDeleted(unnecessaryActs);
                        log.info("Delete unnecessary act drafts: {}, message: {}",
                                unnecessaryActs.size(),
                                requestStatus.getMessage());
                    });
        }

        importCompleteEventBuilder.results(messages);

        return uploadResults;
    }

    private Config<RouteTelegramReceiptDto, TransshipmentAct> buildConfig(Map<MessageType, List<String>> messages) {
        return new Config<>(new TransshipmentActValidationStrategy(filesImporterMessagesBundle, messages),
                new TransshipmentActSearchStrategy(filesImporterMessagesBundle,
                        transportHubService,
                        transshipmentActs,
                        shipmentConditionService,
                        routeNodeService,
                        shippingDocumentService,
                        uomService,
                        messages),
                TransshipmentAct::new,
                transshipmentActMergeStrategy,
                (entity, status) -> transshipmentActService.save(entity));
    }
}
