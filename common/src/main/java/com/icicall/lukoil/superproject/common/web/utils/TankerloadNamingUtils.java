package com.icicall.lukoil.superproject.common.web.utils;

import com.icicall.lukoil.superproject.common.tankers.TankerDto;
import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadData;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadDto;
import lombok.experimental.UtilityClass;
import lombok.val;

import java.time.LocalDate;
import java.util.UUID;

@UtilityClass
public class TankerloadNamingUtils {

    public String buildTankerloadName(TankerloadDto tankerload) {
        if (tankerload == null) {
            return null;
        }

        val loadingInfo = buildLoadingInfo(tankerload.getId(),
                tankerload.getShippingDateSince(),
                tankerload.getShippingDateTill(),
                tankerload.getLoadingOrderPosition());

        val tankerInfo = buildTankerInfo(tankerload.getTanker());

        return StringUtils.join(System.lineSeparator(), loadingInfo, tankerInfo);
    }

    public String buildTankerloadName(TankerloadData tankerloadData) {
        if (tankerloadData == null) {
            return null;
        }

        val loadingInfo = buildLoadingInfo(tankerloadData.getId(),
                tankerloadData.getShippingDateSince(),
                tankerloadData.getShippingDateTill(),
                tankerloadData.getLoadingOrderPosition());

        val tankerInfo = buildTankerInfo(tankerloadData.getTankerName());

        return StringUtils.join(System.lineSeparator(), loadingInfo, tankerInfo);
    }

    private String buildLoadingInfo(UUID tankerloadId,
                                    LocalDate shippingDateSince,
                                    LocalDate shippingDateTill,
                                    String loadingOrderPosition) {
        if (tankerloadId == null) {
            return "";
        }

        String dateInterval = DateUtils.getDateInterval(shippingDateSince, shippingDateTill, true);

        if (StringUtils.isBlank(loadingOrderPosition)) {
            return dateInterval;
        }

        return String.format("%s, %s", loadingOrderPosition, dateInterval);
    }

    private String buildTankerInfo(TankerDto tanker) {
        if (tanker == null) {
            return "";
        }
        return tanker.getEnglishName();
    }

    private String buildTankerInfo(String tankerName) {
        if (StringUtils.isBlank(tankerName)) {
            return "";
        }
        return tankerName;
    }
}
