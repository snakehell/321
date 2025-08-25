package com.icicall.lukoil.superproject.application.transportationorders.placements.processors;

import com.icicall.lukoil.superproject.application.externalencodingdictionaries.ExternalEncodingDictionaryService;
import com.icicall.lukoil.superproject.application.transportationorders.TransportationOrderService;
import com.icicall.lukoil.superproject.application.transportationorders.placements.TransportationOrderRefineryConfirmationHelper;
import com.icicall.lukoil.superproject.application.uploads.SaveUploadedFileEvent;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentDto;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryDocumentType;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPositionDto;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderDto;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderPrintedForm;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderPrintedForm.TransportationOrderPrintedFormHeaderInfo.TransportationOrderPrintedFormHeaderInfoBuilder;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderPrintedForm.TransportationOrderPrintedFormItem;
import com.icicall.lukoil.superproject.common.web.transportationorders.placements.TransportationOrderPlacementConfig;
import com.icicall.lukoil.superproject.common.web.transportationorders.placements.TransportationOrderPlacementContext;
import com.icicall.lukoil.superproject.common.web.transportationorders.placements.TransportationOrderPlacementContext.PrintedFormContext;
import com.icicall.lukoil.superproject.common.web.transportationorders.placements.multiple.PlanBatchOrderPlacementDto;
import com.icicall.lukoil.superproject.domain.main.transportationorders.TransportationOrder;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.util.Pair;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.text.MessageFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.utils.DateUtils.DatePattern.DATE_TIME_PATTERN_FILE_NAME;
import static com.icicall.lukoil.superproject.common.utils.DateUtils.getDateFormatter;
import static com.icicall.lukoil.superproject.common.web.transportationorders.placements.TransportationDocumentNumberBuilder.TransportationDocumentType.TRANSPORTATION_ORDER;
import static com.icicall.lukoil.superproject.common.web.transportationorders.placements.TransportationDocumentNumberBuilder.buildFullNumber;
import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractElementFieldsToCollection;
import static java.util.Comparator.comparing;
import static java.util.Comparator.naturalOrder;
import static java.util.Comparator.nullsLast;

/**
 * Реализация процессора для множественного Заказа.
 */
@Service
@FieldDefaults(level = AccessLevel.PRIVATE)
public final class TransportationOrderPlacementProcessorMultiple extends TransportationOrderPlacementProcessor {
    final TransportationOrderBuilder transportationOrderBuildProcessor;

    public TransportationOrderPlacementProcessorMultiple(
            TransportationOrderService transportationOrderService,
            ExternalEncodingDictionaryService externalEncodingDictionaryService,
            TransportationOrderRefineryConfirmationHelper refineryConfirmationHelper,
            ApplicationEventPublisher publisher) {
        super(transportationOrderService,
                externalEncodingDictionaryService,
                refineryConfirmationHelper,
                publisher);

        this.externalDescriptionsBuilder = new TransportationOrderExternalExternalDescriptionsBuilderMultiple();
        this.transportationOrderBuildProcessor = new TransportationOrderBuilderMultiple();
        this.transportationOrderPrintedFormBuilder = new TransportationOrderPrintedFormBuilderMultiple();
        this.excelDocumentBuilder = new TransportationOrderExcelDocumentBuilderMultiple();
        this.excelDocumentFileNameBuilder = new TransportationOrderExcelDocumentFileNameBuilderMultiple();
    }

    @Override
    protected void extendedValidate(TransportationOrderPlacementContext placementContext) {
        if (CollectionUtils.isEmpty(placementContext.getPlanBatches())) {
            throw new IllegalStateException("Null plan batches while placing transportation orders");
        }
    }

