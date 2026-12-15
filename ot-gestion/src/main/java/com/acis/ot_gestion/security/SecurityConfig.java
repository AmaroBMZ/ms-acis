package com.acis.ot_gestion.security;
import org.springframework.context.annotation.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.http.MediaType;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.*;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.Map;
/** Configura las reglas de acceso y los filtros de seguridad. */
@Configuration @EnableMethodSecurity
public class SecurityConfig {
 private static final Logger log = LoggerFactory.getLogger(SecurityConfig.class);
 @Bean SecurityFilterChain chain(HttpSecurity http, JwtFilter jwt, ObjectMapper mapper) throws Exception {
  return http.csrf(c->c.disable()).cors(c->{}).sessionManagement(s->s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
   .authorizeHttpRequests(a->a.dispatcherTypeMatchers(jakarta.servlet.DispatcherType.ERROR).permitAll()
       .anyRequest().authenticated())
   .exceptionHandling(e->e.accessDeniedHandler((request,response,exception)->{
    var auth=SecurityContextHolder.getContext().getAuthentication();
    String roles=auth==null?"sin autenticación":auth.getAuthorities().toString();
    log.warn("Acceso denegado: ruta={}, authorities={}",request.getRequestURI(),roles);
    response.setStatus(403);
    response.setContentType(MediaType.APPLICATION_JSON_VALUE);
    mapper.writeValue(response.getOutputStream(), Map.of("status",403,"mensaje","Acceso denegado. Roles recibidos: "+roles));
   }))
   .headers(h->h.frameOptions(f->f.sameOrigin())).addFilterBefore(jwt,UsernamePasswordAuthenticationFilter.class).build();
 }
}
