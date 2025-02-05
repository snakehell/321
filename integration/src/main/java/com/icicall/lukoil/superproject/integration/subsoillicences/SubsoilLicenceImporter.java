package com.icicall.lukoil.superproject.integration.subsoillicences;

import com.icicall.ideal.integrator.importer.api.Config;
import com.icicall.ideal.integrator.importer.api.Importer;
import com.icicall.lukoil.superproject.domain.main.subsoillicences.SubsoilLicence;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import static com.icicall.lukoil.superproject.integration.config.RabbitConfig.KSSS_SUBSOIL_LICENCES_QUEUE;

@Component
@Transactional
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SubsoilLicenceImporter {
    Config<SubsoilLicenceDto, SubsoilLicence> importConfiguration;
    @com.icicall.ideal.integrator.importer.impl.Transactional
    Importer importer;

    @RabbitListener(queues = KSSS_SUBSOIL_LICENCES_QUEUE)
    public void doImport(SubsoilLicenceDto subsoilLicence) {
        importer.importData(subsoilLicence, importConfiguration);
    }
}
