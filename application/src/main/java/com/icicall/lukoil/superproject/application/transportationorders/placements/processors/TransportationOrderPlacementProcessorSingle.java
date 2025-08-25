package com.icicall.lukoil.superproject.application.transportationorders.placements.processors;

import com.icicall.lukoil.superproject.application.externalencodingdictionaries.ExternalEncodingDictionaryService;
import com.icicall.lukoil.superproject.application.transportationorders.TransportationOrderService;
import com.icicall.lukoil.superproject.application.transportationorders.placements.TransportationOrderRefineryConfirmationHelper;
import com.icicall.lukoil.superproject.application.uploads.SaveUploadedFileEvent;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentDto;
import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.enums.Market;
import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryDocumentType;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPositionDto;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderDto;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderPrintedForm;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderPrintedForm.TransportationOrderPrintedFormHeaderInfo.TransportationOrderPrintedFormHeaderInfoBuilder;
import com.icicall.lukoil.superproject.common.web.transportationorders.placements.TransportationOrderPlacementConfig;
import com.icicall.lukoil.superproject.common.web.transportationorders.placements.TransportationOrderPlacementContext;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.util.Pair;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.text.MessageFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.temporal.IsoFields;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.icicall.lukoil.superproject.common.utils.DateUtils.DatePattern.DATE_TIME_PATTERN_FILE_NAME;
import static com.icicall.lukoil.superproject.common.utils.DateUtils.DatePattern.DAY_MONTH_WORD_YEAR;
import static com.icicall.lukoil.superproject.common.utils.DateUtils.getDateFormatter;
import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;

/**
 * Реализация процессора для единичного Заказа.
 */
@Service
@FieldDefaults(level = AccessLevel.PRIVATE)
public final class TransportationOrderPlacementProcessorSingle extends TransportationOrderPlacementProcessor {
    final TransportationOrderBuilder transportationOrderBuildProcessor;

    public TransportationOrderPlacementProcessorSingle(
            TransportationOrderService transportationOrderService,
            ExternalEncodingDictionaryService externalEncodingDictionaryService,
            TransportationOrderRefineryConfirmationHelper refineryConfirmationHelper,
            ApplicationEventPublisher publisher) {
        super(transportationOrderService,
                externalEncodingDictionaryService,
                refineryConfirmationHelper,
                publisher);

        this.externalDescriptionsBuilder = new TransportationOrderExternalExternalDescriptionsBuilderSingle();
        this.transportationOrderBuildProcessor = new TransportationOrderBuilderSingle();
        this.transportationOrderPrintedFormBuilder = new TransportationOrderPrintedFormBuilderSingle();
        this.excelDocumentBuilder = new TransportationOrderExcelDocumentBuilderSingle();
        this.excelDocumentFileNameBuilder = new TransportationOrderExcelDocumentFileNameBuilderSingle();
    }

    @Override
    protected void extendedValidate(TransportationOrderPlacementContext placementContext) {
        if (placementContext.getPlanBatch() == null) {
            throw new IllegalStateException("Null plan batch while placing transportation order");
        }
    }

    @Override
    protected void buildTransportationOrder(TransportationOrderPlacementContext placementContext) {
        var transportationOrder = transportationOrderBuildProcessor.buildTransportationOrder(
                placementContext.getPlanBatch(), placementContext);

        placementContext.setTransportationOrder(transportationOrder);
    }

    @Override
    protected void saveAsCreation(TransportationOrderPlacementContext placementContext) {
        TransportationOrderPlacementConfig placementConfig = placementContext.getPlacementConfig();
        TransportationOrderDto transportationOrder = placementContext.getTransportationOrder();
        UUID transportationContractId = transportationOrder.getTransportationContract().getId();
        PlanBatchDto planBatch = transportationOrder.getPlanBatch();
        ResourceBundle transportationOrderBundle = placementConfig.getTransportationOrderPlacementBundle();

        int nextSerialNumber = transportationOrderService.getNextSerialNumber(transportationContractId);
        transportationOrder.setSerialNumber(nextSerialNumber);
        transportationOrder.setNumber(generateNumber(planBatch, transportationOrder, transportationOrderBundle));

        transportationOrder.setOutgoingNumber(nextSerialNumber);
        transportationOrder.setOutgoingNumberDate(LocalDate.now());

        transportationOrderService.save(
                transportationOrder, placementContext.getTankerloadPositions());
    }

