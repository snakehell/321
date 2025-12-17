package com.icicall.lukoil.superproject.application.transportationorders.placements.processors;

import com.icicall.lukoil.superproject.application.downloadreports.excelutils.AutoRowHeightMergeCell;
import com.icicall.lukoil.superproject.application.externalencodingdictionaries.ExternalEncodingDictionaryService;
import com.icicall.lukoil.superproject.application.transportationorders.TransportationOrderService;
import com.icicall.lukoil.superproject.application.transportationorders.placements.TransportationOrderRefineryConfirmationHelper;
import com.icicall.lukoil.superproject.common.contracts.ContractDto;
import com.icicall.lukoil.superproject.common.customcargodeclarations.CustomCargoDeclarationDto;
import com.icicall.lukoil.superproject.common.externalencoding.ExternalDescriptionsMatchingHelper;
import com.icicall.lukoil.superproject.common.plannedorders.PlannedOrderContent;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentDto;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentHeaderDto;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentState;
import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.amounts.AmountDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.counterparties.ConsigneeNaming;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.countries.CountryDto;
import com.icicall.lukoil.superproject.common.web.enums.CompoundType;
import com.icicall.lukoil.superproject.common.web.enums.Market;
import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryBelonging;
import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryDocumentType;
import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryDto;
import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionarySearchCriteria;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.common.web.responsiblepersons.ResponsiblePersonDto;
import com.icicall.lukoil.superproject.common.web.responsiblepersons.authorities.AuthorityDocumentDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.salesplaces.SalesPlaceDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPositionDto;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderDto;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderPrintedForm;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderPrintedForm.PrintedFormAuthorityDocument;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderPrintedForm.TransportationOrderPrintedFormHeaderInfo;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderPrintedForm.TransportationOrderPrintedFormHeaderInfo.TransportationOrderPrintedFormHeaderInfoBuilder;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderPrintedForm.TransportationOrderPrintedFormItem;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderType;
import com.icicall.lukoil.superproject.common.web.transportationorders.placements.TransportationDocumentNumberBuilder;
import com.icicall.lukoil.superproject.common.web.transportationorders.placements.TransportationOrderPlacementConfig;
import com.icicall.lukoil.superproject.common.web.transportationorders.placements.TransportationOrderPlacementContext;
import com.icicall.lukoil.superproject.common.web.transportationorders.placements.TransportationOrderPlacementResult;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jxls.builder.xls.XlsCommentAreaBuilder;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.util.Pair;
import org.springframework.util.StringUtils;
import processor.ExcelProcessor;

import java.io.IOException;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.MessageFormat;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;

import static com.icicall.lukoil.superproject.common.utils.DateUtils.DatePattern.YY;
import static com.icicall.lukoil.superproject.common.utils.DateUtils.getDateFormatter;
import static com.icicall.lukoil.superproject.common.web.transportationorders.placements.TransportationDocumentNumberBuilder.TransportationDocumentType.TRANSPORTATION_ORDER;
import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;

/**
 * Абстракция процессора для выполнения операций с Заказами.
 * {@link com.icicall.lukoil.superproject.domain.main.transportationorders.TransportationOrder Заказов}.
 */
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PROTECTED)
public abstract class TransportationOrderPlacementProcessor {
    final TransportationOrderService transportationOrderService;
    final ExternalEncodingDictionaryService externalEncodingDictionaryService;
    final TransportationOrderRefineryConfirmationHelper refineryConfirmationHelper;
    final ApplicationEventPublisher publisher;

    TransportationOrderExternalExternalDescriptionsBuilder externalDescriptionsBuilder;
    TransportationOrderPrintedFormBuilder transportationOrderPrintedFormBuilder;
    TransportationOrderExcelDocumentBuilder excelDocumentBuilder;
    TransportationOrderExcelDocumentFileNameBuilder excelDocumentFileNameBuilder;

    /**
     * Метод позволяет выполнить операцию размещения Заказа.
     */
    public final TransportationOrderPlacementResult place(
            @NonNull TransportationOrderPlacementContext placementContext) throws IOException {
        validate(placementContext);
        buildExternalDescriptions(placementContext);
        buildTransportationOrder(placementContext);
        saveTransportationOrder(placementContext);
        buildPrintedForm(placementContext);
        buildExcelDocument(placementContext);
        buildExcelDocumentFilename(placementContext);
        buildUploadDocument(placementContext);
        saveUploadDocument(placementContext);

        return buildPlacementResult(placementContext);
    }

    /**
     * Метод позволяет выполнить операцию формирования Заказа черновика.
     */
    public final TransportationOrderPlacementResult buildDraft(
            @NonNull TransportationOrderPlacementContext placementContext) throws IOException {
        validate(placementContext);
        buildExternalDescriptions(placementContext);
        buildTransportationOrder(placementContext);
        buildPrintedForm(placementContext);
        buildExcelDocument(placementContext);
        buildExcelDocumentFilename(placementContext);
        buildUploadDocument(placementContext);

        return buildPlacementResult(placementContext);
    }

