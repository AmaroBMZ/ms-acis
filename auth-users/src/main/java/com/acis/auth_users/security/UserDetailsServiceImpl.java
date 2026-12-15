package com.acis.auth_users.security;

import com.acis.auth_users.model.Usuario;
import com.acis.auth_users.repository.UsuarioRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/** Adapta las cuentas persistidas a Spring Security. */
@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;

    public UserDetailsServiceImpl(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String identificador) throws UsernameNotFoundException {
        Usuario usuario = usuarioRepository.findByIdentificador(identificador)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado con identificador: " + identificador));

        return UsuarioPrincipal.build(usuario);
    }
}