    @Override
    protected void saveAsCorrection(TransportationOrderPlacementContext placementContext) {
        transportationOrderService.save(
                placementContext.getTransportationOrder(), placementContext.getTankerloadPositions());
    }

    @Override
    protected void saveAsOverwrite(TransportationOrderPlacementContext placementContext) {
        transportationOrderService.save(
                placementContext.getTransportationOrder(), placementContext.getTankerloadPositions());
    }

    @Override
    protected void saveUploadDocument(TransportationOrderPlacementContext placementContext) {
        UploadDocumentDto uploadDocument = placementContext.getTransportationOrderUploadDocument();

        publisher.publishEvent(new SaveUploadedFileEvent(uploadDocument));

        TransportationOrderDto transportationOrder = placementContext.getTransportationOrder();
        transportationOrder.setUploadDocumentHeaderId(uploadDocument.getHeader().getId());

        transportationOrderService.save(transportationOrder);
    }

    protected final class TransportationOrderBuilderSingle extends TransportationOrderBuilder {
        @Override
        protected TankerloadDto getTankerload(List<TankerloadPositionDto> tankerloadPositions) {
            if (tankerloadPositions == null) {
                return null;
            }

            return tankerloadPositions.stream()
                    .filter(TankerloadPositionDto::isInitial)
                    .map(TankerloadPositionDto::getTankerload)
                    .filter(Objects::nonNull)
                    .findAny()
                    .orElse(null);
        }

        @Override
        protected void setDraftFields(TransportationOrderDto.TransportationOrderDtoBuilder builder,
                                      PlanBatchDto planBatch,
                                      TransportationOrderPlacementContext placementContext) {
        }

        /**
         * Метод присваивает номер и следующий номер версии превью Заказа для отображения в редакторе ПП.
         */
        @Override
        protected void setPreviewFields(TransportationOrderDto.TransportationOrderDtoBuilder builder,
                                        TransportationOrderPlacementContext placementContext) {
            builder.id(null);

            TransportationOrderDto lastVersion = placementContext.getTransportationOrderLastVersion();

            if (lastVersion == null) {
                return;
            }

            builder.number(lastVersion.getNumber())
                    .changeNumber(lastVersion.getChangeNumber() + 1);
        }
    }

    protected final class TransportationOrderPrintedFormBuilderSingle extends TransportationOrderPrintedFormBuilder {

        /**
         * Для Единичного Заказа отсутствует логика подготовки.
         */
        @Override
        protected void prepare(TransportationOrderPlacementContext placementContext) {

        }

        @Override
        protected TransportationOrderDto getTransportationOrder(TransportationOrderPlacementContext placementContext) {
            return placementContext.getTransportationOrder();
        }

        /**
         * Для Единичного Заказа отсутствует логика по доп. обработке полей хедера.
         */
        @Override
        protected void setHeaderAdditionalFields(TransportationOrderPrintedFormHeaderInfoBuilder headerBuilder,
                                                 TransportationOrderDto transportationOrder,
                                                 TransportationOrderPlacementContext placementContext) {
        }

        @Override
        protected void buildContent(TransportationOrderPrintedForm.TransportationOrderPrintedFormBuilder builder,
                                    TransportationOrderPlacementContext placementContext) {
            builder.item(super.buildItem(placementContext, placementContext.getTransportationOrder()));
        }

        /**
         * Для Единичного Заказа отсутствует необходимость отображать массу предыдущего Заказа.
         */
        @Override
        protected BigDecimal getMaterialQuantityBefore(TransportationOrderDto transportationOrder,
                                                       TransportationOrderPlacementContext placementContext) {
            return BigDecimal.ZERO;
        }

