# Guía de Contribución 

Este documento define las convenciones de **commits** y **branching** que seguimos en el desarrollo de **OpenBike**.

---

## Commits

Utilizamos **Conventional Commits** para mantener un historial limpio y comprensible. Puedes consultar la especificación oficial en [Conventional Commits v1.0.0](https://www.conventionalcommits.org/es/v1.0.0/).

### Reglas básicas
* Usar siempre el infinitivo para las acciones en el cuerpo principal (arreglar, implementar, actualizar, etc.).

* Escribir siempre en minúsculas.

* Mantener el cuerpo principal breve. Si necesitas dar más contexto, detállalo en el cuerpo opcional.
* Seguir la siguiente estructura:
```bash
tipo: cuerpo principal

[cuerpo opcional]
```

### Tipos habituales y ejemplos:
Si se ha implementado una **funcionalidad nueva** se usa "feat", que significa algo así como “logro” en español. Por ejemplo:
```bash
git commit -m "feat: implementar servicio de mapas"
```
Si se ha **arreglado parte del código** que no funcionaba, se usará "fix". Por ejemplo:
```bash
git commit -m "fix: corregir llamada a la api de mailgun"
```
Si se ha **cambiado el código para mejorar** su rendimiento o legibilidad sin alterar su funcionamiento, estamos refactorizando. En este caso se usa “refactor”. Por ejemplo:
```bash
git commit -m "refactor: actualizar variables tipo Date a LocalDate"
```
Si para este “commit” se han tocado **varios archivos** para hacer una sola tarea, **hay que especificarlo**. En este caso lo aconsejable es llamar “git commit” sin argumentos adicionales y completar el mensaje de commit en el editor de texto. Por ejemplo:
```bash
feat: implementar servicio de mapas

- configurar llamada a la api de OpenStreetMap
- añadir endpoint al controlador para llamar al servicio
- implementar el servicio MapsService
```
## Branching
La estrategia de ramas será sencilla. Habrá una rama main con el proyecto funcionando y ramas con las feature o características que se estén desarrollando en el momento. A continuación describo un escenario de ejemplo:

> [!NOTE]
> **Escenario:** Queremos implementar la API de Open-Meteo en su respectivo servicio.

#### 1. Creo una rama nueva llamada: `feature/weather-service`:
```bash
git branch feature/weather-service
```
#### 2. Me muevo a la nueva rama:
```bash
git switch feature/weather-service
```
#### 3. Compruebo la rama en la que estoy trabajando:
```bash
git branch
```
#### 4. Desarrollo el servicio paso a paso, haciendo un commit por cada paso que de. Por ejemplo:
- `feat: implementar endpoint en controlador`
- `feat: implementar servicio que llame a la api de Open-Meteo`
- `feat: generar fragment en thymeleaf para renderizar los datos del servicio`

#### 5. Una vez implementado el servicio completo, hago un push de la rama `feature/weather-service` al repositorio de GitHub.

#### 6. Hago un pull request a main en el que se explican los cambios hechos sobre el código ya existente y las funcionalidades nuevas que se incluyen en el código.
