package com.icicall.lukoil.superproject.upload.files.importer.routeteleramreconciliations;

import com.icicall.lukoil.superproject.application.shippingdocuments.ShippingDocumentService;
import com.icicall.lukoil.superproject.common.uploads.UploadResult;
import com.icicall.lukoil.superproject.common.uploads.UploadStatus;
import com.icicall.lukoil.superproject.common.uploads.filescontent.UploadDocumentContentDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.RouteTelegramReconciliationDto;
import com.icicall.lukoil.superproject.common.web.shippingdocuments.ShippingDocumentSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocument;
import com.icicall.lukoil.superproject.upload.files.importer.utils.ConversionUtils;
import com.icicall.lukoil.superproject.upload.files.importer.utils.ProcessingStatusUtils;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Value;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Year;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.icicall.lukoil.superproject.upload.files.importer.utils.ConversionUtils.THOUSAND;
import static java.util.stream.Collectors.groupingBy;

@Slf4j
@Component
@Transactional
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RouteTelegramReconciliationImporter {
    ShippingDocumentService shippingDocumentService;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public Collection<UploadResult<ShippingDocument>> doImport(Collection<RouteTelegramReconciliationDto> dtos) {
        Collector<RouteTelegramReconciliationDto, RouteTelegramTotal, RouteTelegramTotal> totalCollector =
                Collector.of(RouteTelegramTotal::new, RouteTelegramTotal::accumulate, RouteTelegramTotal::combine);

        return dtos.stream()
                .map(d -> {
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
                    UploadResult<ShippingDocument> status = process(v);
                    ProcessingStatusUtils.fillProcessingStatus(v.getDtos(), status);

                    return status;
                })
                .collect(Collectors.toList());
    }

    //TODO: refactor messages
    private UploadResult<ShippingDocument> process(RouteTelegramTotal routeTelegramTotal) {
        UploadResult.Builder<ShippingDocument> status = UploadResult.builder();

        ShippingDocumentSearchCriteria searchCriteria = ShippingDocumentSearchCriteria.builder()
                .routeTelegramDate(routeTelegramTotal.getRouteTelegramData().getDate())
                .routeTelegramNumber(routeTelegramTotal.getRouteTelegramData().getNumber())
                .routeTelegramPeriod(routeTelegramTotal.getRouteTelegramData().getShippingYear())
                .build();

        Optional<ShippingDocument> found = shippingDocumentService.find(searchCriteria);
        ShippingDocument shippingDocument = null;

        if (found.isEmpty()) {
            status.addWarning("Route telegram "
                    + routeTelegramTotal.getRouteTelegramData().getNumber()
                    + " not found");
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

        status.withStatus(UploadStatus.SUCCESS);
        status.withObject(shippingDocument);

        return status.build();
    }

    @Value
    private static class RouteTelegramData {
        LocalDate reportDate;
        String number;
        LocalDate date;
        Year shippingYear;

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
                LocalDate receiptActDate = ConversionUtils.convertUploadedToDate(dto.getRouteTelegramDate());
                this.shippingYear = receiptActDate != null
                        ? Year.from(receiptActDate)
                        : null;
            } else {
                this.shippingYear = null;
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
