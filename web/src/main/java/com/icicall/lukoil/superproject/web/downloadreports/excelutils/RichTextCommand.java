package com.icicall.lukoil.superproject.web.downloadreports.excelutils;

import com.icicall.lukoil.superproject.web.downloadreports.plannedorders.ExcelFontParameters;
import lombok.Getter;
import lombok.Setter;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.jxls.area.Area;
import org.jxls.command.AbstractCommand;
import org.jxls.command.Command;
import org.jxls.common.CellRef;
import org.jxls.common.Context;
import org.jxls.common.Size;
import org.jxls.transform.poi.PoiTransformer;
import org.jxls.util.Util;

import java.util.Collection;

/**
 * Команда для сохранения RichText форматирования в ячейках при обработке шаблона JXLS.
 */
public class RichTextCommand extends AbstractCommand {
    public static final String COMMAND_NAME = "richText";

    private Area area;
    @Getter
    @Setter
    private String excelFontParameters;

    @Override
    public String getName() {
        return COMMAND_NAME;
    }

    @Override
    public Size applyAt(CellRef cellRef, Context context) {
        Size size = this.area.applyAt(cellRef, context);

        if (excelFontParameters != null) {
            PoiTransformer transformer = (PoiTransformer) area.getTransformer();
            Workbook workbook = transformer.getWorkbook();
            Sheet sheet = workbook.getSheet(area.getAreaRef().getSheetName());
            Row row = sheet.getRow(cellRef.getRow());
            Cell cell = row.getCell(cellRef.getCol());
            if (cell != null) {
                CellStyle style = cell.getCellStyle();
                Font existingFont = workbook.getFontAt(style.getFontIndex());

                Collection<ExcelFontParameters> parameters =
                        (Collection<ExcelFontParameters>) Util.transformToCollectionObject(
                                getTransformationConfig().getExpressionEvaluator(), excelFontParameters, context);

                for (ExcelFontParameters excelFontParameters : parameters) {
                    Font font = workbook.createFont();

                    if (excelFontParameters.getFontColor() != null) {
                        font.setColor(excelFontParameters.getFontColor().getIndex());
                    } else {
                        font.setColor(existingFont.getColor());
                    }

                    if (excelFontParameters.getFontHeight() != null) {
                        font.setFontHeightInPoints(excelFontParameters.getFontHeight());
                    } else {
                        font.setFontHeightInPoints(existingFont.getFontHeightInPoints());
                    }

                    if (excelFontParameters.getFontName() != null) {
                        font.setFontName(excelFontParameters.getFontName());
                    } else {
                        font.setFontName(existingFont.getFontName());
                    }

                    if (excelFontParameters.getBold() != null) {
                        font.setBold(excelFontParameters.getBold());
                    } else {
                        font.setBold(existingFont.getBold());
                    }

                    if (excelFontParameters.getItalic() != null) {
                        font.setItalic(excelFontParameters.getItalic());
                    } else {
                        font.setItalic(existingFont.getItalic());
                    }

                    cell.getRichStringCellValue().applyFont(
                            excelFontParameters.getStartIndex(), excelFontParameters.getEndIndex(), font);
                }
            }
        }

        return size;
    }

    @Override
    public Command addArea(Area area) {
        super.addArea(area);
        this.area = area;
        return this;
    }
}