    /**
     * Метод позволяет получить представление Заказа для превью.
     */
    public final TransportationOrderPlacementResult buildPreview(
            @NonNull TransportationOrderPlacementContext placementContext) {
        validate(placementContext);
        buildExternalDescriptions(placementContext);
        buildTransportationOrder(placementContext);

        return buildPlacementResult(placementContext);
    }

    //TODO: change protected final to private in class
    protected final void validate(TransportationOrderPlacementContext placementContext) {
        TransportationOrderPlacementConfig placementConfig = placementContext.getPlacementConfig();

        if (placementConfig.getTransportationOrderPlacementBundle() == null) {
            throw new IllegalStateException("Null transportation order bundle while placing transportation order");
        }

        extendedValidate(placementContext);
    }

    protected abstract void extendedValidate(TransportationOrderPlacementContext placementContext);

    protected final void buildExternalDescriptions(TransportationOrderPlacementContext placementContext) {
        var matches = externalDescriptionsBuilder.buildExternalDescriptions(placementContext);

        placementContext.setMatches(matches);
        placementContext.setExternalDescriptionsMatchingHelper(new ExternalDescriptionsMatchingHelper(matches));
    }

    protected abstract void buildTransportationOrder(TransportationOrderPlacementContext placementContext);

    protected final void saveTransportationOrder(TransportationOrderPlacementContext placementContext) {
        TransportationOrderPlacementConfig placementConfig = placementContext.getPlacementConfig();

        if (placementConfig.isCreation()) {
            saveAsCreation(placementContext);
            return;
        }

        if (placementConfig.isCorrection()) {
            saveAsCorrection(placementContext);
            return;
        }

        if (placementConfig.isOverwrite()) {
            saveAsOverwrite(placementContext);
            return;
        }

        throw new IllegalStateException("Unsupported operation while saving " + placementConfig.getOperationType());
    }

    protected abstract void saveAsCreation(TransportationOrderPlacementContext placementContext);

    protected abstract void saveAsCorrection(TransportationOrderPlacementContext placementContext);

    protected abstract void saveAsOverwrite(TransportationOrderPlacementContext placementContext);

    protected final void buildPrintedForm(TransportationOrderPlacementContext placementContext) {
        placementContext.setPrintedForm(transportationOrderPrintedFormBuilder.buildPrintedForm(placementContext));
    }

    protected final void buildExcelDocument(TransportationOrderPlacementContext placementContext) throws IOException {
        placementContext.setExcelContent(excelDocumentBuilder.buildExcelDocument(placementContext));
    }

    protected final void buildExcelDocumentFilename(TransportationOrderPlacementContext placementContext) {
        var fileName = excelDocumentFileNameBuilder.getExcelDocumentFilename(placementContext);

        placementContext.setFileName(fileName);
    }

    protected abstract void saveUploadDocument(TransportationOrderPlacementContext placementContext);

    protected final void buildUploadDocument(TransportationOrderPlacementContext placementContext) {
        UploadDocumentHeaderDto uploadDocumentHeaderDto = UploadDocumentHeaderDto.builder()
                .id(UUID.randomUUID())
                .fileName(placementContext.getFileName())
                .contentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
                .state(UploadDocumentState.CREATED)
                .username(placementContext.getPlacementConfig().getUserPresentation().getLogin())
                .build();

        var uploadDocument = UploadDocumentDto.builder()
                .header(uploadDocumentHeaderDto)
                .content(placementContext.getExcelContent())
                .build();

        placementContext.setTransportationOrderUploadDocument(uploadDocument);
    }

    protected final TransportationOrderPlacementResult buildPlacementResult(
            TransportationOrderPlacementContext placementContext) {
        return new TransportationOrderPlacementResult(
                placementContext.getTransportationOrder(),
                placementContext.getTransportationOrderUploadDocument(),
                placementContext.getMatches()
        );
    }

    /**
     * Метод позволяет сгенерировать номер заказа в процессе операции сохранения Заказа.
     * @param planBatch ПП на основе которой сохраняем Заказ
     * @param transportationOrder Сохраняемый Заказ
     * @param transportationOrderPlacementBundle Бандл для Заказов.
     * @return Сгенерированный номер Заказа
     */
    protected final String generateNumber(PlanBatchDto planBatch,
                                          TransportationOrderDto transportationOrder,
                                          ResourceBundle transportationOrderPlacementBundle) {
        String cargoType = planBatch.getCargoType() == CargoType.OIL
                ? transportationOrderPlacementBundle.getString("oilShort")
                : transportationOrderPlacementBundle.getString("oilProductShort");

        String lastTwoDigitsOfYear = getDateFormatter(YY).format(planBatch.getShippingPeriod());
        String contractBasedNumber = buildContractBasedNumber(planBatch.getTransportationContract());

        return String.format(
                "%s%s%s-%05d",
                cargoType,
                lastTwoDigitsOfYear,
                contractBasedNumber,
                transportationOrder.getSerialNumber()
        );
    }

