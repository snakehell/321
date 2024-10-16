package com.icicall.lukoil.superproject.upload.files.importer.impl;

import com.icicall.lukoil.superproject.common.uploads.UploadResult;
import com.icicall.lukoil.superproject.common.uploads.UploadStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class UploadDocumentStagedImporter {

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public <D, E> UploadResult<E> importData(D dto, Config<D, E> config) {
        return importData(dto, config, UploadResult.builder());
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public <D, E> UploadResult<E> importData(D dto, Config<D, E> config, UploadResult.Builder<E> status) {
        try {
            doImport(dto, config, status);
            defineUploadStatus(status);

            if (status.hasErrors()) {
                TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            }
            return status.build();
        } catch (Exception e) {
            log.error("Import error", e);
            status.addSysError(e.getMessage());
            status.withStatus(UploadStatus.SYS_ERROR);
            return status.build();
        }
    }

    private static <D, E> void doImport(D dto, Config<D, E> config, UploadResult.Builder<E> status) {
        config.getDtoValidationStrategy().validate(dto, status);
        if (status.hasErrors() || status.isSkipped()) {
            return;
        }

        Optional<E> found = config.getEntitySearchStrategy().findCorrespondingEntity(dto, status);
        if (status.hasErrors() || status.isSkipped()) {
            return;
        }

        final boolean isNewEntity = found.isEmpty();

        E entity = found.orElseGet(() -> config.getNewEntitySupplier().get());
        if (status.hasErrors() || status.isSkipped()) {
            return;
        }

        config.getDtoMergeStrategy().merge(dto, entity, status);
        if (status.hasErrors() || status.isSkipped()) {
            return;
        }

        E result = config.getEntitySaveStrategy().save(entity, status);
        if (status.hasErrors() || status.isSkipped()) {
            return;
        }

        status.addInfo(isNewEntity ? "Entity created" : "Entity updated")
                .withObject(result);
    }

    private <E> void defineUploadStatus(UploadResult.Builder<E> status) {
        if (status.isSkipped()) {
            return;
        }

        if (status.hasSysErrors()) {
            status.withStatus(UploadStatus.SYS_ERROR);
        } else if (status.hasErrors()) {
            status.withStatus(UploadStatus.PROCESSING_ERROR);
        } else {
            status.withStatus(UploadStatus.SUCCESS);
        }
    }
}
