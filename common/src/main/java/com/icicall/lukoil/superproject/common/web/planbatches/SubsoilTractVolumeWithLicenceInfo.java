package com.icicall.lukoil.superproject.common.web.planbatches;

import com.icicall.lukoil.superproject.common.subsoillicences.SubsoilLicenceContent;
import com.icicall.lukoil.superproject.common.subsoiltracts.SubsoilTractContent;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;

@FieldNameConstants
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@AllArgsConstructor
@EqualsAndHashCode
public class SubsoilTractVolumeWithLicenceInfo implements SubsoilLicenceContent, SubsoilTractContent {
    String subsoilTractName;
    @Getter
    BigDecimal subsoilTractVolume;
    String subsoilTractLicenceNumber;
    String subsoilTractLicenceSeries;
    String subsoilTractLicenceType;

    public String getName() {
        return subsoilTractName;
    }

    public String getNumber() {
        return subsoilTractLicenceNumber;
    }

    public String getSeries() {
        return subsoilTractLicenceSeries;
    }

    public String getKind() {
        return subsoilTractLicenceType;
    }
}
