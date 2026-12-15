package com.acis.ot_gestion.service;

import com.acis.ot_gestion.dto.EquipoTrabajoRequest;
import com.acis.ot_gestion.model.EquipoTrabajo;
import com.acis.ot_gestion.model.EstadoOt;
import com.acis.ot_gestion.repository.EquipoTrabajoRepository;
import com.acis.ot_gestion.repository.OrdenTrabajoRepository;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/** Mantiene la pertenencia de los técnicos y aplica las reglas de edición mientras haya órdenes abiertas. */
@Service
public class EquipoTrabajoService {
    private final EquipoTrabajoRepository equipos;
    private final OrdenTrabajoRepository ordenes;

    public EquipoTrabajoService(EquipoTrabajoRepository equipos, OrdenTrabajoRepository ordenes) {
        this.equipos = equipos;
        this.ordenes = ordenes;
    }

    @Transactional(readOnly = true)
    public List<EquipoTrabajo> listar(String correo, String rol) {
        if ("PLANIFICADOR".equals(rol)) return equipos.findAll().stream()
                .sorted(java.util.Comparator.comparing(EquipoTrabajo::getNombre, String.CASE_INSENSITIVE_ORDER)).toList();
        if ("TECNICO".equals(rol)) return equipos.findAllByTecnicoCorreoIgnoreCase(correo);
        throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Solo planificadores y técnicos pueden consultar equipos");
    }

    @Transactional
    public EquipoTrabajo crear(EquipoTrabajoRequest request) {
        String nombre = normalizarNombre(request.nombre());
        if (equipos.existsByNombreIgnoreCase(nombre)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un equipo con ese nombre");
        }
        Set<String> miembros = normalizarMiembros(request.tecnicoCorreos());
        validarDisponibilidad(miembros, null);
        EquipoTrabajo nuevo = new EquipoTrabajo();
        nuevo.setNombre(nombre);
        nuevo.setTecnicoCorreos(miembros);
        return equipos.save(nuevo);
    }

    @Transactional
    public EquipoTrabajo actualizar(Long id, EquipoTrabajoRequest request) {
        EquipoTrabajo actual = porId(id);
        String nombre = normalizarNombre(request.nombre());
        boolean nombreRepetido = equipos.findAll().stream().anyMatch(e -> !e.getId().equals(id)
                && e.getNombre().equalsIgnoreCase(nombre));
        if (nombreRepetido) throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un equipo con ese nombre");
        Set<String> miembros = normalizarMiembros(request.tecnicoCorreos());
        boolean quitaIntegrantes = !miembros.containsAll(actual.getTecnicoCorreos());
        var ordenesAbiertas = ordenes.findByEquipoTrabajo_IdAndEstadoNot(id, EstadoOt.CERRADA);
        boolean tieneOrdenesAbiertas = !ordenesAbiertas.isEmpty();
        if (quitaIntegrantes && tieneOrdenesAbiertas) {
            String codigos = ordenesAbiertas.stream().map(orden -> orden.getCodigoOt())
                    .collect(java.util.stream.Collectors.joining(", "));
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "No puedes quitar integrantes mientras haya órdenes abiertas. Primero termina y cierra: " + codigos);
        }
        validarDisponibilidad(miembros, id);
        actual.setNombre(nombre);
        actual.setTecnicoCorreos(miembros);
        var actualizado = equipos.save(actual);
        if (tieneOrdenesAbiertas) {
            // Las órdenes abiertas reciben el nombre y los integrantes actualizados. Las cerradas conservan su copia histórica.
            ordenes.findByEquipoTrabajo_IdAndEstadoNot(id, EstadoOt.CERRADA).forEach(orden -> {
                orden.guardarSnapshotEquipo(actualizado);
                ordenes.save(orden);
            });
            ordenes.flush();
        }
        return actualizado;
    }

    @Transactional
    public void eliminar(Long id) {
        EquipoTrabajo actual = porId(id);
        if (ordenes.existsByEquipoTrabajo_IdAndEstadoNot(id, EstadoOt.CERRADA)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Reasigna o cierra las órdenes abiertas antes de eliminar el equipo");
        }
        // Desvincula las órdenes cerradas antes de borrar el equipo. La copia histórica queda en cada OT.
        ordenes.findByEquipoTrabajo_Id(id).forEach(orden -> {
            orden.setEquipoTrabajo(null);
            ordenes.save(orden);
        });
        ordenes.flush();
        equipos.delete(actual);
    }

    @Transactional(readOnly = true)
    public EquipoTrabajo porId(Long id) {
        return equipos.findById(id).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Equipo no encontrado"));
    }

    private void validarDisponibilidad(Set<String> miembros, Long equipoActual) {
        for (String correo : miembros) {
            equipos.findByTecnicoCorreoIgnoreCase(correo).ifPresent(otro -> {
                if (!otro.getId().equals(equipoActual)) {
                    throw new ResponseStatusException(HttpStatus.CONFLICT,
                            correo + " ya pertenece al equipo " + otro.getNombre());
                }
            });
        }
    }

    private Set<String> normalizarMiembros(Set<String> correos) {
        if (correos == null || correos.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Selecciona al menos un técnico");
        }
        Set<String> resultado = new LinkedHashSet<>();
        for (String correo : correos) {
            if (correo == null || !correo.trim().matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Correo de técnico no válido");
            }
            resultado.add(correo.trim().toLowerCase(Locale.ROOT));
        }
        return resultado;
    }

    private String normalizarNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ingresa el nombre del equipo");
        }
        return nombre.trim();
    }
}
