package com.icicall.lukoil.superproject.web.transshipmentacts.processing.uploads;

import java.util.List;

interface TransshipmentActDataMerging {
    void merge(UploadAct uploadAct,
               UploadActsDestinationPointValidator destinationPointValidator,
               ShipmentsHandler shipmentsHandler,
               List<PreprocessedPositionWrapper> preprocessedPositions,
               String userCompanyId,
               String userName);
}
