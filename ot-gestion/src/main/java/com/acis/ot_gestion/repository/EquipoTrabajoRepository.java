package com.acis.ot_gestion.repository;

import com.acis.ot_gestion.model.EquipoTrabajo;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/** Define el acceso de Spring Data a la entidad persistida. */
public interface EquipoTrabajoRepository extends JpaRepository<EquipoTrabajo, Long> {
    boolean existsByNombreIgnoreCase(String nombre);
    @Query("select distinct e from EquipoTrabajo e join e.tecnicoCorreos t where lower(t) = lower(:correo)")
    Optional<EquipoTrabajo> findByTecnicoCorreoIgnoreCase(@Param("correo") String correo);
    @Query("select distinct e from EquipoTrabajo e join e.tecnicoCorreos t where lower(t) = lower(:correo)")
    List<EquipoTrabajo> findAllByTecnicoCorreoIgnoreCase(@Param("correo") String correo);
}
