package com.icicall.lukoil.superproject.web.dictionaries.tankers;

import com.icicall.ideal.idealfaces.components.EditorController;
import com.icicall.lukoil.superproject.application.tankers.TankerService;
import com.icicall.lukoil.superproject.common.tankers.TankerDto;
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
public class TankerEditor implements EditorController<TankerDto> {
    @Getter
    TankerDto tanker;

    final TankerService service;

    @Override
    public void prepare(TankerDto tanker) {
        this.tanker = tanker;
    }

    @Override
    public void save() {
        service.save(tanker);
    }
}
