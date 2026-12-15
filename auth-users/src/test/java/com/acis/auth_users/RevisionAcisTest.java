package com.acis.auth_users;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import com.acis.auth_users.service.UsuarioService;
import com.acis.auth_users.dto.ModificarPerfilDto;
import com.acis.auth_users.repository.UsuarioRepository;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
@SpringBootTest
class RevisionAcisTest {
    @Autowired UsuarioService service;
    @Autowired UsuarioRepository repo;
    @Test void directorioPorRol(){
        for(String cuenta : List.of("tecnico", "cliente", "planificador")){
            var auth = new UsernamePasswordAuthenticationToken(cuenta+"@acis.cl", null, List.of());
            var codigo = service.listarUsuarios(auth,null,null).getStatusCode().value();
            System.out.println("Directorio: "+cuenta+" "+codigo);
            assertEquals("planificador".equals(cuenta)?200:403,codigo);
        }
    }
    @Test void perfilRechazadoNoDebeCambiarNombre(){
        String correo="cliente@acis.cl";
        var auth = new UsernamePasswordAuthenticationToken(correo,null,List.of());
        String antes = repo.findByEmailIgnoreCase(correo).orElseThrow().getNombre();
        var respuesta = service.modificarPerfil(auth,new ModificarPerfilDto("Nombre transitorio",correo,null,"Cambio12345"));
        assertEquals(400,respuesta.getStatusCode().value());
        String despues = repo.findByEmailIgnoreCase(correo).orElseThrow().getNombre();
        assertEquals(antes,despues);
    }
}
