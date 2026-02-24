package com.icicall.lukoil.superproject.web.formatters;

import lombok.NonNull;
import org.springframework.stereotype.Component;

import java.util.Collection;

import static com.icicall.lukoil.superproject.web.utils.Constants.COMMA_LINE_BREAK;

@Component
public class MultipleStringFormatter {

    public String format(@NonNull Collection<String> items) {
        return format(items, COMMA_LINE_BREAK);
    }

    public String format(@NonNull Collection<String> items, @NonNull String separator) {
        return String.join(separator, items);
    }
}
