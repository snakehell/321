package com.icicall.lukoil.superproject.web.downloadreports.excelutils;

import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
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

/**
 * Класс описывает команду, которая позволяет нарисовать границы ячеек в зоне до ячейки, указной в lastCell.
 * Может использоваться вместе с командой jx:mergeCells, в результате которой часть границ ячеек может пропасть.
 * TODO: (скопирована из ltsm) перенести в Excel Processor.
 */
public class DrawBordersCommand extends AbstractCommand {
    protected static final String COMMAND_NAME = "drawBorders";
    protected Area area;

    @Override
    public String getName() {
        return COMMAND_NAME;
    }

    @Override
    public Size applyAt(CellRef cellRef, Context context) {
        Size size = area.applyAt(cellRef, context);
        PoiTransformer transformer = (PoiTransformer) area.getTransformer();

        Workbook workbook = transformer.getWorkbook();
        workbook.setMissingCellPolicy(Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
        Sheet sheet = workbook.getSheet(area.getAreaRef().getSheetName());

        int rows = size.getHeight();
        int columns = size.getWidth();
        size.setHeight(1);

        CellRef firstCellRef = area.getStartCellRef();

        int firstRow = cellRef.getRow();
        int firstColumn = cellRef.getCol();

        if (cellRef.equals(firstCellRef)) {
            for (int rowNumber = firstRow; rowNumber < firstRow + rows; rowNumber++) {
                Row row = sheet.getRow(rowNumber);
                for (int columnNumber = firstColumn; columnNumber < firstColumn + columns; columnNumber++) {
                    Cell cell = row.getCell(columnNumber);
                    CellStyle style = cell.getCellStyle();
                    CellStyle newStyle = workbook.createCellStyle();
                    newStyle.cloneStyleFrom(style);
                    newStyle.setBorderLeft(BorderStyle.THIN);
                    newStyle.setBorderRight(BorderStyle.THIN);
                    newStyle.setBorderTop(BorderStyle.THIN);
                    newStyle.setBorderBottom(BorderStyle.THIN);
                    cell.setCellStyle(newStyle);
                }
            }
            return size;
        }

        Row firstAreaRow = sheet.getRow(area.getStartCellRef().getRow());
        for (int rowNumber = firstRow; rowNumber < firstRow + rows; rowNumber++) {
            Row row = sheet.getRow(rowNumber);
            for (int columnNumber = firstColumn; columnNumber < firstColumn + columns; columnNumber++) {
                Cell cell = row.getCell(columnNumber);
                Cell firstRowCell = firstAreaRow.getCell(columnNumber);
                cell.setCellStyle(firstRowCell.getCellStyle());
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
