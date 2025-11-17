package com.icicall.lukoil.superproject.web.downloadreports.loadinginstructions;

import com.icicall.lukoil.superproject.web.downloadreports.PrintedFormHelper;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.omnifaces.util.Faces;
import org.springframework.stereotype.Component;
import processor.ExcelProcessor;

import javax.faces.view.ViewScoped;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@ViewScoped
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

        Faces.sendFile(excelContent, generateFileName(printedForm), true);
    }

    private String generateFileName(LoadingInstructionPrintedForm printedForm) {
        List<String> params = new ArrayList<>();
        params.add(printedForm.getMonthNumber());
        params.add(printedForm.getTankerloadDatesPeriod());
        params.add(printedForm.getVesselEn().toUpperCase());
        params.add(printedForm.getInstr());

        return printedFormHelper.generateFileName(FILE_NAME_BUNDLE, params);
    }
}
