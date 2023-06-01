package com.icicall.lukoil.superproject.web.components.requests;

import com.icicall.lukoil.superproject.common.web.requests.RequestHistory;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.io.Serializable;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import static java.util.Comparator.comparing;
import static java.util.Comparator.nullsLast;
import static java.util.Comparator.reverseOrder;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RequestHistoryPopup implements Serializable {
    @Getter
    private List<RequestHistory> items = Collections.emptyList();

    public boolean prepare(@NonNull List<RequestHistory> items) {
        this.items = items
                .stream()
                .sorted(comparing(RequestHistory::getTimestamp, reverseOrder())
                        .thenComparing(RequestHistory::getResponseTimestamp, nullsLast(reverseOrder())))
                .collect(Collectors.toList());
        return true;
    }
}
