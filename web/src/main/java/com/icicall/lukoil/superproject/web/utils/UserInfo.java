package com.icicall.lukoil.superproject.web.utils;

import com.icicall.ideal.portal.spring.core.user.User;
import com.icicall.lukoil.superproject.application.userinfo.UserInfoService;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.util.List;

@Component
@ViewScoped
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserInfo {
    @Getter
    List<CargoType> availableCargoTypes;

    public UserInfo(User currentUser, UserInfoService userInfoService) {
        this.availableCargoTypes = userInfoService.getAvailableCargoTypes(currentUser.getUsername());
    }
}
