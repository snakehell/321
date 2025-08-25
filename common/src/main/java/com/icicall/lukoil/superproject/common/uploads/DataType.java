package com.icicall.lukoil.superproject.common.uploads;

import com.icicall.lukoil.superproject.common.uploads.filescontent.UploadDocumentContentDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.planning.PlannedOrderUploadDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.OrderDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.OrderRemovalDocumentDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.PaymentAssignmentDocumentDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.RouteTelegramCorrectionDocumentDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.RouteTelegramDocumentDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.RouteTelegramReceiptDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.RouteTelegramReconciliationDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.ServiceDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.ServicePaymentDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.TariffCatalogItemDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.TariffSectionDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.transshipment.TransshipmentActMigrationDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.transshipment.TransshipmentActUploadDto;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import java.util.function.Supplier;

@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public enum DataType {
    /**
     * Заказ на транспорт.
     * Содержит описание электронной карточки заказа.
     */
    TN_ORDERS {
        @Override
        public <T extends UploadDocumentContentDto> Class<T> getClazz() {
            return (Class<T>) OrderDto.class;
        }

        @Override
        public <T extends UploadDocumentContentDto> Supplier<T> getNewEntitySupplier() {
            return () -> (T) new OrderDto();
        }
    },

    /**
     * Тарифные участки маршрута к МП.
     * Содержит описание тарифных участков маршрута.
     */
    TN_TARIFF_SECTIONS {
        @Override
        public <T extends UploadDocumentContentDto> Class<T> getClazz() {
            return (Class<T>) TariffSectionDto.class;
        }

        @Override
        public <T extends UploadDocumentContentDto> Supplier<T> getNewEntitySupplier() {
            return () -> (T) new TariffSectionDto();
        }
    },

    /**
     * Раскладка по сервисным участкам, плановый объем.
     * Содержит описание маршрута поставки с перечнем исполнителей (ОАО МН) на маршруте, плановыми объемами
     * транспортировки по каждому исполнителю в разрезе транспортных услуг.
     */
    TN_SERVICE {
        @Override
        public <T extends UploadDocumentContentDto> Class<T> getClazz() {
            return (Class<T>) ServiceDto.class;
        }

        @Override
        public <T extends UploadDocumentContentDto> Supplier<T> getNewEntitySupplier() {
            return () -> (T) new ServiceDto();
        }
    },

    /**
     * Платежи по сервисным участкам, плановая тарифная выручка.
     * Содержит стоимость поставки и тариф по каждой транспортной услуге для каждого исполнителя (ОАО МН) на маршруте.
     */
    TN_SERVICE_PAYMENTS {
        @Override
        public <T extends UploadDocumentContentDto> Class<T> getClazz() {
            return (Class<T>) ServicePaymentDto.class;
        }

        @Override
        public <T extends UploadDocumentContentDto> Supplier<T> getNewEntitySupplier() {
            return () -> (T) new ServicePaymentDto();
        }
    },

    /**
     * Задание на платеж.
     * Содержит текст документа «Задание на платеж» в формате ASCII и атрибуты документа.
     */
    TN_PAYMENT_DOCUMENT {
        @Override
        public <T extends UploadDocumentContentDto> Class<T> getClazz() {
            return (Class<T>) PaymentAssignmentDocumentDto.class;
        }

        @Override
        public <T extends UploadDocumentContentDto> Supplier<T> getNewEntitySupplier() {
            return () -> (T) new PaymentAssignmentDocumentDto();
        }
    },

    /**
     * Изменение тарифов.
     * Содержит текст документа «Задание на платеж» в формате ASCII и атрибуты документа.
     */
    TN_DP_PAY {
        @Override
        public <T extends UploadDocumentContentDto> Class<T> getClazz() {
            return (Class<T>) PaymentAssignmentDocumentDto.class;
        }

        @Override
        public <T extends UploadDocumentContentDto> Supplier<T> getNewEntitySupplier() {
            return () -> (T) new PaymentAssignmentDocumentDto();
        }
    },

    /**
     * Маршрутное поручение.
     * Содержит текст документа «Маршрутное поручение» в формате ASCII и атрибуты документа.
     */
    TN_MPDOC {
        @Override
        public <T extends UploadDocumentContentDto> Class<T> getClazz() {
            return (Class<T>) RouteTelegramDocumentDto.class;
        }

        @Override
        public <T extends UploadDocumentContentDto> Supplier<T> getNewEntitySupplier() {
            return () -> (T) new RouteTelegramDocumentDto();
        }
    },

    /**
     * Доп. МП.
     * Содержит текст документа «Доп. МП».
     */
    TN_DOP_MP {
        @Override
        public <T extends UploadDocumentContentDto> Class<T> getClazz() {
            return (Class<T>) RouteTelegramCorrectionDocumentDto.class;
        }

        @Override
        public <T extends UploadDocumentContentDto> Supplier<T> getNewEntitySupplier() {
            return () -> (T) new RouteTelegramCorrectionDocumentDto();
        }
    },

    /**
     * Удаление заказа.
     * Содержит текст документа «Удаление заказа».
     */
    TN_REMOV {
        @Override
        public <T extends UploadDocumentContentDto> Class<T> getClazz() {
            return (Class<T>) OrderRemovalDocumentDto.class;
        }

        @Override
        public <T extends UploadDocumentContentDto> Supplier<T> getNewEntitySupplier() {
            return () -> (T) new OrderRemovalDocumentDto();
        }
    },

    /**
     * Удаление задания на платеж.
     * Содержит текст документа «Удаление задания на платеж».
     */
    TN_REMOV_ZP {
        @Override
        public <T extends UploadDocumentContentDto> Class<T> getClazz() {
            return (Class<T>) OrderRemovalDocumentDto.class;
        }

        @Override
        public <T extends UploadDocumentContentDto> Supplier<T> getNewEntitySupplier() {
            return () -> (T) new OrderRemovalDocumentDto();
        }
    },

    /**
     * Полный перечень всех участков маршрута с тарифами транспортировки нефти.
     */
    TN_TARIFF_CATALOG {
        @Override
        public <T extends UploadDocumentContentDto> Class<T> getClazz() {
            return (Class<T>) TariffCatalogItemDto.class;
        }

        @Override
        public <T extends UploadDocumentContentDto> Supplier<T> getNewEntitySupplier() {
            return () -> (T) new TariffCatalogItemDto();
        }
    },

    /**
     * Справка по поставке нефтепродуктов в пункты назначения по МП.
     * Содержит сводку с актами слива из трубы в конечных пунктах транспортировки.
     */
    TN_ROUTE_TELEGRAM_RECEIPTS {
        @Override
        public <T extends UploadDocumentContentDto> Class<T> getClazz() {
            return (Class<T>) RouteTelegramReceiptDto.class;
        }

        @Override
        public <T extends UploadDocumentContentDto> Supplier<T> getNewEntitySupplier() {
            return () -> (T) new RouteTelegramReceiptDto();
        }
    },

    /**
     * Сверка МП.
     * Содержит данные по заявленным и отгруженным объемам МП накопленным итогом на дату.
     */
    TN_ROUTE_TELEGRAM_RECONCILIATION {
        @Override
        public <T extends UploadDocumentContentDto> Class<T> getClazz() {
            return (Class<T>) RouteTelegramReconciliationDto.class;
        }

        @Override
        public <T extends UploadDocumentContentDto> Supplier<T> getNewEntitySupplier() {
            return () -> (T) new RouteTelegramReconciliationDto();
        }
    },

    /**
     * Данные по актам слива/погрузки из пунктов перевалки/терминалов.
     */
    TRANSSHIPMENT_ACT_UPLOADS {
        @Override
        public <T extends UploadDocumentContentDto> Class<T> getClazz() {
            return (Class<T>) TransshipmentActUploadDto.class;
        }

        @Override
        public <T extends UploadDocumentContentDto> Supplier<T> getNewEntitySupplier() {
            return () -> (T) new TransshipmentActUploadDto();
        }
    },

    /**
     * Данные квартальной плановой заявки.
     */
    QUARTER_PLANNED_ORDER_UPLOADS {
        @Override
        public <T extends UploadDocumentContentDto> Class<T> getClazz() {
            return (Class<T>) PlannedOrderUploadDto.class;
        }

        @Override
        public <T extends UploadDocumentContentDto> Supplier<T> getNewEntitySupplier() {
            return () -> (T) new PlannedOrderUploadDto();
        }
    },

    /**
     * Данные годовой плановой заявки.
     */
    YEAR_PLANNED_ORDER_UPLOADS {
        @Override
        public <T extends UploadDocumentContentDto> Class<T> getClazz() {
            return (Class<T>) PlannedOrderUploadDto.class;
        }

        @Override
        public <T extends UploadDocumentContentDto> Supplier<T> getNewEntitySupplier() {
            return () -> (T) new PlannedOrderUploadDto();
        }
    },

    /**
     * Данные по актам слива/погрузки из пунктов перевалки/терминалов (миграция).
     */
    MIGRATION_TRANSSHIPMENT_ACT_UPLOADS {
        @Override
        public <T extends UploadDocumentContentDto> Class<T> getClazz() {
            return (Class<T>) TransshipmentActMigrationDto.class;
        }

        @Override
        public <T extends UploadDocumentContentDto> Supplier<T> getNewEntitySupplier() {
            return () -> (T) new TransshipmentActMigrationDto();
        }
    };

    public abstract <T extends UploadDocumentContentDto> Class<T> getClazz();

    public abstract <T extends UploadDocumentContentDto> Supplier<T> getNewEntitySupplier();
}
