package com.icicall.lukoil.superproject.web.downloadreports.loadinginstructions;

import com.icicall.lukoil.superproject.application.materialtechnicalresources.MaterialTechnicalResourceService;
import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.common.contracts.ContractDto;
import com.icicall.lukoil.superproject.common.oiltypes.OilTypeDto;
import com.icicall.lukoil.superproject.common.tankers.TankerNameDto;
import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.buyerrequirements.BuyerRequirementDto;
import com.icicall.lukoil.superproject.common.web.cargoacceptance.CargoAcceptanceTypeDto;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.enums.InstructionPart;
import com.icicall.lukoil.superproject.common.web.enums.InstructionType;
import com.icicall.lukoil.superproject.common.web.freightconditions.FreightConditionDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchType;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.shippingdocuments.ShippingDocumentDto;
import com.icicall.lukoil.superproject.common.web.signingconditions.SigningConditionDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingInstructionBuyerRequirementDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingInstructionDocumentDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingInstructionDocumentTypeDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingInstructionDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.NotifyPartyDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPositionDto;
import com.icicall.lukoil.superproject.common.web.userpresentation.LocalUserPresentation;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import com.icicall.lukoil.superproject.web.downloadreports.loadinginstructions.LoadingInstructionPrintedForm.BlToBeMarkedBlockPrintedForm;
import com.icicall.lukoil.superproject.web.downloadreports.loadinginstructions.LoadingInstructionPrintedForm.DetailItemPrintedForm;
import com.icicall.lukoil.superproject.web.downloadreports.loadinginstructions.LoadingInstructionPrintedForm.DetailsGroupBy;
import com.icicall.lukoil.superproject.web.downloadreports.loadinginstructions.LoadingInstructionPrintedForm.DistributionPrintedForm;
import com.icicall.lukoil.superproject.web.downloadreports.loadinginstructions.LoadingInstructionPrintedForm.DocumentaryInstructionItemPrintedForm;
import com.icicall.lukoil.superproject.web.downloadreports.loadinginstructions.LoadingInstructionPrintedForm.DocumentaryInstructionPrintedForm;
import com.icicall.lukoil.superproject.web.downloadreports.loadinginstructions.LoadingInstructionPrintedForm.NotifyParty;
import com.icicall.lukoil.superproject.web.downloadreports.loadinginstructions.LoadingInstructionPrintedForm.UnloadPointPrintedForm;
import com.icicall.lukoil.superproject.web.utils.TankerNamingHelper;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.val;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.NullValueMappingStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.utils.DateUtils.DatePattern.DEFAULT;
import static com.icicall.lukoil.superproject.common.utils.DateUtils.DatePattern.MM;
import static com.icicall.lukoil.superproject.common.utils.DateUtils.DatePattern.MONTH_YEAR_WITH_DOT;
import static com.icicall.lukoil.superproject.common.utils.DateUtils.getDateFormatter;
import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;
import static com.icicall.lukoil.superproject.web.downloadreports.loadinginstructions.LoadingInstructionPrintedFormMapper.MethodNames.BUILD_DETAILS_TABLE;
import static com.icicall.lukoil.superproject.web.downloadreports.loadinginstructions.LoadingInstructionPrintedFormMapper.MethodNames.BUILD_DISTRIBUTION;
import static com.icicall.lukoil.superproject.web.downloadreports.loadinginstructions.LoadingInstructionPrintedFormMapper.MethodNames.BUYER_REQUIREMENTS;
import static com.icicall.lukoil.superproject.web.downloadreports.loadinginstructions.LoadingInstructionPrintedFormMapper.MethodNames.EXTRACT_BL_TO_BE_MARKED_BLOCK;
import static com.icicall.lukoil.superproject.web.downloadreports.loadinginstructions.LoadingInstructionPrintedFormMapper.MethodNames.EXTRACT_BUYER_EMAIL;
import static com.icicall.lukoil.superproject.web.downloadreports.loadinginstructions.LoadingInstructionPrintedFormMapper.MethodNames.EXTRACT_COUNTERPARTY_NAME;
import static com.icicall.lukoil.superproject.web.downloadreports.loadinginstructions.LoadingInstructionPrintedFormMapper.MethodNames.EXTRACT_DOCUMENTARY_INSTRUCTIONS;
import static com.icicall.lukoil.superproject.web.downloadreports.loadinginstructions.LoadingInstructionPrintedFormMapper.MethodNames.EXTRACT_NOTIFY_PARTY;
import static com.icicall.lukoil.superproject.web.downloadreports.loadinginstructions.LoadingInstructionPrintedFormMapper.MethodNames.EXTRACT_PRODUCT;
import static com.icicall.lukoil.superproject.web.downloadreports.loadinginstructions.LoadingInstructionPrintedFormMapper.MethodNames.EXTRACT_QUANTITY;
import static com.icicall.lukoil.superproject.web.downloadreports.loadinginstructions.LoadingInstructionPrintedFormMapper.MethodNames.EXTRACT_QUANTITY_DESCRIPTION;
import static com.icicall.lukoil.superproject.web.downloadreports.loadinginstructions.LoadingInstructionPrintedFormMapper.MethodNames.EXTRACT_UNLOAD_POINTS;
import static com.icicall.lukoil.superproject.web.downloadreports.loadinginstructions.LoadingInstructionPrintedFormMapper.MethodNames.EXTRACT_VESSEL;
import static com.icicall.lukoil.superproject.web.downloadreports.loadinginstructions.LoadingInstructionPrintedFormMapper.MethodNames.EXTRACT_VESSEL_RU;
import static com.icicall.lukoil.superproject.web.downloadreports.loadinginstructions.LoadingInstructionPrintedFormMapper.MethodNames.FORMAT_CREATION_DATE;
import static com.icicall.lukoil.superproject.web.downloadreports.loadinginstructions.LoadingInstructionPrintedFormMapper.MethodNames.FORMAT_POSITION_INFO;
import static com.icicall.lukoil.superproject.web.downloadreports.loadinginstructions.LoadingInstructionPrintedFormMapper.MethodNames.HAS_ROUTE_TELEGRAM;
import static com.icicall.lukoil.superproject.web.downloadreports.loadinginstructions.LoadingInstructionPrintedFormMapper.MethodNames.MONTH_NUMBER;
import static com.icicall.lukoil.superproject.web.downloadreports.loadinginstructions.LoadingInstructionPrintedFormMapper.MethodNames.TANKERLOAD_DATES_PERIOD;
import static com.icicall.lukoil.superproject.web.downloadreports.loadinginstructions.LoadingInstructionPrintedFormMapper.PrintedFormConstants.LITASCO_MIDDLE_EAST_DMCC_EMAIL;
import static com.icicall.lukoil.superproject.web.downloadreports.loadinginstructions.LoadingInstructionPrintedFormMapper.PrintedFormConstants.LITASCO_SA_EMAIL;
import static com.icicall.lukoil.superproject.web.downloadreports.loadinginstructions.LoadingInstructionPrintedFormMapper.PrintedFormConstants.LUKOIL_ASIA_PACIFIC_PTE_LTD_EMAIL;
import static com.icicall.lukoil.superproject.web.downloadreports.loadinginstructions.LoadingInstructionPrintedFormMapper.PrintedFormConstants.ONE;
import static com.icicall.lukoil.superproject.web.downloadreports.loadinginstructions.LoadingInstructionPrintedFormMapper.PrintedFormConstants.SIGNING_CONDITION_FIRST_PART;
import static com.icicall.lukoil.superproject.web.downloadreports.loadinginstructions.LoadingInstructionPrintedFormMapper.PrintedFormConstants.SIGNING_CONDITION_SECOND_PART;
import static com.icicall.lukoil.superproject.web.downloadreports.loadinginstructions.LoadingInstructionPrintedFormMapper.PrintedFormConstants.TWO;
import static com.icicall.lukoil.superproject.web.utils.Constants.LINE_SEPARATOR;
import static java.util.Comparator.comparing;
import static java.util.Comparator.naturalOrder;
import static java.util.Comparator.nullsFirst;
import static java.util.Comparator.nullsLast;

