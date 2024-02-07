package com.icicall.lukoil.superproject.web.validators;

import com.icicall.lukoil.superproject.common.transshipmentactpositions.CustomCargoDeclarationRow;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.omnifaces.util.Messages;
import org.primefaces.component.datatable.DataTable;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.RequestScope;

import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.validator.Validator;
import javax.faces.validator.ValidatorException;
import java.math.BigDecimal;
import java.text.MessageFormat;
import java.util.ResourceBundle;

import static com.icicall.lukoil.superproject.web.utils.FormatUtils.formatDecimalValue;

@Component
@RequestScope
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SelectedMassValidator implements Validator<BigDecimal> {

    ResourceBundle messagesBundle;

    @Override
    public void validate(FacesContext context, UIComponent component, BigDecimal value) throws ValidatorException {
        if (value != null) {
            DataTable table = (DataTable) context.getViewRoot()
                    .findComponent("createTransshipmentActPopup:createTransshipmentActPopupForm:remainsTable");

            var row = (CustomCargoDeclarationRow) table.getRowData();

            BigDecimal minValue = BigDecimal.valueOf(0.001);
            if (value.compareTo(minValue) < 0
                    || value.compareTo(row.getAvailableMass()) > 0) {

                String availableMass = formatDecimalValue("#,##0.###", row.getAvailableMass());

                String message = MessageFormat.format(messagesBundle.getString("selectedMassValidationError"),
                        minValue, availableMass);

                throw new ValidatorException(Messages.createError(message));
            }
        }
    }
}
