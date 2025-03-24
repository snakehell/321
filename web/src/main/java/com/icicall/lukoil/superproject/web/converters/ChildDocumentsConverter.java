package com.icicall.lukoil.superproject.web.converters;

import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.cargomovement.ChildDocumentDto;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;
import javax.faces.view.ViewScoped;
import java.text.MessageFormat;
import java.util.List;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ChildDocumentsConverter implements Converter<List<ChildDocumentDto>> {

    ResourceBundle applicationBundle;

    @Override
    public List<ChildDocumentDto> getAsObject(FacesContext facesContext, UIComponent uiComponent, String s) {
        throw new UnsupportedOperationException();
    }

    @Override
    public String getAsString(FacesContext facesContext, UIComponent uiComponent,
                              List<ChildDocumentDto> childDocuments) {

        return childDocuments.stream()
                .map(this::formatChildDocument)
                .collect(Collectors.joining("; "));
    }

    private String formatChildDocument(ChildDocumentDto childDocument) {
        String number = childDocument.getDocumentNumber();
        String formattedDate = DateUtils.getDateFormatter().format(childDocument.getDocumentDate());
        String additionalInfo = switch (childDocument.getChildDocumentType()) {
            case NEXT_ACT -> formatWithParentheses(childDocument.getVehicleNumber());
            case SHORTAGE -> formatWithParentheses(childDocument.getInventoryPositionNumber());
        };

        return MessageFormat.format(applicationBundle.getString("childDocumentNumberFormat"),
                number, formattedDate, additionalInfo);
    }

    private String formatWithParentheses(String value) {
        return !StringUtils.isBlank(value)
                ? String.format(" (%s)", value)
                : "";
    }
}
