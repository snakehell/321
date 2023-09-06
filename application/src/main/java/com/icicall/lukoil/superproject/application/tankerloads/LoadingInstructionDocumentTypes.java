package com.icicall.lukoil.superproject.application.tankerloads;

import com.icicall.lukoil.superproject.domain.main.tankerloads.LoadingInstructionDocumentType;

import java.util.List;

public interface LoadingInstructionDocumentTypes {
    List<LoadingInstructionDocumentType> getAll(Boolean binding);
}
