package com.icicall.lukoil.superproject.web.tankerloads;

import com.icicall.ideal.portal.spring.core.user.User;
import com.icicall.lukoil.superproject.application.tankerloads.TankerloadService;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingStatus;
import com.icicall.lukoil.superproject.common.web.tankerloads.SearchCriteria;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadReportDto;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.faces.view.ViewScoped;
import java.io.Serializable;
import java.time.YearMonth;
import java.util.List;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TankerloadsManager implements Serializable {
    final TankerloadService tankerloadService;

    @Getter
    final Filters filters;

    @Getter
    List<TankerloadReportDto> items;

    @PostConstruct
    private void init() {
        update();
    }

    public void update() {
        items = tankerloadService.getReport(filters.toSearchCriteria());
    }

    @Component
    @ViewScoped
    @Getter
    @Setter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class Filters implements Serializable {
        String userName;
        YearMonth month;
        CargoType cargoType;
        RouteNodeDto port;
        LoadingStatus loadingStatus;

        public Filters(User currentUser) {
            this.userName = currentUser.getUsername();
            month = YearMonth.now();
        }

        public SearchCriteria toSearchCriteria() {
            return SearchCriteria.builder()
                    .username(userName)
                    .month(month)
                    .cargoType(cargoType)
                    .port(port)
                    .build();
        }
    }
}
