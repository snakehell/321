package com.icicall.lukoil.superproject.parser;

import com.icicall.lukoil.superproject.common.uploads.filescontent.UploadDocumentContentDto;

import java.util.Collection;
import java.util.List;

public interface Parser {

    FileType processedFileType();

    <T extends UploadDocumentContentDto> Result<T> parse(
            byte[] content, Collection<UploadConfigurationDto<T>> uploadConfigurations);

    default <T extends UploadDocumentContentDto> Result<T> parse(
            byte[] content, UploadConfigurationDto<T> uploadConfiguration) {
        return parse(content, List.of(uploadConfiguration));
    }

}
