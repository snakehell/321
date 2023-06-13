package com.icicall.lukoil.superproject.application.tankerloads;

import com.icicall.lukoil.superproject.domain.main.tankerloads.Tankerload;
import lombok.NonNull;

import java.util.UUID;

public interface Tankerloads {

    Tankerload get(@NonNull UUID id);

    Tankerload add(Tankerload tankerload);
}
