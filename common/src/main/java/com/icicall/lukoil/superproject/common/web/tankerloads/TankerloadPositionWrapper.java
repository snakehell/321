package com.icicall.lukoil.superproject.common.web.tankerloads;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.experimental.FieldDefaults;

import java.io.Serializable;

@Data
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TankerloadPositionWrapper implements Serializable {

    TankerloadPositionDto tankerloadPosition;
    boolean canBeDeleted;
    boolean canBeEdited;
    boolean newPosition;

    public void deletePosition() {
        tankerloadPosition.setDeleted(true);
        tankerloadPosition.setBalance(false);
        setCanBeDeleted(false);
        setCanBeEdited(false);
    }
}
