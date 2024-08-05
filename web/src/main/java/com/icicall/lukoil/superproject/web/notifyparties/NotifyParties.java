package com.icicall.lukoil.superproject.web.notifyparties;

import com.icicall.lukoil.superproject.application.tankerloads.TankerloadService;
import com.icicall.lukoil.superproject.common.web.tankerloads.NotifyPartyDto;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.util.Collections;
import java.util.List;

@Component
@ViewScoped
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class NotifyParties {

    List<NotifyPartyDto> values;

    public NotifyParties(TankerloadService service) {
        this.values = service.getAllNotifyParties();
    }

    public List<NotifyPartyDto> getValues() {
        return Collections.unmodifiableList(values);
    }
}
