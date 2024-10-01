package com.icicall.lukoil.superproject.web.utils;

import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadDto;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import com.icicall.lukoil.superproject.common.web.utils.TankerloadNamingUtils;
import org.springframework.stereotype.Component;

@Component
public class InstructionPositionNamingHelper {

    public String getPositionName(TankerloadDto tankerload) {
        if (tankerload == null
                || tankerload.getShippingDateSince() == null
                || tankerload.getShippingDateTill() == null) {

            return null;
        }

        String shippingDateSince = DateUtils.getDateFormatter().format(tankerload.getShippingDateSince());
        String shippingDateTill = DateUtils.getDateFormatter().format(tankerload.getShippingDateTill());

        if (StringUtils.isBlank(tankerload.getLoadingOrderPosition())) {
            return String.format("%s-%s", shippingDateSince, shippingDateTill);
        }

        return String.format("%s|%s-%s", tankerload.getLoadingOrderPosition(), shippingDateSince, shippingDateTill);
    }

    public String getNominationPosition(TankerloadDto tankerload) {
        if (tankerload == null || tankerload.getId() == null) {
            return null;
        }

        return TankerloadNamingUtils.buildTankerloadName(tankerload);
    }
}
