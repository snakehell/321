package com.icicall.lukoil.superproject.web.utils;

import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPositionDto;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.text.MessageFormat;
import java.util.ResourceBundle;
import java.util.StringJoiner;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TankerloadPositionNamingHelper {
    TankerNamingHelper tankerNamingHelper;
    ResourceBundle applicationBundle;

    public String getPositionName(TankerloadPositionDto position) {
        if (position == null) {
            return null;
        }

        TankerloadDto tankerload = position.getTankerload();

        String since = "";
        String till = "";

        if (tankerload.getShippingDateSince() != null && tankerload.getShippingDateTill() != null) {
            since = DateUtils.getDateFormatter().format(position.getTankerload().getShippingDateSince());
            till = DateUtils.getDateFormatter().format(position.getTankerload().getShippingDateTill());
        }

        StringJoiner joiner = new StringJoiner(", ");
        joiner.add(MessageFormat.format(applicationBundle.getString("tankerloadLabel"),
                FormatUtils.formatDecimalValue("#,##0.####", position.getNetVolume()),
                since,
                till));

        if (tankerload.getTanker() != null) {
            joiner.add(tankerNamingHelper.getTankerloadTankerName(tankerload));
        }

        if (position.getBillOfLadingPlanNumber() != null) {
            joiner.add(position.getBillOfLadingPlanNumber().toString());
        }
        return joiner.toString();
    }
}
