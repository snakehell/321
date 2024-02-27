package com.icicall.lukoil.superproject.web.cargomovement;

import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActService;
import com.icicall.lukoil.superproject.common.web.transshipmentacts.pipedistribution.ActsDistributionInfo;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.faces.view.ViewScoped;
import java.io.Serializable;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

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

    private void update() {
        selectedAll = false;
        fillDistributionInfo();
    }

    public void onShippingPeriodChange() {
        update();
    }

    public void onSelectedAllChange() {
        items.forEach(i -> i.setSelected(selectedAll));
    }

    public void onSelectChange() {
        selectedAll = items.stream()
                .allMatch(ActsDistributionInfo::isSelected);
    }

    public void linkPipeActs() {
        val selectedItems = items.stream()
                .filter(ActsDistributionInfo::isSelected)
                .filter(i -> !CollectionUtils.isEmpty(i.getAvailableHeadDistribution()))
                .filter(i -> !CollectionUtils.isEmpty(i.getAvailableTailDistribution()))
                .collect(Collectors.toList());

        if (!CollectionUtils.isEmpty(selectedItems)) {
            service.linkPipeActs(selectedItems);
            update();
        }
    }

    public boolean hasAnySelectedRow() {
        return items.stream()
                .anyMatch(ActsDistributionInfo::isSelected);
    }
}
