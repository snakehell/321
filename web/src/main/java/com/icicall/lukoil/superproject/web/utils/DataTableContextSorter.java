package com.icicall.lukoil.superproject.web.utils;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.primefaces.component.datatable.DataTable;
import org.primefaces.component.datatable.feature.DataTableFeatureKey;
import org.primefaces.component.datatable.feature.SortFeature;
import org.springframework.stereotype.Component;

import javax.faces.context.FacesContext;
import javax.faces.view.ViewScoped;
import java.util.List;
import java.util.function.Consumer;

@Component
@ViewScoped
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class DataTableContextSorter<T> {

    public void sort(DataTablePath path,
                     Consumer<List<T>> sorter,
                     List<T> items) {
        sort(path, sorter, items, true);
    }

    public void sort(DataTablePath path,
                     Consumer<List<T>> sorter,
                     List<T> items,
                     boolean viewIsCreated) {
        if (!viewIsCreated) {
            sorter.accept(items);
            return;
        }

        FacesContext facesContext = FacesContext.getCurrentInstance();
        DataTable dataTable = (DataTable) facesContext.getViewRoot()
                .findComponent(path.getDataTableId());

        if (dataTable.getActiveSortMeta().isEmpty()) {
            sorter.accept(items);
            return;
        }
        SortFeature sortFeature = (SortFeature) dataTable.getFeature(DataTableFeatureKey.SORT);
        sortFeature.sort(facesContext, dataTable);
    }

    @AllArgsConstructor(access = AccessLevel.PRIVATE)
    @FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
    @Getter
    public enum DataTablePath {
        CARGO_MOVEMENT("cargoMovementForm:cargoMovementWrapper:cargoMovementTable"),
        EXTERNAL_ENCODING_DICTIONARY("externalEncodingDictionariesForm:"
                + "externalEncodingDictionariesWrapper:"
                + "externalEncodingDictionaryTable"),
        FILES_LOADING("filesLoadingForm:filesLoadingWrapper:filesLoadingTable"),
        INVENTORIES("inventoriesForm:inventoriesWrapper:inventoriesTable"),
        PLAN_BATCHES("planBatchesForm:planBatchesWrapper:planBatchesTable"),
        TANKERLOADS("tankerloadsForm:tankerloadsWrapper:tankerloadsTable");

        String dataTableId;
    }
}
