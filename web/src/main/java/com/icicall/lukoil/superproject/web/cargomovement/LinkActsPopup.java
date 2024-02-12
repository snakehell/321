package com.icicall.lukoil.superproject.web.cargomovement;

import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActService;
import com.icicall.lukoil.superproject.common.web.transshipmentacts.pipedistribution.ActsDistributionInfo;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.io.Serializable;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class LinkActsPopup implements Serializable {
    final TransshipmentActService service;

    @Getter
    @Setter
    YearMonth shippingPeriod;
    @Getter
    @Setter
    boolean selectedAll;

    @Getter
    final List<ActsDistributionInfo> items = new ArrayList<>();

    public boolean prepare() {
        shippingPeriod = YearMonth.now();
        selectedAll = false;
        fillDistributionInfo();

        return true;
    }

    private void fillDistributionInfo() {
        items.clear();
        items.addAll(service.getActsDistributionInfo(shippingPeriod));
    }

    public void onShippingPeriodChange() {
        fillDistributionInfo();
    }

    public void onSelectedAllChange() {
        this.items.forEach(i -> i.setSelected(selectedAll));
    }

    public void onSelectChange() {
        selectedAll = items.stream()
                .allMatch(ActsDistributionInfo::isSelected);
    }
}
