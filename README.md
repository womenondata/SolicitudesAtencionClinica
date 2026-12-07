# Sistema de gestión de solicitudes de atención clínica

Reto 3. Backend que administra el ciclo de vida de una solicitud de atención médica ambulatoria: registro,
validación, clasificación de prioridad, asignación a un médico disponible de la especialidad, cambios de estado
y trazabilidad de cada cambio. Implementado con arquitectura hexagonal (puertos y adaptadores).

## Ciclo de vida

```mermaid
stateDiagram-v2
    [*] --> CREADA: registrar
    CREADA --> EN_REVISION: iniciar revisión
    CREADA --> RECHAZADA: rechazar
    EN_REVISION --> ASIGNADA: asignar médico disponible
    EN_REVISION --> RECHAZADA: rechazar
    ASIGNADA --> CERRADA: cerrar (libera al médico)
    RECHAZADA --> [*]
    CERRADA --> [*]
```

Cada transición deja un evento en el historial con: id del evento, solicitud asociada, estado anterior,
estado nuevo, fecha del cambio y observación. El evento lo genera el propio agregado `SolicitudAtencion`,
de modo que ningún cambio de estado puede ocurrir sin quedar registrado.

## Reglas de negocio

| Regla | Dónde se aplica | Respuesta HTTP |
|---|---|---|
| No se puede crear una solicitud sin paciente (nombre y documento) | `SolicitudAtencion.crear`, `Paciente` | 422 |
| No se puede crear una solicitud sin especialidad | `SolicitudAtencion.crear`, `Especialidad` | 422 |
| La descripción debe tener entre 20 y 1000 caracteres | `SolicitudAtencion.crear` | 422 |
| La prioridad la clasifica el sistema, no el solicitante | `PoliticaPrioridad` | — |
| No se puede asignar una solicitud rechazada o cerrada | `SolicitudAtencion.verificarAsignable` | 409 |
| Solo se asigna una solicitud en revisión | `EstadoSolicitud` | 409 |
| Debe existir al menos un médico disponible de la especialidad | `AsignarMedicoServicio` | 409 |
| No se puede cerrar una solicitud que no haya sido asignada | `SolicitudAtencion.cerrar` | 409 |
| El rechazo exige motivo | `SolicitudAtencion.rechazar` | 422 |

Clasificación de prioridad (`PoliticaPrioridadPorSintomas`): si el motivo contiene un término de prioridad alta
(p. ej. "dolor torácico", "sangrado", "dificultad para respirar") la solicitud es ALTA; si contiene uno de
prioridad media ("fiebre", "dolor") es MEDIA; en otro caso, BAJA. Los términos se configuran en
`application.properties`. Es una estrategia: un triaje formal se incorpora implementando `PoliticaPrioridad`.

Asignación: se toma el primer médico disponible de la especialidad (orden por nombre); el médico queda no
disponible hasta que la solicitud se cierra. Solicitud y médico se actualizan en la misma transacción, con
bloqueo de las filas, para que dos asignaciones simultáneas no tomen al mismo médico.

## API

| Operación | Descripción |
|---|---|
| `POST /api/solicitudes` | Registra una solicitud. 201 con la solicitud creada |
| `GET /api/solicitudes/{id}` | Consulta por id |
| `GET /api/solicitudes?estado=&especialidad=` | Lista todas, con filtros opcionales por estado y especialidad |
| `GET /api/solicitudes/{id}/historial` | Historial de cambios de estado |
| `POST /api/solicitudes/{id}/revision` | Pasa a EN_REVISION. Cuerpo opcional `{"observacion":"..."}` |
| `POST /api/solicitudes/{id}/asignacion` | Asigna un médico disponible de la especialidad |
| `POST /api/solicitudes/{id}/rechazo` | Rechaza. Cuerpo `{"observacion":"motivo"}` obligatorio |
| `POST /api/solicitudes/{id}/cierre` | Cierra una solicitud asignada. Cuerpo opcional |
| `POST /api/medicos` | Registra un médico `{"nombre":"...","especialidad":"..."}` |
| `GET /api/medicos?especialidad=` | Lista médicos |

Errores en formato RFC 9457 (`ProblemDetail`): 400 forma inválida, 404 no existe, 409 operación no permitida
en el estado actual o sin médico disponible, 422 regla de negocio.

```json
POST /api/solicitudes
{"nombrePaciente":"Maria Perez","documentoPaciente":"12345678","especialidad":"Cardiología",
 "descripcion":"Paciente con dolor toracico al subir escaleras"}
```

