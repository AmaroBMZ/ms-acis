// Recibe el código de la orden y la ubicación del check-in.
package com.acis.terain_photo.dto;import jakarta.validation.constraints.NotBlank;public record CheckInRequest(@NotBlank String codigoOt,String ubicacionCheckIn, String fechaEvento){}