    @Override
    protected void buildTransportationOrder(TransportationOrderPlacementContext placementContext) {
        List<TransportationOrderDto> transportationOrders = placementContext.getPlanBatches()
                .stream()
                .sorted(comparing(PlanBatchDto::getCreatedTimestamp, nullsLast(naturalOrder())))
                .map(pb -> transportationOrderBuildProcessor.buildTransportationOrder(pb, placementContext))
                .collect(Collectors.toCollection(ArrayList::new));

        placementContext.setTransportationOrders(transportationOrders);
    }

    @Override
    protected void saveAsCreation(TransportationOrderPlacementContext placementContext) {
        TransportationOrderPlacementConfig placementConfig = placementContext.getPlacementConfig();

        TransportationOrder saved = null;
        LocalDate outgoingDate = LocalDate.now();

        Integer firstGeneratedSerialNumber = null;

        for (TransportationOrderDto transportationOrder : placementContext.getTransportationOrders()) {
            UUID transportationContractId = transportationOrder.getTransportationContract().getId();
            PlanBatchDto planBatch = transportationOrder.getPlanBatch();

            int nextSerialNumber = saved != null
                    ? saved.getSerialNumber() + 1
                    : transportationOrderService.getNextSerialNumber(transportationContractId);

            if (firstGeneratedSerialNumber == null) {
                firstGeneratedSerialNumber = nextSerialNumber;
            }

            transportationOrder.setSerialNumber(nextSerialNumber);
            transportationOrder.setNumber(generateNumber(
                    planBatch, transportationOrder, placementConfig.getTransportationOrderPlacementBundle()));

            transportationOrder.setOutgoingNumber(firstGeneratedSerialNumber);
            transportationOrder.setOutgoingNumberDate(outgoingDate);

            saved = transportationOrderService.save(transportationOrder);
        }
    }

    @Override
    protected void saveAsCorrection(TransportationOrderPlacementContext placementContext) {
        List<TransportationOrderDto> transportationOrders = placementContext.getTransportationOrders();

        var nextChangeNumberOpt =
                transportationOrderService.findNextChangeNumberWithinMultipleCorrection(transportationOrders);

        for (TransportationOrderDto transportationOrder : transportationOrders) {
            nextChangeNumberOpt.ifPresentOrElse(transportationOrder::setChangeNumber,
                    () -> {
                        throw new NoSuchElementException(String.format(
                                "No change number found with outgoing number %s and transportation contract id %s",
                                transportationOrder.getOutgoingNumber(),
                                transportationOrder.getTransportationContract().getId())
                        );
                    });

            transportationOrderService.save(transportationOrder);
        }
    }

    @Override
    protected void saveAsOverwrite(TransportationOrderPlacementContext placementContext) {
        throw new UnsupportedOperationException(
                "Unsupported operation to overwrite existing transportation order within MULTIPLE type");
    }

    @Override
    protected void saveUploadDocument(TransportationOrderPlacementContext placementContext) {
        UploadDocumentDto uploadDocument = placementContext.getTransportationOrderUploadDocument();

        publisher.publishEvent(new SaveUploadedFileEvent(uploadDocument));

        placementContext.getTransportationOrders()
                .forEach(transportationOrder -> {
                    transportationOrder.setUploadDocumentHeaderId(uploadDocument.getHeader().getId());
                    transportationOrderService.save(transportationOrder);
                });
    }

