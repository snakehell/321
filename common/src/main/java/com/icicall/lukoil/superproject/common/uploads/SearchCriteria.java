package com.icicall.lukoil.superproject.common.uploads;

import lombok.Builder;
import lombok.Value;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Value
@Builder
public class SearchCriteria {
    String template;
    LocalDate uploadFrom;
    LocalDate uploadTo;
    LocalDate processedFrom;
    LocalDate processedTo;
    DataType dataType;
    List<UploadStatus> eventStatuses;
    String dataTemplate;
    UUID uploadConfigurationId;
    String userCompanyCode;
}
