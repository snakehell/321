package com.icicall.lukoil.superproject.web.utils;

import com.icicall.ideal.idealfaces.components.datatable.ColumnOrderController;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.primefaces.component.column.Column;
import org.primefaces.component.datatable.DataTable;
import org.primefaces.component.datatable.feature.DataTableFeatureKey;
import org.primefaces.component.datatable.feature.SortFeature;
import org.springframework.stereotype.Component;

import javax.faces.context.FacesContext;
import javax.faces.view.ViewScoped;
import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Collectors;

@Component
@ViewScoped
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class DataTableContextSorter {
    ColumnOrderController columnOrderController;

    public <T> void sort(DataTablePath path, Consumer<List<T>> sorter, List<T> items, boolean viewIsCreated) {
        if (!viewIsCreated) {
            sorter.accept(items);
            return;
        }

        FacesContext facesContext = FacesContext.getCurrentInstance();
        DataTable dataTable = (DataTable) facesContext.getViewRoot()
                .findComponent(path.getDataTableId());

        arrangeColumns(dataTable);

        if (dataTable.getActiveSortMeta().isEmpty()) {
            sorter.accept(items);
            return;
        }
        SortFeature sortFeature = (SortFeature) dataTable.getFeature(DataTableFeatureKey.SORT);
        sortFeature.sort(facesContext, dataTable);
    }

    /**
     * Необходимо для корректного отображения столбцов в таблице с неотображаемыми столбцами (rendered=false).
     */
    private void arrangeColumns(@NonNull DataTable dataTable) {
        if (dataTable.isDraggableColumns()) {
            dataTable.setColumns(dataTable.getColumns().stream()
                    .sorted(Comparator.comparing(c -> columnOrderController.getColumnNumber(((Column) c).getId())))
                    .collect(Collectors.toList()));
        }
    }
}
