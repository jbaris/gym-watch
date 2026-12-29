---
name: gym-watch-update
description: >-
  Actualiza la app del gimnasio del Galaxy Watch (gym-watch, "Gimnasio" en el reloj): pasa los
  cambios de la planilla de ejercicios a la app, elige los dibujos, compila e instala en el reloj.
  Usar cuando el usuario diga "cambié la rutina", "cambiaron los ejercicios del gimnasio",
  "actualizá la app del reloj", "cambiá un ejercicio", "cambiá el dibujo de tal ejercicio",
  "instalá la app en el reloj", o quiera ajustar el diseño de esa app.
---

# Actualizar la app del gimnasio

Las rutas son relativas a la raíz del repo. La rutina va dentro de la app: si cambia la planilla hay que
actualizar `Routine.kt`, compilar y reinstalar.

**El repo es público.** No escribir acá el link de la planilla, nombres, mails, IPs, rutas de la máquina ni
credenciales. El link de la planilla está en las notas locales del usuario; si no aparece, pedírselo.

## Lo que hace el usuario

1. Editar la planilla de ejercicios, **Hoja 1**. Cada día empieza con una fila `DIA N`. **El borde horizontal separa las series**: sin borde,
   los ejercicios quedan en la misma serie.
2. Avisar que cambió la rutina.
3. Preparar el reloj, con la Mac en el mismo WiFi:
   - Ajustes → Opciones de desarrollador → activar **Depuración ADB** y **Depuración inalámbrica** (son dos opciones).
   - Dejarlo en el cargador con la pantalla encendida. Si no responde, apagar el Bluetooth del reloj.
   - Pasar la **IP y puerto** de la pantalla principal de Depuración inalámbrica. El puerto cambia cada vez.
4. Solo si pide vincular de nuevo: abrir "Vincular dispositivo nuevo" y, sin salir de ahí, correr
   `adb -P 5038 pair IP:PUERTO CODIGO`. Ese puerto es distinto del principal.
5. Probar la app y, al terminar, apagar las dos depuraciones.

Si faltan las opciones de desarrollador: Ajustes → Acerca del reloj → Información de software → tocar
varias veces "Versión de software".

## Lo que hace el agente

### 1. Leer la planilla
- Valores de `'Hoja 1'!A1:F60` y, con `get_spreadsheet`, los campos `formattedValue`,
  `userEnteredFormat.borders.top.style` y `userEnteredFormat.borders.bottom.style`.
- Corte de serie: la celda A tiene borde inferior, o la siguiente tiene borde superior. En dic-2026 da
  4+4+4, 4+4+3 y 4+4+4.
- Si una serie queda con menos de 3 o más de 4 ejercicios, o los bordes no son claros, preguntar.
- `Hoja 2` es otra rutina: no usarla salvo pedido.

### 2. Mostrar la diferencia
Comparar con `Routine.kt` y mostrar qué entra, qué sale y qué se mueve, por día y serie, con el dibujo
propuesto para cada ejercicio nuevo.

### 3. Editar la rutina
- `app/src/main/java/com/gymwatch/app/Routine.kt`: días → series → `Exercise("Nombre", R.drawable.ex_...)`.
- Nombres tal cual la planilla, sin espacios sobrantes. No corregir la ortografía sin preguntar.
- La app muestra **solo los nombres**: ni repeticiones, ni series, ni carga.
- La pantalla está pensada para 4 ejercicios (filas de 38 dp). Con 5 no entra: hay que rediseñar.
- La lista de días admite 3 botones; con 4 hay que hacerla desplazable.

### 4. Dibujos de ejercicios nuevos
1. Ver si ya hay uno que sirva en `app/src/main/res/drawable-nodpi/`.
2. Buscar: `python3 tools/make_icons.py --list curl` (nombres en inglés).
3. Comparar poses: `python3 tools/make_icons.py --preview <scratchpad>/p.png hammer-curl cable-curl` y mirar la imagen.
   Elegir por la forma, no por el nombre. Conviene la pose de línea fina: la gruesa queda oscura.
4. Agregar `<ejercicio>-<pose>` a `ICONS` y correr `python3 tools/make_icons.py`. Genera
   `ex_<ejercicio con guiones bajos>.png`. Borrar los que ya no se usen, de `ICONS` y de la carpeta.
5. Si el nombre es ambiguo (máquina, polea, parado o acostado), preguntar cómo lo hace.

Los dibujos son CC BY-SA 4.0: mantener `ATTRIBUTION.md`.

### 5. Compilar e instalar
`tools/install.sh <ip:puerto>`

### 6. Verificar
- **No mandar toques ni deslizamientos al reloj** (`input tap`/`swipe`): el usuario lo está usando y parece
  que la app se mueve sola. Pedirle que recorra las pantallas y sacar solo capturas:
  `adb -P 5038 -s <ip:puerto> exec-out screencap -p > <scratchpad>/cap.png`.
- Mirar que los nombres largos entren en dos renglones y no toquen el borde ni el título.

### 7. Guardar
Commit de una línea en el repo. Push cuando el usuario lo pida.

## Problemas conocidos

| Síntoma | Causa y solución |
|---|---|
| `No route to host` con `adb` pero `nc -z -v -G 3 IP PUERTO` conecta | El servidor `adb` por defecto (5037) llevaba semanas corriendo y no llegaba al reloj. Usar siempre `-P 5038`. |
| `nc` da `timed out` | Se durmió el WiFi del reloj: cargador, pantalla encendida, Bluetooth apagado. |
| `Connection refused` | El puerto cambió: pedir el actual. |
| `pair`: `protocol fault` | No llegó al reloj (ver filas anteriores), o el código ya venció. |
| Aparece `offline` | Falta vincular, o se apagó la depuración. Reconectar con el puerto actual. |
| `INSTALL_FAILED_UPDATE_INCOMPATIBLE` | Otra Mac u otra clave de prueba (`~/.android/debug.keystore`). Hay que desinstalar la app del reloj; avisar antes. |
| `prefer settings repositories over project repositories` | `settings.gradle.kts` tiene que seguir con `RepositoriesMode.PREFER_SETTINGS` cuando la máquina tiene un script global de Gradle que agrega repositorios. |

## Diseño acordado
- Fondo negro y azul fijo (`Blue` en `Decor.kt`), según las imágenes que pasó el usuario. No usa los colores de la esfera.
- Días: botones con calendario y franjas; en azul, el último día abierto.
- Título `D1 | S1` curvo, arriba al centro y **fijo**: está fuera del `VerticalPager`. Los nombres pasan por
  detrás de una tapa negra.
- Las series se pasan a mano. Nada de avance automático ni temporizadores.
- Reloj de referencia: 480×480, 340 dpi (226 dp).
