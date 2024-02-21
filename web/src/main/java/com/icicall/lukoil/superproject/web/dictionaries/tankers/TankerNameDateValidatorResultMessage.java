package com.icicall.lukoil.superproject.web.dictionaries.tankers;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

@AllArgsConstructor(access = AccessLevel.PRIVATE)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TankerNameDateValidatorResultMessage {
    @Getter
    String messageFromBundle;
    boolean status;

    public static TankerNameDateValidatorResultMessage buildFailureResult(String messageFromBundle) {
        return new TankerNameDateValidatorResultMessage(messageFromBundle, false);
    }

    public static TankerNameDateValidatorResultMessage buildSuccessfulResult() {
        return new TankerNameDateValidatorResultMessage(null, true);
    }

    public boolean isFailure() {
        return Boolean.FALSE.equals(status);
    }
}
