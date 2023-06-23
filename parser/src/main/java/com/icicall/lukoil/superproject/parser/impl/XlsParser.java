package com.icicall.lukoil.superproject.parser.impl;

import com.icicall.lukoil.superproject.parser.FileType;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Workbook;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class XlsParser extends ExcelPoiParser {

    @Override
    public FileType processedFileType() {
        return FileType.XLS;
    }

    @Override
    protected Workbook getWorkbook(InputStream is) throws IOException {
        return new HSSFWorkbook(is);
    }
}
