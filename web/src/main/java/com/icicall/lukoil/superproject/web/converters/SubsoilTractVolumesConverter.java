package com.icicall.lukoil.superproject.web.converters;

import com.icicall.lukoil.superproject.common.subsoillicences.SubsoilLicenceContent;
import com.icicall.lukoil.superproject.common.subsoiltracts.SubsoilTractContent;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchReportDto.SubsoilTractVolumeWithLicenceInfo;
import com.icicall.lukoil.superproject.web.utils.SubsoilTractNamingHelper;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;
import javax.faces.view.ViewScoped;
import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.web.utils.Constants.LINE_BREAK;
import static com.icicall.lukoil.superproject.web.utils.FormatUtils.formatDecimalValue;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SubsoilTractVolumesConverter implements Converter<List<SubsoilTractVolumeWithLicenceInfo>> {

    ResourceBundle applicationBundle;
    SubsoilTractNamingHelper subsoilTractNamingHelper;

    @Override
    public List<SubsoilTractVolumeWithLicenceInfo> getAsObject(FacesContext context,
                                                               UIComponent component,
                                                               String value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public String getAsString(FacesContext context,
                              UIComponent component,
                              List<SubsoilTractVolumeWithLicenceInfo> subsoilTracts) {
        return CollectionUtils.isEmpty(subsoilTracts)
                ? ""
                : subsoilTracts.stream()
                    .sorted(Comparator.comparing(SubsoilTractVolumeWithLicenceInfo::getName))
                    .map(s -> formatSubsoilTractWithLicenceAndVolume(s, s, s.getSubsoilTractVolume()))
                    .collect(Collectors.joining(LINE_BREAK));
    }

    private String formatSubsoilTractWithLicenceAndVolume(SubsoilTractContent subsoilTract,
                                                          SubsoilLicenceContent subsoilLicence,
                                                          BigDecimal subsoilTractVolume) {
        String subsoilTractName = subsoilTractNamingHelper.formatSubsoilTractWithLicence(subsoilTract, subsoilLicence);

        if (subsoilTractVolume != null) {
            return String.format("%s - %s, %s",
                    subsoilTractName,
                    formatDecimalValue("#,##0.####", subsoilTractVolume),
                    applicationBundle.getString("tonnShort"));
        }

        return subsoilTractName;
    }
}
