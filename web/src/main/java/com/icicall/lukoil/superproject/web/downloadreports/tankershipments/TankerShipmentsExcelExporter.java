package com.icicall.lukoil.superproject.web.downloadreports.tankershipments;

import com.icicall.ideal.portal.spring.web.export.excel.ExcelProcessor;
import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.downloadreports.tankershipments.TankerShipmentsPrintedForm;
import com.icicall.lukoil.superproject.web.downloadreports.PrintedFormHelper;
import com.icicall.lukoil.superproject.web.downloadreports.excelutils.DrawBordersCommand;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jxls.builder.xls.XlsCommentAreaBuilder;
import org.omnifaces.util.Faces;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.icicall.lukoil.superproject.common.utils.DateUtils.getDateFormatter;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TankerShipmentsExcelExporter {
    private static final String TANKER_SHIPMENTS_TEMPLATE_PATH =
            "/META-INF/resources/exceltemplates/tankerShipmentsTemplate.xlsx";
    private static final String FILE_NAME_BUNDLE = "tankerShipments";

    PrintedFormHelper printedFormHelper;

    public void downloadReport(TankerShipmentsPrintedForm printedForm,
                               YearMonth sinceDate,
                               YearMonth tillDate) throws IOException {
        Map<String, Object> data = new HashMap<>();
        data.put("report", printedForm);

        XlsCommentAreaBuilder.addCommandMapping("drawBorders", DrawBordersCommand.class);

        ExcelProcessor excelProcessor = new ExcelProcessor(TANKER_SHIPMENTS_TEMPLATE_PATH);

        val defaultRowsCount = 6;
        val defaultColumnsCount = 7;

        val extendedRowsCount = printedForm.getTerminals().size()
                + printedForm.getTerminals()
                    .stream()
                    .mapToInt(TankerShipmentsPrintedForm.TerminalItem::getMergedRowsQuantityByHeight)
                    .sum();
        val extendedColumnsCount = (int) ChronoUnit.MONTHS.between(sinceDate, tillDate);

        excelProcessor.addPrintArea(0,
                defaultRowsCount + extendedRowsCount,
                defaultColumnsCount + extendedColumnsCount);

        byte[] excelContent = excelProcessor.process(data);
        Faces.sendFile(excelContent, generateFileName(sinceDate, tillDate), true);
    }

    private String generateFileName(YearMonth sinceDate, YearMonth tillDate) {
        val monthYearFormatter = getDateFormatter(DateUtils.DatePattern.MONTH_YEAR_FULL_WITH_UNDERSCORE);
        String since = monthYearFormatter.format(sinceDate);
        String till = monthYearFormatter.format(tillDate);

        String currentDate = PrintedFormHelper.getDateTimeFormatter().format(LocalDateTime.now());

        return printedFormHelper.generateFileName(FILE_NAME_BUNDLE, List.of(since, till, currentDate));
    }
}
