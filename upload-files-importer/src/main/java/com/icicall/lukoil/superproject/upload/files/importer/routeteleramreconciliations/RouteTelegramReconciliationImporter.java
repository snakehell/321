package com.icicall.lukoil.superproject.upload.files.importer.routeteleramreconciliations;

import com.icicall.lukoil.superproject.application.shippingdocuments.ShippingDocumentService;
import com.icicall.lukoil.superproject.common.mailings.routetelegramsummary.MessageType;
import com.icicall.lukoil.superproject.common.uploads.UploadResult;
import com.icicall.lukoil.superproject.common.uploads.UploadStatus;
import com.icicall.lukoil.superproject.common.uploads.filescontent.UploadDocumentContentDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.RouteTelegramReconciliationDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.RouteTelegramReconciliationDto.Fields;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.shippingdocuments.ShippingDocumentSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocument;
import com.icicall.lukoil.superproject.upload.files.importer.events.RouteTelegramSummaryImportCompleteEvent.RouteTelegramSummaryImportCompleteEventBuilder;
import com.icicall.lukoil.superproject.upload.files.importer.utils.ConversionUtils;
import com.icicall.lukoil.superproject.upload.files.importer.utils.ProcessingStatusUtils;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Value;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Year;
import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.icicall.lukoil.superproject.upload.files.importer.utils.ConversionUtils.THOUSAND;
import static java.text.MessageFormat.format;
import static java.util.stream.Collectors.groupingBy;