    private String buildContractBasedNumber(@NonNull ContractDto transportationContract) {
        String clearedContractNumber = transportationContract.getFullNumber()
                .replaceFirst("(\\D*)", "");

        if (clearedContractNumber.length() < 5) {
            return clearedContractNumber;
        }
        return clearedContractNumber.substring(4);
    }

    protected abstract class TransportationOrderExternalExternalDescriptionsBuilder {
        protected final Map<ExternalEncodingDictionaryDocumentType, Map<String, List<ExternalEncodingDictionaryDto>>>
                buildExternalDescriptions(TransportationOrderPlacementContext placementContext) {
            Map<ExternalEncodingDictionaryDocumentType,
                    Map<String, List<ExternalEncodingDictionaryDto>>> result =
                    new EnumMap<>(ExternalEncodingDictionaryDocumentType.class);

            var planBatch = getPlanBatch(placementContext);

            if (planBatch.getCargoType() == CargoType.OIL_PRODUCT) {
                val materials = getDescriptions(placementContext, ExternalEncodingDictionaryDocumentType.PRODUCT);
                result.put(ExternalEncodingDictionaryDocumentType.PRODUCT, materials);
            }

            val consignee = getDescriptions(placementContext, ExternalEncodingDictionaryDocumentType.COUNTERPARTY);
            result.put(ExternalEncodingDictionaryDocumentType.COUNTERPARTY, consignee);

            val routeNodes = getDescriptions(placementContext, ExternalEncodingDictionaryDocumentType.ROUTE_NODE);
            result.put(ExternalEncodingDictionaryDocumentType.ROUTE_NODE, routeNodes);

            return result;
        }

        protected abstract PlanBatchDto getPlanBatch(TransportationOrderPlacementContext placementContext);

        private Map<String, List<ExternalEncodingDictionaryDto>> getDescriptions(
                TransportationOrderPlacementContext placementContext,
                ExternalEncodingDictionaryDocumentType type) {
            ExternalEncodingDictionarySearchCriteria searchCriteria = getSearchCriteria(placementContext, type);

            if (searchCriteria == null) {
                return Collections.emptyMap();
            }

            return externalEncodingDictionaryService.getGroupedByDictionaryCodes(searchCriteria);
        }

        protected final ExternalEncodingDictionarySearchCriteria getSearchCriteria(
                TransportationOrderPlacementContext placementContext,
                ExternalEncodingDictionaryDocumentType type) {
            Set<String> codes = getCodes(placementContext, type);

            if (codes.isEmpty()) {
                return null;
            }

            return ExternalEncodingDictionarySearchCriteria.builder()
                    .dictionaryCodes(codes)
                    .belonging(ExternalEncodingDictionaryBelonging.TN)
                    .documentType(type)
                    .build();
        }

        protected abstract Set<String> getCodes(TransportationOrderPlacementContext placementContext,
                                                ExternalEncodingDictionaryDocumentType type);
    }

