package com.icicall.lukoil.superproject.common.web.cargomovement;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;

@Data
@Builder
public class ChildDocumentsReportDto {
    String documentsInfo;
    LocalDate minDocumentDate;
    LocalDate maxDocumentDate;
}
