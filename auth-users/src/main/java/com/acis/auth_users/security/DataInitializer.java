package com.acis.auth_users.security;

import com.acis.auth_users.model.Rol;
import com.acis.auth_users.model.Usuario;
import com.acis.auth_users.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Inicializa los datos de demostración cuando corresponde. */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        crearUsuarioSiNoExiste("admin@acis.cl", "11111111-1", "Administrador General",
                "Admin123!", Rol.ADMINISTRADOR, true);
        crearUsuarioSiNoExiste("planificador@acis.cl", "22222222-2", "Planificador de Operaciones",
                "Planif123!", Rol.PLANIFICADOR, true);
        crearUsuarioSiNoExiste("tecnico@acis.cl", "33333333-3", "Técnico de Terreno",
                "Tecnico123!", Rol.TECNICO, true);
        crearUsuarioSiNoExiste("cliente@acis.cl", "44444444-4", "Cliente Solicitante",
                "Cliente123!", Rol.CLIENTE, true);
        crearUsuarioSiNoExiste("cliente2@acis.cl", "66666666-6", "Segundo Cliente",
                "Cliente2_123!", Rol.CLIENTE, true);
        crearUsuarioSiNoExiste("inactivo@acis.cl", "55555555-5", "Usuario Desactivado",
                "Inactivo123!", Rol.CLIENTE, false);
        logger.info("Cuentas de demostración verificadas (5 activas y 1 inactiva)");
    }

    private void crearUsuarioSiNoExiste(String email, String rut, String nombre,
                                        String clavePlana, Rol rol, boolean activo) {
        if (!usuarioRepository.existsByEmailIgnoreCase(email)) {
            Usuario usuario = new Usuario();
            usuario.setEmail(email);
            usuario.setRut(rut);
            usuario.setNombre(nombre);
            usuario.setClave(passwordEncoder.encode(clavePlana));
            usuario.setRol(rol);
            usuario.setActivo(activo);
            usuarioRepository.save(usuario);
            logger.info("Usuario creado: email='{}', rol='{}', activo={}", email, rol, activo);
        }
    }
}