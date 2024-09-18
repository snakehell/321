package com.icicall.lukoil.superproject.application.uploads.transshipmentacts;

import com.icicall.lukoil.superproject.common.uploads.SearchCriteria;
import com.icicall.lukoil.superproject.common.uploads.transshipmentacts.TransshipmentActUploadEventDto;

import java.util.List;

public interface TransshipmentActUploadEventsQuery {
    List<TransshipmentActUploadEventDto> perform(SearchCriteria searchCriteria);
}
