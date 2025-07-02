package com.icicall.lukoil.superproject.web.downloadreports.excelutils;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.jxls.area.Area;
import org.jxls.command.Command;
import org.jxls.command.MergeCellsCommand;
import org.jxls.common.CellRef;
import org.jxls.common.Context;
import org.jxls.common.Size;
import org.jxls.transform.poi.PoiTransformer;

public class MergeCellsAndFixStyleCommand extends MergeCellsCommand {
    public static final String COMMAND_NAME = "mergeCellsAndFixStyle";
    protected Area area;

    @Override
    public Size applyAt(CellRef cellRef, Context context) {
        Size size = super.applyAt(cellRef, context);
        PoiTransformer transformer = (PoiTransformer) area.getTransformer();

        Workbook workbook = transformer.getWorkbook();
        workbook.setMissingCellPolicy(Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
        Sheet sheet = workbook.getSheet(area.getAreaRef().getSheetName());

        int rows = size.getHeight();
        int columns = size.getWidth();

        int firstRowNumber = cellRef.getRow();
        int firstColumnNumber = cellRef.getCol();
        Row firstRow = sheet.getRow(firstRowNumber);
        Cell firstCell = firstRow.getCell(firstColumnNumber);
        CellStyle firstCellStyle = firstCell.getCellStyle();

        for (int rowNumber = firstRowNumber; rowNumber < firstRowNumber + rows; rowNumber++) {
            Row row = sheet.getRow(rowNumber);
            for (int columnNumber = firstColumnNumber; columnNumber < firstColumnNumber + columns; columnNumber++) {
                Cell cell = row.getCell(columnNumber);
                cell.setCellStyle(firstCellStyle);
            }
        }

        return size;
    }

    @Override
    public Command addArea(Area area) {
        if (super.getAreaList().size() >= 1) {
            throw new IllegalArgumentException("You can only add 1 area to 'mergeCells' command!");
        } else {
            this.area = area;
            return super.addArea(area);
        }
    }
}
