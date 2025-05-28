package com.icicall.lukoil.superproject.web.converters;

import com.icicall.ideal.idealfaces.el.Functions;
import com.icicall.lukoil.superproject.common.web.riverloads.VettingInspectionStatus;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.stereotype.Component;

import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;
import javax.faces.view.ViewScoped;
import java.util.List;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.web.utils.Constants.COMMA;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class VettingInspectionStatusesConverter implements Converter<List<VettingInspectionStatus>> {
    ResourceBundle enumsBundle;

    @Override
    public List<VettingInspectionStatus> getAsObject(FacesContext context, UIComponent component, String value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public String getAsString(FacesContext context, UIComponent component, List<VettingInspectionStatus> statuses) {
        if (CollectionUtils.isEmpty(statuses)) {
            return "";
        }

        return statuses.stream()
                .sorted()
                .map(status -> Functions.getEnumDescriptionFromBundle(enumsBundle, status))
                .collect(Collectors.joining(COMMA));
    }
}
