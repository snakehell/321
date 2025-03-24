package com.icicall.lukoil.superproject.common.web.cargomovement;

import lombok.Value;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;
import java.util.function.Function;

@Value
public class ChildDocumentsReportDto implements Serializable {

    public ChildDocumentsReportDto(List<ChildDocumentDto> childDocuments) {
        this.childDocuments = childDocuments;
        minDocumentDate = getChildDocumentDate(childDocuments, list -> list.get(0));
        maxDocumentDate = getChildDocumentDate(childDocuments, list -> list.get(list.size() - 1));
    }

    List<ChildDocumentDto> childDocuments;
    LocalDate minDocumentDate;
    LocalDate maxDocumentDate;

    private LocalDate getChildDocumentDate(List<ChildDocumentDto> childDocuments,
                                           Function<List<ChildDocumentDto>, ChildDocumentDto> extractor) {

        return !childDocuments.isEmpty()
                ? extractor.apply(childDocuments).getDocumentDate()
                : null;
    }
}
