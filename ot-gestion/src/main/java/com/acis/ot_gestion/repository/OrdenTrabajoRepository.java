package com.acis.ot_gestion.repository;
import com.acis.ot_gestion.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
/** Define el acceso de Spring Data a la entidad persistida. */
public interface OrdenTrabajoRepository extends JpaRepository<OrdenTrabajo,Long> {
 Optional<OrdenTrabajo> findByCodigoOt(String codigoOt); boolean existsByCodigoOt(String codigoOt);
 List<OrdenTrabajo> findByClienteCorreoIgnoreCase(String correo); List<OrdenTrabajo> findByTecnicoAsignadoIgnoreCase(String correo);
 List<OrdenTrabajo> findByEquipoTrabajoIn(List<com.acis.ot_gestion.model.EquipoTrabajo> equipos);
 List<OrdenTrabajo> findByEquipoTrabajo_Id(Long equipoTrabajoId);
 List<OrdenTrabajo> findByEquipoTrabajo_IdAndEstadoNot(Long equipoTrabajoId, EstadoOt estado);
 boolean existsByEquipoTrabajo_IdAndEstadoNot(Long equipoTrabajoId, EstadoOt estado);
 List<OrdenTrabajo> findByEstado(EstadoOt estado);
}
