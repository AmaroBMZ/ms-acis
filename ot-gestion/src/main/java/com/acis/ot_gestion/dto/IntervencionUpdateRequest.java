package com.acis.ot_gestion.dto;

/** Define los datos intercambiados y validados en la API. */
public record IntervencionUpdateRequest(
        String checkIn,
        String ubicacionCheckIn,
        String checkOut,
        String diagnostico,
        String actividad,
        String materiales,
        String fotoEvidencia,
        String checkInPor,
        String finalizadaPor, String estadoDestino) {
}