    protected abstract class TransportationOrderBuilder {
        protected final TransportationOrderDto buildTransportationOrder(
                PlanBatchDto planBatch,
                TransportationOrderPlacementContext placementContext) {
            var placementConfig = placementContext.getPlacementConfig();

            TankerloadDto tankerload = getTankerload(placementContext.getTankerloadPositions());

            ResponsiblePersonDto userPresentation = placementConfig.getUserPresentation();

            String transportationOrderSignatoryName = getSignatoryName(
                    planBatch,
                    PlanBatchDto::getTransportationOrderAuthorityDocument,
                    ResponsiblePersonDto::getName
            );
            String transportationOrderSignatoryMiddleName = getSignatoryName(
                    planBatch,
                    PlanBatchDto::getTransportationOrderAuthorityDocument,
                    ResponsiblePersonDto::getMiddleName
            );
            String transportationOrderSignatoryLastName = getSignatoryName(
                    planBatch,
                    PlanBatchDto::getTransportationOrderAuthorityDocument,
                    ResponsiblePersonDto::getLastName
            );

            String refineryConfirmationSignatoryName = getSignatoryName(
                    planBatch,
                    PlanBatchDto::getRefineryConfirmationAuthorityDocument,
                    ResponsiblePersonDto::getName
            );
            String refineryConfirmationSignatoryMiddleName = getSignatoryName(
                    planBatch,
                    PlanBatchDto::getRefineryConfirmationAuthorityDocument,
                    ResponsiblePersonDto::getMiddleName
            );
            String refineryConfirmationSignatoryLastName = getSignatoryName(
                    planBatch,
                    PlanBatchDto::getRefineryConfirmationAuthorityDocument,
                    ResponsiblePersonDto::getLastName
            );

            val creationDate = LocalDate.now();
            val matchingHelper = placementContext.getExternalDescriptionsMatchingHelper();

            val consigneeName = matchingHelper.getDescription(planBatch.getConsignee(),
                            CounterpartyDto::getCode,
                            ExternalEncodingDictionaryDocumentType.COUNTERPARTY)
                    .orElseGet(() -> extractField(planBatch.getConsignee(),
                            c -> c.getDisplayName(false, creationDate)));

            val subConsigneeName = matchingHelper.getDescription(planBatch.getSubConsignee(),
                            CounterpartyDto::getCode,
                            ExternalEncodingDictionaryDocumentType.COUNTERPARTY)
                    .orElseGet(() -> extractField(planBatch.getSubConsignee(),
                            c -> c.getDisplayName(false, creationDate)));

            TransportationOrderDto.TransportationOrderDtoBuilder builder = TransportationOrderDto.builder()
                    .id(UUID.randomUUID())
                    .creationDate(creationDate)
                    .consignor(planBatch.getConsignor())
                    .consignorName(extractField(planBatch.getConsignor(), c -> c.getDisplayName(false, creationDate)))
                    .transportationContract(planBatch.getTransportationContract())
                    .material(planBatch.getMaterial())
                    .quantity(extractField(planBatch.getAmount(), AmountDto::getValue))
                    .headLossCalculated(planBatch.isHeadLossCalculated())
                    .producer(planBatch.getProducer())
                    .producerName(extractField(planBatch.getProducer(), c -> c.getDisplayName(false, creationDate)))
                    .departurePoint(planBatch.getDeparturePoint())
                    .destinationPoint(planBatch.getDestinationPoint())
                    .salesPlace(planBatch.getSalesPlace())
                    .destinationCountry(planBatch.getDestinationCountry())
                    .consignee(planBatch.getConsignee())
                    .consigneeName(consigneeName)
                    .subConsignee(planBatch.getSubConsignee())
                    .subConsigneeName(subConsigneeName)
                    .tariffPayer(planBatch.getTransportationTariffPayer())
                    .tariffPayerName(extractField(planBatch.getTransportationTariffPayer(),
                            c -> c.getDisplayName(false, creationDate)))
                    .market(planBatch.getMarket())
                    .exporter(planBatch.getExporter())
                    .exporterName(extractField(planBatch.getExporter(), c -> c.getDisplayName(false, creationDate)))
                    .executive(extractField(userPresentation, ResponsiblePersonDto::getFullName))
                    .executivePhoneNumber(extractField(userPresentation, ResponsiblePersonDto::getPhone))
                    .ccd(extractField(planBatch.getTemporaryCustomCargoDeclaration(),
                            CustomCargoDeclarationDto::getExternalNumber,
                            planBatch.getMissCustomCargoDeclarationNote()))
                    .ccdRecipient(extractField(planBatch.getTemporaryCustomCargoDeclaration(),
                            ccd -> ccd.getRecipient().getName()))
                    .portPositionNumber(extractField(tankerload, TankerloadDto::getLoadingOrderPosition))
                    .shippingDateSince(extractField(tankerload, TankerloadDto::getShippingDateSince))
                    .shippingDateTill(extractField(tankerload, TankerloadDto::getShippingDateTill))
                    .shippingPeriod(planBatch.getShippingPeriod())
                    .transportationOrderType(placementConfig.getOrderType())
                    .notes(planBatch.getNote())
                    .compoundType(planBatch.getCompoundType())
                    .scheduleOwner(planBatch.getScheduleOwner())
                    .scheduleOwnerName(extractField(planBatch.getScheduleOwner(),
                            c -> c.getDisplayName(false, creationDate)))
                    .transportationOrderSignatoryName(transportationOrderSignatoryName)
                    .transportationOrderSignatoryMiddleName(transportationOrderSignatoryMiddleName)
                    .transportationOrderSignatoryLastName(transportationOrderSignatoryLastName)
                    .transportationOrderAuthorityDocumentNumber(extractField(
                            planBatch.getTransportationOrderAuthorityDocument(), AuthorityDocumentDto::getNumber))
                    .transportationOrderAuthorityDocumentDate(extractField(
                            planBatch.getTransportationOrderAuthorityDocument(), AuthorityDocumentDto::getSinceDate))
                    .refineryConfirmationSignatoryName(refineryConfirmationSignatoryName)
                    .refineryConfirmationSignatoryMiddleName(refineryConfirmationSignatoryMiddleName)
                    .refineryConfirmationSignatoryLastName(refineryConfirmationSignatoryLastName)
                    .refineryConfirmationAuthorityDocumentNumber(extractField(
                            planBatch.getRefineryConfirmationAuthorityDocument(), AuthorityDocumentDto::getNumber))
                    .refineryConfirmationAuthorityDocumentDate(extractField(
                            planBatch.getRefineryConfirmationAuthorityDocument(), AuthorityDocumentDto::getSinceDate))
                    .exportScheduleChangeDate(planBatch.getExportScheduleChangeDate())
                    .exportScheduleChangeNumber(planBatch.getExportScheduleChangeNumber())
                    .plannedOrderDate(extractField(
                            placementContext.getPlannedOrder(), PlannedOrderContent::getPlannedOrderDate))
                    .plannedOrderNumber(extractField(
                            placementContext.getPlannedOrder(), PlannedOrderContent::getPlannedOrderNumber))
                    .plannedOrderChangeNumber(extractField(
                            placementContext.getPlannedOrder(), PlannedOrderContent::getPlannedOrderChangeNumber))
                    .planBatch(planBatch);

            if (placementConfig.isDraft()) {
                String draftNumberName = placementConfig.getTransportationOrderPlacementBundle().getString("draft");

                setDraftFields(builder, planBatch, placementContext);

                return builder.number(draftNumberName)
                        .build();
            }

            if (placementConfig.isPreview()) {
                setPreviewFields(builder, placementContext);

                return builder.build();
            }

            TransportationOrderDto linkedTransportationOrder =
                    transportationOrderService.findLastLinkedTransportationOrder(planBatch.getId())
                            .orElse(null);

            if (linkedTransportationOrder != null) {
                builder.changeNumber(linkedTransportationOrder.getChangeNumber() + 1)
                        .serialNumber(linkedTransportationOrder.getSerialNumber())
                        .number(linkedTransportationOrder.getNumber())
                        .outgoingNumber(linkedTransportationOrder.getOutgoingNumber())
                        .outgoingNumberDate(LocalDate.now())
                        .previousTransportationOrder(linkedTransportationOrder)
                        .confirmationChangeNumber(linkedTransportationOrder.getConfirmationChangeNumber());
            }

            var newTransportationOrder = builder.build();

            if (refineryConfirmationHelper.canBeFormed(planBatch, newTransportationOrder)) {
                var confirmationChangeNumber =
                        extractField(linkedTransportationOrder, TransportationOrderDto::getConfirmationChangeNumber);

                if (confirmationChangeNumber != null) {
                    newTransportationOrder.setConfirmationChangeNumber(
                            buildConfirmationChangeNumber(planBatch, linkedTransportationOrder));
                } else {
                    newTransportationOrder.setConfirmationChangeNumber(0);
                }
            }

            if (placementConfig.isOverwrite()) {
                var lastVersion = placementContext.getTransportationOrderLastVersion();

                newTransportationOrder.setId(lastVersion.getId());
                newTransportationOrder.setChangeNumber(lastVersion.getChangeNumber());
                newTransportationOrder.setConfirmationChangeNumber(lastVersion.getConfirmationChangeNumber());
            }

            planBatch.setTransportationOrder(newTransportationOrder);

            return newTransportationOrder;
        }

