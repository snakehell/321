package com.icicall.lukoil.superproject.application.transshipmentacts.deviations;

import com.icicall.lukoil.superproject.common.mailings.transshipmentacts.TransshipmentActDeviationDto;
import com.icicall.lukoil.superproject.common.mailings.transshipmentacts.TransshipmentActDeviationType;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Сервис по поиску актов с отклонениями.
 * <br>
 * Используется в рамках таймера для рассылок, см. {@code TransshipmentActDeviationTimer}.
 */
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransshipmentActDeviationService {
    TransshipmentActDeviationsQuery transshipmentActDeviations;

    /**
     * Метод предоставляет возможность получить коллекцию актов с отклонениями, разбитые по типу отклонения.
     * <br>
     * Предварительно делается запрос на поиск актов с потенциальным отклонением, которые были
     * созданы/отредактированы за последние 3 дня.
     * @param searchStartDate Начальная дата от которой будут искаться акты для поиска отклонений.
     * @return Коллекцию актов с отклонениями<br>
     *         иначе пустую коллекцию, если поиск ничего не вернул.
     */
    public Map<TransshipmentActDeviationType, List<TransshipmentActDeviationDto>> getDeviationActs(
            @NonNull LocalDateTime searchStartDate) {
        return transshipmentActDeviations.perform(searchStartDate);
    }
}