    protected final class TransportationOrderExternalExternalDescriptionsBuilderMultiple
            extends TransportationOrderExternalExternalDescriptionsBuilder {
        @Override
        protected PlanBatchDto getPlanBatch(TransportationOrderPlacementContext placementContext) {
            return placementContext.getPlanBatches().get(0);
        }

        @Override
        protected Set<String> getCodes(TransportationOrderPlacementContext placementContext,
                                       ExternalEncodingDictionaryDocumentType type) {
            Set<String> codes = new HashSet<>();

            var planBatches = placementContext.getPlanBatches();

            if (type == ExternalEncodingDictionaryDocumentType.PRODUCT) {
                codes.addAll(extractElementFieldsToCollection(planBatches, PlanBatchDto::getMaterial,
                        MaterialTechnicalResourceNodeDto::getCode, HashSet::new));
            } else if (type == ExternalEncodingDictionaryDocumentType.ROUTE_NODE) {
                codes.addAll(extractElementFieldsToCollection(planBatches, PlanBatchDto::getDestinationPoint,
                        RouteNodeDto::getCode, HashSet::new));

                codes.addAll(extractElementFieldsToCollection(planBatches, PlanBatchDto::getDeparturePoint,
                        RouteNodeDto::getCode, HashSet::new));
            } else if (type == ExternalEncodingDictionaryDocumentType.COUNTERPARTY) {
                codes.addAll(extractElementFieldsToCollection(planBatches, PlanBatchDto::getConsignee,
                        CounterpartyDto::getCode, HashSet::new));

                codes.addAll(extractElementFieldsToCollection(planBatches, PlanBatchDto::getSubConsignee,
                        CounterpartyDto::getCode, HashSet::new));
            }

            return codes;
        }
    }

    protected final class TransportationOrderBuilderMultiple extends TransportationOrderBuilder {
        /**
         * Для множественного Заказа не предусмотрена логика по обработке позиций номинаций.
         */
        @Override
        protected TankerloadDto getTankerload(List<TankerloadPositionDto> tankerloadPositions) {
            return null;
        }

        @Override
        protected void setDraftFields(TransportationOrderDto.TransportationOrderDtoBuilder builder,
                                      PlanBatchDto planBatch,
                                      TransportationOrderPlacementContext placementContext) {
            if (placementContext.getPlacementConfig().isCorrection()) {
                var lastOrder = getLastOrderFromSelectedPlanBatches(
                        placementContext.getSelectedPlanBatches(), planBatch.getId());

                // TODO: investigate the necessity of this assignment
                builder.changeNumber(lastOrder.getChangeNumber() + 1)
                        .previousTransportationOrder(lastOrder);
            }
        }

        private TransportationOrderDto getLastOrderFromSelectedPlanBatches(
                List<PlanBatchOrderPlacementDto> selectedPlanBatches,
                Integer planBatchId) {
            return selectedPlanBatches.stream()
                    .filter(selectedItem -> selectedItem.getId().equals(planBatchId))
                    .map(PlanBatchOrderPlacementDto::getLastUnloadedOrder)
                    .filter(Objects::nonNull)
                    .findAny()
                    .orElse(null);
        }

        @Override
        protected void setPreviewFields(TransportationOrderDto.TransportationOrderDtoBuilder builder,
                                        TransportationOrderPlacementContext placementContext) {
            throw new UnsupportedOperationException(
                    "Unsupported operation to build preview transportation orders in MULTIPLE type");
        }
    }

    protected final class TransportationOrderPrintedFormBuilderMultiple extends TransportationOrderPrintedFormBuilder {

        @Override
        protected void prepare(TransportationOrderPlacementContext placementContext) {
            var builder = PrintedFormContext.builder();

            setPreviousTransportationOrder(builder, placementContext);
            setPreviousMaterialQuantity(builder, placementContext);
            setTransportationOrderWithMaxChangeNumber(builder, placementContext);

            placementContext.setPrintedFormContext(builder.build());
        }

        private void setPreviousTransportationOrder(PrintedFormContext.PrintedFormContextBuilder builder,
                                                    TransportationOrderPlacementContext placementContext) {
            TransportationOrderPlacementConfig placementConfig = placementContext.getPlacementConfig();
            List<TransportationOrderDto> transportationOrders = placementContext.getTransportationOrders();

            if (!placementConfig.isDraft() && placementConfig.isCorrection()) {
                var transportationOrderWithPreviousNumber = getPreviousTransportationOrder(transportationOrders);

                builder.transportationOrderWithPreviousChangeNumber(transportationOrderWithPreviousNumber);
            }
        }

