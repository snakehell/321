package com.icicall.lukoil.superproject.web.utils;

import org.springframework.stereotype.Component;

@Component
public class SortHelper {
    public int sortStringsAsNumbers(Object string1, Object string2) {

        int number1 = Integer.parseInt((String) string1);
        int number2 = Integer.parseInt((String) string2);

        if (number1 < number2) {
            return -1;
        } else if (number1 == number2) {
            return 0;
        } else {
            return 1;
        }
    }
}