@Slf4j
@Component
@Transactional
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RouteTelegramReconciliationImporter {
    ShippingDocumentService shippingDocumentService;
    ResourceBundle filesImporterMessagesBundle;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public Collection<UploadResult<ShippingDocument>> doImport(
            Collection<RouteTelegramReconciliationDto> dtos,
            RouteTelegramSummaryImportCompleteEventBuilder<?, ?> importCompleteEventBuilder) {
        Collector<RouteTelegramReconciliationDto, RouteTelegramTotal, RouteTelegramTotal> totalCollector =
                Collector.of(RouteTelegramTotal::new, RouteTelegramTotal::accumulate, RouteTelegramTotal::combine);
        final Map<MessageType, List<String>> messages = new EnumMap<>(MessageType.class);

        Collection<UploadResult<ShippingDocument>> results = dtos.stream()
                .map(d -> {
                    validate(d, messages);

                    if (StringUtils.hasText(d.getRouteTelegram())) {
                        return d;
                    } else {
                        d.setProcessingStatus(UploadDocumentContentDto.Status.PROCESSED);
                        d.setProcessingTimestamp(LocalDateTime.now());
                        return null;
                    }
                })
                .filter(Objects::nonNull)
                .collect(groupingBy(RouteTelegramData::new, totalCollector))
                .values()
                .stream()
                .map(v -> {
                    UploadResult<ShippingDocument> status = process(v, messages);
                    ProcessingStatusUtils.fillProcessingStatus(v.getDtos(), status);

                    importCompleteEventBuilder.cargoType(v.getRouteTelegramData().getCargoType());

                    return status;
                })
                .collect(Collectors.toList());

        importCompleteEventBuilder.results(messages);

        return results;
    }

    private void validate(RouteTelegramReconciliationDto dto, Map<MessageType, List<String>> messages) {
        if (StringUtils.hasText(dto.getProducer()) && !dto.getProducer().toLowerCase().contains("итого:")) {
            if (!StringUtils.hasText(dto.getRouteTelegram())) {
                val message = format(filesImporterMessagesBundle.getString("missingRequiredField"),
                        Fields.routeTelegram);
                val lineNumber = format(filesImporterMessagesBundle.getString("lineNumber"),
                        String.valueOf(dto.getLineNumber()));
                messages.computeIfAbsent(MessageType.MISSING_REQUIRED_FIELDS, k -> new ArrayList<>())
                        .add(message + ", " + lineNumber);
            }
            if (StringUtils.hasText(dto.getAllocatedMass())) {
                if (!StringUtils.hasText(dto.getRouteTelegramDate())) {
                    val message = format(filesImporterMessagesBundle.getString("missingRequiredField"),
                            Fields.routeTelegramDate);
                    val lineNumber = format(filesImporterMessagesBundle.getString("lineNumber"),
                            String.valueOf(dto.getLineNumber()));
                    messages.computeIfAbsent(MessageType.MISSING_REQUIRED_FIELDS, k -> new ArrayList<>())
                            .add(message + ", " + lineNumber);
                }
            } else {
                if (!StringUtils.hasText(dto.getReceiptActDate())) {
                    val message = format(filesImporterMessagesBundle.getString("missingRequiredField"),
                            Fields.receiptActDate);
                    val lineNumber = format(filesImporterMessagesBundle.getString("lineNumber"),
                            String.valueOf(dto.getLineNumber()));
                    messages.computeIfAbsent(MessageType.MISSING_REQUIRED_FIELDS, k -> new ArrayList<>())
                            .add(message + ", " + lineNumber);
                }
                if (!StringUtils.hasText(dto.getActualMass())) {
                    val message = format(filesImporterMessagesBundle.getString("missingRequiredField"),
                            Fields.actualMass);
                    val lineNumber = format(filesImporterMessagesBundle.getString("lineNumber"),
                            String.valueOf(dto.getLineNumber()));
                    messages.computeIfAbsent(MessageType.MISSING_REQUIRED_FIELDS, k -> new ArrayList<>())
                            .add(message + ", " + lineNumber);
                }
            }
        }
    }

    //TODO: refactor messages
    private UploadResult<ShippingDocument> process(RouteTelegramTotal routeTelegramTotal,
                                                   Map<MessageType, List<String>> messages) {
        UploadResult.Builder<ShippingDocument> status = UploadResult.builder();

        ShippingDocumentSearchCriteria searchCriteria = ShippingDocumentSearchCriteria.builder()
                .routeTelegramDate(routeTelegramTotal.getRouteTelegramData().getDate())
                .routeTelegramNumber(routeTelegramTotal.getRouteTelegramData().getNumber())
                .routeTelegramPeriod(routeTelegramTotal.getRouteTelegramData().getShippingYear())
                .onlyActive(true)
                .build();

        Optional<ShippingDocument> found = shippingDocumentService.find(searchCriteria);
        ShippingDocument shippingDocument = null;

        if (found.isEmpty()) {
            String message = "Route telegram "
                    + routeTelegramTotal.getRouteTelegramData().getNumber()
                    + " not found";
            status.addWarning(message);

            List<String> existedMessages = messages.computeIfAbsent(
                    MessageType.MISSING_ROUTE_TELEGRAMS, k -> new ArrayList<>());
            if (!existedMessages.contains(message)) {
                existedMessages.add(message);
            }
        } else {
            shippingDocument = found.get();

            if (shippingDocument.getReconciliationReportDate() != null
                    && shippingDocument.getReconciliationReportDate().isAfter(
                            routeTelegramTotal.getRouteTelegramData().getReportDate())) {
                status.addWarning("Route telegram "
                        + routeTelegramTotal.getRouteTelegramData().getNumber()
                        + " has later reconciliation report date");
            } else {
                shippingDocument.setReconciliationRouteTelegramMass(routeTelegramTotal.getAllocatedMass());
                shippingDocument.setReconciliationActualMass(routeTelegramTotal.getActualMass());
                shippingDocument.setReconciliationReportDate(routeTelegramTotal.getRouteTelegramData().getReportDate());

                shippingDocumentService.save(shippingDocument);

                status.addInfo("Route telegram "
                        + routeTelegramTotal.getRouteTelegramData().getNumber()
                        + " updated");
            }
        }

        List<String> duplicatedRows = routeTelegramTotal.getDtos()
                .stream()
                .collect(Collectors.groupingBy(RouteTelegramUniqueFields::new))
                .values()
                .stream()
                .filter(f -> f.size() > 1)
                .flatMap(Collection::stream)
                .map(UploadDocumentContentDto::getLineNumber)
                .filter(Objects::nonNull)
                .sorted()
                .map(String::valueOf)
                .toList();

        if (!duplicatedRows.isEmpty()) {
            List<String> existedMessages = messages.computeIfAbsent(MessageType.DUPLICATE_ROWS, k -> new ArrayList<>());
            existedMessages.addAll(duplicatedRows);
        }

        status.withStatus(UploadStatus.SUCCESS);
        status.withObject(shippingDocument);

        return status.build();
    }

    @Value
    private static class RouteTelegramUniqueFields {
        String reportDate;
        String producer;
        String routeTelegram;
        String routeTelegramDate;
        String receiptActNumber;
        String receiptActDate;
        String allocatedMass;
        String actualMass;
        String remain;

        RouteTelegramUniqueFields(RouteTelegramReconciliationDto dto) {
            this.reportDate = dto.getReportDate();
            this.producer = dto.getProducer();
            this.routeTelegram = dto.getRouteTelegram();
            this.routeTelegramDate = dto.getRouteTelegramDate();
            this.receiptActNumber = dto.getReceiptActNumber();
            this.receiptActDate = dto.getReceiptActDate();
            this.allocatedMass = dto.getAllocatedMass();
            this.actualMass = dto.getActualMass();
            this.remain = dto.getRemain();
        }
    }

    @Value
    private static class RouteTelegramData {
        LocalDate reportDate;
        String number;
        LocalDate date;
        Year shippingYear;
        CargoType cargoType;

        public RouteTelegramData(RouteTelegramReconciliationDto dto) {
            if (StringUtils.hasText(dto.getReportDate())) {
                this.reportDate = ConversionUtils.convertUploadedToDate(dto.getReportDate());
            } else {
                this.reportDate = null;
            }

            this.number = dto.getRouteTelegram();

            if (StringUtils.hasText(dto.getRouteTelegramDate())) {
                this.date = ConversionUtils.convertUploadedToDate(dto.getRouteTelegramDate());
            } else {
                this.date = null;
            }

            if (StringUtils.hasText(dto.getReceiptActDate())) {
                LocalDate receiptActDate = ConversionUtils.convertUploadedToDate(dto.getReceiptActDate());
                this.shippingYear = receiptActDate != null
                        ? Year.from(receiptActDate)
                        : null;
            } else {
                this.shippingYear = null;
            }

            if (StringUtils.hasText(dto.getCargoType())) {
                this.cargoType = CargoType.valueOf(dto.getCargoType());
            } else {
                this.cargoType = null;
            }
        }
    }

    @Getter
    private static class RouteTelegramTotal {
        RouteTelegramData routeTelegramData;
        BigDecimal allocatedMass;
        BigDecimal actualMass;
        BigDecimal remain;
        Collection<RouteTelegramReconciliationDto> dtos = new HashSet<>();

        void accumulate(RouteTelegramReconciliationDto dto) {
            routeTelegramData = new RouteTelegramData(dto);

            BigDecimal conversionRate = StringUtils.hasText(dto.getAllocatedMass())
                    ? THOUSAND
                    : BigDecimal.ONE.movePointLeft(3);

            BigDecimal allocatedMass = ConversionUtils.convertToBigDecimal(dto.getAllocatedMass())
                    .map(m -> m.multiply(conversionRate))
                    .orElse(null);
            BigDecimal actualMass = ConversionUtils.convertToBigDecimal(dto.getActualMass())
                    .map(m -> m.multiply(conversionRate))
                    .orElse(null);
            BigDecimal remain = ConversionUtils.convertToBigDecimal(dto.getRemain())
                    .map(m -> m.multiply(conversionRate))
                    .orElse(null);

            add(allocatedMass, actualMass, remain, List.of(dto));
        }

        RouteTelegramTotal combine(RouteTelegramTotal routeTelegramTotal) {
            add(routeTelegramTotal.getAllocatedMass(),
                    routeTelegramTotal.getActualMass(),
                    routeTelegramTotal.getRemain(),
                    routeTelegramTotal.getDtos());
            return this;
        }

        private void add(BigDecimal allocatedMass,
                         BigDecimal actualMass,
                         BigDecimal remain,
                         Collection<RouteTelegramReconciliationDto> dtos) {
            this.allocatedMass = sumOrNull(this.allocatedMass, allocatedMass);
            this.actualMass = sumOrNull(this.actualMass, actualMass);
            this.remain = sumOrNull(this.remain, remain);

            if (!CollectionUtils.isEmpty(dtos)) {
                this.dtos.addAll(dtos);
            }
        }

        private static BigDecimal sumOrNull(BigDecimal... amounts) {
            return Stream.of(amounts)
                    .filter(Objects::nonNull)
                    .reduce(BigDecimal::add)
                    .orElse(null);
        }
    }
}
