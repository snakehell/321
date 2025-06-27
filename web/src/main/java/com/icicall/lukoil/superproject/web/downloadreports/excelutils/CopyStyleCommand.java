package com.icicall.lukoil.superproject.web.downloadreports.excelutils;

import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import lombok.Getter;
import lombok.Setter;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.jxls.area.Area;
import org.jxls.command.AbstractCommand;
import org.jxls.command.Command;
import org.jxls.common.CellRef;
import org.jxls.common.Context;
import org.jxls.common.Size;
import org.jxls.transform.poi.PoiTransformer;
import org.jxls.util.Util;

/**
 * Команда для копирования стиля ячейки из указанного источника в текущую ячейку шаблона.
 *
 * <p>Параметры:
 * <ul>
 *     <li>{@link #condition} —  булево выражение, определяющее нужно ли выполнять копирование;</li>
 *     <li>{@link #sourceSheetName} — имя листа с исходной ячейкой (необязательно);</li>
 *     <li>{@link #sourceCell} — адрес ячейки-источника (например, "A1").</li>
 * </ul>
 *
 * <p>Если имя листа не задано, источник берётся с того же листа, что и целевая ячейка.
 */
public class CopyStyleCommand extends AbstractCommand {

    public static final String COMMAND_NAME = "copyStyle";

    private Area area;
    @Getter
    @Setter
    private String condition;
    @Getter
    @Setter
    private String sourceCell;
    @Getter
    @Setter
    private String sourceSheetName;

    @Override
    public String getName() {
        return COMMAND_NAME;
    }

    @Override
    public Size applyAt(CellRef cellRef, Context context) {
        Size size = this.area.applyAt(cellRef, context);
        PoiTransformer transformer = (PoiTransformer) area.getTransformer();
        Sheet sheet = transformer.getWorkbook().getSheet(cellRef.getSheetName());

        Boolean shouldCopy = Util.isConditionTrue(getTransformationConfig().getExpressionEvaluator(),
                condition,
                context);

        if (Boolean.TRUE.equals(shouldCopy)) {
            Sheet sourceSheet = !StringUtils.isBlank(sourceSheetName)
                    ? transformer.getWorkbook().getSheet(sourceSheetName)
                    : sheet;

            CellRef sourceRef = new CellRef(sourceCell);
            Row sourceRow = sourceSheet.getRow(sourceRef.getRow());
            Row targetRow = sheet.getRow(cellRef.getRow());

            Cell source = sourceRow.getCell(sourceRef.getCol());
            Cell target = targetRow.getCell(cellRef.getCol());

            if (source != null && target != null) {
                CellStyle sourceStyle = source.getCellStyle();
                CellStyle targetStyle = transformer.getWorkbook().createCellStyle();
                targetStyle.cloneStyleFrom(sourceStyle);
                target.setCellStyle(targetStyle);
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
