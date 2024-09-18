package com.icicall.lukoil.superproject.application.uploads;

import com.icicall.lukoil.superproject.common.uploads.DataType;
import com.icicall.lukoil.superproject.domain.main.uploads.UploadConfiguration;

import javax.validation.constraints.NotNull;
import java.util.Collection;
import java.util.UUID;

public interface UploadConfigurations {

    Collection<UploadConfiguration> find(DataType dataType);

    UploadConfiguration get(@NotNull UUID id);
}