@Mapper(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        nullValueMappingStrategy = NullValueMappingStrategy.RETURN_DEFAULT)
public abstract class LoadingInstructionPrintedFormMapper {

    @Autowired
    MaterialTechnicalResourceService mtrSerivce;

    @Mapping(target = "instr", source = "loadingInstruction.tankerload.departurePoint.name")
    @Mapping(target = "vesselRu", source = "loadingInstruction.tankerload",
            qualifiedByName = EXTRACT_VESSEL_RU)
    @Mapping(target = "to", source = "loadingInstruction.addressee.company.englishName")
    @Mapping(target = "attn", source = "loadingInstruction.addressee.englishNameWithReferName")
    @Mapping(target = "date", source = "loadingInstruction.creationDate",
            qualifiedByName = FORMAT_CREATION_DATE)
    @Mapping(target = "ourRef", source = "loadingInstruction.number")
    @Mapping(target = "vesselEn", source = "loadingInstruction.tankerload",
            qualifiedByName = EXTRACT_VESSEL)
    @Mapping(target = "product", source = "loadingInstruction",
            qualifiedByName = EXTRACT_PRODUCT)
    @Mapping(target = "position", source = "loadingInstruction.tankerload",
            qualifiedByName = FORMAT_POSITION_INFO)
    @Mapping(target = "surveyorName", source = "loadingInstruction.tankerload.surveyor",
            qualifiedByName = EXTRACT_COUNTERPARTY_NAME)
    @Mapping(target = "quantity", source = "loadingInstruction",
            qualifiedByName = EXTRACT_QUANTITY)
    @Mapping(target = "quantityDescription", source = "loadingInstruction",
            qualifiedByName = EXTRACT_QUANTITY_DESCRIPTION)
    @Mapping(target = "buyer", source = "loadingInstruction.customer",
            qualifiedByName = EXTRACT_COUNTERPARTY_NAME)
    @Mapping(target = "buyerEmail", source = "loadingInstruction.customer",
            qualifiedByName = EXTRACT_BUYER_EMAIL)
    @Mapping(target = "unloadPoints", source = "loadingInstruction",
            qualifiedByName = EXTRACT_UNLOAD_POINTS)
    @Mapping(target = "blToBeMarkedBlocks", source = "loadingInstruction",
            qualifiedByName = EXTRACT_BL_TO_BE_MARKED_BLOCK)
    @Mapping(target = "notifyParty", source = "loadingInstruction",
            qualifiedByName = EXTRACT_NOTIFY_PARTY)
    @Mapping(target = "documentaryInstructions", source = "loadingInstruction.documents",
            qualifiedByName = EXTRACT_DOCUMENTARY_INSTRUCTIONS)
    @Mapping(target = "distribution", source = "loadingInstruction.documents",
            qualifiedByName = BUILD_DISTRIBUTION)
    @Mapping(target = "executive", source = "loadingInstruction.executive")
    @Mapping(target = "details", source = "loadingInstruction",
            qualifiedByName = BUILD_DETAILS_TABLE)
    @Mapping(target = "hasRouteTelegram", source = "loadingInstruction",
            qualifiedByName = HAS_ROUTE_TELEGRAM)
    @Mapping(target = "monthNumber", source = "loadingInstruction.tankerload.planBatchTill",
            qualifiedByName = MONTH_NUMBER)
    @Mapping(target = "tankerloadDatesPeriod", source = "loadingInstruction.tankerload",
            qualifiedByName = TANKERLOAD_DATES_PERIOD)
    @Mapping(target = "buyerRequirements", source = "loadingInstruction",
            qualifiedByName = BUYER_REQUIREMENTS)

