package com.icicall.lukoil.superproject.application.uploads;

import com.icicall.lukoil.superproject.common.uploads.stages.UploadDocumentStageDto;
import com.icicall.lukoil.superproject.domain.main.uploads.stages.UploadDocumentStage;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.validation.constraints.NotNull;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UploadDocumentStageService {
    UploadDocumentStages uploadDocumentStages;
    UploadDocumentObjectsMapper mapper;

    @Transactional
    public <T> void ensure(UploadDocumentStageDto<T> uploadDocumentStage, @NotNull UUID uploadDocumentEventId) {
        UploadDocumentStage entity = uploadDocumentStages.find(uploadDocumentEventId, uploadDocumentStage.getType())
                .orElseGet(() -> createFor(uploadDocumentEventId));
        mapper.mapToEntity(uploadDocumentStage, entity);
        uploadDocumentStages.add(entity);
    }

    private UploadDocumentStage createFor(@NotNull UUID uploadDocumentEventId) {
        UploadDocumentStage uploadDocumentStage = new UploadDocumentStage();
        uploadDocumentStage.setUploadDocumentEventId(uploadDocumentEventId);

        return uploadDocumentStage;
    }
}
