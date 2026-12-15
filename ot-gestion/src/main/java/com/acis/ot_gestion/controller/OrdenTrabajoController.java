package com.acis.ot_gestion.controller;

import com.acis.ot_gestion.dto.OrdenRequest;
import com.acis.ot_gestion.dto.IntervencionUpdateRequest;
import com.acis.ot_gestion.model.EstadoOt;
import com.acis.ot_gestion.service.OrdenTrabajoService;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/** Expone las operaciones de órdenes y sus transiciones. */
@RestController
@RequestMapping("/api/ordenes")
public class OrdenTrabajoController {
    private final OrdenTrabajoService service;

    public OrdenTrabajoController(OrdenTrabajoService service) {
        this.service = service;
    }

    @GetMapping
    public Object listar(@RequestParam(required = false) EstadoOt estado, Authentication auth) {
        return service.listar(auth.getName(), rol(auth), estado);
    }

    @GetMapping("/{codigoOt}")
    public Object buscar(@PathVariable String codigoOt, Authentication auth) {
        return service.buscar(codigoOt, auth.getName(), rol(auth));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','PLANIFICADOR')")
    public ResponseEntity<?> crear(@Valid @RequestBody OrdenRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(request));
    }

    @PutMapping("/{codigoOt}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','PLANIFICADOR')")
    public Object actualizar(@PathVariable String codigoOt, @Valid @RequestBody OrdenRequest request) {
        return service.actualizar(codigoOt, request);
    }

    @PutMapping("/{codigoOt}/asignacion")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','PLANIFICADOR')")
    public Object asignar(@PathVariable String codigoOt, @RequestBody Map<String, String> body) {
        return service.asignar(codigoOt, body.get("tecnicoAsignado"));
    }

    @PatchMapping("/{codigoOt}/estado")
    public Object estado(@PathVariable String codigoOt, @RequestBody Map<String, String> body, Authentication auth) {
        return service.cambiarEstado(codigoOt, EstadoOt.valueOf(body.getOrDefault("estado", "")),
                auth.getName(), rol(auth), body.get("observacionCliente"), body.get("respuestaTecnico"));
    }

    @PutMapping("/{codigoOt}/intervencion")
    @PreAuthorize("hasRole('TECNICO')")
    public Object actualizarIntervencion(@PathVariable String codigoOt,
            @RequestBody IntervencionUpdateRequest body, Authentication auth) {
        return service.actualizarIntervencion(codigoOt, auth.getName(), rol(auth), body);
    }

    @DeleteMapping("/{codigoOt}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','PLANIFICADOR')")
    public ResponseEntity<Void> borrar(@PathVariable String codigoOt) {
        service.borrar(codigoOt);
        return ResponseEntity.noContent().build();
    }

    private String rol(Authentication auth) {
        return auth.getAuthorities().stream().findFirst()
                .map(a -> a.getAuthority().replace("ROLE_", "")).orElse("");
    }
}
