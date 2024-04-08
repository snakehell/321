package com.icicall.lukoil.superproject.common.uploads;

import lombok.Builder;
import lombok.Value;

import java.time.LocalDate;
import java.util.List;

@Value
@Builder
public class SearchCriteria {
    String template;
    LocalDate uploadFrom;
    LocalDate uploadTo;
    LocalDate processedFrom;
    LocalDate processedTo;
    DataType dataType;
    List<UploadDocumentEventStatus> eventStatuses;
    String dataTemplate;
}