        /**
         * Метод позволяет получить текст для заголовка печатной форме для Нефти Экспорт.
         */
        @Override
        protected String getMainHeaderInfo(TransportationOrderPlacementContext placementContext) {
            TransportationOrderPlacementConfig placementConfig = placementContext.getPlacementConfig();
            TransportationOrderDto transportationOrder = placementContext.getTransportationOrder();
            PlanBatchDto planBatch = placementContext.getPlanBatch();

            ResourceBundle placementBundle = placementConfig.getTransportationOrderPlacementBundle();

            String cargoType = placementConfig.getEnumDescriptionFromBundle()
                    .apply(placementConfig.getTransportationOrderPlacementBundle(), planBatch.getCargoType())
                    .toLowerCase();

            String headerInfoTemplate = planBatch.getCargoType() == CargoType.OIL
                    ? "mainHeaderInfoOilPrintedForm"
                    : "mainHeaderInfoOilProductPrintedForm";

            String mainHeaderInfo = MessageFormat.format(
                    placementBundle.getString(headerInfoTemplate),
                    transportationOrder.getConsignorName(),
                    cargoType,
                    getPlannedOrderInfo(placementContext.getPlannedOrder(), placementBundle),
                    buildShippingPeriod(transportationOrder.getShippingPeriod())
            );

            return Stream.of(mainHeaderInfo, getApprovedScheduleInfo(planBatch, placementBundle))
                    .filter(Objects::nonNull)
                    .collect(Collectors.joining(" ", "", "."));
        }

        /**
         * Метод предоставляет возможность получить информацию по утвержденному экспортному графику.
         */
        private String getApprovedScheduleInfo(PlanBatchDto planBatch, ResourceBundle placementBundle) {

            if (!planBatch.getBusinessOperation().isTransportable()
                    || planBatch.getCargoType() != CargoType.OIL
                    || planBatch.getMarket() != Market.EXPORT) {
                return null;
            }

            YearMonth shippingPeriod = planBatch.getShippingPeriod();

            String approvedScheduleHeader =
                    MessageFormat.format(placementBundle.getString("approvedScheduleHeaderInfoPrintedForm"),
                            getQuarter(shippingPeriod),
                            String.valueOf(shippingPeriod.getYear())
                    );

            String changedScheduleInfo = getChangedScheduleInfo(
                    planBatch.getExportScheduleChangeDate(),
                    planBatch.getExportScheduleChangeNumber(),
                    placementBundle
            );

            if (!StringUtils.hasText(changedScheduleInfo)) {
                return approvedScheduleHeader;
            }

            return String.format("%s %s", approvedScheduleHeader, changedScheduleInfo);
        }

        private String getQuarter(YearMonth shippingPeriod) {
            ResourceBundle romanNumeralsBundle =
                    ResourceBundle.getBundle("com.icicall.lukoil.superproject.common.RomanNumerals");

            return romanNumeralsBundle.getString(String.valueOf(shippingPeriod.get(IsoFields.QUARTER_OF_YEAR)));
        }

        /**
         * Метод предоставляет возможность получить информацию по измененному экспортному графику.
         */
        private String getChangedScheduleInfo(LocalDate exportScheduleChangeDate,
                                              String exportScheduleChangeNumber,
                                              ResourceBundle placementBundle) {
            if (exportScheduleChangeDate == null || !StringUtils.hasText(exportScheduleChangeNumber)) {
                return null;
            }

            return MessageFormat.format(placementBundle.getString("changedScheduleHeaderInfoPrintedForm"),
                    DateUtils.getDateFormatter(DAY_MONTH_WORD_YEAR).format(exportScheduleChangeDate),
                    exportScheduleChangeNumber);
        }
    }

