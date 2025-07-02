package com.icicall.lukoil.superproject.web.downloadreports.plannedorders;

import lombok.Builder;
import lombok.Value;
import org.apache.poi.ss.usermodel.IndexedColors;

@Value
@Builder
public class ExcelFontParameters {
    IndexedColors fontColor;
    String fontName;
    Short fontHeight;
    Boolean bold;
    Boolean italic;
    Integer startIndex;
    Integer endIndex;
}
