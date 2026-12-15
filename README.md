# ACIS · Microservicios

Backend de la [aplicación Android ACIS](https://github.com/AmaroBMZ/acis), desarrollado con Java y Spring Boot. PostgreSQL conserva las cuentas, órdenes e intervenciones en bases separadas.

## Servicios

| Servicio | Función | Puerto interno |
|---|---|---:|
| gateway | Entrada HTTP y validación de sesión | 8080 |
| auth-users | Acceso y administración de cuentas | 8081 |
| ot-gestion | Órdenes y equipos de trabajo | 8082 |
| terain-photo | Check-in, informe y fotografías | 8083 |
| postgres | Bases acis_auth, acis_ot y acis_intervenciones | 5432 |
| mailpit | Correo de recuperación en desarrollo | 8025 para la interfaz |

## Ejecutar con Docker

Desde esta carpeta ejecuta

```powershell
docker compose up -d --build
docker compose ps
docker compose logs -f gateway
```

El gateway se expone en `http://localhost:8080/`. Mailpit se abre en `http://localhost:8025/`. Para detener los servicios y conservar los datos usa `docker compose down`. La opción `-v` elimina el volumen de la base.

Para consultar órdenes en PostgreSQL

```powershell
docker compose exec postgres psql -U acis -d acis_ot
```

Las variables de desarrollo se pueden personalizar mediante `.env` a partir de `.env.example`. Cambia las contraseñas y el secreto JWT antes de publicar los servicios.

## API y pruebas

La aplicación documenta las rutas propias y las de Open-Meteo en su [README](https://github.com/AmaroBMZ/acis#endpoints). Las solicitudes protegidas usan un token Bearer. La autorización depende del rol y de la operación.

Desde cada carpeta de servicio ejecuta

```powershell
.\mvnw.cmd test
```

El 15 de diciembre de 2026 pasaron 9 pruebas entre los cuatro módulos. Las pruebas automatizadas usan su configuración de prueba. Docker Compose utiliza PostgreSQL para la persistencia del backend.

Los documentos auxiliares asociados a la aplicación y al backend se guardan localmente fuera de estos repositorios en `C:\Users\amaro\Desktop\acis documnetacion`.
