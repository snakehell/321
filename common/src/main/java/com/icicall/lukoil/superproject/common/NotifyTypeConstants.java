package com.icicall.lukoil.superproject.common;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class NotifyTypeConstants {
    public static final String TANKER_UPDATED = "tankerUpdated";
    public static final String TANKER_UPDATED_SUBJECT = "tankerUpdated.subject";
    public static final String TRANSSHIPMENT_ACT_DEVIATION = "transshipmentActDeviation";
    public static final String TRANSSHIPMENT_ACT_DEVIATION_SUBJECT = "transshipmentActDeviation.subject";
    public static final String TRANSSHIPMENT_ACTS_FILE_UPLOAD = "transshipmentActsFileUpload";
    public static final String TRANSSHIPMENT_ACTS_FILE_UPLOAD_SUBJECT = "transshipmentActsFileUpload.subject";
}
