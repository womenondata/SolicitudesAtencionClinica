# 0002. Historial de estados generado por el agregado

Estado: aceptada

## Contexto

Hoy no hay trazabilidad del proceso. Si cada caso de uso fuera responsable de escribir el historial, un caso de
uso nuevo podría cambiar el estado sin dejar registro.

## Decisión

`SolicitudAtencion` concentra todos los cambios de estado en un único método privado que valida la transición
(`EstadoSolicitud.puedeCambiarA`) y agrega un `EventoSolicitud` a su historial. El repositorio guarda la
solicitud y sus eventos nuevos en la misma operación. Los eventos ya guardados no se actualizan ni se borran.

## Consecuencias

- No existe forma de cambiar el estado sin registro: la trazabilidad es una invariante del dominio.
- El historial se carga con la solicitud; si crece mucho, se puede separar en un puerto de consulta propio.
