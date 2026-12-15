package com.acis.ot_gestion.model;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.Instant;
/** Guarda los datos de la orden, su asignación y las marcas de terreno que consulta la app. */
@Entity @Table(name="ordenes_trabajo", uniqueConstraints=@UniqueConstraint(columnNames="codigo_ot"))
public class OrdenTrabajo {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="codigo_ot",nullable=false,unique=true) private String codigoOt;
 @Column(nullable=false) private String clienteCorreo;
 @Column(nullable=false) private String local;
 private String ubicacionLocal;
 @Column(nullable=false) private String equipo;
 @Column(nullable=false,length=2000) private String descripcion;
 @Column(nullable=false) private String fechaProgramada;
 @Enumerated(EnumType.STRING) @Column(nullable=false) private TipoOt tipo;
 @Enumerated(EnumType.STRING) @Column(nullable=false) private PrioridadOt prioridad;
 @Enumerated(EnumType.STRING) @Column(nullable=false) private EstadoOt estado=EstadoOt.CREADA;
 private String tecnicoAsignado;
 @ManyToOne(fetch=FetchType.EAGER) @JoinColumn(name="equipo_trabajo_id") @JsonIgnore private EquipoTrabajo equipoTrabajo;
 @Column(name="equipo_trabajo_nombre_snapshot") private String equipoTrabajoNombreSnapshot;
 @Column(name="tecnicos_equipo_snapshot", length=3000) private String tecnicosEquipoSnapshot;
 private String checkInPor;
 private String finalizadaPor;
 private String checkIn, ubicacionCheckIn, checkOut;
 @Column(length=3000) private String diagnostico, actividad, materiales, observacionCliente, respuestaTecnico;
 private String fechaConformidad, fotoEvidencia;
 private Long ultimaActualizacion=System.currentTimeMillis();
 @PrePersist @PreUpdate void touch(){ultimaActualizacion=Instant.now().toEpochMilli();}
 public Long getId(){return id;} public String getCodigoOt(){return codigoOt;} public void setCodigoOt(String v){codigoOt=v;}
 public String getClienteCorreo(){return clienteCorreo;} public void setClienteCorreo(String v){clienteCorreo=v;}
 public String getLocal(){return local;} public void setLocal(String v){local=v;} public String getEquipo(){return equipo;} public void setEquipo(String v){equipo=v;}
 public String getUbicacionLocal(){return ubicacionLocal;} public void setUbicacionLocal(String v){ubicacionLocal=v;}
 public String getDescripcion(){return descripcion;} public void setDescripcion(String v){descripcion=v;} public String getFechaProgramada(){return fechaProgramada;} public void setFechaProgramada(String v){fechaProgramada=v;}
 public TipoOt getTipo(){return tipo;} public void setTipo(TipoOt v){tipo=v;} public PrioridadOt getPrioridad(){return prioridad;} public void setPrioridad(PrioridadOt v){prioridad=v;}
 public EstadoOt getEstado(){return estado;} public void setEstado(EstadoOt v){estado=v;} public String getTecnicoAsignado(){return tecnicoAsignado;} public void setTecnicoAsignado(String v){tecnicoAsignado=v;}
 public EquipoTrabajo getEquipoTrabajo(){return equipoTrabajo;} public void setEquipoTrabajo(EquipoTrabajo v){equipoTrabajo=v;}
 @Transient public Long getEquipoTrabajoId(){return equipoTrabajo==null?null:equipoTrabajo.getId();}
 @Transient public String getEquipoTrabajoNombre(){return equipoTrabajoNombreSnapshot!=null&&!equipoTrabajoNombreSnapshot.isBlank()?equipoTrabajoNombreSnapshot:(equipoTrabajo==null?null:equipoTrabajo.getNombre());}
 /** Las órdenes antiguas que carecen de una copia de los integrantes usan el equipo vinculado. */
 @Transient public java.util.Set<String> getTecnicosEquipo(){
  if(tecnicosEquipoSnapshot!=null&&!tecnicosEquipoSnapshot.isBlank()) return new java.util.LinkedHashSet<>(java.util.Arrays.asList(tecnicosEquipoSnapshot.split("\\|")));
  return equipoTrabajo==null?java.util.Set.of():equipoTrabajo.getTecnicoCorreos();
 }
 public void guardarSnapshotEquipo(EquipoTrabajo equipo){
  equipoTrabajoNombreSnapshot=equipo==null?null:equipo.getNombre();
  tecnicosEquipoSnapshot=equipo==null?null:String.join("|",equipo.getTecnicoCorreos());
 }
 public String getCheckInPor(){return checkInPor;} public void setCheckInPor(String v){checkInPor=v;}
 public String getFinalizadaPor(){return finalizadaPor;} public void setFinalizadaPor(String v){finalizadaPor=v;}
 public String getCheckIn(){return checkIn;} public void setCheckIn(String v){checkIn=v;} public String getUbicacionCheckIn(){return ubicacionCheckIn;} public void setUbicacionCheckIn(String v){ubicacionCheckIn=v;}
 public String getCheckOut(){return checkOut;} public void setCheckOut(String v){checkOut=v;} public String getDiagnostico(){return diagnostico;} public void setDiagnostico(String v){diagnostico=v;}
 public String getActividad(){return actividad;} public void setActividad(String v){actividad=v;} public String getMateriales(){return materiales;} public void setMateriales(String v){materiales=v;}
 public String getObservacionCliente(){return observacionCliente;} public void setObservacionCliente(String v){observacionCliente=v;} public String getRespuestaTecnico(){return respuestaTecnico;} public void setRespuestaTecnico(String v){respuestaTecnico=v;}
 public String getFechaConformidad(){return fechaConformidad;} public void setFechaConformidad(String v){fechaConformidad=v;} public String getFotoEvidencia(){return fotoEvidencia;} public void setFotoEvidencia(String v){fotoEvidencia=v;}
 public Long getUltimaActualizacion(){return ultimaActualizacion;}
}
