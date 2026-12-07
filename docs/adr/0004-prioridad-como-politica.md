# 0004. Clasificación de prioridad como política del dominio

Estado: aceptada

## Contexto

El sistema debe clasificar la prioridad de cada solicitud. El enunciado no define el criterio clínico y es
previsible que cambie (por ejemplo, a un triaje formal).

## Decisión

Interfaz `PoliticaPrioridad` en el dominio. La implementación inicial, `PoliticaPrioridadPorSintomas`, busca
términos configurables en el motivo de consulta (alta, luego media, si no baja). El solicitante no envía la
prioridad.

## Consecuencias

- El criterio se ajusta por configuración o se reemplaza con otra implementación sin tocar la solicitud ni los
  casos de uso.
- La clasificación por términos es una aproximación inicial: los términos deben validarse con el personal
  clínico antes de usarse en operación.
