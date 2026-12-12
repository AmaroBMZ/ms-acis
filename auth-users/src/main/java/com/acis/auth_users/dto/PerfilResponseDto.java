package com.acis.auth_users.dto;

import com.acis.auth_users.model.Rol;
import com.acis.auth_users.model.Usuario;

/** Perfil propio con JWT renovado para continuar usando el servicio tras cambiar el correo. */
public class PerfilResponseDto {
    private Long id;
    private String rut;
    private String nombre;
    private String email;
    private Rol rol;
    private Boolean activo;
    private String token;

    public PerfilResponseDto(Long id, String rut, String nombre, String email, Rol rol, Boolean activo, String token) {
        this.id = id;
        this.rut = rut;
        this.nombre = nombre;
        this.email = email;
        this.rol = rol;
        this.activo = activo;
        this.token = token;
    }

    public static PerfilResponseDto fromEntity(Usuario usuario, String token) {
        return new PerfilResponseDto(usuario.getId(), usuario.getRut(), usuario.getNombre(), usuario.getEmail(),
                usuario.getRol(), usuario.getActivo(), token);
    }

    public Long getId() { return id; }
    public String getRut() { return rut; }
    public String getNombre() { return nombre; }
    public String getEmail() { return email; }
    public Rol getRol() { return rol; }
    public Boolean getActivo() { return activo; }
    public String getToken() { return token; }
}
