# gym-watch

*[English](README.md)*

App para Wear OS que muestra la rutina del gimnasio en un Galaxy Watch. Se elige el día y se pasa de serie
deslizando o con el bisel. Cada serie muestra sus 3 o 4 ejercicios con un dibujo. Funciona sin internet: la
rutina va dentro de la app.

| Días | Serie |
|:---:|:---:|
| <img src="docs/images/days.png" width="240" alt="Lista de días"> | <img src="docs/images/block.png" width="240" alt="Ejercicios de una serie"> |

## Compilar e instalar

Hace falta JDK 21, el Android SDK y `adb`. El script está pensado para macOS.

1. En el reloj, activar **Depuración ADB** y **Depuración inalámbrica** en Opciones de desarrollador.
2. La primera vez, abrir "Vincular dispositivo nuevo" y correr `adb -P 5038 pair <ip:puerto> <código>`.
3. Correr `tools/install.sh <ip:puerto>` con la dirección de la pantalla principal de Depuración inalámbrica.
   No es la misma que la de vinculación.

## Cambiar la rutina

- Ejercicios: `app/src/main/java/com/gymwatch/app/Routine.kt`
- Dibujos: agregarlos a `ICONS` en `tools/make_icons.py` y correrlo (necesita Chrome y Pillow). `--list`
  muestra los disponibles y `--preview` compara poses.
- Diseño: `MainActivity.kt` y `Decor.kt`

El procedimiento completo y los problemas conocidos están en
[skills/gym-watch-update/SKILL.md](skills/gym-watch-update/SKILL.md).

## Licencia y créditos

El código tiene [licencia MIT](LICENSE). Los dibujos tienen la suya.

Los dibujos están adaptados de [Workout Guide](https://github.com/bryllim/workout-guide), basado en
[Everkinetic](https://github.com/everkinetic/data), con licencia CC BY-SA 4.0. Ver [ATTRIBUTION.md](ATTRIBUTION.md).
