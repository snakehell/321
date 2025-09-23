package com.icicall.lukoil.superproject.web.downloadreports.riverloads;

import com.icicall.lukoil.superproject.common.web.riverloads.RiverloadPrintedForm;
import com.icicall.lukoil.superproject.web.downloadreports.PrintedFormHelper;
import com.icicall.lukoil.superproject.web.downloadreports.excelutils.CopyStyleCommand;
import com.icicall.lukoil.superproject.web.downloadreports.excelutils.MergeCellsAndFixStyleCommand;
import com.icicall.lukoil.superproject.web.utils.EnumsNamingHelper;
import com.icicall.lukoil.superproject.web.utils.FormatUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.jxls.builder.xls.XlsCommentAreaBuilder;
import org.omnifaces.util.Faces;
import org.springframework.stereotype.Component;
import processor.ExcelProcessor;

import javax.faces.view.ViewScoped;
import java.io.IOException;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import static com.icicall.lukoil.superproject.web.downloadreports.PrintedFormHelper.getFormattedDate;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RiverloadsExcelExporter {

    private static final String RIVERLOADS_TEMPLATE_PATH =
            "/META-INF/resources/exceltemplates/riverloadsTemplate.xlsx";

    private static final String FILE_NAME_BUNDLE = "riverloadsReport";

    final PrintedFormHelper printedFormHelper;
    final EnumsNamingHelper enumsNamingHelper;

    public void downloadReport(List<RiverloadPrintedForm> report, List<YearMonth> shippingDates) throws IOException {
        Map<String, Object> data = new HashMap<>();

        data.put("report", report);
        data.put("enumsNamingHelper", enumsNamingHelper);

        ExcelProcessor excelProcessor = new ExcelProcessor(RIVERLOADS_TEMPLATE_PATH);
        XlsCommentAreaBuilder.addCommandMapping(CopyStyleCommand.COMMAND_NAME, CopyStyleCommand.class);
        XlsCommentAreaBuilder.addCommandMapping(MergeCellsAndFixStyleCommand.COMMAND_NAME,
                MergeCellsAndFixStyleCommand.class);

        byte[] excelContent = excelProcessor.process(data);

        Faces.sendFile(excelContent, generateFileName(shippingDates), true);
    }

    private String generateFileName(List<YearMonth> shippingPeriod) {
        String shippingDate;
        Locale locale = new Locale("ru");

        if (shippingPeriod.size() < 2) {
            shippingDate = FormatUtils.getLocalizedYearMonth(shippingPeriod.get(0), locale);
        } else {
            shippingDate = printedFormHelper.getLocalizedIntervalYearMonth(shippingPeriod.get(0), shippingPeriod.get(1),
                    locale);
        }

        return printedFormHelper.generateFileName(FILE_NAME_BUNDLE, List.of(shippingDate, getFormattedDate()));
    }
}
