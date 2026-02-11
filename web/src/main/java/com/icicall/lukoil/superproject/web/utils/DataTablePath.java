package com.icicall.lukoil.superproject.web.utils;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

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
    TANKERLOADS("tankerloadsForm:tankerloadsWrapper:tankerloadsTable"),
    TRANSSHIPMENT_ACTS_PROCESSING(
            "transshipmentActsProcessingForm:transshipmentActsProcessingWrapper:uploadEventsTable"),
    RIVERLOADS("riverloadsForm:riverloadsWrapper:riverloadsTable"),
    PORT_SHIPMENTS("portShipmentsForm:portShipmentsWrapper:portShipmentsTable");

    String dataTableId;
}
