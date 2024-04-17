package com.icicall.lukoil.superproject.web.uploads;

import com.icicall.lukoil.superproject.common.uploads.UploadResult;
import lombok.Value;

import java.util.List;

@Value
public class FileUploadResult {
    String fileName;
    List<UploadResult.Message> processingMessages;
}
