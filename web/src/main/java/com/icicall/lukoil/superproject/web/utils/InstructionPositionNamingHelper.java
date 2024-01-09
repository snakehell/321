package com.icicall.lukoil.superproject.web.utils;

import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadDto;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class InstructionPositionNamingHelper {

    public String getPositionName(TankerloadDto tankerload) {
        if (hasEmptyShippingDates(tankerload)) {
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
        if (hasEmptyShippingDates(tankerload)) {
            return null;
        }

        String dateInterval = DateUtils.getDateInterval(tankerload.getShippingDateSince(),
                        tankerload.getShippingDateTill());

        if (StringUtils.isBlank(tankerload.getLoadingOrderPosition())) {
            return dateInterval;
        }

        return String.format("%s, %s", tankerload.getLoadingOrderPosition(), dateInterval);
    }

    private boolean hasEmptyShippingDates(TankerloadDto tankerload) {
        return tankerload == null
                || tankerload.getShippingDateSince() == null
                || tankerload.getShippingDateTill() == null;
    }
}
