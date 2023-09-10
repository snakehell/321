package com.icicall.lukoil.superproject.web.downloadreports.loadinginstructions;

import com.icicall.ideal.portal.spring.web.export.excel.ExcelProcessor;
import com.icicall.lukoil.superproject.web.downloadreports.PrintedFormHelper;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.omnifaces.util.Faces;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class LoadingInstructionExcelExporter {
    static final String LOADING_INSTRUCTION_TEMPLATE_PATH =
            "/META-INF/resources/exceltemplates/loadingInstructionTemplate.xlsx";
    static final String FILE_NAME_BUNDLE = "loadingInstruction";

    final PrintedFormHelper printedFormHelper;

    public void downloadReport(LoadingInstructionPrintedForm printedForm) throws IOException {
        Map<String, Object> data = new HashMap<>();

        data.put("report", printedForm);

        ExcelProcessor excelProcessor = new ExcelProcessor(LOADING_INSTRUCTION_TEMPLATE_PATH);

        byte[] excelContent = excelProcessor.process(data);

        Faces.sendFile(excelContent, generateFileName(printedForm, FILE_NAME_BUNDLE), true);
    }

    public String generateFileName(LoadingInstructionPrintedForm printedForm, String fileName) {
        String currentDate = PrintedFormHelper.getDateTimeFormatter().format(LocalDateTime.now());

        return printedFormHelper.generateFileName(fileName, currentDate);
    }
}
