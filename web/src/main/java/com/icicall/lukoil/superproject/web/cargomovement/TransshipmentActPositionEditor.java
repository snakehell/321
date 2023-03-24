package com.icicall.lukoil.superproject.web.cargomovement;

import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActPositionDto;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.omnifaces.util.Ajax;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TransshipmentActPositionEditor {
    final TransshipmentActPositionCopyStrategy copyStrategy;

    @Getter
    TransshipmentActPositionDto position;

    @Getter
    boolean opened;

    public void close() {
        opened = false;
    }

    public void open() {
        opened = true;
    }

    public void prepare(@NonNull TransshipmentActPositionDto position) {
        this.position = copyStrategy.copy(position);
    }

    public void save() {
        position.getTransshipmentAct()
                .getPositions()
                .remove(position);

        position.getTransshipmentAct()
                .getPositions()
                .add(position);

        Ajax.oncomplete("closeTransshipmentActPositionEditor()");
    }
}
