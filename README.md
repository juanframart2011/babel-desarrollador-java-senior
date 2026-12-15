# Employee Service

Backend microservice to manage **Employee** records (Spring Boot 3.4 / Java 21).

## Desarrollo con Docker y recarga en caliente

Requisitos: Docker con Docker Compose v2.22 o posterior.

```powershell
docker compose -f compose.dev.yaml watch
```

Compose compila y arranca el servicio, sincroniza los cambios de `src` dentro
del contenedor y reinicia automáticamente Spring Boot. Los cambios en
`pom.xml` o `.mvn` reconstruyen la imagen. La API queda disponible en
`http://localhost:8080`.

Para detener el entorno:

```powershell
docker compose -f compose.dev.yaml down
```
