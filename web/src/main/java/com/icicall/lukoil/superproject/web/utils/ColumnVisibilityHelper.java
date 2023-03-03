package com.icicall.lukoil.superproject.web.utils;

import com.icicall.ideal.idealfaces.components.datatable.ColumnVisibilityController;
import lombok.NoArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;

@Component
@ViewScoped
@NoArgsConstructor
public class ColumnVisibilityHelper {

    private ColumnVisibilityController columnVisibilityController;

    @Autowired
    public ColumnVisibilityHelper(ColumnVisibilityController columnVisibilityController) {
        this.columnVisibilityController = columnVisibilityController;
    }

    public String getStyle(String columnId) {
        boolean hiddenColumn = !columnVisibilityController.isVisibleColumn(columnId);

        return getStyleForHiddenColumn(hiddenColumn);
    }

    public String getStyleColumn() {
        boolean hiddenColumn = !columnVisibilityController.isVisible();

        return getStyleForHiddenColumn(hiddenColumn);
    }

    private String getStyleForHiddenColumn(boolean hiddenColumn) {
        return hiddenColumn
                ? "ui-helper-hidden"
                : "";
    }
}
