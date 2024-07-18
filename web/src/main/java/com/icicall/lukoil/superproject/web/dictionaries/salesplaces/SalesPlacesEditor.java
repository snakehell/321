package com.icicall.lukoil.superproject.web.dictionaries.salesplaces;

import com.icicall.ideal.idealfaces.components.EditorController;
import com.icicall.lukoil.superproject.application.salesplaces.SalesPlaceService;
import com.icicall.lukoil.superproject.common.web.salesplaces.SalesPlaceDto;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;

@ViewScoped
@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SalesPlacesEditor implements EditorController<SalesPlaceDto> {

    final SalesPlaceService salesPlaceService;

    @Getter
    SalesPlaceDto salesPlace;

    @Override
    public void prepare(SalesPlaceDto salesPlace) {
        this.salesPlace = salesPlace;
    }

    @Override
    public void save() {
        salesPlaceService.save(salesPlace);
    }
}
