package com.icicall.lukoil.superproject.web.utils;

import com.icicall.lukoil.superproject.common.utils.DateUtils;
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

    final ResourceBundle applicationBundle;

    public String getPositionName(TankerloadPositionDto position) {
        if (position == null) {
            return null;
        }

        StringJoiner joiner = new StringJoiner(", ");
        joiner.add(MessageFormat.format(applicationBundle.getString("tankerloadLabel"),
                FormatUtils.formatDecimalValue("#,##0.####", position.getNetVolume()),
                DateUtils.getDateFormatter().format(position.getTankerload().getShippingDateSince()),
                DateUtils.getDateFormatter().format(position.getTankerload().getShippingDateTill())));

        if (position.getTankerload() != null && position.getTankerload().getTanker() != null) {
            joiner.add(position.getTankerload().getTanker().getEnglishName());
        }
        if (position.getBillOfLadingPlanNumber() != null) {
            joiner.add(position.getBillOfLadingPlanNumber().toString());
        }
        return joiner.toString();
    }
}
