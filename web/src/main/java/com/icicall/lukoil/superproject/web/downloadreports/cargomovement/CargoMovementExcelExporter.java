package com.icicall.lukoil.superproject.web.downloadreports.cargomovement;

import com.icicall.ideal.portal.spring.web.layout.LocaleController;
import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.cargomovement.printedform.CargoMovementPrintedForm;
import com.icicall.lukoil.superproject.common.web.cargomovement.printedform.CargoMovementPrintedFormPosition;
import com.icicall.lukoil.superproject.common.web.planbatches.SubsoilTractVolumeWithLicenceInfo;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadData;
import com.icicall.lukoil.superproject.common.web.utils.TankerloadNamingUtils;
import com.icicall.lukoil.superproject.web.cargomovement.LocalizedNamesFormatter;
import com.icicall.lukoil.superproject.web.downloadreports.PrintedFormHelper;
import com.icicall.lukoil.superproject.web.utils.ChildDocumentNamingHelper;
import com.icicall.lukoil.superproject.web.utils.DocumentInfoNamingHelper;
import com.icicall.lukoil.superproject.web.utils.EnumsNamingHelper;
import com.icicall.lukoil.superproject.web.utils.InventoryPositionNamingHelper;
import com.icicall.lukoil.superproject.web.utils.MassComparisonNamingHelper;
import com.icicall.lukoil.superproject.web.utils.PlanBatchNamingHelper;
import com.icicall.lukoil.superproject.web.utils.ShippingDocumentNamingHelper;
import com.icicall.lukoil.superproject.web.utils.SubsoilTractNamingHelper;
import com.icicall.lukoil.superproject.web.utils.UomLabelNamingHelper;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.omnifaces.util.Faces;
import org.springframework.stereotype.Component;
import processor.ExcelProcessor;

import javax.faces.view.ViewScoped;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.function.Function;

