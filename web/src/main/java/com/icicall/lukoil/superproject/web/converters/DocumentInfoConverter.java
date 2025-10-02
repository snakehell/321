package com.icicall.lukoil.superproject.web.converters;

import com.icicall.lukoil.superproject.common.DocumentInfo;
import com.icicall.lukoil.superproject.web.utils.DocumentInfoNamingHelper;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;
import javax.faces.view.ViewScoped;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class DocumentInfoConverter implements Converter<DocumentInfo> {

    DocumentInfoNamingHelper namingHelper;

    @Override
    public DocumentInfo getAsObject(FacesContext facesContext, UIComponent uiComponent, String s) {
        throw new UnsupportedOperationException();
    }

    public String getAsString(FacesContext facesContext, UIComponent uiComponent, DocumentInfo documentInfo) {
        return namingHelper.getName(documentInfo);
    }
}
