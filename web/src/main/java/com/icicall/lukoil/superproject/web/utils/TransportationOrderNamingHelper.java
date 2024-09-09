package com.icicall.lukoil.superproject.web.utils;

import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.text.MessageFormat;
import java.util.ResourceBundle;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransportationOrderNamingHelper {

    ResourceBundle applicationBundle;

    /**
     * Метод возвращает номер заказа с указанием его версии.
     * В случае наличия данных по заказу ожидается, что оба параметра(orderNumber, changeNumber) должны присутствовать.
     * В случае отсутствия данных по заказу ожидается, что оба параметра будут пустыми,
     * иначе может вылететь исключение(например, в случае наличия непустого orderNumber и пустого changeNumber).
     */
    public String getFormattedName(String orderNumber, Integer changeNumber) {
        if (StringUtils.isBlank(orderNumber)) {
            return "";
        }

        return changeNumber == 0
                ? orderNumber
                : MessageFormat.format(
                        applicationBundle.getString("correctedTransportationOrder"), orderNumber, changeNumber);
    }
}
