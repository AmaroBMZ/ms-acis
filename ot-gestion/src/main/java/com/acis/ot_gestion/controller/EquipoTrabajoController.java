package com.acis.ot_gestion.controller;

import com.acis.ot_gestion.dto.EquipoTrabajoRequest;
import com.acis.ot_gestion.model.EquipoTrabajo;
import com.acis.ot_gestion.service.EquipoTrabajoService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Expone las operaciones de administración de equipos. */
@RestController
@RequestMapping("/api/equipos")
public class EquipoTrabajoController {
    private final EquipoTrabajoService service;

    public EquipoTrabajoController(EquipoTrabajoService service) { this.service = service; }

    @GetMapping
    public List<EquipoTrabajo> listar(Authentication authentication) {
        return service.listar(authentication.getName(), rol(authentication));
    }

    @PostMapping
    @PreAuthorize("hasRole('PLANIFICADOR')")
    public ResponseEntity<EquipoTrabajo> crear(@Valid @RequestBody EquipoTrabajoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('PLANIFICADOR')")
    public EquipoTrabajo actualizar(@PathVariable Long id, @Valid @RequestBody EquipoTrabajoRequest request) {
        return service.actualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('PLANIFICADOR')")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    private String rol(Authentication authentication) {
        return authentication.getAuthorities().stream().findFirst()
                .map(a -> a.getAuthority().replace("ROLE_", "")).orElse("");
    }
}
