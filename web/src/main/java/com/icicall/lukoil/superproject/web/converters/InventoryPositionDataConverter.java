package com.icicall.lukoil.superproject.web.converters;

import com.icicall.lukoil.superproject.common.web.inventories.InventoryPositionDataDto;
import com.icicall.lukoil.superproject.web.utils.InventoryPositionNamingHelper;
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
public class InventoryPositionDataConverter implements Converter<InventoryPositionDataDto> {

    InventoryPositionNamingHelper namingHelper;

    @Override
    public InventoryPositionDataDto getAsObject(FacesContext facesContext,
                                                UIComponent uiComponent,
                                                String string) {

        throw new UnsupportedOperationException();
    }

    @Override
    public String getAsString(FacesContext facesContext,
                              UIComponent uiComponent,
                              InventoryPositionDataDto inventoryPositionData) {

        if (inventoryPositionData == null) {
            return "";
        }
        return namingHelper.getFormattedData(inventoryPositionData);
    }
}
