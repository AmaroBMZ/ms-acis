package com.acis.terain_photo.service;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

/** Guarda las evidencias en el directorio configurado. */
@Service
public class StorageService {
    private final Path root;

    public StorageService(@Value("${evidencias.dir}") String dir) {
        root = Paths.get(dir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(root);
        } catch (Exception error) {
            throw new IllegalStateException("No se pudo preparar almacenamiento de evidencias", error);
        }
    }

    public String guardar(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Archivo vacío");
        }
        String type = file.getContentType();
        if (type == null || !type.matches("image/(jpeg|png|webp)")) {
            throw new ResponseStatusException(HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                    "Solo se permiten imágenes JPEG, PNG o WEBP");
        }
        String ext = switch (type) {
            case "image/jpeg" -> ".jpg";
            case "image/png" -> ".png";
            default -> ".webp";
        };
        String name = UUID.randomUUID() + ext;
        try {
            Path destination = root.resolve(name).normalize();
            if (!destination.startsWith(root)) throw new SecurityException("Ruta inválida");
            try (var input = file.getInputStream()) {
                Files.copy(input, destination, StandardCopyOption.REPLACE_EXISTING);
            }
            return name;
        } catch (Exception error) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "No se pudo guardar la evidencia");
        }
    }

    public Path resolver(String name) {
        if (name == null || !name.matches("[a-f0-9-]{36}\\.(jpg|png|webp)")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nombre de evidencia inválido");
        }
        Path path = root.resolve(name).normalize();
        if (!path.startsWith(root) || !Files.isRegularFile(path)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Evidencia no encontrada");
        }
        return path;
    }
}
