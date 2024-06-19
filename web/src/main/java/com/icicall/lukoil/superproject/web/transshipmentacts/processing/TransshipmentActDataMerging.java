package com.icicall.lukoil.superproject.web.transshipmentacts.processing;

import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentActPosition;

import java.util.List;

public interface TransshipmentActDataMerging {
    void merge(UploadAct uploadAct,
               List<TransshipmentActPosition> preprocessedPositions,
               String userCompanyId,
               String userName);
}
