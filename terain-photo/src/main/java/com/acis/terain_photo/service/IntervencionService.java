package com.acis.terain_photo.service;

import com.acis.terain_photo.model.Intervencion;
import com.acis.terain_photo.repository.IntervencionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.Map;

/** Guarda una intervención por OT y publica sus datos en ot-gestion para la consulta de los roles autorizados. */
@Service
public class IntervencionService {
    private static final Logger log = LoggerFactory.getLogger(IntervencionService.class);
    private final IntervencionRepository repo;
    private final RestClient ordenes;

    public IntervencionService(IntervencionRepository repo, RestClient ordenesRestClient) {
        this.repo = repo;
        this.ordenes = ordenesRestClient;
    }

    public Intervencion checkIn(String code, String geo, String email, String auth, String fechaEvento) {
        String estado = verificarAsignacion(code, email, auth);
        var intervencion = repo.findByCodigoOt(code).orElseGet(Intervencion::new);
        boolean reintento = intervencion.getCheckIn() != null
                && email.equalsIgnoreCase(intervencion.getTecnicoEmail());
        if (!"ACEPTADA".equals(estado) && !("EN_VISITA".equals(estado) && reintento)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La OT debe estar aceptada antes del check-in");
        }
        if (intervencion.getCheckIn() != null && !reintento) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Check-in ya registrado");
        }
        if (!reintento) {
            intervencion.setCodigoOt(code);
            intervencion.setTecnicoEmail(email);
            intervencion.setCheckIn(fechaValidada(fechaEvento));
            intervencion.setUbicacionCheckIn(geo);
            intervencion = repo.save(intervencion);
        }
        Map<String, Object> datos = new HashMap<>();
        datos.put("estadoDestino", "EN_VISITA");
        datos.put("checkIn", intervencion.getCheckIn());
        datos.put("ubicacionCheckIn", intervencion.getUbicacionCheckIn() == null ? "" : intervencion.getUbicacionCheckIn());
        datos.put("checkInPor", email);
        actualizarDatosOrden(code, auth, datos);
        return intervencion;
    }

    public Intervencion informe(String code, String diagnostico, String actividad,
            String materiales, String email, String auth, String fechaEvento) {
        String estado = verificarAsignacion(code, email, auth);
        var intervencion = obtenerParaIntegrante(code, email, auth);
        boolean reintento = intervencion.getCheckOut() != null && email.equalsIgnoreCase(intervencion.getFinalizadaPor())
                && diagnostico.trim().equals(intervencion.getDiagnostico())
                && actividad.trim().equals(intervencion.getActividad());
        if (!"EN_VISITA".equals(estado) && !("PENDIENTE_CONFORMIDAD".equals(estado) && reintento)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La OT no está en visita");
        }
        if (intervencion.getCheckIn() == null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Registra check-in antes del informe");
        }
        if (!reintento) {
            intervencion.setDiagnostico(diagnostico.trim());
            intervencion.setActividad(actividad.trim());
            intervencion.setMateriales(materiales == null ? "" : materiales.trim());
            intervencion.setCheckOut(fechaValidada(fechaEvento));
            intervencion.setFinalizadaPor(email);
            intervencion = repo.save(intervencion);
        }
        Map<String, Object> datos = new HashMap<>();
        datos.put("estadoDestino", "PENDIENTE_CONFORMIDAD");
        datos.put("checkOut", intervencion.getCheckOut());
        datos.put("diagnostico", intervencion.getDiagnostico());
        datos.put("actividad", intervencion.getActividad());
        datos.put("materiales", intervencion.getMateriales());
        datos.put("finalizadaPor", email);
        actualizarDatosOrden(code, auth, datos);
        return intervencion;
    }
    public void actualizarFotoEnOrdenes(String code, String nombre, String auth) {
        actualizarDatosOrden(code, auth, Map.of("fotoEvidencia", nombre));
    }

    /** Consulta en ot-gestion el estado y la asignación vigentes antes de modificar la intervención. */
    private String verificarAsignacion(String code, String email, String auth) {
        try {
            Map<?, ?> orden = ordenes.get().uri("/api/ordenes/{code}", code)
                    .header("Authorization", auth).retrieve().body(Map.class);
            if (orden == null) {
                throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                        "Respuesta vacía de ot-gestion");
            }
            boolean asignado = email.equalsIgnoreCase(String.valueOf(orden.get("tecnicoAsignado")));
            Object miembros = orden.get("tecnicosEquipo");
            if (miembros instanceof Iterable<?> lista) {
                for (Object miembro : lista) asignado |= email.equalsIgnoreCase(String.valueOf(miembro));
            }
            if (!asignado) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                        "La OT no está asignada a este técnico");
            }
            return String.valueOf(orden.get("estado"));
        } catch (org.springframework.web.client.HttpClientErrorException error) {
            log.warn("ot-gestion rechazó validar {}: HTTP {}, {}", code, error.getStatusCode(),
                    error.getResponseBodyAsString());
            throw new ResponseStatusException(error.getStatusCode(),
                    "ot-gestion rechazó la operación");
        } catch (ResponseStatusException error) {
            throw error;
        } catch (Exception error) {
            log.error("No se pudo validar {} en ot-gestion", code, error);
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "No se pudo validar la OT en ot-gestion");
        }
    }

    public void validarAccesoLectura(String code, String auth) {
        try {
            ordenes.get().uri("/api/ordenes/{code}", code)
                    .header("Authorization", auth).retrieve().toBodilessEntity();
        } catch (org.springframework.web.client.HttpClientErrorException error) {
            throw new ResponseStatusException(error.getStatusCode(), "No tienes acceso a la evidencia");
        } catch (Exception error) {
            log.error("No se pudo validar el acceso a la evidencia de {}", code, error);
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "No se pudo validar el acceso a la OT");
        }
    }

    public String verificarAsignacionParaFoto(String code, String email, String auth) {
        return verificarAsignacion(code, email, auth);
    }

    public Intervencion porFoto(String name) {
        return repo.findByFotoEvidencia(name).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Evidencia sin intervención asociada"));
    }

    public Intervencion obtenerPropia(String code, String email) {
        var intervencion = repo.findByCodigoOt(code).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Intervención no encontrada"));
        if (!email.equalsIgnoreCase(intervencion.getTecnicoEmail())
                && !email.equalsIgnoreCase(intervencion.getFinalizadaPor())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "La intervención pertenece a otro técnico");
        }
        return intervencion;
    }

    /** Devuelve el informe compartido únicamente después de validar la pertenencia actual a la OT. */
    public Intervencion obtenerParaIntegrante(String code, String email, String auth) {
        verificarAsignacion(code, email, auth);
        return repo.findByCodigoOt(code).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Intervención no encontrada"));
    }

    public Intervencion save(Intervencion intervencion) {
        return repo.save(intervencion);
    }

    // Conserva la hora declarada por el dispositivo para eventos sin conexión.
    private String fechaValidada(String fecha) {
        if (fecha == null || fecha.isBlank()) return OffsetDateTime.now().toString();
        try {
            var evento = OffsetDateTime.parse(fecha);
            if (evento.isAfter(OffsetDateTime.now().plusMinutes(5))) {
                throw new IllegalArgumentException("Fecha futura");
            }
            return evento.toString();
        } catch (RuntimeException error) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Fecha de evento inválida");
        }
    }

    private void actualizarEstado(String code, String estado, String auth) {
        try {
            ordenes.patch().uri("/api/ordenes/{code}/estado", code)
                    .header("Authorization", auth)
                    .body(Map.of("estado", estado)).retrieve().toBodilessEntity();
        } catch (Exception error) {
            log.error("ot-gestion rechazó el cambio de estado {} a {}", code, estado, error);
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "No se pudo actualizar el estado en ot-gestion");
        }
    }

    private void actualizarDatosOrden(String code, String auth, Map<String, ?> datos) {
        try {
            ordenes.put().uri("/api/ordenes/{code}/intervencion", code)
                    .header("Authorization", auth).body(datos).retrieve().toBodilessEntity();
        } catch (org.springframework.web.client.HttpClientErrorException error) {
            log.warn("ot-gestion rechazó actualizar intervención {}: HTTP {}, {}", code,
                    error.getStatusCode(), error.getResponseBodyAsString());
            throw new ResponseStatusException(error.getStatusCode(),
                    "ot-gestion rechazó la actualización de la intervención");
        } catch (Exception error) {
            log.error("No se pudo sincronizar intervención {} con ot-gestion", code, error);
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "No se pudo sincronizar la intervención con ot-gestion");
        }
    }
}
