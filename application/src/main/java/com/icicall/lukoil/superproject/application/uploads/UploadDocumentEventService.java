package com.icicall.lukoil.superproject.application.uploads;

import com.icicall.lukoil.superproject.common.uploads.SearchCriteria;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentEventDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.UploadDocumentContentDto;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UploadDocumentEventService {

    UploadDocumentEventsQuery uploadDocumentEventsQuery;
    UploadDocumentContents uploadDocumentContents;
    UploadDocumentContentMapper uploadDocumentContentMapper;

    public List<UploadDocumentEventDto> getAll(SearchCriteria searchCriteria) {
        return uploadDocumentEventsQuery.perform(searchCriteria);
    }

    public List<? extends UploadDocumentContentDto> getFileContent(@NotNull UUID uploadDocumentEventId) {
        return uploadDocumentContents.getFileContent(uploadDocumentEventId)
                .stream()
                .map(uploadDocumentContentMapper::mapToDto)
                .collect(Collectors.toList());
    }
}
