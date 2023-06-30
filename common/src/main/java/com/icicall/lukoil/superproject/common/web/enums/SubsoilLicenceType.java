package com.icicall.lukoil.superproject.common.web.enums;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import java.util.List;

/**
 * Виды лицензий.
 */
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Getter
public enum SubsoilLicenceType {
    /**
     * ВЭ: Вода - эксплуатация.
     */
    VE("2263124"),

    /**
     * ЗЭ: Захоронение (закачка) промстоков.
     */
    ZE("2263130"),

    /**
     * МЭ: Подземные минеральные воды - добыча и доразведка.
     */
    ME("2263136"),

    /**
     * НП: Углеводородное сырье - поиск (геологическое изучение, включающее поиски и оценку).
     */
    NP("2263138"),

    /**
     * НР: Углеводородное сырье - разведка (Геологическое изучение, разведка и добыча).
     */
    NR("2263140"),

    /**
     * НЭ: Углеводородное сырье - эксплуатация (добыча и доразведка).
     */
    NE("2263142"),

    /**
     * ПР: Прочие - разведка (геологическое изучение, разведка и добыча).
     */
    PR("2263146"),

    /**
     * ПЭ: Прочие - эксплуатация (добыча подземных вод).
     */
    PE("2263148"),

    /**
     * ТР: Твердые полезные ископаемые - поиски, разведка и добыча.
     */
    TR("2263150"),

    /**
     * БРДЗХ: Поверхностные водные объекты (водопользование).
     */
    BRDZH("2429406"),

    /**
     * ОЭ: Общераспространенные полезные ископаемые - добыча, разведка.
     */
    OE("3155637"),

    /**
     * ПГ: Прочие - не связанные с добычей полезных ископаемых.
     */
    PG("3251611");

    private static final List<SubsoilLicenceType> VALUES = List.of(values());

    String code;

    public static SubsoilLicenceType getByCode(Integer code) {
        if (code == null) {
            return null;
        }

        return VALUES.stream()
                .filter(v -> v.getCode().equalsIgnoreCase(String.valueOf(code)))
                .findAny()
                .orElse(null);
    }
}
