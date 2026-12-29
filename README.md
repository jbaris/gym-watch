# gym-watch

*[Español](README.es.md)*

A Wear OS app that shows your gym routine on a Galaxy Watch. Pick the day, then swipe or turn the bezel to
move between blocks. Each block lists its 3 or 4 exercises with a drawing. It works offline: the routine is
built into the app.

| Days | Block |
|:---:|:---:|
| <img src="docs/images/days.png" width="240" alt="Day list"> | <img src="docs/images/block.png" width="240" alt="Exercises in a block"> |

The app's text is in Spanish.

## Build and install

You need JDK 21, the Android SDK and `adb`. The script assumes macOS.

1. On the watch, turn on **ADB debugging** and **Wireless debugging** in Developer options.
2. The first time, open "Pair new device" and run `adb -P 5038 pair <ip:port> <code>`.
3. Run `tools/install.sh <ip:port>` with the address on the main Wireless debugging screen. It is not the
   pairing address.

## Change the routine

- Exercises: `app/src/main/java/com/gymwatch/app/Routine.kt`
- Drawings: add them to `ICONS` in `tools/make_icons.py` and run it (needs Chrome and Pillow). `--list` shows
  what is available and `--preview` compares poses.
- Look and layout: `MainActivity.kt` and `Decor.kt`

[skills/gym-watch-update/SKILL.md](skills/gym-watch-update/SKILL.md) has the full procedure and
troubleshooting, in Spanish.

## License and credits

The code is under the [MIT license](LICENSE). The drawings have their own license.

The exercise drawings are adapted from [Workout Guide](https://github.com/bryllim/workout-guide), based on
[Everkinetic](https://github.com/everkinetic/data), under CC BY-SA 4.0. See [ATTRIBUTION.md](ATTRIBUTION.md).
