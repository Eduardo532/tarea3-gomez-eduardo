# Tarea 3 - Ingeniería de Software

Sistema de validación de solicitudes de préstamo de libros para la Biblioteca Central de la Universidad de La Frontera.

- **Estudiante:** Eduardo Gómez
- **Usuario de GitHub:** Eduardo532
- **Tecnologías:** Java 21, Spring Boot 4.1.1, Maven, JaCoCo

## Ejecución local

```bash
./mvnw spring-boot:run
```

## Ejemplo de uso (`curl`)

### Solicitud válida (HTTP 200)

```bash
curl -X POST http://localhost:8080/api/prestamos/validar \
  -H "Content-Type: application/json" \
  -d '{"cadena":"INF-0042,20.345.678-6,estudiante,2026-11-10,2026-11-17"}'
```

### Solicitud con errores de validación (HTTP 200)

```bash
curl -X POST http://localhost:8080/api/prestamos/validar \
  -H "Content-Type: application/json" \
  -d '{"cadena":"INF-0042,20.345.678-9,estudiante,2026-11-10,2026-11-25"}'
```

### Solicitud con cantidad incorrecta de campos (HTTP 400)

```bash
curl -X POST http://localhost:8080/api/prestamos/validar \
  -H "Content-Type: application/json" \
  -d '{"cadena":"INF-0042,20.345.678-6"}'
```
