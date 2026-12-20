# Plan: pecera ECS interactiva

Estado: plan de `ECS_#33`, iniciado desde `2a3e6f1` el 20-12-2026. La sección de inventario conserva los hallazgos iniciales; el avance figura al final.

## Resultado de producto

Una persona abre la pecera, ve peces y burbujas, puede pausarla y añadir comida con un clic o un control visible. Los peces cercanos se orientan hacia la comida, la consumen al alcanzarla y después recuperan su movimiento normal. La escena funciona en ventanas de distintos tamaños. Se distribuye una aplicación de escritorio comprobada.

Fuera de esta entrega: reproducción de peces, depredadores, persistencia de acuarios, física entre todos los peces, optimización para miles de entidades y aleatoriedad cuántica. Son posibles iteraciones posteriores.

## Inventario y problemas observados

- `MainScene` crea entidades, carga imágenes, configura sistemas, genera parámetros aleatorios y gestiona la UI. Es el principal punto de acoplamiento.
- `Entity` es un mapa de componentes y cada sistema recorre la lista completa. Esto es suficiente para la escala actual; no hace falta reescribir el almacenamiento ECS.
- `Transform` contiene posición, rotación y escala. `PositionComponent` existe pero no se usa. Conservar `Transform` como fuente única de posición.
- `ColliderComponent.intersects` calcula solapamiento de cajas AABB, pero no hay un sistema de interacción entre entidades. Los colliders se usan para bordes y depuración. Para comida, implementar una comprobación geométrica exacta y pequeña, no un motor de física general.
- El orden actual es movimiento, render, bordes, orientación, depuración. Esto dibuja el estado anterior a las correcciones. El texto FPS se pinta antes de que `RenderSystem` repinte el fondo.
- `GameLoop` llama a `Thread.sleep` desde `AnimationTimer`, en el hilo de JavaFX. El umbral de salto solo actúa en depuración. Separar actualización temporal de render y limitar `deltaTime`.
- `RenderSystem` asume que toda entidad tiene `Transform`, `SpriteComponent` e imagen válida. Definir explícitamente el contrato o filtrar antes de dibujar.
- La escena fija un canvas de 2200 x 1200. Los límites deben leer las dimensiones efectivas del canvas.
- `ImageManager` usa un singleton y devuelve `null` si falla la carga. Precargar recursos y fallar con un mensaje claro. La lógica de simulación no debe depender de imágenes JavaFX.
- No hay `src/test`. El workflow de escritorio usa `-DskipTests`. La ejecución local de `run.ps1 test` se detuvo al iniciar Maven por `NoClassDefFoundError: org/apache/commons/cli/UnrecognizedOptionException`; aún no demuestra un fallo de compilación del código.
- El README declara licencia MIT, pero no hay archivo `LICENSE` en la rama.

## Contratos de diseño

1. `Transform` es la posición y escala de una entidad. Quitar el componente duplicado solo después de comprobar que ninguna rama o código vigente lo requiere.
2. Los componentes guardan datos; los sistemas aplican reglas. La UI solicita acciones; no implementa persecución ni consumo.
3. Las entidades de comida tienen un `FoodComponent` marcador y un `CircleCollider`. Cada pellet desaparece al primer contacto; se dibuja sin recurso externo nuevo.
4. El comportamiento de pez se modela con `FishComponent` (marca) y `SteeringComponent` (velocidad preferida, alcance de detección y objetivo opcional). No usar `SpriteComponent` como forma de identificar peces.
5. Un `FoodInteractionSystem` comprueba el contacto pez-comida y retira el pellet. Para la escala inicial (decenas de peces y pocas piezas de comida) vale un recorrido simple. Medir antes de introducir índices espaciales.
6. El orden de actualización es: selección de objetivo y steering -> movimiento -> límites -> consumo y eliminación diferida -> orientación -> render -> depuración/HUD. Los eventos JavaFX añaden entidades en el mismo hilo entre cuadros.
7. El paso de tiempo se expresa en segundos, con tope para evitar saltos tras pausas o ventanas bloqueadas. Sin `sleep` en el hilo de JavaFX.
8. La fábrica recibe un generador `Random`, que permite una semilla fija en pruebas. La API cuántica queda fuera del ciclo por cuadro.
9. Las reglas de steering, límites y consumo deben poder probarse sin abrir JavaFX. No introducir una jerarquía o framework ECS adicional.

