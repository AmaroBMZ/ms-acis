package com.acis.ot_gestion.model;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.util.LinkedHashSet;
import java.util.Set;

/** Representa un concepto persistente o un estado del dominio. */
@Entity
@Table(name = "equipos_trabajo", uniqueConstraints = @UniqueConstraint(name = "uk_equipo_trabajo_nombre", columnNames = "nombre"))
public class EquipoTrabajo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String nombre;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "equipo_trabajo_tecnicos", joinColumns = @JoinColumn(name = "equipo_trabajo_id"),
            uniqueConstraints = @UniqueConstraint(name = "uk_tecnico_un_equipo", columnNames = "tecnico_correo"))
    @Column(name = "tecnico_correo", nullable = false, length = 254)
    private Set<String> tecnicoCorreos = new LinkedHashSet<>();

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public Set<String> getTecnicoCorreos() { return tecnicoCorreos; }
    public void setTecnicoCorreos(Set<String> correos) { tecnicoCorreos = new LinkedHashSet<>(correos); }
}
