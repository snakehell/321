package com.icicall.lukoil.superproject.common.web.userrestrictions;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

@Data
@Builder
@AllArgsConstructor
public class UserRestrictionElementDto implements Serializable {
    UserRestrictionType type;
    String value;
}
