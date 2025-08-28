package com.icicall.lukoil.superproject.integration.utils;

import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.ideal.integrator.importer.api.Status.Message.Scope;
import lombok.experimental.UtilityClass;

import java.util.Optional;
import java.util.ResourceBundle;
import java.util.function.Consumer;
import java.util.function.Function;

import static com.icicall.lukoil.superproject.integration.utils.MessageKeys.REQUIRED_FIELD;
import static com.icicall.lukoil.superproject.integration.utils.MessageKeys.UNKNOWN_OBJECT_CODE;
import static java.text.MessageFormat.format;
import static org.springframework.util.StringUtils.hasText;

@UtilityClass
public class EntityUtils {

    public <T, V, E> void setFieldValue(String fieldName,
                                        V value,
                                        Function<V, Optional<T>> valueFinder,
                                        boolean requiredField,
                                        Consumer<T> valueSetter,
                                        Status.Builder<E> status,
                                        ResourceBundle messagesBundle) {
        setFieldValue(new Scope(null, fieldName),
                value,
                valueFinder,
                requiredField,
                valueSetter,
                status,
                messagesBundle);
    }

    public <T, V, E> void setFieldValue(Scope scope,
                                        V value,
                                        Function<V, Optional<T>> valueFinder,
                                        boolean requiredField,
                                        Consumer<T> valueSetter,
                                        Status.Builder<E> status,
                                        ResourceBundle messagesBundle) {
        boolean emptyValue = value == null
                || ((value.getClass().equals(String.class)) && !hasText((String) value));

        if (emptyValue) {
            if (requiredField) {
                status.addValidationError(scope, messagesBundle.getString(REQUIRED_FIELD));
            } else {
                valueSetter.accept(null);
            }
            return;
        }

        Optional<T> found = valueFinder.apply(value);
        if (found.isPresent()) {
            valueSetter.accept(found.get());
        } else {
            status.addValidationError(scope,
                    format(messagesBundle.getString(UNKNOWN_OBJECT_CODE), value));
        }
    }

    //TODO: get rid
    public Boolean resolveDeletedSign(Boolean deleted) {
        return convertSign(deleted);
    }

    /**
     * Метод преобразования булевых переменных к виду:
     * true - поле с признаком в сообщении присутствует;
     * false/null - поле с признаком в сообщении отсутствует.
     */
    public Boolean convertSign(Boolean sign) {
        return Boolean.TRUE.equals(sign)
                ? true
                : null;
    }

    /**
     * Конвертирует признак активности приходящий из SCM для SUPER.
     */
    public boolean isActive(Boolean active) {
        return active == null || active;
    }
}
