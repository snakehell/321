package com.icicall.lukoil.superproject.web.downloadreports;

import com.icicall.ideal.portal.spring.web.export.excel.ExcelProcessor;
import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.cargomovement.ReportDataType;
import com.icicall.lukoil.superproject.common.web.cargomovement.printedform.CargoMovementPrintedForm;
import com.icicall.lukoil.superproject.common.web.cargomovement.printedform.CargoMovementPrintedFormPosition;
import com.icicall.lukoil.superproject.web.utils.UomLabelNamingHelper;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.omnifaces.util.Faces;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.ResourceBundle;

import static com.icicall.ideal.idealfaces.el.Functions.getEnumDescriptionFromBundle;
import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;
import static com.icicall.lukoil.superproject.web.utils.FormatUtils.getLocalizedYearMonth;
import static java.util.Comparator.naturalOrder;
import static java.util.Comparator.nullsLast;
import static java.util.Comparator.reverseOrder;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CargoMovementExcelExporter {
    private static final String TRANSSHIPMENT_ACT_TEMPLATE_PATH =
            "/META-INF/resources/exceltemplates/transshipmentActTemplate.xlsx";
    private static final String SHIPMENT_TEMPLATE_PATH =
            "/META-INF/resources/exceltemplates/shipmentTemplate.xlsx";
    private static final String FILE_NAME_BUNDLE = "cargoMovement";
    private static final DateTimeFormatter formatter = DateUtils.getDateFormatter();

    UomLabelNamingHelper uomLabelNamingHelper;
    ResourceBundle enumsBundle;
    PrintedFormHelper printedFormHelper;

    public void downloadReport(CargoMovementPrintedForm printedForm) throws IOException {
        printedForm.getPositions()
                .forEach(p -> {
                    p.setCargoTypeRu(getEnumDescriptionFromBundle(enumsBundle, p.getCargoType()));
                    p.setTransferStatusToLukoil(
                            extractField(p.getTransferStatus(), (s) -> getEnumDescriptionFromBundle(enumsBundle, s)));
                    p.setMeasurementSystem(uomLabelNamingHelper.getUomLabel(p.getUomCode()));
                    p.setDocumentDateStr(convertLocalDateToString(p.getDocumentDate()));
                    p.setShipmentDateStr(convertLocalDateToString(p.getShipmentDate()));
                    p.setPreviousActDateStr(convertLocalDateToString(p.getPreviousActDate()));

                    if (p.getPlanBatchDate() != null) {
                        YearMonth yearMonth = getPlanPatchShippingPeriod(p.getPlanBatchDate());
                        p.setPlanBatchShippingPeriod(getLocalizedYearMonth(yearMonth, new Locale("ru")));
                    }
                });

        printedForm.getPositions().sort(getPrintedFormPositionsComparator());

        Map<String, Object> data = new HashMap<>();
        data.put("report", printedForm);
        ExcelProcessor excelProcessor = printedForm.getReportDataType() == ReportDataType.SHIPMENT
                ? new ExcelProcessor(SHIPMENT_TEMPLATE_PATH)
                : new ExcelProcessor(TRANSSHIPMENT_ACT_TEMPLATE_PATH);
        byte[] excelContent = excelProcessor.process(data);
        Faces.sendFile(excelContent, generateFileName(printedForm), true);
        // При выгрузке большого отчета куча быстро заполняется и не всегда очищается, из-за чего вся система
        // может зависнуть или упасть (OutOfMemoryError), поэтому лучше чистить кучу сразу после выгрузки отчета.
        // Если кто-то будет копипастить этот кусок, дважды подумайте над необходимостью ручного вызова сборщика мусора
        System.gc();
    }

    private String generateFileName(CargoMovementPrintedForm printedForm) {
        DateTimeFormatter dateDashFormatter = DateUtils.getDateFormatter(DateUtils.DatePattern.DEFAULT_WITH_DASHES);
        String sinceDate = dateDashFormatter.format(printedForm.getSinceDate());
        String tillDate = dateDashFormatter.format(printedForm.getTillDate());
        String currentDate = PrintedFormHelper.getDateTimeFormatter().format(LocalDateTime.now());
        List<String> params = List.of(sinceDate, tillDate, currentDate);
        return printedFormHelper.generateFileName(FILE_NAME_BUNDLE, params);
    }

    private Comparator<CargoMovementPrintedFormPosition> getPrintedFormPositionsComparator() {
        return Comparator.comparing(CargoMovementPrintedFormPosition::getDocumentDate, nullsLast(reverseOrder()))
                .thenComparing(CargoMovementPrintedFormPosition::getShipmentCondition, nullsLast(naturalOrder()))
                .thenComparing(CargoMovementPrintedFormPosition::getDocumentType, nullsLast(naturalOrder()))
                .thenComparing(CargoMovementPrintedFormPosition::getDocumentNumber, nullsLast(reverseOrder()))
                .thenComparing(CargoMovementPrintedFormPosition::getShipmentDocumentNumber, nullsLast(naturalOrder()))
                .thenComparing(CargoMovementPrintedFormPosition::getVehicleNumber, nullsLast(naturalOrder()))
                .thenComparing(CargoMovementPrintedFormPosition::getPreviousActNumber, nullsLast(naturalOrder()))
                .thenComparing(CargoMovementPrintedFormPosition::getPlanBatchNumber, nullsLast(naturalOrder()));
    }

    private String convertLocalDateToString(LocalDate date) {
        return date == null
                ? null
                : formatter.format(date);
    }

    private YearMonth getPlanPatchShippingPeriod(LocalDate date) {
        return date == null
                ? null
                : YearMonth.from(date);
    }
}
