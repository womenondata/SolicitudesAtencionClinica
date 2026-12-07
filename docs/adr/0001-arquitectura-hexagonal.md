# 0001. Arquitectura hexagonal con raíz de composición

Estado: aceptada

## Contexto

La clínica necesita una primera versión que pueda crecer: cambiar base de datos, mecanismo de notificación o
interfaz sin romper la lógica de negocio, y que sea fácil de probar.

## Decisión

Tres capas: `dominio` (Java puro), `aplicacion` (puertos de entrada y salida, casos de uso sin Spring) e
`infraestructura` (adaptadores). Las dependencias apuntan hacia el dominio. `infraestructura.config` es la
única raíz de composición: crea los casos de uso con `@Bean` y les entrega los adaptadores. La regla se verifica
en cada build con ArchUnit.

## Consecuencias

- Los casos de uso se prueban sin Spring, con dobles en memoria de los puertos.
- Cambiar un adaptador es agregar una clase que implemente un puerto y cambiar un `@Bean`.
- Más clases que en un diseño por capas tradicional (entidades JPA separadas del dominio, mapeo explícito).
