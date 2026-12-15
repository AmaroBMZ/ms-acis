package com.acis.ot_gestion.config;
import org.springframework.context.annotation.*;import org.springframework.web.servlet.config.annotation.*;
/** Define la política CORS de acceso al gateway. */
@Configuration public class CorsConfig implements WebMvcConfigurer { @Override public void addCorsMappings(CorsRegistry r){r.addMapping("/api/**").allowedOriginPatterns("*").allowedMethods("GET","POST","PUT","PATCH","DELETE","OPTIONS").allowedHeaders("Authorization","Content-Type");} }
