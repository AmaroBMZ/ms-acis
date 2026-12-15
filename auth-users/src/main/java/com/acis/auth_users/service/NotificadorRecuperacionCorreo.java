package com.acis.auth_users.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

/** Envía las instrucciones de recuperación por correo. */
@Service
public class NotificadorRecuperacionCorreo {
    private final JavaMailSender mailSender;
    private final String remitente;

    public NotificadorRecuperacionCorreo(
            JavaMailSender mailSender,
            @Value("${acis.mail.from:no-reply@acis.local}") String remitente) {
        this.mailSender = mailSender;
        this.remitente = remitente;
    }

    public void enviar(String email, String nombre, String token) {
        SimpleMailMessage mensaje = new SimpleMailMessage();
        mensaje.setFrom(remitente);
        mensaje.setTo(email);
        mensaje.setSubject("Recuperación de contraseña ACIS");
        mensaje.setText("Hola " + nombre + ",\n\n"
                + "Usa este token para cambiar tu contraseña: " + token + "\n"
                + "El token vence en 30 minutos y solo puede usarse una vez.\n\n"
                + "Si no solicitaste este cambio, ignora este correo.");
        mailSender.send(mensaje);
    }
}
