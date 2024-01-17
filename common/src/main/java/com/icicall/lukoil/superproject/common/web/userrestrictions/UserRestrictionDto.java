package com.icicall.lukoil.superproject.common.web.userrestrictions;

import com.icicall.lukoil.superproject.common.Identifiable;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.FieldDefaults;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserRestrictionDto implements Serializable, Identifiable<String>  {
    @EqualsAndHashCode.Include
    String username;

    @Builder.Default
    List<UserRestrictionElementDto> elements = new ArrayList<>();

    @Override
    public String getId() {
        return username;
    }
}
