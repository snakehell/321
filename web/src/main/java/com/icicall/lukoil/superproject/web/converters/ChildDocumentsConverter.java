package com.icicall.lukoil.superproject.web.converters;

import com.icicall.lukoil.superproject.common.web.cargomovement.ChildDocumentDto;
import com.icicall.lukoil.superproject.web.utils.ChildDocumentNamingHelper;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;
import javax.faces.view.ViewScoped;
import java.util.List;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ChildDocumentsConverter implements Converter<List<ChildDocumentDto>> {

    ChildDocumentNamingHelper childDocumentNamingHelper;

    @Override
    public List<ChildDocumentDto> getAsObject(FacesContext facesContext, UIComponent uiComponent, String s) {
        throw new UnsupportedOperationException();
    }

    @Override
    public String getAsString(FacesContext facesContext, UIComponent uiComponent,
                              List<ChildDocumentDto> childDocuments) {

        return childDocumentNamingHelper.getName(childDocuments);
    }
}
