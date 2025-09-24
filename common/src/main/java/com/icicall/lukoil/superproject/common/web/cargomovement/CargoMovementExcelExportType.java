package com.icicall.lukoil.superproject.common.web.cargomovement;


import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

@Getter
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public enum CargoMovementExcelExportType {
    DOCUMENTS(66,
            "/META-INF/resources/exceltemplates/cargoMovementCustomizableTemplateForDocuments.xlsx",
            "cargoMovementCustomizableDataRegisterDocumentsReport"),
    POSITIONS(69,
            "/META-INF/resources/exceltemplates/cargoMovementCustomizableTemplateForPositions.xlsx",
            "cargoMovementCustomizableDataRegisterPositionsReport");

    int excelColumnsCount;
    String templatePath;
    String fileNameBundle;
}
