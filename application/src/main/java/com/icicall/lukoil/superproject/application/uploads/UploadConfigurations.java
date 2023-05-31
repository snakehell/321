package com.icicall.lukoil.superproject.application.uploads;

import com.icicall.lukoil.superproject.common.uploads.DataType;
import com.icicall.lukoil.superproject.domain.main.uploads.UploadConfiguration;

import java.util.Collection;

public interface UploadConfigurations {

    Collection<UploadConfiguration> find(DataType dataType);
}
