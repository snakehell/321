package com.icicall.lukoil.superproject.db.converters;

import com.icicall.lukoil.superproject.common.responsiblepersons.PrintedFormAuthority;
import org.jooq.impl.EnumConverter;

public class PrintedFormAuthorityConverter extends EnumConverter<String, PrintedFormAuthority> {
    public PrintedFormAuthorityConverter() {
        super(String.class, PrintedFormAuthority.class);
    }
}
