package com.icicall.lukoil.superproject.application.downloadreports.excelutils;

import lombok.Getter;
import lombok.Setter;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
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
import org.springframework.util.StringUtils;

/**
 * Данная команда реализована для Транспортных заказов, но при желании может быть использована и в других местах.
 * Применяется только для горизонтально смерженных ячеек у которых тип в ячейке Строка.
 */
public class AutoRowHeightMergeCell extends AbstractCommand {
    protected static final String COMMAND_NAME = "autoRowHeightWithMergeCell";
    protected Area area;

    /**
     * Параметр определяет максимальное кол-во символов на строку.
     */
    @Getter
    @Setter
    protected String maxCharactersInLine;

    @Override
    public String getName() {
        return COMMAND_NAME;
    }

    @Override
    public Size applyAt(CellRef cellRef, Context context) {
        Size size = this.area.applyAt(cellRef, context);

        PoiTransformer transformer = (PoiTransformer) area.getTransformer();
        Workbook workbook = transformer.getWorkbook();
        Sheet sheet = workbook.getSheet(cellRef.getSheetName());
        Row row = sheet.getRow(cellRef.getRow());

        Cell cell = row.getCell(cellRef.getCol());
        cell.getCellStyle().setWrapText(true);

        if (cell.getCellType() != CellType.STRING || !StringUtils.hasText(cell.getStringCellValue())) {
            row.setHeight((short) -1);
            return size;
        }

        float calculatedHeight = (float) Math.ceil(
                cell.getStringCellValue().length() / Float.parseFloat(maxCharactersInLine))
                * row.getHeightInPoints();

        row.setHeightInPoints(calculatedHeight);

        return size;
    }

    @Override
    public Command addArea(Area area) {
        super.addArea(area);
        this.area = area;
        return this;
    }
}
