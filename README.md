# UM Tesoreria Umhub Service

![Java 25](https://img.shields.io/badge/Java-25-%23ED8B00?logo=openjdk)
![Spring Boot 4.2.0](https://img.shields.io/badge/Spring_Boot-4.2.0-%236DB33F?logo=springboot)
![Spring Cloud 2026.0.0](https://img.shields.io/badge/Spring_Cloud-2026.0.0-%236DB33F?logo=spring)
![Maven](https://img.shields.io/badge/Maven-3-%23C71A36?logo=apachemaven)
![Docker](https://img.shields.io/badge/Docker-✓-%232496ED?logo=docker)
![Consul](https://img.shields.io/badge/Consul-Discovery-%23CA2171?logo=consul)
![Apache Kafka](https://img.shields.io/badge/Apache_Kafka-events-%23231F20?logo=apachekafka)
![Caffeine](https://img.shields.io/badge/Caffeine-cache-%23333)
![OpenAPI](https://img.shields.io/badge/OpenAPI-3.0-%2361DAFB?logo=openapiinitiative)
![JUnit](https://img.shields.io/badge/JUnit-6.0.3-%2325A162?logo=junit5)
![GitHub Actions](https://img.shields.io/badge/GitHub_Actions-CI-%232088FF?logo=githubactions)
![Version 0.12.1](https://img.shields.io/badge/Version-0.12.1-%23333?logo=semver)

Microservicio de concentrador (hub) para el sistema de tesorería de la Universidad de Mendoza. Actúa como punto de integración centralizado, exponiendo funcionalidades mediante una API REST (restringida por API Key) y siguiendo una arquitectura hexagonal con puertos y adaptadores. Incluye los módulos `Campaña`, `ReservaVacante`, `Consulta` (datos personales + deuda por número de documento) y `Política Arancelaria` (aplicación de la P.A. por documento), cada uno con su propio modelo de dominio, casos de uso e infraestructura. Utiliza OpenFeign para la comunicación con otros microservicios del ecosistema y Apache Kafka para el procesamiento asincrónico de eventos de pago, con notificaciones integradas al webhook de n8n.

## Stack Tecnológico

- **Java 25**
- **Spring Boot 4.2.0**
- **Spring Cloud 2026.0.0**
- **Maven 3**
- **API Key Authentication** — seguridad mediante header `X-API-Key`
- **Arquitectura Hexagonal** — módulos `Campaña`, `ReservaVacante`, `Consulta` y `Política Arancelaria` con puertos y adaptadores
- **Consul Discovery** — registro y descubrimiento de servicios (sólo instancias con checks en passing; readiness en `/actuator/health/readiness`)
- **OpenFeign + Feign HC5** — cliente HTTP declarativo con Apache HC5
- **SpringDoc OpenAPI 3.3.0** — documentación interactiva de la API
- **Caffeine Cache** — caché en memoria de alto rendimiento
- **Apache Kafka** — consumer idempotente de eventos `payment-processed` (claim de la notificación en core) con reintentos con backoff y `payment-processed.DLT`; los consumers arrancan en `latest` por defecto (`SPRING_KAFKA_CONSUMER_AUTO_OFFSET_RESET`) y el DLT se publica con el JSON del evento, sin el header `__TypeId__`
- **n8n Webhook** — notificación de pagos procesados vía Feign a n8n
- **Actuator** — métricas y monitoreo
- **Docker** — imagen runtime-only con JRE 25 Alpine (el JAR se compila fuera de Docker)

## Requisitos

- JDK 25
- Maven 3
- Consul (o Docker para entornos locales)
- Apache Kafka (obligatorio al arrancar: con `spring.kafka.admin.fail-fast: true` el servicio no levanta si `KafkaAdmin` no puede conectarse ni administrar los topics)

## Ejecución local

```bash
# Compilar
./mvnw clean package

# Ejecutar
./mvnw spring-boot:run
```

## Docker

La imagen es runtime-only (`eclipse-temurin:25-jre-alpine`): requiere el JAR compilado en `target/` antes de construirla (ver `.dockerignore`, que excluye fuentes y sólo incluye `target/um.tesoreria.umhub-service.jar`).

```bash
# Compilar el JAR fuera de Docker
./mvnw -DskipTests package

# Construir y ejecutar la imagen
docker build -t umhub-service .
docker run -p 8080:8080 umhub-service
```

En CI el JAR se genera una sola vez en el job de verificación (`mvn -B verify`) y se pasa al job `build-image` como artefacto.

## API

Todos los endpoints requieren el header `X-API-Key` con la clave configurada.

### Campañas

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| `POST` | `/api/tesoreria/umhub/campanha/` | Crear una nueva campaña |
| `PUT` | `/api/tesoreria/umhub/campanha/update/{id}` | Actualizar una campaña existente |

### Reserva de Vacantes

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| `POST` | `/api/tesoreria/umhub/reservaVacante/vacante/add` | Crear una nueva reserva de vacante |
| `GET` | `/api/tesoreria/umhub/reservaVacante/reserva/status/{id}` | Consultar el estado de una reserva de vacante |

Body esperado para el alta (claves `snake_case` obligatorias: `tipo_documento`, `numero_documento`,
`campanha_id`; `nombre`, `apellido`, `email` e `importe` opcionales):

```json
{
  "tipo_documento": 1,
  "numero_documento": "30123456",
  "nombre": "Maria",
  "apellido": "Garcia",
  "email": "maria@example.com",
  "campanha_id": "550e8400-e29b-41d4-a716-446655440000",
  "importe": 20000
}
```

- Respuesta exitosa: `201` con `{ "success": true, "data": { ... }, "mensaje": "..." }` y claves
  `snake_case`.
- Errores: faltantes o `numero_documento` sin dígitos → `400` con `{ "success": false, "mensaje": "..." }`;
  rechazo `4xx` de core (incluido `422`) → `400` con el detalle del backend; consulta inexistente
  → `404`; cualquier fallo de integración (`5xx`, timeout o conexión) → `502`.

### Consulta de Persona y Deuda (solo lectura)

Datos personales + domicilio/contacto y detalle de deuda usando **sólo el número de documento**
(6 a 10 dígitos; el backend agrega todos los tipos registrados bajo el mismo número).
Formato de respuesta: `{ "success": bool, "data": {...}, "mensaje": "..." }` con claves en `snake_case`.

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| `GET` | `/api/tesoreria/umhub/persona/{numeroDocumento}` | Identidad, tipos de documento, contacto (emails, teléfono, celular) y domicilio |
| `GET` | `/api/tesoreria/umhub/persona/{numeroDocumento}/deuda` | Deuda agregada por chequera (`?extended=true` agrega vencimientos con `init_point` de MercadoPago) |

**Rate limiting**: estos endpoints están limitados por ventana de 1 minuto (`app.rate-limit.requests-per-minute`,
default 60, configurable vía `APP_RATE_LIMIT_PER_MINUTE`; desactivable con `APP_RATE_LIMIT_ENABLED=false`).
Al excederlo se responde `429` con `Retry-After`.

**PII**: la respuesta nunca incluye `password`, `cbu`, `cuit` ni datos de terceros (`emailPagador`);
el filtrado ocurre en `tesoreria-core` (slice `umhub/consulta`).

### Actualización de Política Arancelaria (mutación)

Solicita a `tesoreria-core` la aplicación de la P.A. a todas las cuotas elegibles de un documento.
El hub no reimplementa la regla: delega en el endpoint manual de core.

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| `POST` | `/api/tesoreria/umhub/persona/{numeroDocumento}/politicaArancelaria` | Aplica o simula la P.A. del documento |

Body (el `dryRun` es obligatorio para evitar escrituras accidentales):

```json
{
  "documentoId": 1,
  "dryRun": false
}
```

- `documentoId` es opcional: si se omite se envía `null` y core resuelve todos los tipos del número.
- `dryRun: true` simula; `dryRun: false` escribe `importe3`, `vencimiento3` y `manual` en las
  cuotas elegibles.
- Respuesta: `{ "success": bool, "data": { ... }, "mensaje": "..." }` con claves en `snake_case`.
  `data` incluye contadores, `importe3_incremento` y el detalle informado por core para cada cuota.
  Además informa el resultado de las preferencias de Mercado Pago de las cuotas afectadas:
  `preferencias_verificadas`, `preferencias_actualizadas`, `preferencias_consistentes`,
  `preferencias_omitidas`, `preferencias_error` y `preferencias[]` con `cuota`, `estado`,
  `preference_id`, `init_point`, `importe_antes/despues`, `vencimiento_antes/despues` y `error`.
  Las preferencias se actualizan en la misma llamada después de la P.A., conservando el
  `init_point` existente; con `dryRun: true` no se tocan.
- Errores: documento inválido, `dryRun` ausente o `documentoId <= 0` → `400`; persona inexistente
  → `404`; error de negocio de core (`400`/`422`) se propaga con ese status; cualquier otro fallo
  de integración (incluido `401`/`403` si core exige identidad) → `502`.
- El request hub → core **no** lleva usuario, contraseña ni token: usa la red interna y la
  seguridad ya existente (API key en el hub). Sólo propaga `X-Request-Id` para correlación.
- Queda bajo `/persona`, por lo que hereda el rate limit de 60/min.

## Diagramas de Arquitectura

La documentación incluye los siguientes diagramas Mermaid:

| Diagrama | Archivo | Descripción |
|----------|---------|-------------|
| Arquitectura General | `docs/diagrams/arquitectura-general.mmd` | Visión general del ecosistema y módulos hexagonales |
| Flujo Campaña | `docs/diagrams/flujo-campanha.mmd` | Flujo hexagonal del módulo Campaña |
| Flujo Creación Campaña | `docs/diagrams/flujo-creacion-campanha.mmd` | Secuencia HTTP de creación de campaña |
| Creación Reserva Vacante | `docs/diagrams/flujo-creacion-reservavacante.mmd` | Secuencia HTTP de alta de reserva con validación local y mapeo de errores |
| Flujo Reserva Vacante | `docs/diagrams/flujo-reservavacante.mmd` | Flujo hexagonal del módulo ReservaVacante |
| Consulta Reserva Vacante | `docs/diagrams/flujo-consulta-reservavacante.mmd` | Secuencia HTTP de consulta de estado de reserva |
| Consulta Persona y Deuda | `docs/diagrams/flujo-consulta-persona-deuda.mmd` | Secuencia HTTP de consulta por número de documento vía core |
| Actualización P.A. | `docs/diagrams/flujo-politica-arancelaria.mmd` | Secuencia HTTP de actualización de P.A. por documento vía core, con sincronización de preferencias de Mercado Pago |
| Flujo Pago Kafka | `docs/diagrams/flujo-pago-kafka.mmd` | Flujo idempotente de eventos de pago: claim en core, notificación a n8n, liberación y derivación a `payment-processed.DLT` |

## Documentación

Los diagramas Mermaid se convierten automáticamente a SVG mediante el pipeline CI/CD (`.github/workflows/generate-docs.yml`) y se despliegan en GitHub Pages en cada push a `main`.

## Versionado

Siguiendo [SemVer](https://semver.org/). Ver [CHANGELOG.md](CHANGELOG.md).
