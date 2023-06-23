package com.icicall.lukoil.superproject.web.filesloading;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.io.Serializable;

@Getter
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ColumnModel implements Serializable {
    String header;
    String property;

    public ColumnModel(String name) {
        this(name, name);
    }
}
