package com.icicall.lukoil.superproject.common.uploads.shippingdocuments;

import com.icicall.lukoil.superproject.common.uploads.UploadResult;
import lombok.Value;

import java.util.List;

@Value(staticConstructor = "of")
public class ProcessingResult {
    String source;
    List<UploadResult.Message> messages;
}
