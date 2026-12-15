package com.acis.ot_gestion.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.util.Set;

/** Define los datos intercambiados y validados en la API. */
public record EquipoTrabajoRequest(@NotBlank String nombre, @NotEmpty Set<String> tecnicoCorreos) { }
