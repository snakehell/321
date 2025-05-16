package com.icicall.lukoil.superproject.common.uploads;

import lombok.Value;

import java.time.LocalDateTime;
import java.util.List;

@Value
public class MailUploaderExecutionStatusDto {
    LocalDateTime lastExecutionTimestamp;
    List<String> additionalMessagesToUpload;
}
