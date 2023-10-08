package com.icicall.lukoil.superproject.common.subsoillicences;

import com.icicall.lukoil.superproject.common.web.enums.SubsoilLicenceType;

public interface SubsoilLicenceContent {
    Integer getNumber();

    String getSeries();

    SubsoilLicenceType getType();
}
