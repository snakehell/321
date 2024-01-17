package com.icicall.lukoil.superproject.web.userrestrictions;

import com.icicall.ideal.portal.spring.core.user.UserSavedEvent;
import com.icicall.lukoil.superproject.application.administration.userrestrictions.UserRestrictionService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserSavedEventListener {
    UserRestrictionService userRestrictionService;

    @EventListener
    public void process(UserSavedEvent event) {
        if (!event.isUserSavedHimselfOnHisOwn()) {
            userRestrictionService.ensure(event.getUser().getUsername());
        }
    }
}
