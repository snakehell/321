package com.icicall.lukoil.superproject.web.tankerloads;

import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NonNull;
import org.springframework.stereotype.Component;

import static java.util.Comparator.comparing;
import static java.util.Comparator.nullsFirst;
import static java.util.Comparator.reverseOrder;

/**
 * Данный класс используется для сортировки номера позиции танкерной номинации, которая состоит из числовой и
 * текстовой частей.
 * Числовой частью считаются цифры, идущие до появления каких-либо иных знаков.
 * Оставшаяся часть считается текстовой вне зависимости от наличия цифр.
 * Приоритетной сортировкой является сортировка по числовой части (в порядке возрастания чисел, с учетом параметра
 * {@code sortOrder="desc"} в данной колонке в {@code tankerloads.xhtml}), вторичной является сортировка текстовой
 * части в лексикографическом порядке.
 */
@Component
public class TankerloadOrderPositionSorter {

    public int sortOrderPositions(String orderPosition1, String orderPosition2) {
        return OrderPositionByNumberAndString.of(orderPosition1)
                .compareTo(OrderPositionByNumberAndString.of(orderPosition2));
    }

    @Getter
    @AllArgsConstructor
    private static class OrderPositionByNumberAndString implements Comparable<OrderPositionByNumberAndString> {
        Integer numericPart;
        String lettersPart;

        private static OrderPositionByNumberAndString of(String string) {
            if (string == null) {
                return new OrderPositionByNumberAndString(null, null);
            }

            String lettersPart = "";
            StringBuilder builder = new StringBuilder();

            for (int i = 0; i < string.length(); i++) {
                if (Character.isDigit(string.charAt(i))) {
                    builder.append(string.charAt(i));
                } else if (!StringUtils.isBlank(string.substring(i))) {
                    lettersPart = string.substring(i);
                    break;
                }
            }

            Integer numericPart = StringUtils.isBlank(builder.toString())
                    ? null
                    : Integer.parseInt(builder.toString());

            return new OrderPositionByNumberAndString(numericPart, lettersPart);
        }

        @Override
        public int compareTo(@NonNull TankerloadOrderPositionSorter.OrderPositionByNumberAndString other) {
            return comparing(OrderPositionByNumberAndString::getNumericPart, nullsFirst(reverseOrder()))
                    .thenComparing(OrderPositionByNumberAndString::getLettersPart,
                            nullsFirst(reverseOrder())).compare(this, other);
        }
    }
}