    public abstract LoadingInstructionPrintedForm mapToPrintedForm(LoadingInstructionDto loadingInstruction,
                                                                   LocalUserPresentation userPresentation);

    @Named(FORMAT_CREATION_DATE)
    String formatCreationDate(LocalDate creationDate) {
        return DateTimeFormatter.ofPattern("MMMM d, yyyy", Locale.ENGLISH).format(creationDate).toUpperCase();
    }

    @Named(EXTRACT_VESSEL)
    String extractVessel(TankerloadDto tankerload) {
        return extractField(
                TankerNamingHelper.getTankerNameDto(
                        tankerload.getTanker(),
                        tankerload.resolveTankerloadDateToTankerName()),
                TankerNameDto::getEnglishName,
                "");
    }

    @Named(EXTRACT_VESSEL_RU)
    String extractVesselRu(TankerloadDto tankerload) {
        return extractField(
                TankerNamingHelper.getTankerNameDto(
                        tankerload.getTanker(),
                        tankerload.resolveTankerloadDateToTankerName()),
                TankerNameDto::getName,
                "");
    }

    @Named(EXTRACT_PRODUCT)
    String extractProduct(LoadingInstructionDto loadingInstruction) {
        if (loadingInstruction == null) {
            return null;
        }

        return extractField(loadingInstruction.getOilType(), OilTypeDto::getEnglishName);
    }