En `docs/solicitudes.http` hay el flujo completo listo para ejecutar desde VS Code o IntelliJ.

## Arquitectura

```mermaid
flowchart LR
    subgraph Entrada["Adaptadores de entrada"]
        REST["rest<br/>SolicitudController<br/>MedicoController"]
    end
    subgraph Nucleo["Núcleo"]
        subgraph App["aplicacion"]
            PE["puerto.entrada<br/>RegistrarSolicitud, RevisarSolicitud,<br/>AsignarMedico, CerrarSolicitud,<br/>ConsultarSolicitudes, GestionarMedicos"]
            CU["casouso<br/>*Servicio"]
            PS["puerto.salida<br/>SolicitudRepositorio, MedicoRepositorio,<br/>NotificadorPort, Transacciones"]
        end
        DOM["dominio<br/>SolicitudAtencion, Medico, EstadoSolicitud,<br/>EventoSolicitud, PoliticaPrioridad"]
    end
    subgraph Salida["Adaptadores de salida"]
        JPA["persistencia<br/>JPA (H2 / PostgreSQL)"]
        NOT["notificacion<br/>NotificadorRegistro"]
        TX["transaccion<br/>TransaccionesSpring"]
    end
    CFG["config<br/>raíz de composición"]
    REST --> PE
    PE --> CU
    CU --> DOM
    CU --> PS
    JPA -.implementa.-> PS
    NOT -.implementa.-> PS
    TX -.implementa.-> PS
    CFG -.arma.-> CU
```

| Capa | Paquete | Contenido |
|---|---|---|
| Dominio | `dominio` | Agregado `SolicitudAtencion` con su historial, `Medico`, `Paciente`, `Especialidad`, `EstadoSolicitud` (transiciones), `PoliticaPrioridad`. Java puro |
| Aplicación | `aplicacion` | Puertos de entrada (un caso de uso por interfaz), puertos de salida y servicios que orquestan. Sin Spring ni JPA |
| Infraestructura | `infraestructura.rest`, `.persistencia`, `.notificacion`, `.transaccion`, `.config` | Controladores y manejo de errores, JPA con entidades separadas del dominio, notificador, transacción de Spring y raíz de composición |

Puntos de extensión previstos por el enunciado:

| Cambio futuro | Qué se toca |
|---|---|
| Otra base de datos | `DB_URL` (PostgreSQL ya incluido) o un nuevo adaptador de `SolicitudRepositorio`/`MedicoRepositorio` |
| Otro mecanismo de notificación (correo, SMS, cola) | Nuevo adaptador de `NotificadorPort` y un `@Bean` en `config` |
| Otra interfaz (mensajería, GraphQL, CLI) | Nuevo adaptador de entrada que llame a los puertos de entrada |
| Otro criterio de prioridad | Nueva implementación de `PoliticaPrioridad` |

Las decisiones están en [docs/adr](docs/adr).

## Calidad

| Verificación | Cómo |
|---|---|
| Reglas de arquitectura | ArchUnit (`ReglasArquitecturaTest`): regla de dependencia hexagonal, dominio y aplicación sin frameworks, puertos como interfaces, controladores solo hacia puertos de entrada, entidades JPA solo en persistencia, sin ciclos |
| Pruebas de dominio y aplicación | JUnit 5 sin Spring; los casos de uso se prueban con dobles en memoria de los puertos |
| Pruebas de adaptadores | REST de punta a punta con MockMvc y H2; persistencia contra H2; notificador sin datos personales completos |
| Cobertura ≥ 80 % de líneas | JaCoCo en `mvn verify` (el build falla bajo el umbral) |
| Mutación ≥ 70 % en dominio y aplicación | PIT con mutadores STRONGER |
| Pipeline | `.github/workflows/ci.yml` |

Datos personales: el documento del paciente se enmascara en logs (`****5678`) y no se devuelve en mensajes de
error. Los médicos de carga inicial son ficticios y se desactivan con `CARGA_INICIAL=false`.

## Ejecutar

Requisitos: JDK 21 y Maven 3.9.

```bash
mvn verify                                                # pruebas, ArchUnit y cobertura
mvn test-compile org.pitest:pitest-maven:mutationCoverage # mutación
mvn spring-boot:run                                       # API en http://localhost:8080
```

Con PostgreSQL:

```bash
cp docker/.env.example docker/.env     # completar DB_PASSWORD; docker/.env no se sube al repositorio
docker compose -f docker/docker-compose.yml up --build
```