import static com.icicall.lukoil.superproject.web.downloadreports.PrintedFormHelper.getFormattedDate;
import static java.util.Comparator.naturalOrder;
import static java.util.Comparator.nullsLast;
import static java.util.Comparator.reverseOrder;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CargoMovementExcelExporter {
    private static final String CARGO_MOVEMENT_TEMPLATE_PATH =
            "/META-INF/resources/exceltemplates/cargoMovementTemplate.xlsx";
    private static final String FILE_NAME_BUNDLE = "cargoMovementExtendedDataRegisterReport";

    UomLabelNamingHelper uomLabelNamingHelper;
    SubsoilTractNamingHelper subsoilTractNamingHelper;
    InventoryPositionNamingHelper inventoryPositionNamingHelper;
    PrintedFormHelper printedFormHelper;
    ChildDocumentNamingHelper childDocumentNamingHelper;
    PlanBatchNamingHelper planBatchNamingHelper;
    ShippingDocumentNamingHelper shippingDocumentNamingHelper;
    MassComparisonNamingHelper massComparisonNamingHelper;
    EnumsNamingHelper enumsNamingHelper;
    LocalizedNamesFormatter localizedNamesFormatter;
    ResourceBundle cargoMovementBundle;
    LocaleController localeController;
    DocumentInfoNamingHelper documentInfoNamingHelper;

    public void downloadReport(CargoMovementPrintedForm printedForm) throws IOException {
        downloadReport(printedForm,
                CARGO_MOVEMENT_TEMPLATE_PATH,
                FILE_NAME_BUNDLE,
                Collections.emptyList(),
                printedForm.getColumnsCount());
    }

    public void downloadReport(CargoMovementPrintedForm printedForm,
                               String templatePath,
                               String fileNameBundle,
                               List<Integer> excludedColumns,
                               Integer columnsCount) throws IOException {

        printedForm.getPositions().sort(getPrintedFormPositionsComparator());

        Map<String, Object> data = new HashMap<>();
        data.put("report", printedForm);
        data.put("tankerloadNamingHelper", (Function<TankerloadData, String>) this::convertTankerloadDataToString);
        data.put("subsoilTractNamingHelper",
                (Function<List<SubsoilTractVolumeWithLicenceInfo>, String>)
                        this::convertSubsoilTractsToString);
        data.put("excludedColumnIndexes", excludedColumns);
        data.put("childDocumentNamingHelper", childDocumentNamingHelper);
        data.put("inventoryPositionNamingHelper", inventoryPositionNamingHelper);
        data.put("planBatchNamingHelper", planBatchNamingHelper);
        data.put("shippingDocumentNamingHelper", shippingDocumentNamingHelper);
        data.put("massComparisonNamingHelper", massComparisonNamingHelper);
        data.put("enumsNamingHelper", enumsNamingHelper);
        data.put("uomLabelNamingHelper", uomLabelNamingHelper);
        data.put("localizedNamesFormatter", localizedNamesFormatter);
        data.put("cargoMovementBundle", cargoMovementBundle);
        data.put("localeController", localeController);
        data.put("documentInfoNamingHelper", documentInfoNamingHelper);

        ExcelProcessor excelProcessor = new ExcelProcessor(templatePath);
        excelProcessor.addPrintArea(0, printedForm.getRowsCount(), columnsCount - excludedColumns.size());

        byte[] excelContent = excelProcessor.process(data);
        Faces.sendFile(excelContent, generateFileName(printedForm, fileNameBundle), true);
        // При выгрузке большого отчета куча быстро заполняется и не всегда очищается, из-за чего вся система
        // может зависнуть или упасть (OutOfMemoryError), поэтому лучше чистить кучу сразу после выгрузки отчета.
        // Если кто-то будет копипастить этот кусок, дважды подумайте над необходимостью ручного вызова сборщика мусора
        System.gc();
    }

    private String generateFileName(CargoMovementPrintedForm printedForm, String fileNameBundle) {
        DateTimeFormatter dateDashFormatter = DateUtils.getDateFormatter(DateUtils.DatePattern.DEFAULT_WITH_DASHES);
        String sinceDate = dateDashFormatter.format(printedForm.getSinceDate());
        String tillDate = dateDashFormatter.format(printedForm.getTillDate());
        List<String> params = List.of(sinceDate, tillDate, getFormattedDate());
        return printedFormHelper.generateFileName(fileNameBundle, params);
    }

    private Comparator<CargoMovementPrintedFormPosition> getPrintedFormPositionsComparator() {
        return Comparator.comparing(CargoMovementPrintedFormPosition::getDocumentDate, nullsLast(reverseOrder()))
                .thenComparing(CargoMovementPrintedFormPosition::getShipmentCondition, nullsLast(naturalOrder()))
                .thenComparing(CargoMovementPrintedFormPosition::getDocumentType, nullsLast(naturalOrder()))
                .thenComparing(CargoMovementPrintedFormPosition::getDocumentNumber, nullsLast(reverseOrder()))
                .thenComparing(CargoMovementPrintedFormPosition::getCargoMovementId, nullsLast(reverseOrder()))
                .thenComparing(CargoMovementPrintedFormPosition::getShipmentDocumentNumber, nullsLast(naturalOrder()))
                .thenComparing(CargoMovementPrintedFormPosition::getVehicleNumber, nullsLast(naturalOrder()))
                .thenComparing(CargoMovementPrintedFormPosition::getPreviousActNumber, nullsLast(naturalOrder()))
                .thenComparing(CargoMovementPrintedFormPosition::getPlanBatchNumber, nullsLast(naturalOrder()));
    }

    private String convertTankerloadDataToString(TankerloadData tankerloadData) {
        return TankerloadNamingUtils.buildTankerloadName(tankerloadData);
    }

    private String convertSubsoilTractsToString(
            List<SubsoilTractVolumeWithLicenceInfo> subsoilTracts) {
        return subsoilTractNamingHelper.formatSubsoilTractWithLicence(subsoilTracts);
    }
}