    @Named(FORMAT_POSITION_INFO)
    String formatPositionInfo(TankerloadDto tankerload) {
        val dayFormatter = getDateFormatter(DateUtils.DatePattern.DD);
        val monthInWordFormatter = getDateFormatter(DateUtils.DatePattern.MONTH_WORD, Locale.ENGLISH);

        String month = monthInWordFormatter.format(tankerload.getPlanBatchTill()).toUpperCase();

        if (tankerload.getShippingDateSince() == null || tankerload.getShippingDateTill() == null) {
            return String.format("%s -", month);
        }

        String sinceDay = dayFormatter.format(tankerload.getShippingDateSince());
        String tillDay = dayFormatter.format(tankerload.getShippingDateTill());

        int year = tankerload.getPlanBatchTill().getYear();

        return String.format("%s %s - %s, %s", month, sinceDay, tillDay, year);
    }

    @Named(EXTRACT_QUANTITY)
    BigDecimal extractQuantity(LoadingInstructionDto loadingInstruction) {
        if (loadingInstruction == null) {
            return null;
        }

        List<TankerloadPositionDto> filteredPositionsByLoadingInstruction =
                extractPositionsForCurrentLoadingInstruction(loadingInstruction);

        if (CollectionUtils.isEmpty(filteredPositionsByLoadingInstruction)) {
            return null;
        }

        return filteredPositionsByLoadingInstruction.stream()
                .map(TankerloadPositionDto::getNetVolume)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Named(EXTRACT_QUANTITY_DESCRIPTION)
    String extractQuantityDescription(LoadingInstructionDto loadingInstruction) {
        if (loadingInstruction == null) {
            return null;
        }

        List<TankerloadPositionDto> filteredPositionsByLoadingInstruction =
                extractPositionsForCurrentLoadingInstruction(loadingInstruction);

        if (CollectionUtils.isEmpty(filteredPositionsByLoadingInstruction)) {
            return null;
        }

        return String.format("MT %s", loadingInstruction.getLoadType().name().replaceAll("_", " "));
    }

    @Named(EXTRACT_UNLOAD_POINTS)
    List<UnloadPointPrintedForm> extractUnloadPoints(LoadingInstructionDto loadingInstruction) {
        if (loadingInstruction == null) {
            return Collections.emptyList();
        }

        var unloadPoints = loadingInstruction.getUnloadPoints();

        if (CollectionUtils.isEmpty(unloadPoints)) {
            return List.of(new UnloadPointPrintedForm());
        }

        return unloadPoints.stream()
                .map(UnloadPointPrintedForm::new)
                .sorted(Comparator.comparing(UnloadPointPrintedForm::getBillOfLadingNumber, nullsFirst(naturalOrder())))
                .collect(Collectors.toList());
    }

    @Named(BUYER_REQUIREMENTS)
    List<String> extractBuyerRequirements(LoadingInstructionDto loadingInstruction) {
        if (loadingInstruction == null) {
            return Collections.emptyList();
        }

        var buyerRequirements = loadingInstruction.getBuyerRequirements();

        if (CollectionUtils.isEmpty(buyerRequirements)) {
            return Collections.emptyList();
        }

        return buyerRequirements.stream()
                .sorted(Comparator.comparing(LoadingInstructionBuyerRequirementDto::getNumber))
                .map(LoadingInstructionBuyerRequirementDto::getBuyerRequirement)
                .map(BuyerRequirementDto::getRequirementText)
                .flatMap(r -> Arrays.stream(r.split(LINE_SEPARATOR)))
                .collect(Collectors.toList());
    }

    @Named(EXTRACT_BL_TO_BE_MARKED_BLOCK)
    List<BlToBeMarkedBlockPrintedForm> extractBlToBeMarkedBlock(LoadingInstructionDto loadingInstruction) {
        if (loadingInstruction == null) {
            return Collections.emptyList();
        }

        List<BlToBeMarkedBlockPrintedForm> blMarks = new ArrayList<>();

        FreightConditionDto freightCondition = loadingInstruction.getFreightCondition();
        if (freightCondition != null) {
            blMarks.add(createBlToBeMarkedBlock(freightCondition.getName().toUpperCase()));
        }

        var cargoAcceptanceType = extractField(
                loadingInstruction.getCargoAcceptanceType(), CargoAcceptanceTypeDto::getName);
        if (!StringUtils.isBlank(cargoAcceptanceType)) {
            blMarks.add(createBlToBeMarkedBlock(cargoAcceptanceType.toUpperCase()));
        }

        if (!StringUtils.isBlank(loadingInstruction.getConsignee())) {
            blMarks.add(createBlToBeMarkedBlock(loadingInstruction.getConsignee().toUpperCase()));
        }

        String signingConditions = extractField(loadingInstruction.getSigningCondition(), SigningConditionDto::getName);
        if (!StringUtils.isBlank(signingConditions)) {
            boolean defaultSigningConditions = signingConditions.startsWith(SIGNING_CONDITION_FIRST_PART)
                    && signingConditions.endsWith(SIGNING_CONDITION_SECOND_PART);

            if (defaultSigningConditions) {
                blMarks.add(createBlToBeMarkedBlock(SIGNING_CONDITION_FIRST_PART));
                blMarks.add(createBlToBeMarkedBlock(SIGNING_CONDITION_SECOND_PART));
            } else if (signingConditions.matches(".+(?i)signed by.+")) {
                Matcher signMatcher = Pattern.compile("(?i)signed by")
                        .matcher(signingConditions);

                if (signMatcher.find()) {
                    blMarks.add(createBlToBeMarkedBlock(
                            signingConditions.substring(0, signMatcher.end()).toUpperCase()));
                    blMarks.add(createBlToBeMarkedBlock(
                            signingConditions.substring(signMatcher.end() + 1).toUpperCase()));
                }
            } else {
                blMarks.add(createBlToBeMarkedBlock(signingConditions.toUpperCase()));
            }
        }

        return blMarks;
    }

    private BlToBeMarkedBlockPrintedForm createBlToBeMarkedBlock(String blMark) {
        return new BlToBeMarkedBlockPrintedForm(blMark);
    }

    @Named(EXTRACT_NOTIFY_PARTY)
    NotifyParty extractNotifyParty(LoadingInstructionDto loadingInstruction) {
        if (loadingInstruction == null) {
            return null;
        }

        var notifyParty = extractField(loadingInstruction.getNotifyParty(), NotifyPartyDto::getName);

        return notifyParty != null
                ? new NotifyParty(notifyParty)
                : null;
    }

    @Named(EXTRACT_DOCUMENTARY_INSTRUCTIONS)
    DocumentaryInstructionPrintedForm extractDocumentaryInstructions(List<LoadingInstructionDocumentDto> documents) {
        if (CollectionUtils.isEmpty(documents)) {
            return null;
        }

        boolean isPresentAnyCountersign = documents.stream()
                .map(LoadingInstructionDocumentDto::getIndependentInspectorsCountersign)
                .anyMatch(Boolean.TRUE::equals);

        return DocumentaryInstructionPrintedForm.builder()
                .billsOfLading(getBillOfLadingDocuments(documents))
                .certificates(getCertificateDocuments(documents))
                .cargoManifests(getCargoManifestDocuments(documents))
                .others(getOtherDocuments(documents))
                .isPresentAnyCountersign(isPresentAnyCountersign)
                .build();
    }

    @Named(MONTH_NUMBER)
    String getMonthNumber(YearMonth planBatchTill) {
        return DateUtils.getDateFormatter(MM).format(planBatchTill);
    }

    @Named(TANKERLOAD_DATES_PERIOD)
    String getTankerloadDatesPeriod(TankerloadDto tankerload) {
        LocalDate sinceDate = tankerload.getShippingDateSince();
        LocalDate tillDate = tankerload.getShippingDateTill();
        DateTimeFormatter formatter;
        String since;
        String till;

        if (sinceDate != null && tillDate != null) {
            formatter = DateUtils.getDateFormatter(DEFAULT);
            since = formatter.format(sinceDate);
            till = formatter.format(tillDate);
        } else {
            formatter = DateUtils.getDateFormatter(MONTH_YEAR_WITH_DOT);
            since = formatter.format(tankerload.getPlanBatchSince());
            till = formatter.format(tankerload.getPlanBatchTill());
        }

        return String.format("%s-%s", since, till);
    }

    private List<DocumentaryInstructionItemPrintedForm> getBillOfLadingDocuments(
            List<LoadingInstructionDocumentDto> documents) {
        return getDocuments(documents, InstructionPart.BILLS_OF_LADING);
    }

    private List<DocumentaryInstructionItemPrintedForm> getCertificateDocuments(
            List<LoadingInstructionDocumentDto> documents) {
        return getDocuments(documents, InstructionPart.CERTIFICATES);
    }

    private List<DocumentaryInstructionItemPrintedForm> getCargoManifestDocuments(
            List<LoadingInstructionDocumentDto> documents) {
        return getDocuments(documents, InstructionPart.CARGO_MANIFEST);
    }

    private List<DocumentaryInstructionItemPrintedForm> getOtherDocuments(
            List<LoadingInstructionDocumentDto> documents) {
        return getDocuments(documents, InstructionPart.OTHERS);
    }

    private List<DocumentaryInstructionItemPrintedForm> getDocuments(
            List<LoadingInstructionDocumentDto> documents, InstructionPart instructionPart) {
        return documents.stream()
                .filter(d -> instructionPart
                        == d.getLoadingInstructionDocumentType().getInstructionType().getInstructionPart())
                .sorted(Comparator.comparing(LoadingInstructionDocumentDto::getOrdinalNumber))
                .map(this::buildDocumentaryInstruction)
                .collect(Collectors.toList());
    }

    private DocumentaryInstructionItemPrintedForm buildDocumentaryInstruction(LoadingInstructionDocumentDto document) {
        String documentName = extractField(
                document.getLoadingInstructionDocumentType(), LoadingInstructionDocumentTypeDto::getName);

        InstructionType documentType = document.getLoadingInstructionDocumentType().getInstructionType();

        String originalsNumber = document.getOriginalsNumber();

        if (documentType == InstructionType.BILLS_OF_LADING) {
            originalsNumber = String.format("%s/%s", originalsNumber, 3);
        }

        if (documentType == InstructionType.CERTIFICATE_OF_ORIGIN) {
            int numberOriginals = Integer.parseInt(originalsNumber);

            String wordNumber = numberOriginals == 1
                    ? ONE
                    : TWO;

            originalsNumber = numberOriginals < 3
                ? String.format("%s(%s)", originalsNumber, wordNumber)
                : originalsNumber;
        }

        if (document.getIndependentInspectorsCountersign()) {
            documentName = String.format("%s *", documentName);
        }

        return DocumentaryInstructionItemPrintedForm.builder()
                .documentName(documentName)
                .originalsNumber(originalsNumber)
                .copiesNumber(document.getCopiesNumber())
                .independentInspectorsCountersign(document.getIndependentInspectorsCountersign())
                .build();
    }

    @Named(BUILD_DISTRIBUTION)
    DistributionPrintedForm buildDistribution(List<LoadingInstructionDocumentDto> documents) {
        if (CollectionUtils.isEmpty(documents)) {
            return null;
        }

        Predicate<LoadingInstructionDocumentDto> predicate =
                d -> InstructionType.CERTIFICATE_OF_ORIGIN == extractField(d.getLoadingInstructionDocumentType(),
                    LoadingInstructionDocumentTypeDto::getInstructionType);

        return documents.stream()
                .filter(predicate)
                .findAny()
                .map(this::buildDistribution)
                .orElse(null);
    }

    private DistributionPrintedForm buildDistribution(LoadingInstructionDocumentDto document) {
        int originalQuantity = Integer.parseInt(document.getOriginalsNumber());

        String originals = originalQuantity == 1
                ? "ONE COPY OF ALL DOCUMENTS"
                : "ONE ORIGINAL CERTIFICATE OF ORIGIN";

        String copies = originalQuantity == 1
                ? null
                : "AND ONE COPY OF ALL DOCUMENTS ";

        return DistributionPrintedForm.builder()
                .originalDocsInfo(originals)
                .copyDocsInfo(copies)
                .build();
    }

    @Named(EXTRACT_COUNTERPARTY_NAME)
    String extractCounterpartyName(CounterpartyDto counterparty) {
        if (counterparty == null) {
            return null;
        }

        return !StringUtils.isBlank(counterparty.getEnglishName())
                ? counterparty.getEnglishName()
                : counterparty.getName();
    }

    @Named(EXTRACT_BUYER_EMAIL)
    String extractBuyerEmail(CounterpartyDto counterparty) {
        if (counterparty == null) {
            return null;
        }

        String code = counterparty.getCode();

        if (KsssCodeConstants.Counterparties.LITASCO_SA.equals(code)) {
            return LITASCO_SA_EMAIL;
        }

        if (KsssCodeConstants.Counterparties.LITASCO_MIDDLE_EAST_DMCC.equals(code)) {
            return LITASCO_MIDDLE_EAST_DMCC_EMAIL;
        }

        if (KsssCodeConstants.Counterparties.LUKOIL_ASIA_PACIFIC_PTE_LTD.equals(code)) {
            return LUKOIL_ASIA_PACIFIC_PTE_LTD_EMAIL;
        }

        return null;
    }

    @Named(BUILD_DETAILS_TABLE)
    List<DetailItemPrintedForm> buildDetailsTable(LoadingInstructionDto loadingInstruction) {
        if (loadingInstruction == null) {
            return Collections.emptyList();
        }

        List<TankerloadPositionDto> filteredPositionsByLoadingInstruction =
                extractPositionsForCurrentLoadingInstruction(loadingInstruction);

        if (CollectionUtils.isEmpty(filteredPositionsByLoadingInstruction)) {
            return null;
        }

        return filteredPositionsByLoadingInstruction.stream()
                .filter(position -> position.getPlanBatch() != null)
                .collect(Collectors.groupingBy(
                        position -> new DetailsGroupBy(
                                position.getBillOfLadingPlanNumber(),
                                extractField(position.getPlanBatch().getProducer(),
                                        CounterpartyDto::getEnglishName),
                                extractField(position.getPlanBatch().getSalesContract(),
                                        ContractDto::getFullNumber),
                                extractField(position.getPlanBatch().getPurchaseContract(),
                                        ContractDto::getFullNumber)),
                        HashMap::new,
                        Collectors.mapping(position -> position, Collectors.toList())))
                .entrySet()
                .stream()
                .sorted(comparing(entry -> entry.getKey().getBillOfLadingPlanNumber(), nullsLast(naturalOrder())))
                .map(this::buildDetailItem)
                .collect(Collectors.toList());
    }

    private DetailItemPrintedForm buildDetailItem(Map.Entry<DetailsGroupBy, List<TankerloadPositionDto>> detailEntry) {
        DetailsGroupBy generalInfo = detailEntry.getKey();
        List<TankerloadPositionDto> groupedPositions = detailEntry.getValue();

        BigDecimal quantity = groupedPositions.stream()
                .map(TankerloadPositionDto::getNetVolume)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        String routeTelegramNumbers = groupedPositions.stream()
                .map(position ->
                        Optional.ofNullable(extractField(position.getPlanBatch().getShippingDocument(),
                                        ShippingDocumentDto::getRouteTelegramNumber))
                        .map(number -> number.replaceAll("\\D+$", ""))
                        .map(number -> Map.entry(position.isBalance(), number)))
                .filter(Optional::isPresent)
                .map(Optional::get)
                .sorted(Comparator.comparing(Map.Entry<Boolean, String>::getKey)
                        .thenComparing(Map.Entry::getValue))
                .map(Map.Entry::getValue)
                .collect(Collectors.joining(", "));

        String departurePoints = groupedPositions.stream()
                .map(TankerloadPositionDto::getPlanBatch)
                .map(pb -> extractField(pb.getDeparturePoint(), RouteNodeDto::getName))
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.joining(String.format(", %s", "\r\n")));

        return DetailItemPrintedForm.builder()
                .billOfLadingPlanNumber(generalInfo.getBillOfLadingPlanNumber())
                .resources(generalInfo.getProducer())
                .quantity(quantity)
                .salesContract(generalInfo.getSalesContract())
                .purchaseContract(generalInfo.getPurchaseContract())
                .telegram(routeTelegramNumbers)
                .deliveryAcceptancePoint(departurePoints)
                .build();
    }

