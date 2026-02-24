package com.icicall.lukoil.superproject.application.history;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Value;
import org.hibernate.envers.RevisionType;

import java.time.LocalDate;
import java.util.List;

@Value
@AllArgsConstructor
@Builder
public class AudSearchCriteria {

    LocalDate dateFrom;
    LocalDate dateTo;
    String username;
    List<String> ids;
    RevisionType revisionType;
    String value;
    List<ObjectPropertyDto> objectsWithIds;
}
