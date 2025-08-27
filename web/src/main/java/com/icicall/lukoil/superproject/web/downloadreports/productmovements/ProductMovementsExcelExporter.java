package com.icicall.lukoil.superproject.web.downloadreports.productmovements;

import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.downloadreports.productmovements.ProductMovementsPrintedForm;
import com.icicall.lukoil.superproject.web.downloadreports.PrintedFormHelper;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.omnifaces.util.Faces;
import org.springframework.stereotype.Component;
import processor.ExcelProcessor;

import javax.faces.view.ViewScoped;
import java.io.IOException;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.icicall.lukoil.superproject.common.utils.DateUtils.getDateFormatter;
import static com.icicall.lukoil.superproject.web.downloadreports.PrintedFormHelper.getFormattedDate;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ProductMovementsExcelExporter {
    private static final String PRODUCT_MOVEMENTS_TEMPLATE_PATH =
            "/META-INF/resources/exceltemplates/productMovementsTemplate.xlsx";
    private static final String FILE_NAME_BUNDLE = "productMovements";

    PrintedFormHelper printedFormHelper;

    public void downloadReport(ProductMovementsPrintedForm printedForm) throws IOException {
        Map<String, Object> data = new HashMap<>();
        data.put("report", printedForm);
        ExcelProcessor excelProcessor = new ExcelProcessor(PRODUCT_MOVEMENTS_TEMPLATE_PATH);
        byte[] excelContent = excelProcessor.process(data);
        Faces.sendFile(excelContent, generateFileName(printedForm), true);
    }

    private String generateFileName(ProductMovementsPrintedForm printedForm) {
        String formattedMonth = getDateFormatter(DateUtils.DatePattern.MONTH_YEAR_FULL)
                .format(printedForm.getMonth().toInstant().atZone(ZoneId.systemDefault()));
        String currentDate = getFormattedDate(printedForm.getCreationTime());

        return printedFormHelper.generateFileName(FILE_NAME_BUNDLE, List.of(formattedMonth, currentDate));
    }
}
