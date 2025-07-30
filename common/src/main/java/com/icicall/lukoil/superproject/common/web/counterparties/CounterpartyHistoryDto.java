package com.icicall.lukoil.superproject.common.web.counterparties;

import com.icicall.lukoil.superproject.common.web.utils.LocalizedNameProvider;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.io.Serializable;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class CounterpartyHistoryDto implements Serializable, LocalizedNameProvider {
    LocalDate startDate;
    LocalDate endDate;
    String name;
    String fullName;
    String englishName;

    public String getDisplayName(boolean englishEnable) {
        if (englishEnable && !StringUtils.isBlank(englishName)) {
            return englishName;
        }
        return name;
    }
}
