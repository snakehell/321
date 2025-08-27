package com.icicall.lukoil.superproject.web.downloadreports.contractenforcement;

import com.icicall.lukoil.superproject.common.web.downloadreports.contractenforcement.ContractEnforcementPrintedForm;
import com.icicall.lukoil.superproject.web.downloadreports.PrintedFormHelper;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.omnifaces.util.Faces;
import org.springframework.stereotype.Component;
import processor.ExcelProcessor;

import javax.faces.view.ViewScoped;
import java.io.IOException;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.icicall.lukoil.superproject.common.utils.DateUtils.convertToNominativeCase;
import static com.icicall.lukoil.superproject.web.downloadreports.PrintedFormHelper.getFormattedDate;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ContractEnforcementExcelExporter {
    private static final String CONTRACT_ENFORCEMENT_TEMPLATE_PATH =
            "/META-INF/resources/exceltemplates/contractEnforcementTemplate.xlsx";
    private static final String FILE_NAME_BUNDLE = "contractEnforcement";

    PrintedFormHelper printedFormHelper;

    public void downloadReport(ContractEnforcementPrintedForm printedForm, YearMonth period) throws IOException {
        Map<String, Object> data = new HashMap<>();
        data.put("report", printedForm);
        ExcelProcessor excelProcessor = new ExcelProcessor(CONTRACT_ENFORCEMENT_TEMPLATE_PATH);
        excelProcessor.addPrintArea(0, printedForm.getRowsCount(), printedForm.getColumnsCount());
        byte[] excelContent = excelProcessor.process(data);
        Faces.sendFile(excelContent, generateFileName(period), true);
    }

    private String generateFileName(YearMonth period) {
        String month = convertToNominativeCase(period, "_");

        return printedFormHelper.generateFileName(FILE_NAME_BUNDLE, List.of(month, getFormattedDate()));
    }
}