        private void setPreviousMaterialQuantity(PrintedFormContext.PrintedFormContextBuilder builder,
                                                 TransportationOrderPlacementContext placementContext) {
            if (placementContext.getPlacementConfig().isCorrection()) {
                var previousMaterialQuantity = placementContext.getTransportationOrders()
                        .stream()
                        .map(TransportationOrderDto::getPreviousTransportationOrder)
                        .collect(Collectors.toMap(
                                Function.identity(),
                                TransportationOrderDto::getQuantity)
                        );

                builder.transportationOrderWithPreviousMaterialQuantity(previousMaterialQuantity);
            }
        }

        private void setTransportationOrderWithMaxChangeNumber(PrintedFormContext.PrintedFormContextBuilder builder,
                                                               TransportationOrderPlacementContext placementContext) {
            var transportationOrderWithMaxChangeNumber = placementContext.getTransportationOrders()
                    .stream()
                    .max(Comparator.comparing(TransportationOrderDto::getChangeNumber))
                    .orElseThrow(() -> new RuntimeException("No data for the order placement"));

            builder.transportationOrderWithMaxChangeNumber(transportationOrderWithMaxChangeNumber);
        }

        private TransportationOrderDto getPreviousTransportationOrder(List<TransportationOrderDto> placedOrders) {
            var placedOrder = placedOrders.stream()
                    .findAny()
                    .orElseThrow(() -> new IllegalStateException("Transportation order is not present"));

            var outgoingNumber = placedOrder.getOutgoingNumber();
            var transportationContractId = placedOrder.getTransportationContract().getId();
            var changeNumber = placedOrder.getChangeNumber();

            return findTransportationOrderWithPreviousChangeNumber(placedOrders, changeNumber - 1)
                    .or(() -> transportationOrderService.findTransportationOrderWithPreviousChangeNumberBy(
                            outgoingNumber, transportationContractId))
                    .orElseThrow(() -> new IllegalStateException("Previous transportation order is not present"));
        }

        /**
         * Попытка найти Заказ среди размещенных, где номер изменения прошлого Заказа = новый номер изменения - 1.
         */
        private Optional<TransportationOrderDto> findTransportationOrderWithPreviousChangeNumber(
                List<TransportationOrderDto> placedOrders, int changeNumber) {
            return placedOrders.stream()
                    .map(TransportationOrderDto::getPreviousTransportationOrder)
                    .filter(previousOrder -> previousOrder.getChangeNumber() == changeNumber)
                    .findAny();
        }

        @Override
        protected TransportationOrderDto getTransportationOrder(TransportationOrderPlacementContext placementContext) {
            return placementContext.getPrintedFormContext().getTransportationOrderWithMaxChangeNumber();
        }

        @Override
        protected void setHeaderAdditionalFields(TransportationOrderPrintedFormHeaderInfoBuilder headerBuilder,
                                                 TransportationOrderDto transportationOrder,
                                                 TransportationOrderPlacementContext placementContext) {
            if (placementContext.getPlacementConfig().isCorrection()) {
                var previous =
                        placementContext.getPrintedFormContext().getTransportationOrderWithPreviousChangeNumber();

                if (previous != null) {
                    headerBuilder.previousOrderOutgoingNumberFull(buildFullNumber(
                            transportationOrder.getPlanBatch().getCargoType(), previous, TRANSPORTATION_ORDER));
                    headerBuilder.previousOrderOutgoingDate(
                            getDateFormatter().format(previous.getOutgoingNumberDate()));
                }
            }
        }

        @Override
        protected void buildContent(TransportationOrderPrintedForm.TransportationOrderPrintedFormBuilder builder,
                                    TransportationOrderPlacementContext placementContext) {
            var printedFormItems = placementContext.getTransportationOrders()
                    .stream()
                    .map(order -> super.buildItem(placementContext, order))
                    .sorted(comparing(TransportationOrderPrintedFormItem::getMaterial, naturalOrder()))
                    .collect(Collectors.toList());

            builder.items(printedFormItems);
        }

