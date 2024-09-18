package com.icicall.lukoil.superproject.application.uploads;

import com.icicall.lukoil.superproject.common.uploads.stages.UploadDocumentStageType;
import com.icicall.lukoil.superproject.domain.main.uploads.stages.UploadDocumentStage;

import javax.validation.constraints.NotNull;
import java.util.Optional;
import java.util.UUID;

public interface UploadDocumentStages {

    Optional<UploadDocumentStage> find(@NotNull UUID uploadDocumentEventId, @NotNull UploadDocumentStageType type);

    UploadDocumentStage add(UploadDocumentStage uploadDocumentStage);
}
