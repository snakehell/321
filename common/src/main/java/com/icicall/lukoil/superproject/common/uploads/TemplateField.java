package com.icicall.lukoil.superproject.common.uploads;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

@Retention(RetentionPolicy.RUNTIME)
public @interface TemplateField {
    String value();
    boolean required() default true;
    FieldType type() default FieldType.STRING;
}
