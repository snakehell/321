package com.icicall.lukoil.superproject.web.transshipmentacts.processing.uploads;

import java.util.List;

public interface TransshipmentActDataMerging {
    void merge(UploadAct uploadAct,
               List<PreprocessedPositionWrapper> preprocessedPositions,
               String userCompanyId,
               String userName);
}