        @Override
        protected BigDecimal getMaterialQuantityBefore(TransportationOrderDto transportationOrder,
                                                       TransportationOrderPlacementContext placementContext) {
            if (!placementContext.getPlacementConfig().isCorrection()) {
                return BigDecimal.ZERO;
            }

            return placementContext.getPrintedFormContext()
                    .getTransportationOrderWithPreviousMaterialQuantity()
                    .get(transportationOrder.getPreviousTransportationOrder());
        }

        /**
         * Для множественного Заказа не требуется.
         */
        @Override
        protected String getMainHeaderInfo(TransportationOrderPlacementContext placementContext) {
            val placementBundle = placementContext.getPlacementConfig().getTransportationOrderPlacementBundle();

            return MessageFormat.format(
                    placementBundle.getString("mainHeaderInfoMultipleOrderPrintedForm"),
                    getPlannedOrderInfo(placementContext.getPlannedOrder(), placementBundle),
                    buildShippingPeriod(getTransportationOrder(placementContext).getShippingPeriod())
            );
        }
    }

    protected final class TransportationOrderExcelDocumentBuilderMultiple
            extends TransportationOrderExcelDocumentBuilder {
        private static final String MULTIPLE_CREATION_TEMPLATE_PATH =
                "/exceltemplates/transportationOrderMultipleCreationTemplate.xlsx";
        private static final String MULTIPLE_CORRECTION_TEMPLATE_PATH =
                "/exceltemplates/transportationOrderMultipleCorrectionTemplate.xlsx";

        @Override
        protected String getTemplatePath(TransportationOrderPlacementContext placementContext) {
            return placementContext.getPlacementConfig().isCreation()
                    ? MULTIPLE_CREATION_TEMPLATE_PATH
                    : MULTIPLE_CORRECTION_TEMPLATE_PATH;
        }

        @Override
        protected Pair<Integer, Integer> getPrintAreaRangeSettings(
                TransportationOrderPlacementContext placementContext) {
            TransportationOrderPlacementConfig placementConfig = placementContext.getPlacementConfig();
            TransportationOrderPrintedForm printedForm = placementContext.getPrintedForm();

            return placementConfig.isCreation()
                    ? Pair.of(
                            printedForm.getMultipleTemplateCreationRowsCount(),
                            printedForm.getMultipleTemplateCreationDefaultCols())
                    : Pair.of(
                            printedForm.getMultipleTemplateCorrectionRowsCount(),
                            printedForm.getMultipleTemplateCorrectionDefaultCols());
        }
    }

    protected final class TransportationOrderExcelDocumentFileNameBuilderMultiple
            extends TransportationOrderExcelDocumentFileNameBuilder {
        private static final String FILE_NAME_TEMPLATE_DRAFT = "transportationOrderMultipleDraft";
        private static final String FILE_NAME_TEMPLATE_CREATION = "transportationOrderMultiple";
        private static final String FILE_NAME_TEMPLATE_CORRECTION = "transportationOrderCorrectionMultiple";


        @Override
        protected String getFileNameTemplateDraft() {
            return FILE_NAME_TEMPLATE_DRAFT;
        }

        @Override
        protected String getFileNameTemplate(TransportationOrderPlacementContext placementContext) {
            return placementContext.getPlacementConfig().isCreation()
                    ? FILE_NAME_TEMPLATE_CREATION
                    : FILE_NAME_TEMPLATE_CORRECTION;
        }

        @Override
        protected List<String> getParametersDraft(TransportationOrderPlacementContext placementContext) {
            return List.of(getDateFormatter(DATE_TIME_PATTERN_FILE_NAME).format(LocalDateTime.now()));
        }

        @Override
        protected List<String> getParameters(TransportationOrderPlacementContext placementContext) {
            return List.of(getDateFormatter(DATE_TIME_PATTERN_FILE_NAME).format(LocalDateTime.now()));
        }
    }
}
