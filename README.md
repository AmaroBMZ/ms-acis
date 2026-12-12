# ACIS microservicios

Backend ACIS en Spring Boot 3 y Java 21. auth-users, ot-gestion y terain-photo usan bases PostgreSQL separadas; gateway expone el acceso de la aplicación en el puerto 8080.

## Iniciar todo con Docker

Desde esta carpeta ejecuta:

    docker compose up --build

La primera compilación puede tardar unos minutos. Espera a que los cuatro servicios indiquen que iniciaron. Docker crea un volumen persistente para PostgreSQL y tres bases: acis_auth, acis_ot y acis_intervenciones. Las tablas y usuarios de demostración se crean al arrancar cada servicio.

Para detener los servicios sin borrar los datos:

    docker compose down

El gateway queda disponible en http://localhost:8080. En un emulador Android, el host del computador se alcanza como http://10.0.2.2:8080/; la variante debug de la app ya usa esa dirección. Para un teléfono físico, compila con la IP local del computador:

    .\gradlew.bat assembleDebug -PACIS_DEBUG_API_BASE_URL=http://192.168.1.10:8080/

Sustituye la IP por la dirección LAN del computador y permite conexiones entrantes al puerto 8080 en el firewall. La dirección de publicación de la app se configura separadamente con ACIS_RELEASE_API_BASE_URL.

## Cuentas de demostración

| Perfil | Correo | Clave |
|---|---|---|
| Administrador | admin@acis.cl | Admin123! |
| Planificador | planificador@acis.cl | Planif123! |
| Técnico | tecnico@acis.cl | Tecnico123! |
| Cliente | cliente@acis.cl | Cliente123! |
| Segundo cliente | cliente2@acis.cl | Cliente2_123! |

Estas claves son únicamente para desarrollo. Cambia POSTGRES_PASSWORD y JWT_SECRET antes de un despliegue real. .env.example muestra las variables configurables; puedes copiarlo a .env para personalizar Compose.

## Servicios

| Servicio | Puerto interno | Base de datos |
|---|---:|---|
| gateway | 8080 | — |
| auth-users | 8081 | acis_auth |
| ot-gestion | 8082 | acis_ot |
| terain-photo | 8083 | acis_intervenciones |
| PostgreSQL | 5432 | — |

Los servicios hablan entre sí mediante nombres DNS de Compose. PostgreSQL solo se requiere para el backend; la app conserva SQLite local como caché para borradores y uso sin conexión.

## Ejecución local sin Docker

También puedes ejecutar PostgreSQL en Docker y lanzar los servicios desde sus carpetas con mvnw.cmd spring-boot:run. Configura DB_URL, DB_USER, DB_PASSWORD y la misma JWT_SECRET en los cuatro procesos; usa OT_GESTION_URL=http://localhost:8082 para terain-photo y las variables AUTH_USERS_URL, OT_GESTION_URL y TERAIN_PHOTO_URL para el gateway.