        protected abstract TankerloadDto getTankerload(List<TankerloadPositionDto> tankerloadPositions);

        protected abstract void setDraftFields(TransportationOrderDto.TransportationOrderDtoBuilder builder,
                                               PlanBatchDto planBatch,
                                               TransportationOrderPlacementContext placementContext);

        protected abstract void setPreviewFields(TransportationOrderDto.TransportationOrderDtoBuilder builder,
                                                 TransportationOrderPlacementContext placementContext);

        private String getSignatoryName(PlanBatchDto planBatch,
                                        Function<PlanBatchDto, AuthorityDocumentDto> getAuthorityDocumentFunction,
                                        Function<ResponsiblePersonDto, String> getNameFunction) {
            val authority = extractField(
                    getAuthorityDocumentFunction.apply(planBatch), AuthorityDocumentDto::getAuthority);

            return authority != null
                    ? extractField(authority.getResponsiblePerson(), getNameFunction, "")
                    : "";
        }

        private int buildConfirmationChangeNumber(PlanBatchDto planBatch,
                                                  TransportationOrderDto previousTransportationOrder) {
            return refineryConfirmationHelper.isFieldsChanged(planBatch, previousTransportationOrder)
                    ? previousTransportationOrder.getConfirmationChangeNumber() + 1
                    : previousTransportationOrder.getConfirmationChangeNumber();
        }
    }

