package com.icicall.lukoil.superproject.web.utils;

import com.icicall.ideal.idealfaces.util.Toasts;
import lombok.experimental.UtilityClass;
import lombok.val;

import javax.validation.constraints.NotBlank;
import java.time.Duration;
import java.util.function.BiConsumer;

import static java.lang.Math.max;
import static java.lang.Math.round;

@UtilityClass
public class ToastAssistant {

    public void showError(@NotBlank String message) {
        show(message, Toasts::showError);
    }

    public void showInfo(@NotBlank String message) {
        show(message, Toasts::showInfo);
    }

    public void showSuccess(@NotBlank String message) {
        show(message, (msg, duration) -> Toasts.show(msg, duration, "success"));
    }

    /**
     * Метод высчитывает время отображения уведомления пропорционально длине строки.
     * Продолжительность отображения вычисляется как: <br>
     * max(minSecondsDuration, округленное значение(длина сообщения / messageLengthDivisor)).
     * @param message Сообщение для отображения.
     * @param notifier Функция отображения уведомления.
     */
    private void show(String message, BiConsumer<String, Duration> notifier) {
        val messageLengthDivisor = 10;
        val minSecondsDuration = 3;
        val roundedSecondsDuration = round((double) message.length() / messageLengthDivisor);

        Duration duration = Duration.ofSeconds(max(minSecondsDuration, roundedSecondsDuration));
        notifier.accept(message, duration);
    }
}
