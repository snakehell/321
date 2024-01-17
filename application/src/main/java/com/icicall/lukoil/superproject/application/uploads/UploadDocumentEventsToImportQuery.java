package com.icicall.lukoil.superproject.application.uploads;

import com.icicall.lukoil.superproject.common.uploads.DataType;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentEventDto;

import javax.validation.constraints.NotNull;
import java.util.Collection;
import java.util.List;

public interface UploadDocumentEventsToImportQuery {
    List<UploadDocumentEventDto> perform(@NotNull Collection<DataType> dataTypes);
}
