# Tarea 3 - Ingeniería de Software (Validación de Préstamos)

Sistema de validación de solicitudes de préstamo de libros para la Biblioteca Central de la Universidad de La Frontera, desarrollado con Java 21, Spring Boot 4.1.1, Maven y enfoque TDD.

## Datos del Estudiante

* **Nombre:** Alessandro Duarte
* **Usuario de GitHub:** `@rz-eizy`

## Requisitos Técnicos

* Java 21
* Maven
* Spring Boot 4.1.1

## Ejecución del Proyecto

```bash
mvn spring-boot:run
```

## Pruebas y Cobertura (JaCoCo)

```bash
mvn test
```

## Uso del Endpoint

* **Método:** `POST`
* **URL:** `/api/prestamos/validar`

### Ejemplo de llamada con `curl`

```bash
curl -X POST http://localhost:8080/api/prestamos/validar \
  -H "Content-Type: application/json" \
  -d '{"cadena": "INF-0042,20.345.678-6,estudiante,2026-11-10,2026-11-17"}'
```

### Ejemplo de respuesta exitosa (HTTP 200)

```json
{
  "valido": true,
  "mensaje": "Préstamo validado correctamente",
  "timestamp": "2026-12-20T10:20:00Z"
}
```

## Informe SonarQube

### Métricas antes y después de las mejoras

| Métrica | Antes | Después |
| :--- | :--- | :--- |
| Bugs |  1| 0|
| Vulnerabilidades |  0| 0 |
| Cobertura |  81.2% |  > 60%|
| Code Smells |  0|  < 2|

### Registro de commits en `feature/SonarQube`

| Commit | Problema reportado por SonarQube | Cambio realizado |
| :--- | :--- | :--- |
|  |  |  |