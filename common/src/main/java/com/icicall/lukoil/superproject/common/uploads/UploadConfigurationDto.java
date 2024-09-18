package com.icicall.lukoil.superproject.common.uploads;

import com.icicall.lukoil.superproject.common.Identifiable;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Value;

import java.util.UUID;

@Value
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class UploadConfigurationDto implements Identifiable<UUID> {
    @EqualsAndHashCode.Include
    UUID id;
    String name;
    @Getter(AccessLevel.NONE)
    String displayName;

    public String getName() {
        if (StringUtils.isBlank(displayName)) {
            return name;
        }
        return displayName;
    }
}
