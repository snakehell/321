package com.icicall.lukoil.superproject.common.web.routes;

import com.icicall.lukoil.superproject.common.Identifiable;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.io.Serializable;
import java.util.UUID;

@Data
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Setter(value = AccessLevel.PRIVATE)
public class RouteReportDto implements Serializable, Identifiable<UUID> {
    @EqualsAndHashCode.Include
    UUID id;
    String name;
    String code;
    boolean active;
    @Setter(value = AccessLevel.PUBLIC)
    boolean selected;

    public boolean isManual() {
        return StringUtils.isBlank(code);
    }
}
