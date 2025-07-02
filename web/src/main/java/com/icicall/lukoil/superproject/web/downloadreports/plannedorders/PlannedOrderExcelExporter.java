package com.icicall.lukoil.superproject.web.downloadreports.plannedorders;

import com.icicall.lukoil.superproject.web.downloadreports.PrintedFormHelper;
import com.icicall.lukoil.superproject.web.downloadreports.excelutils.CopyStyleCommand;
import com.icicall.lukoil.superproject.web.downloadreports.excelutils.MergeCellsAndFixStyleCommand;
import com.icicall.lukoil.superproject.web.downloadreports.excelutils.RichTextCommand;
import com.icicall.lukoil.superproject.web.utils.ContractNamingHelper;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.jxls.builder.xls.XlsCommentAreaBuilder;
import org.omnifaces.util.Faces;
import org.springframework.stereotype.Component;
import processor.ExcelProcessor;

import javax.faces.view.ViewScoped;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlannedOrderExcelExporter {

    PrintedFormHelper printedFormHelper;
    ContractNamingHelper contractNamingHelper;

    public void downloadReport(@NonNull PlannedOrderPrintedForm printedForm) throws IOException {
        Map<String, Object> data = new HashMap<>();
        data.put("report", printedForm);
        data.put("contractNamingHelper", contractNamingHelper);

        ExcelProcessor excelProcessor = new ExcelProcessor(printedForm.getTemplatePath());
        XlsCommentAreaBuilder.addCommandMapping(CopyStyleCommand.COMMAND_NAME, CopyStyleCommand.class);
        XlsCommentAreaBuilder.addCommandMapping(MergeCellsAndFixStyleCommand.COMMAND_NAME,
                MergeCellsAndFixStyleCommand.class);
        XlsCommentAreaBuilder.addCommandMapping(RichTextCommand.COMMAND_NAME, RichTextCommand.class);
        excelProcessor.addSheetName(printedForm.getSheetName());
        excelProcessor.addPrintArea(0, printedForm.getTotalRowsCount(), printedForm.getTotalColumnsCount());
        byte[] excelContent = excelProcessor.process(data);
        Faces.sendFile(excelContent, generateFileName(printedForm), true);
    }

    private String generateFileName(@NonNull PlannedOrderPrintedForm printedForm) {
        return printedFormHelper.generateFileName(printedForm.getFileNameBundleKey(), printedForm.getFileNameParams());
    }
}
