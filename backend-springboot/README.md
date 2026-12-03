# Microservicios MPAZ Notifica (Spring Boot)

| Microservicio | Puerto | Responsabilidad |
|---|---|---|
| `ms-comunicaciones` | 3000 | Login (token Bearer), datos de referencia, canal preferente, bitácora de comunicados. Base H2 + Spring Data JPA. Reenvía `POST /mensajes` a ms-mensajeria. |
| `ms-mensajeria` | 3001 | Despacho simulado por correo, SMS o WhatsApp. |

## Ejecutar

Iniciar primero `ms-mensajeria` y luego `ms-comunicaciones` (IntelliJ: botón ▶ en la clase `...Application`; consola: `mvn spring-boot:run` dentro de cada carpeta). Requiere JDK 17.

Comprobar: `http://localhost:3001/health` y `http://localhost:3000/health` deben responder `{"estado":"ok",...}`.

## Estructura de ms-comunicaciones

```
cl.duoc.mpaz.comunicaciones
├── modelo/        Entidades JPA: Usuario, Taller, Estudiante, Apoderado, Comunicacion, Envio
├── repositorio/   Interfaces JpaRepository (consultas derivadas: findByCurso, findByComunicacionId...)
├── servicio/      AuthService (login/token), ComunicacionService (reglas de negocio), Mapeo (entidad -> DTO)
├── controlador/   Endpoints REST (AuthController, ReferenciaController, ComunicacionController, MensajeriaProxyController)
├── dto/           Records JSON, iguales a Dtos.kt de la app
└── config/        Interceptor del token, errores JSON {error, campo}, datos iniciales, RestTemplate
```

## Probar con Postman o curl

```
curl -X POST http://localhost:3000/auth/login -H "Content-Type: application/json" -d "{\"usuario\":\"inspectoria@mpaznotifica.cl\",\"clave\":\"inspectoria123\"}"
curl http://localhost:3000/comunicaciones -H "Authorization: Bearer <token>"
```

Pruebas: `mvn test` (MockMvc + H2 en memoria en ms-comunicaciones; JUnit 5 en ms-mensajeria).
