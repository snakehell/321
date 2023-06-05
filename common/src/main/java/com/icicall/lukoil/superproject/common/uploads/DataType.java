package com.icicall.lukoil.superproject.common.uploads;

import com.icicall.lukoil.superproject.common.uploads.filescontent.OrderDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.PaymentAssignmentDocumentDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.RouteTelegramDocumentDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.RouteTelegramReceiptDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.ServiceDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.ServicePaymentDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.TariffCatalogItemDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.TariffSectionDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.UploadDocumentContentDto;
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
    };

    public abstract <T extends UploadDocumentContentDto> Class<T> getClazz();

    public abstract <T extends UploadDocumentContentDto> Supplier<T> getNewEntitySupplier();
}