    @Named(HAS_ROUTE_TELEGRAM)
    boolean hasRouteTelegram(LoadingInstructionDto loadingInstruction) {
        List<TankerloadPositionDto> loadingInstructionPositions
                = extractPositionsForCurrentLoadingInstruction(loadingInstruction);

        if (CollectionUtils.isEmpty(loadingInstructionPositions)) {
            return false;
        }

        return loadingInstructionPositions
                .stream()
                .map(TankerloadPositionDto::getPlanBatch)
                .filter(Objects::nonNull)
                .anyMatch(pb -> !(pb.getPlanBatchType() == PlanBatchType.COMMISSION_OIL_WITHOUT_TRANSPORTATION
                                    && pb.getShipmentCondition().isSea()));
    }

    private List<TankerloadPositionDto> extractPositionsForCurrentLoadingInstruction(
            LoadingInstructionDto loadingInstruction) {
        TankerloadDto tankerload = loadingInstruction.getTankerload();

        if (tankerload == null) {
            return null;
        }

        return tankerload.getTankerloadPositions()
                .stream()
                .filter(position -> position.getLoadingInstruction() != null)
                .filter(position -> position.getLoadingInstruction().equals(loadingInstruction))
                .filter(TankerloadPositionDto::isNotLinkedWithDeletedPlanBatch)
                .filter(position -> !position.isDeleted())
                .collect(Collectors.toList());
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    static final class MethodNames {
        static final String FORMAT_CREATION_DATE = "formatCreationDate";
        static final String EXTRACT_VESSEL = "extractVessel";
        static final String EXTRACT_VESSEL_RU = "extractVesselRu";
        static final String EXTRACT_PRODUCT = "extractProduct";
        static final String FORMAT_POSITION_INFO = "formatPositionInfo";
        static final String EXTRACT_QUANTITY = "extractQuantity";
        static final String EXTRACT_QUANTITY_DESCRIPTION = "extractQuantityDescription";
        static final String EXTRACT_UNLOAD_POINTS = "extractUnloadPoints";
        static final String EXTRACT_BL_TO_BE_MARKED_BLOCK = "extractBlToBeMarkedBlock";
        static final String EXTRACT_NOTIFY_PARTY = "extractNotifyParty";
        static final String EXTRACT_DOCUMENTARY_INSTRUCTIONS = "extractDocumentaryInstructions";
        static final String BUILD_DISTRIBUTION = "buildDistribution";
        static final String EXTRACT_COUNTERPARTY_NAME = "extractCounterpartyName";
        static final String EXTRACT_BUYER_EMAIL = "extractBuyerEmail";
        static final String BUILD_DETAILS_TABLE = "buildDetailsTable";
        static final String HAS_ROUTE_TELEGRAM = "hasRouteTelegram";
        static final String MONTH_NUMBER = "monthNumber";
        static final String TANKERLOAD_DATES_PERIOD = "tankerloadDatesPeriod";
        static final String BUYER_REQUIREMENTS = "buyerRequirements";
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    static class PrintedFormConstants {
        static final String SIGNING_CONDITION_FIRST_PART = "EACH ORIGINAL TO BE ORIGINALLY SIGNED BY";
        static final String SIGNING_CONDITION_SECOND_PART = "MASTER OR AGENTS AND SHOWING VESSEL'S STAMP";
        static final String LITASCO_SA_EMAIL = "CRUDE@LITASCO.COM";
        static final String LITASCO_MIDDLE_EAST_DMCC_EMAIL = "LMEEnergyCrudeOPS@lme-energy.com";
        static final String LUKOIL_ASIA_PACIFIC_PTE_LTD_EMAIL = "LAPCRUDEOPS@LITASCO.COM";
        static final String ONE = "ONE";
        static final String TWO = "TWO";
    }
}