    protected abstract class TransportationOrderPrintedFormBuilder {
        protected final TransportationOrderPrintedForm buildPrintedForm(
                TransportationOrderPlacementContext placementContext) {
            prepare(placementContext);

            var builder = TransportationOrderPrintedForm.builder();

            buildHeader(builder, placementContext);
            buildContent(builder, placementContext);

            TransportationOrderPlacementConfig placementConfig = placementContext.getPlacementConfig();
            builder.creation(placementConfig.isCreation());
            builder.single(placementConfig.getOrderType() == TransportationOrderType.SINGLE);

            var transportationOrder = getTransportationOrder(placementContext);
            builder.cargoType(transportationOrder.getPlanBatch().getCargoType());

            builder.authorityDocument(buildAuthorityDocument(transportationOrder));

            ResponsiblePersonDto userPresentation = placementConfig.getUserPresentation();
            builder.executive(extractField(userPresentation, ResponsiblePersonDto::getFullName));
            builder.executivePhoneNumber(extractField(userPresentation, ResponsiblePersonDto::getPhone));

            return builder.build();
        }

        protected abstract void prepare(TransportationOrderPlacementContext placementContext);

        protected final void buildHeader(TransportationOrderPrintedForm.TransportationOrderPrintedFormBuilder builder,
                                         TransportationOrderPlacementContext placementContext) {
            TransportationOrderPlacementConfig placementConfig = placementContext.getPlacementConfig();

            TransportationOrderDto transportationOrder = getTransportationOrder(placementContext);

            CargoType cargoType = transportationOrder.getPlanBatch().getCargoType();

            var cargoTypeFromBundle = placementConfig.getEnumDescriptionFromBundle()
                    .apply(placementConfig.getTransportationOrderPlacementBundle(), cargoType)
                    .toLowerCase();

            var headerBuilder = TransportationOrderPrintedFormHeaderInfo.builder()
                    .mainHeaderInfo(getMainHeaderInfo(placementContext))
                    .planBatchNumber(transportationOrder.getPlanBatch().getId().toString())
                    .shippingPeriod(buildShippingPeriod(transportationOrder.getShippingPeriod()))
                    .consignor(transportationOrder.getConsignorName())
                    .cargoType(cargoTypeFromBundle)
                    .tariffPayer(transportationOrder.getTariffPayerName())
                    .headLossCalculated(transportationOrder.isHeadLossCalculated())
                    .currentDate(getDateFormatter().format(LocalDate.now()))
                    .outgoingNumberFull(TransportationDocumentNumberBuilder
                            .buildFullNumber(cargoType, transportationOrder, TRANSPORTATION_ORDER));

            setHeaderAdditionalFields(headerBuilder, transportationOrder, placementContext);

            builder.headerInfo(headerBuilder.build());
        }

        protected abstract String getMainHeaderInfo(TransportationOrderPlacementContext placementContext);

        /**
         * Метод предоставляет возможность получить информацию о месячной заявке.
         */
        protected String getPlannedOrderInfo(PlannedOrderContent plannedOrder,
                                             ResourceBundle placementBundle) {
            return plannedOrder.isFirstVersion()
                    ? MessageFormat.format(
                        placementBundle.getString("plannedOrderData"),
                        plannedOrder.getPlannedOrderNumber(),
                        getDateFormatter().format(plannedOrder.getPlannedOrderDate()))
                    : MessageFormat.format(
                        placementBundle.getString("plannedOrderCorrectionData"),
                        String.valueOf(plannedOrder.getPlannedOrderChangeNumber()),
                        plannedOrder.getPlannedOrderNumber(),
                        getDateFormatter().format(plannedOrder.getPlannedOrderDate()));
        }

        protected abstract TransportationOrderDto getTransportationOrder(
                TransportationOrderPlacementContext placementContext);

        private PrintedFormAuthorityDocument buildAuthorityDocument(TransportationOrderDto transportationOrder) {
            return PrintedFormAuthorityDocument.builder()
                    .authorityDocumentNumber(transportationOrder.getTransportationOrderAuthorityDocumentNumber())
                    .authorityDocumentDate(extractField(
                            transportationOrder.getTransportationOrderAuthorityDocumentDate(),
                            date -> getDateFormatter().format(date), "")
                    )
                    .signatoryName(transportationOrder.getTransportationOrderSignatoryName())
                    .signatoryMiddleName(transportationOrder.getTransportationOrderSignatoryMiddleName())
                    .signatoryLastName(transportationOrder.getTransportationOrderSignatoryLastName())
                    .build();
        }

        protected final String buildShippingPeriod(YearMonth shippingPeriod) {
            if (shippingPeriod == null) {
                return "";
            }

            return StringUtils.capitalize(
                    shippingPeriod.format(DateTimeFormatter.ofPattern("LLLL yyyy", new Locale("ru"))));
        }

        protected abstract void setHeaderAdditionalFields(TransportationOrderPrintedFormHeaderInfoBuilder headerBuilder,
                                                          TransportationOrderDto transportationOrder,
                                                          TransportationOrderPlacementContext placementContext);

        protected abstract void buildContent(
                TransportationOrderPrintedForm.TransportationOrderPrintedFormBuilder builder,
                TransportationOrderPlacementContext placementContext);

