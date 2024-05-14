package com.icicall.lukoil.superproject.upload.files.importer.tariffcatalogitems;

import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.TariffCatalogItemDto;
import lombok.experimental.UtilityClass;
import lombok.val;

import java.util.Collection;

import static com.icicall.lukoil.superproject.common.web.utils.StringUtils.strip;

@UtilityClass
public class TariffCatalogItemUtils {
    boolean isPresentAnyChangeSign(Collection<TariffCatalogItemDto> dtos) {
        return dtos.stream()
                .map(TariffCatalogItemDto::getChangeSign)
                .anyMatch(TariffCatalogItemUtils::resolveChangeSign);
    }

    boolean resolveChangeSign(String changeSign) {
        val sign = strip(changeSign);

        if ("Y".equals(sign)) {
            return true;
        }
        if ("N".equals(sign)) {
            return false;
        }

        throw new IllegalArgumentException("Unexpected changeSign value " + changeSign);
    }
}
