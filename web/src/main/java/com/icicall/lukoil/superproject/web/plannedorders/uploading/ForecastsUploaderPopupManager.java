package com.icicall.lukoil.superproject.web.plannedorders.uploading;

import com.icicall.lukoil.superproject.application.externalencodingdictionaries.ExternalEncodingDictionaryService;
import com.icicall.lukoil.superproject.application.plannedorders.PlannedOrderService;
import com.icicall.lukoil.superproject.common.externalencoding.ExternalDescriptionsMatchingHelper;
import com.icicall.lukoil.superproject.common.uploads.UploadResult;
import com.icicall.lukoil.superproject.common.uploads.UploadStatus;
import com.icicall.lukoil.superproject.common.uploads.filescontent.planning.PlannedOrderUploadDto;
import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryDocumentType;
import com.icicall.lukoil.superproject.common.web.plannedorders.PlannedOrderDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.PlannedOrderItemDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.PlannedOrdersSearchCriteria;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.salesplaces.SalesPlaceDto;
import com.icicall.lukoil.superproject.parser.UploadConfigurationDto;
import com.icicall.lukoil.superproject.upload.files.importer.ParserUploadConfigurationService;
import com.icicall.lukoil.superproject.upload.files.importer.UploadDocumentParseProcessor;
import com.icicall.lukoil.superproject.web.plannedorders.ForecastsProcessingManager;
import com.icicall.lukoil.superproject.web.uploads.FileUploadResult;
import com.icicall.lukoil.superproject.web.uploads.FileUploaderResultPopupManager;
import com.icicall.lukoil.superproject.web.utils.ToastAssistant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.omnifaces.util.Ajax;
import org.primefaces.model.file.UploadedFile;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryBelonging.TN;
import static com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryDocumentType.ROUTE_NODE;
import static com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryDocumentType.SALES_PLACE;
import static com.icicall.lukoil.superproject.web.plannedorders.PlannedOrderUtils.showMessages;
import static com.icicall.lukoil.superproject.web.utils.Constants.MAX_FILE_SIZE_IN_BYTES;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ForecastsUploaderPopupManager {

    final ResourceBundle messagesBundle;
    final ParserUploadConfigurationService parserUploadConfigurationService;
    final UploadDocumentParseProcessor uploadDocumentParseProcessor;
    final PlannedOrderUploadImporter plannedOrderUploadImporter;
    final PlannedOrderService plannedOrderService;
    final ExternalEncodingDictionaryService externalEncodingDictionaryService;
    final ForecastsProcessingManager forecastsProcessingManager;
    final Collection<UploadConfigurationDto<PlannedOrderUploadDto>> uploadConfigurations = new ArrayList<>();
    final FileUploaderResultPopupManager fileUploaderResultPopupManager;

    @Getter
    @Setter
    UploadedFile file;
    @Getter
    FileUploadResult fileUploadResult;
    PlannedOrderUploadContext context;

    public boolean prepare(PlannedOrderUploadContext context) {
        file = null;
        fileUploadResult = null;
        this.context = context;

        uploadConfigurations.clear();
        if (!context.isConfigSearchSkipped()) {
            uploadConfigurations.addAll(parserUploadConfigurationService.find(context.getDataType()));
        }

        return true;
    }

    public int getMaxFileSize() {
        return MAX_FILE_SIZE_IN_BYTES;
    }

    public void upload() {
        /*
         * Проверяем существование более новой версии заявки для указанного периода.
         *
         * Важно: проверка выполняется только для одного типа груза (из context.getCargoType()),
         * хотя при загрузке годовой заявки могут обрабатываться несколько типов груза
         * (см. метод resolveAvailableCargoTypes в PlannedOrderUploadContext).
         *
         * Это означает, что:
         * 1. Для квартальных заявок проверка работает корректно
         * 2. Для годовых заявок проверка выполняется только для одного типа груза из фильтра,
         *    а не для всех возможных типов, которые могут быть в загружаемом файле
         */
        PlannedOrdersSearchCriteria searchCriteria = PlannedOrdersSearchCriteria.builder()
                .period(context.getPlanningPeriod().getStart())
                .version(context.getVersion() + 1)
                .cargoType(context.getCargoType())
                .type(context.getPlanningPeriod().getType())
                .build();

        if (plannedOrderService.isExistsInTheSamePeriodQuery(searchCriteria)) {
            ToastAssistant.showInfo(messagesBundle.getString("recordWithNewerVersionForPeriodAlreadyExists"));
            closePopup();
            forecastsProcessingManager.setupAfterUploading();
            return;
        }

        Collection<UploadResult<?>> uploadResults = new ArrayList<>();

        try {
            UploadResult<Collection<PlannedOrderUploadDto>> parsingResult = uploadDocumentParseProcessor.process(
                    uploadConfigurations,
                    file.getFileName(),
                    file.getInputStream().readAllBytes());
            uploadResults.add(parsingResult);

            if (parsingResult.getStatus() == UploadStatus.PARSED) {
                UploadResult<Collection<PlannedOrderDto>> uploadResult =
                        plannedOrderUploadImporter.process(parsingResult.getObject(), context);

                uploadResults.add(uploadResult);

                if (uploadResult.getStatus() == UploadStatus.SUCCESS) {
                    uploadResults.add(validateExternalEncodingMatching(uploadResult.getObject()));
                }
            }
        } catch (IOException ex) {
            ToastAssistant.showError(messagesBundle.getString("unableToUploadFile") + " " + file.getFileName());
        }

        buildFileUploadResult(uploadResults);
        closePopup();
        forecastsProcessingManager.setupAfterUploading();
        fileUploaderResultPopupManager.showResults(fileUploadResult);
    }

    private UploadResult<?> validateExternalEncodingMatching(
            Collection<PlannedOrderDto> plannedOrders) {

        UploadResult.Builder<?> validationResult = UploadResult.builder();
        Set<RouteNodeDto> routeNodes =
                extractFromPlannedOrderItems(plannedOrders, PlannedOrderItemDto::getDeparturePoint);
        Set<SalesPlaceDto> salesPlaces =
                extractFromPlannedOrderItems(plannedOrders, PlannedOrderItemDto::getSalesPlace);

        Map<ExternalEncodingDictionaryDocumentType, Set<String>> codesByType =
                new EnumMap<>(ExternalEncodingDictionaryDocumentType.class);

        codesByType.put(ROUTE_NODE,
                routeNodes.stream()
                        .map(RouteNodeDto::getCode)
                        .collect(Collectors.toSet()));

        codesByType.put(SALES_PLACE,
                salesPlaces.stream()
                        .map(SalesPlaceDto::getCode)
                        .collect(Collectors.toSet()));

        val descriptions = externalEncodingDictionaryService.buildExternalDescriptions(codesByType, TN);
        val matchingHelper = new ExternalDescriptionsMatchingHelper(descriptions);

        matchingHelper.handleMappingConflicts(
                routeNodes,
                RouteNodeDto::getCode,
                RouteNodeDto::getName,
                ROUTE_NODE,
                noMatches -> showMessages(noMatches,
                        messagesBundle,
                        "routeNodesWithoutExternalEncoding",
                        validationResult::addInfo),
                multiples -> showMessages(multiples,
                        messagesBundle,
                        "routeNodesWithMultipleExternalEncoding",
                        validationResult::addInfo));

        matchingHelper.handleMappingConflicts(
                salesPlaces,
                SalesPlaceDto::getCode,
                SalesPlaceDto::getName,
                SALES_PLACE,
                noMatches -> showMessages(noMatches,
                        messagesBundle,
                        "salesPlacesWithoutExternalEncoding",
                        validationResult::addInfo),
                multiples -> showMessages(multiples,
                        messagesBundle,
                        "salesPlacesWithMultipleExternalEncoding",
                        validationResult::addInfo));

        return validationResult.build();
    }

    private <T> Set<T> extractFromPlannedOrderItems(Collection<PlannedOrderDto> plannedOrders,
                                                    Function<PlannedOrderItemDto, T> extractor) {
        return plannedOrders.stream()
                .flatMap(po -> po.getPlannedOrderItems().stream())
                .map(extractor)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
    }

    private void buildFileUploadResult(Collection<UploadResult<?>> uploadResults) {
        List<UploadResult.Message> messages = uploadResults.stream()
                .map(UploadResult::getMessages)
                .flatMap(Collection::stream)
                .toList();

        fileUploadResult = new FileUploadResult(file.getFileName(), messages);
    }

    private void closePopup() {
        Ajax.oncomplete("M.Modal.getInstance(document.getElementById('forecastsUploaderPopup')).close();");
    }
}
