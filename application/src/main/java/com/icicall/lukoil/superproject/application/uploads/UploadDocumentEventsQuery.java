package com.icicall.lukoil.superproject.application.uploads;

import com.icicall.lukoil.superproject.common.uploads.SearchCriteria;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentEventDto;

import java.util.List;

public interface UploadDocumentEventsQuery {
    List<UploadDocumentEventDto> perform(SearchCriteria searchCriteria);
}
