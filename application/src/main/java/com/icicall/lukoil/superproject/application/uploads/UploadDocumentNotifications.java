package com.icicall.lukoil.superproject.application.uploads;

import com.icicall.lukoil.superproject.domain.main.uploads.UploadDocumentNotification;
import lombok.NonNull;

import java.util.Optional;
import java.util.UUID;

public interface UploadDocumentNotifications {

    UploadDocumentNotification add(UploadDocumentNotification uploadDocumentNotification);

    Optional<String> findLastNotificationDetails(@NonNull UUID uploadDocumentEventId, @NonNull String notifyType);
}
