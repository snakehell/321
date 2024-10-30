package com.icicall.lukoil.superproject.application.transshipmentacts;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import java.time.Duration;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public final class ExecutionContext {
    String userCompanyId;
    Duration exportDelay;

    public static ExecutionContext of(String userCompanyId, Duration exportDelay) {
        return new ExecutionContext(userCompanyId, exportDelay == null ? Duration.ZERO : exportDelay);
    }

    public static ExecutionContext of(String userCompanyId) {
        return new ExecutionContext(userCompanyId, Duration.ZERO);
    }
}