## Tickets propuestos

| ID | Entrega y archivos principales | Dependencias | Criterio de aceptación |
| --- | --- | --- | --- |
| T0 | Recuperar build reproducible: wrapper/caché, `pom.xml`, prueba mínima y workflow | ninguna | `test` y `package` pasan en entorno limpio; CI ejecuta pruebas; se documenta el JDK requerido. |
| T1 | Contratos ECS: componentes de pez/comida/steering, acceso seguro a componentes, limpieza de duplicados | ninguna | Los componentes no contienen lógica JavaFX; existe una única fuente de posición; pruebas de operaciones de entidad. |
| T2 | Bucle, orden de sistemas y límites del canvas: `GameLoop`, `CanvasBounceSystem`, orientación | T1 para nombres finales | Pausa y reanudación no generan saltos; FPS visible; no se bloquea el hilo JavaFX; rebotes usan el tamaño efectivo. |
| T3 | Geometría e interacción: comprobación pez-comida y retirada diferida de comida | T1 | Un pez solo consume comida dentro del radio definido; una pieza se consume una vez; sin modificaciones concurrentes de la lista. |
| T4 | Movimiento hacia comida: selección de objetivo, steering suave y vuelta a movimiento libre | T1, contrato de T3 | Un pez cercano se aproxima sin teletransportes, respeta velocidad máxima y vuelve a nadar tras consumir. Pruebas con semilla fija. |
| T5 | Experiencia de usuario: crear comida, tamaños de ventana, pausa, reinicio e indicaciones visibles | contratos T1 y T3 | Se puede entender y usar la interacción sin leer el README; canvas y controles caben en una ventana normal. |
| T6 | Recursos y render: carga fiable, representación de comida, dibujo seguro y depuración alineada | T1 | Recursos ausentes dan error claro; entidades sin sprite no rompen el render; cajas coinciden con la geometría usada. |
| T7 | Integración y entrega: prueba manual Windows/Linux/macOS según disponibilidad, documentación, licencia y release | T0-T6 | Escenarios principales comprobados; README coincide con la rama; artefactos descargables arrancan. |

## Secuencia y trabajo en paralelo

1. **Base compartida:** cerrar T0 y los contratos de T1 en la misma rama `ECS_#33`. Publicar nombres de componentes y firmas antes de que otros agentes los consuman.
2. **Paralelo A:** T3 trabaja en geometría e interacción. **Paralelo B:** T4 trabaja en steering. **Paralelo C:** T6 trabaja en recursos y render. Cada agente trabaja en archivos propios; cualquier cambio de contrato se comunica antes de editar el archivo de otro.
3. **Integración:** una persona integra T2 y T5, porque ambos tocan `GameLoop`/`MainScene`; después ejecuta T7. No ejecutar agentes que modifiquen simultáneamente `MainScene`, `GameLoop` o `pom.xml` en el mismo checkout.

Antes de cada integración: compilar, ejecutar pruebas y revisar `git diff`. Los agentes pueden preparar commits en la misma rama, pero deben acordar propiedad de archivos y evitar `reset`, `rebase` o cambios de rama mientras otros trabajan.

## Avance local (20-12-2026)

- T0-T6 tienen implementación en el checkout compartido de `ECS_#33`; la generación de entidades se extrajo a `AquariumEntityFactory` y se añadió Reiniciar durante la integración.
- `run.ps1 clean test` pasa 7 pruebas y `run.ps1 package` genera el JAR. `javafx:run` arrancó y permaneció abierto durante la comprobación de inicio, sin excepciones en consola.
- T7 sigue pendiente de CI real en GitHub, comprobación visual/manual de controles y artefactos de escritorio por sistema operativo. No se ha publicado una release.

## Ideas para después

- Bancos de peces con separación, alineación y cohesión.
- Obstáculos/corales con evitación y varias especies con parámetros distintos.
- Panel para ajustar población, velocidad y reglas, con semilla compartible.
- Guardar y cargar escenas, y modo de observación con estadísticas.
