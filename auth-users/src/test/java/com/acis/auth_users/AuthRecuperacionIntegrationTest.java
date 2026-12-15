package com.acis.auth_users;
// Verifica la recuperación de clave y la actualización de perfil.

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@org.springframework.context.annotation.Import(AuthRecuperacionIntegrationTest.CorreoPrueba.class)
class AuthRecuperacionIntegrationTest {
    @Autowired private MockMvc mvc;
    @Autowired private CapturadorCorreo capturador;

    @Test
    void generaTokenLoEntregaAlCorreoYLoConsumeUnaSolaVez() throws Exception {
        capturador.ultimo = null;

        mvc.perform(post("/api/auth/recuperar-clave")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"identificador\":\"cliente@acis.cl\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensaje").isNotEmpty())
                .andExpect(jsonPath("$.token").doesNotExist());
        assertNotNull(capturador.ultimo);
        assertEquals("cliente@acis.cl", capturador.ultimo.getTo()[0]);
        String cuerpo = capturador.ultimo.getText();
        assertTrue(cuerpo.contains("30 minutos"));
        String token = cuerpo.split("contraseña: ")[1].split("\\R")[0];

        mvc.perform(post("/api/auth/restablecer-clave")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"token\":\"" + token + "\",\"nuevaClave\":\"ClaveNueva123\"}"))
                .andExpect(status().isOk());
        String sesionJson = mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"identificador\":\"cliente@acis.cl\",\"clave\":\"ClaveNueva123\"}"))
                .andReturn().getResponse().getContentAsString();
        String tokenSesion = com.jayway.jsonpath.JsonPath.read(sesionJson, "$.token");
        mvc.perform(get("/api/usuarios/perfil").header("Authorization", "Bearer " + tokenSesion))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("cliente@acis.cl"));
        String perfilJson = mvc.perform(put("/api/usuarios/perfil")
                        .header("Authorization", "Bearer " + tokenSesion)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Cliente actualizado\",\"email\":\"cliente.actualizado@acis.cl\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andReturn().getResponse().getContentAsString();
        String tokenRenovado = com.jayway.jsonpath.JsonPath.read(perfilJson, "$.token");
        mvc.perform(get("/api/usuarios/perfil").header("Authorization", "Bearer " + tokenRenovado))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("cliente.actualizado@acis.cl"))
                .andExpect(jsonPath("$.nombre").value("Cliente actualizado"));
        mvc.perform(get("/api/usuarios/perfil").header("Authorization", "Bearer " + tokenSesion))
                .andExpect(status().isUnauthorized());
        mvc.perform(post("/api/auth/restablecer-clave")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"token\":\"" + token + "\",\"nuevaClave\":\"OtraClave123\"}"))
                .andExpect(status().isBadRequest());
    }

    @TestConfiguration
    static class CorreoPrueba {
        @Bean
        @Primary
        CapturadorCorreo capturadorCorreo() { return new CapturadorCorreo(); }
    }

    static class CapturadorCorreo extends org.springframework.mail.javamail.JavaMailSenderImpl {
        org.springframework.mail.SimpleMailMessage ultimo;
        @Override public void send(org.springframework.mail.SimpleMailMessage mensaje) { ultimo = mensaje; }
    }
}
