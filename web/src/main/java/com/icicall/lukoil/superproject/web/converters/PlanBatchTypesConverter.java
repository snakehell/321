package com.icicall.lukoil.superproject.web.converters;

import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchType;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;
import javax.faces.view.ViewScoped;
import java.util.Collection;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

import static com.icicall.ideal.idealfaces.el.Functions.getEnumDescriptionFromBundle;
import static com.icicall.lukoil.superproject.web.utils.Constants.COMMA;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlanBatchTypesConverter implements Converter<Collection<PlanBatchType>> {

    ResourceBundle enumsBundle;

    @Override
    public Collection<PlanBatchType> getAsObject(FacesContext context, UIComponent component, String value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public String getAsString(FacesContext context, UIComponent component, Collection<PlanBatchType> planBatchTypes) {
        if (CollectionUtils.isEmpty(planBatchTypes)) {
            return "";
        }

        return planBatchTypes.stream()
                .map(planBatchType -> getEnumDescriptionFromBundle(enumsBundle, planBatchType))
                .collect(Collectors.joining(COMMA));
    }
}
