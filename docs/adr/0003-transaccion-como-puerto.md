# 0003. Transacción como puerto de salida

Estado: aceptada

## Contexto

La asignación modifica dos agregados (solicitud y médico). Deben quedar ambos cambiados o ninguno, y dos
asignaciones simultáneas no pueden tomar al mismo médico. La capa de aplicación no puede usar `@Transactional`
de Spring sin acoplarse al framework.

## Decisión

Puerto `Transacciones` en la capa de aplicación (`<T> T ejecutar(Supplier<T>)`), implementado en
infraestructura con `TransactionTemplate`. Dentro de la transacción, la solicitud y los médicos disponibles se
leen con bloqueo pesimista de escritura. Las notificaciones se envían después de confirmar y su falla no revierte
el cambio.

## Consecuencias

- Atomicidad y control de concurrencia sin Spring en la capa de aplicación.
- El bloqueo serializa asignaciones de una misma especialidad; aceptable para el volumen de una clínica
  ambulatoria. Si creciera, se evalúa bloqueo optimista con reintento.
- Si la notificación falla, el cambio queda guardado y la falla se registra en el log; un reintento confiable
  requeriría un outbox (fuera del alcance de esta versión).