        protected final TransportationOrderPrintedFormItem buildItem(
                TransportationOrderPlacementContext placementContext,
                TransportationOrderDto transportationOrder) {
            TransportationOrderPlacementConfig placementConfig = placementContext.getPlacementConfig();
            ResourceBundle transportationOrderPlacementBundle = placementConfig.getTransportationOrderPlacementBundle();

            BigDecimal materialQuantityBefore = getMaterialQuantityBefore(transportationOrder, placementContext);

            var market = placementConfig.getEnumDescriptionFromBundle()
                    .apply(transportationOrderPlacementBundle, transportationOrder.getMarket());

            CompoundType compoundType = transportationOrder.getCompoundType();
            String conditions = null;
            if (compoundType != null) {
                conditions = placementConfig.getEnumDescriptionFromBundle()
                        .apply(transportationOrderPlacementBundle, compoundType);
            }

            var matchingHelper = placementContext.getExternalDescriptionsMatchingHelper();
            var consigneeNamingHelper = placementConfig.getConsigneeNamingHelper();

            return TransportationOrderPrintedFormItem.builder()
                    .consignor(transportationOrder.getConsignorName())
                    .salesOrder(transportationOrder.getNumber())
                    .changeNumber(transportationOrder.getChangeNumber())
                    .contractNumber(transportationOrder.getTransportationContract().getFullNumber())
                    .material(setMaterial(transportationOrder, matchingHelper))
                    .materialQuantity(transportationOrder.getQuantity())
                    .materialQuantityFormatted(formatDecimalValue(transportationOrder.getQuantity()))
                    .materialQuantityBefore(materialQuantityBefore)
                    .producer(transportationOrder.getProducerName())
                    .departurePoint(setDeparturePoint(transportationOrder, matchingHelper))
                    .destinationPoint(setDestinationPoint(transportationOrder, matchingHelper))
                    .destinationCountry(
                            extractField(transportationOrder.getDestinationCountry(), CountryDto::getName, ""))
                    .consignee(setConsignee(transportationOrder, consigneeNamingHelper))
                    .tariffPayer(transportationOrder.getTariffPayerName())
                    .headLossCalculated(transportationOrder.isHeadLossCalculated())
                    .market(market)
                    .ccd(transportationOrder.getCcd())
                    .exporter(transportationOrder.getExporterName())
                    .portPositionNumber(transportationOrder.getPortPositionNumber())
                    .shippingDateSince(extractField(transportationOrder.getShippingDateSince(),
                            date -> getDateFormatter().format(date)))
                    .shippingDateTill(extractField(transportationOrder.getShippingDateTill(),
                            date -> getDateFormatter().format(date)))
                    .export(transportationOrder.getMarket() == Market.EXPORT)
                    .sea(transportationOrder.getPlanBatch().getShipmentCondition().isSea())
                    .notes(transportationOrder.getNotes())
                    .conditions(conditions)
                    .scheduleOwnerName(transportationOrder.getScheduleOwnerName())
                    .build();
        }

        private String formatDecimalValue(BigDecimal value) {
            if (value == null) {
                return "";
            }

            DecimalFormatSymbols dfs = new DecimalFormatSymbols();
            dfs.setGroupingSeparator(' ');
            dfs.setDecimalSeparator(',');

            DecimalFormat decimalFormat = new DecimalFormat("#,###.###", dfs);

            return decimalFormat.format(value);
        }

        protected abstract BigDecimal getMaterialQuantityBefore(TransportationOrderDto transportationOrder,
                                                                TransportationOrderPlacementContext placementContext);

        private String setMaterial(TransportationOrderDto transportationOrder,
                                   ExternalDescriptionsMatchingHelper matchingHelper) {
            return matchingHelper.getDescription(
                    transportationOrder,
                    t -> extractField(transportationOrder.getMaterial(), MaterialTechnicalResourceNodeDto::getCode),
                    ExternalEncodingDictionaryDocumentType.PRODUCT)
                    .orElseGet(() -> extractField(
                            transportationOrder.getMaterial(),
                            MaterialTechnicalResourceNodeDto::getName)
                    );
        }

        private String setDeparturePoint(TransportationOrderDto transportationOrder,
                                         ExternalDescriptionsMatchingHelper matchingHelper) {
            return matchingHelper.getDescription(
                    transportationOrder,
                    t -> extractField(transportationOrder.getDeparturePoint(), RouteNodeDto::getCode),
                    ExternalEncodingDictionaryDocumentType.ROUTE_NODE)
                    .orElseGet(() -> extractField(transportationOrder.getDeparturePoint(), RouteNodeDto::getName));
        }

