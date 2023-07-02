package com.icicall.lukoil.superproject.web.tankerloads;

import com.icicall.ideal.idealfaces.components.InspectionResult;
import com.icicall.ideal.portal.spring.core.user.User;
import com.icicall.lukoil.superproject.application.tankerloads.TankerloadService;
import com.icicall.lukoil.superproject.application.uoms.UomService;
import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingStatus;
import com.icicall.lukoil.superproject.common.web.tankerloads.SearchCriteria;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadReportDto;
import com.icicall.lukoil.superproject.domain.main.uoms.Uom;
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
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.UUID;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TankerloadsManager implements Serializable {
    final TankerloadService tankerloadService;
    final TankerloadCopyStrategy copyStrategy;
    final ResourceBundle messagesBundle;
    final UomService uomService;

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

    public TankerloadDto create() {
        return TankerloadDto.builder()
                .id(UUID.randomUUID())
                .build();
    }

    public TankerloadDto get(UUID id) {
        return tankerloadService.get(id);
    }

    public TankerloadDto copy(UUID id) {
        return copyStrategy.copy(tankerloadService.get(id));
    }

    public InspectionResult validateBeforeTankerloadEditing() {
        InspectionResult result = InspectionResult.createEmpty();

        Optional<Uom> uom = uomService.findByCode(KsssCodeConstants.Uom.TON);
        if (uom.isEmpty()) {
            result.addError(messagesBundle.getString("notFoundUomForTon"));
        }

        return result;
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