    protected final class TransportationOrderExcelDocumentBuilderSingle
            extends TransportationOrderExcelDocumentBuilder {

        private static final String SINGLE_OIL_PRODUCT_INTERNAL_TEMPLATE_PATH =
                "/exceltemplates/transportationOrderOilProductInternalTemplate.xlsx";
        private static final String SINGLE_OIL_PRODUCT_EXPORT_TEMPLATE_PATH =
                "/exceltemplates/transportationOrderOilProductExportTemplate.xlsx";
        private static final String SINGLE_OIL_INTERNAL_TEMPLATE_PATH =
                "/exceltemplates/transportationOrderOilInternalTemplate.xlsx";
        private static final String SINGLE_OIL_EXPORT_TEMPLATE_PATH =
                "/exceltemplates/transportationOrderOilExportTemplate.xlsx";

        @Override
        protected String getTemplatePath(TransportationOrderPlacementContext placementContext) {
            PlanBatchDto planBatch = placementContext.getPlanBatch();
            CargoType cargoType = planBatch.getCargoType();

            switch (cargoType) {
                case OIL: return planBatch.getMarket() == Market.INTERNAL
                        ? SINGLE_OIL_INTERNAL_TEMPLATE_PATH
                        : SINGLE_OIL_EXPORT_TEMPLATE_PATH;
                case OIL_PRODUCT: return planBatch.getMarket() == Market.INTERNAL
                        ? SINGLE_OIL_PRODUCT_INTERNAL_TEMPLATE_PATH
                        : SINGLE_OIL_PRODUCT_EXPORT_TEMPLATE_PATH;
                default: throw new IllegalStateException("There is no printed form for cargo type " + cargoType);
            }
        }

        @Override
        protected Pair<Integer, Integer> getPrintAreaRangeSettings(
                TransportationOrderPlacementContext placementContext) {
            TransportationOrderPrintedForm printedForm = placementContext.getPrintedForm();
            PlanBatchDto planBatch = placementContext.getPlanBatch();

            int additionalRows = hiddenRowProcessor.getAdditionalRows(planBatch, printedForm.getItem());

            boolean isInternalMarket = planBatch.getMarket() == Market.INTERNAL;
            CargoType cargoType = planBatch.getCargoType();

            if (cargoType == CargoType.OIL) {
                int defaultRows = isInternalMarket
                        ? printedForm.getSingleTemplateOilInternalRows()
                        : printedForm.getSingleTemplateOilExportRows();

                return Pair.of(defaultRows + additionalRows, printedForm.getSingleTemplateDefaultCols());
            } else if (cargoType == CargoType.OIL_PRODUCT) {
                int defaultRows = isInternalMarket
                        ? printedForm.getSingleTemplateOilProductInternalRows()
                        : printedForm.getSingleTemplateOilProductExportRows();

                return Pair.of(defaultRows + additionalRows, printedForm.getSingleTemplateDefaultCols());
            }

            throw new IllegalStateException("Not applicable for the cargo type " + cargoType);
        }
    }

    protected final class TransportationOrderExternalExternalDescriptionsBuilderSingle
            extends TransportationOrderExternalExternalDescriptionsBuilder {
        @Override
        protected PlanBatchDto getPlanBatch(TransportationOrderPlacementContext placementContext) {
            return placementContext.getPlanBatch();
        }

        @Override
        protected Set<String> getCodes(TransportationOrderPlacementContext placementContext,
                                       ExternalEncodingDictionaryDocumentType type) {
            Set<String> codes = new HashSet<>();

            var planBatch = placementContext.getPlanBatch();

            if (type == ExternalEncodingDictionaryDocumentType.PRODUCT) {
                codes.add(planBatch.getMaterial().getCode());
            } else if (type == ExternalEncodingDictionaryDocumentType.ROUTE_NODE) {
                var destinationPointCode = extractField(planBatch.getDestinationPoint(), RouteNodeDto::getCode);

                if (destinationPointCode != null) {
                    codes.add(destinationPointCode);
                }

                var departurePointCode = extractField(planBatch.getDeparturePoint(), RouteNodeDto::getCode);

                if (departurePointCode != null) {
                    codes.add(departurePointCode);
                }
            } else if (type == ExternalEncodingDictionaryDocumentType.COUNTERPARTY) {
                var consigneeCode = extractField(planBatch.getConsignee(), CounterpartyDto::getCode);

                if (consigneeCode != null) {
                    codes.add(consigneeCode);
                }

                var subConsigneeCode = extractField(planBatch.getSubConsignee(), CounterpartyDto::getCode);

                if (subConsigneeCode != null) {
                    codes.add(subConsigneeCode);
                }
            }

            return codes;
        }
    }

    protected final class TransportationOrderExcelDocumentFileNameBuilderSingle
            extends TransportationOrderExcelDocumentFileNameBuilder {
        private static final String FILE_NAME_TEMPLATE_DRAFT = "transportationOrderDraft";
        private static final String FILE_NAME_TEMPLATE_CREATION = "transportationOrder";
        private static final String FILE_NAME_TEMPLATE_CORRECTION = "transportationOrderCorrection";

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
            var formattedDate = getDateFormatter(DATE_TIME_PATTERN_FILE_NAME).format(LocalDateTime.now());

            return List.of(placementContext.getPrintedForm().getHeaderInfo().getPlanBatchNumber(), formattedDate);
        }

        @Override
        protected List<String> getParameters(TransportationOrderPlacementContext placementContext) {
            var formattedDate = getDateFormatter(DATE_TIME_PATTERN_FILE_NAME).format(LocalDateTime.now());

            return List.of(placementContext.getPrintedForm().getItem().getSalesOrder(), formattedDate);
        }
    }
}