        private String setDestinationPoint(TransportationOrderDto transportationOrder,
                                           ExternalDescriptionsMatchingHelper matchingHelper) {
            CargoType cargoType = transportationOrder.getPlanBatch().getCargoType();

            return matchingHelper.getDescription(
                    transportationOrder,
                    t -> extractField(transportationOrder.getDestinationPoint(), RouteNodeDto::getCode),
                    ExternalEncodingDictionaryDocumentType.ROUTE_NODE)
                    .orElseGet(() -> cargoType == CargoType.OIL
                            ? extractField(transportationOrder.getSalesPlace(), SalesPlaceDto::getName, "")
                            : extractField(transportationOrder.getDestinationPoint(), RouteNodeDto::getName, ""));
        }

        private String setConsignee(TransportationOrderDto transportationOrder, ConsigneeNaming consigneeNamingHelper) {
            return consigneeNamingHelper.getConsigneeFullName(
                    transportationOrder.getSubConsigneeName(),
                    Objects.requireNonNullElse(transportationOrder.getConsigneeName(), ""));
        }
    }

    protected abstract class TransportationOrderExcelDocumentBuilder {
        protected PrintAreaHiddenRowProcessor hiddenRowProcessor = new PrintAreaHiddenRowProcessor();

        protected final byte[] buildExcelDocument(TransportationOrderPlacementContext placementContext)
                throws IOException {
            Map<String, Object> data = new HashMap<>();
            data.put("report", placementContext.getPrintedForm());
            data.put("dateFormatter", DateUtils.getDateFormatter());

            XlsCommentAreaBuilder.addCommandMapping(
                    "autoRowHeightWithMergeCell", AutoRowHeightMergeCell.class);

            ExcelProcessor excelProcessor = new ExcelProcessor(getTemplatePath(placementContext));
            Pair<Integer, Integer> printAreaSetting = getPrintAreaRangeSettings(placementContext);

            final int rowsCount = printAreaSetting.getFirst();
            final int columnsCount = printAreaSetting.getSecond();

            excelProcessor.addPrintArea(0, rowsCount, columnsCount);

            return excelProcessor.process(data);
        }

        protected abstract String getTemplatePath(TransportationOrderPlacementContext placementContext);

        protected abstract Pair<Integer, Integer> getPrintAreaRangeSettings(
                TransportationOrderPlacementContext placementContext);

        protected final class PrintAreaHiddenRowProcessor {
            int getAdditionalRows(PlanBatchDto planBatch,
                                  TransportationOrderPrintedForm.TransportationOrderPrintedFormItem item) {
                int result = 0;

                if (isVisibleExporter(planBatch, item)) {
                    result++;
                }

                if (isVisibleTankerloadInfo(planBatch, item)) {
                    result++;
                }

                if (isVisibleConditions(planBatch, item)) {
                    result++;
                }

                if (isVisibleNotes(item)) {
                    result++;
                }

                return result;
            }

            private boolean isVisibleExporter(PlanBatchDto planBatch,
                                              TransportationOrderPrintedForm.TransportationOrderPrintedFormItem item) {
                return planBatch.getMarket() == Market.EXPORT
                        && planBatch.getCargoType() == CargoType.OIL
                        && StringUtils.hasText(item.getExporter());
            }

            private boolean isVisibleTankerloadInfo(
                    PlanBatchDto planBatch,
                    TransportationOrderPrintedForm.TransportationOrderPrintedFormItem item) {
                return planBatch.getMarket() == Market.EXPORT
                        && StringUtils.hasText(item.getShippingDateSince())
                        && StringUtils.hasText(item.getShippingDateTill());
            }

            private boolean isVisibleConditions(
                    PlanBatchDto planBatch,
                    TransportationOrderPrintedForm.TransportationOrderPrintedFormItem item) {
                if (planBatch.getCargoType() != CargoType.OIL) {
                    return false;
                }

                return StringUtils.hasText(item.getConditions());
            }

            private boolean isVisibleNotes(TransportationOrderPrintedForm.TransportationOrderPrintedFormItem item) {
                return StringUtils.hasText(item.getNotes());
            }
        }
    }

    protected abstract class TransportationOrderExcelDocumentFileNameBuilder {
        protected final String getExcelDocumentFilename(TransportationOrderPlacementContext placementContext) {
            var placementConfig = placementContext.getPlacementConfig();

            if (placementConfig.isDraft()) {
                return placementConfig.getGenerateFileNameFunction()
                        .apply(getFileNameTemplateDraft(), getParametersDraft(placementContext));
            }

            return placementConfig.getGenerateFileNameFunction()
                    .apply(getFileNameTemplate(placementContext), getParameters(placementContext));
        }

        protected abstract String getFileNameTemplateDraft();

        protected abstract String getFileNameTemplate(TransportationOrderPlacementContext placementContext);

        protected abstract List<String> getParametersDraft(TransportationOrderPlacementContext placementContext);

        protected abstract List<String> getParameters(TransportationOrderPlacementContext placementContext);
    }
}
