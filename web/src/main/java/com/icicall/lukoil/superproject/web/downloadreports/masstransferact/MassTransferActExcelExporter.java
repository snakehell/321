package com.icicall.lukoil.superproject.web.downloadreports.masstransferact;

import com.icicall.ideal.portal.spring.web.export.excel.ExcelProcessor;
import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.downloadreports.masstransferact.MassTransferActPrintedForm;
import com.icicall.lukoil.superproject.common.web.enums.TransneftParticipation;
import com.icicall.lukoil.superproject.web.downloadreports.PrintedFormHelper;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.omnifaces.util.Faces;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.icicall.lukoil.superproject.common.utils.DateUtils.getDateFormatter;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class MassTransferActExcelExporter {

    private static final String MASS_TRANSFER_ACT_WITH_PARTICIPATION_TEMPLATE_PATH =
            "/META-INF/resources/exceltemplates/massTransferActTemplateWithParticipation.xlsx";
    private static final String MASS_TRANSFER_ACT_WITHOUT_PARTICIPATION_TEMPLATE_PATH =
            "/META-INF/resources/exceltemplates/massTransferActTemplateWithoutParticipation.xlsx";
    private static final String FILE_NAME_BUNDLE = "massTransferAct";

    PrintedFormHelper printedFormHelper;

    public void downloadReport(MassTransferActPrintedForm printedForm,
                               YearMonth month) throws IOException {
        Map<String, Object> data = new HashMap<>();
        data.put("report", printedForm);

        var templatePath = printedForm.getTransneftParticipation() == TransneftParticipation.WITH_PARTICIPATION
                ? MASS_TRANSFER_ACT_WITH_PARTICIPATION_TEMPLATE_PATH
                : MASS_TRANSFER_ACT_WITHOUT_PARTICIPATION_TEMPLATE_PATH;

        ExcelProcessor excelProcessor = new ExcelProcessor(templatePath);
        byte[] excelContent = excelProcessor.process(data);
        Faces.sendFile(excelContent, generateFileName(month), true);
    }

    private String generateFileName(YearMonth month) {
        val monthYearFormatter = getDateFormatter(DateUtils.DatePattern.MONTH_YEAR);

        String reportMonth = monthYearFormatter.format(month);
        String currentDate = PrintedFormHelper.getDateTimeFormatter().format(LocalDateTime.now());

        return printedFormHelper.generateFileName(FILE_NAME_BUNDLE, List.of(reportMonth, currentDate));
    }
}
