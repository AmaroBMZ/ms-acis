package com.acis.auth_users.service;
// Verifica la notificación de recuperación por correo.

import org.junit.jupiter.api.Test;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class NotificadorRecuperacionCorreoTest {
    @Test
    void enviaTokenAlCorreoDeLaCuentaConVigencia() {
        JavaMailSender sender = mock(JavaMailSender.class);
        NotificadorRecuperacionCorreo notificador = new NotificadorRecuperacionCorreo(sender, "no-reply@acis.local");

        notificador.enviar("persona@acis.cl", "Persona", "token-demo-123");

        verify(sender).send(argThat((SimpleMailMessage correo) -> {
            assertEquals("persona@acis.cl", correo.getTo()[0]);
            assertEquals("Recuperación de contraseña ACIS", correo.getSubject());
            return correo.getText().contains("token-demo-123") && correo.getText().contains("30 minutos");
        }));
    }
}
