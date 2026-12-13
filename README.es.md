<div align="center">

<img src="docs/banner.png" alt="DevTerm: protector de pantalla estilo hacker para Android TV y Google TV" width="100%">

<p>
  <a href="https://github.com/Err0r404NotFound/devterm/actions/workflows/ci.yml"><img alt="Build" src="https://img.shields.io/github/actions/workflow/status/Err0r404NotFound/devterm/ci.yml?branch=main&style=for-the-badge&logo=githubactions&logoColor=white&label=build"></a>
  <a href="https://github.com/Err0r404NotFound/devterm/releases/latest"><img alt="Release" src="https://img.shields.io/github/v/release/Err0r404NotFound/devterm?style=for-the-badge&logo=android&logoColor=white&color=3fb950"></a>
  <img alt="minSdk 21" src="https://img.shields.io/badge/minSdk-21%20(Android%205.0)-58a6ff?style=for-the-badge&logo=androidstudio&logoColor=white">
  <img alt="Tamaño del APK" src="https://img.shields.io/badge/APK-~64%20KB-d2a8ff?style=for-the-badge">
  <a href="LICENSE"><img alt="Licencia MIT" src="https://img.shields.io/github/license/Err0r404NotFound/devterm?style=for-the-badge&color=ff7b72"></a>
</p>

**Convierte tu TV en reposo en la estación de batalla de un programador.**<br>
Código que se escribe solo, un editor estilo VS Code, un **chat con IA** en vivo, un visualizador de música con los colores de la carátula, lluvia de código, un monitor tipo htop, tus propios mensajes y un reloj tranquilo,<br>
en un APK de unos 64 KB, **sin permiso de internet** y pensado para TVs económicas de 1 a 2 GB de RAM.

[**⬇ Descargar APK**](https://github.com/Err0r404NotFound/devterm/releases/latest) ·
[Instalar](#-instalación) ·
[Personalizar](#-personalización) ·
[Crear escenas](docs/SCENES.md) ·
[🇬🇧 English](README.md)

<img src="docs/demo.gif" alt="Demo de DevTerm: modos terminal, editor, música, lluvia de código y htop" width="90%">

</div>

---

## ✨ Funciones

- 🤖 **Modo chat con IA**: una conversación con un asistente de IA ficticio se escribe en tu TV, con "pensando", herramientas y bloques de código (offline y guionizada)
- 🖥️ **8 modos** más uno *Aleatorio* que rota cada 10 minutos
- 💬 **Modo Mensajes**: tus propias frases escritas en letras grandes, como una bienvenida, recordatorios o citas
- 🎨 **8 temas**: GitHub Dark, **Ember**, Dracula, Monokai, Nord, los retro **Phosphor** y **Amber**, y CMD clásico, más un **efecto CRT** opcional
- 🎵 **Reproduciendo ahora** de Spotify, YouTube Music, Deezer, Tidal… con colores sacados de la carátula
- 🎮 **Ajustes en la TV**, 100 % con el control remoto (D-pad) y con **vista previa en vivo**
- 🧩 **Escenas en JSON**: agrega las tuyas sin recompilar ([guía](docs/SCENES.md))
- 📺 **720p · 1080p · 4K**: todo se diseña sobre un lienzo virtual de 1920×1080 y se escala
- 🔥 **Protección contra quemado**: la imagen se desplaza cada minuto y la pantalla se atenúa
- 🪶 **Ligero y privado**: Java puro, cero dependencias, sin `INTERNET`, sin analíticas ni anuncios
- 🌍 **Español e inglés**, reloj de 12 o 24 h y `usuario@host` personalizable

## 🖼️ Galería

| Chat con IA | Terminal |
|---|---|
| ![Chat con IA](docs/screenshots/mode-chat-es.png) | ![Modo terminal](docs/screenshots/mode-terminal.png) |
| **Editor (estilo VS Code)** | **Chat en inglés** |
| ![Modo editor](docs/screenshots/mode-vscode.png) | ![Chat en inglés](docs/screenshots/mode-chat.png) |
| **Visualizador de música** | **Lluvia de código** |
| ![Visualizador de música](docs/screenshots/mode-music.png) | ![Lluvia de código](docs/screenshots/mode-matrix.png) |
| **Monitor (estilo htop)** | **Ajustes con vista previa** |
| ![Monitor](docs/screenshots/mode-htop.png) | ![Ajustes](docs/screenshots/settings.png) |
| **Mensajes** | **Reloj minimalista** |
| ![Modo Mensajes](docs/screenshots/mode-messages-es.png) | ![Reloj minimalista](docs/screenshots/mode-clock.png) |
| **Phosphor con efecto CRT** | **Amber con efecto CRT** |
| ![Tema Phosphor con efecto CRT](docs/screenshots/crt-phosphor.png) | ![Tema Amber con efecto CRT](docs/screenshots/crt-amber.png) |

<details>
<summary><b>🎨 Todos los temas</b> (clic para ver)</summary>

| | Terminal | Editor |
|---|---|---|
| **GitHub Dark** | ![](docs/screenshots/theme-github-terminal.png) | ![](docs/screenshots/theme-github-vscode.png) |
| **Ember** | ![](docs/screenshots/theme-ember-terminal.png) | ![](docs/screenshots/theme-ember-vscode.png) |
| **Dracula** | ![](docs/screenshots/theme-dracula-terminal.png) | ![](docs/screenshots/theme-dracula-vscode.png) |
| **Monokai** | ![](docs/screenshots/theme-monokai-terminal.png) | ![](docs/screenshots/theme-monokai-vscode.png) |
| **Nord** | ![](docs/screenshots/theme-nord-terminal.png) | ![](docs/screenshots/theme-nord-vscode.png) |
| **Phosphor** | ![](docs/screenshots/theme-phosphor-terminal.png) | ![](docs/screenshots/theme-phosphor-vscode.png) |
| **Amber** | ![](docs/screenshots/theme-amber-terminal.png) | ![](docs/screenshots/theme-amber-vscode.png) |
| **CMD** | ![](docs/screenshots/theme-cmd-terminal.png) | ![](docs/screenshots/theme-cmd-vscode.png) |

**En español con reloj de 12 h:**

![Español, 12 h](docs/screenshots/lang-es-12h.png)

</details>

> Las capturas se generan con el código real de la app usando Robolectric + Skia (`./gradlew testDebugUnitTest -Pshots=docs/screenshots`).
> La canción que aparece es la pista de demostración integrada, así que no se ve ninguna cuenta real.

## 📦 Instalación

### Opción A: APK desde Releases (la más fácil)

1. Descarga `devterm-vX.Y.Z.apk` desde [**Releases**](https://github.com/Err0r404NotFound/devterm/releases/latest).
2. Pásalo a la TV (memoria USB o apps como *Send Files to TV* o *Downloader*) e instálalo.
   Quizá tengas que permitir *Instalar apps desconocidas* para tu explorador de archivos.
3. Abre **DevTerm** desde la fila de apps y elige **Elegir como protector de pantalla**.
   Si la TV abre un menú, selecciona **DevTerm**. Si no lo abre, usa ADB (abajo), como en la mayoría de los Google TV.

### Opción B: ADB (funciona en cualquier TV, incluso en las que esconden el menú)

Activa las **Opciones de desarrollador** (Ajustes → Sistema → Información → pulsa 7 veces en *Compilación del SO de Android TV*) y luego la **Depuración por USB o red**:

```bash
adb connect <IP-DE-LA-TV>:5555      # o conecta por USB
adb install -r devterm-v1.0.0.apk

# 1. Usar DevTerm como protector de pantalla
adb shell settings put secure screensaver_components io.github.devterm/.TermDream
adb shell settings put secure screensaver_enabled 1

# 2. Permitir leer qué suena (tarjeta de música y visualizador)
adb shell cmd notification allow_listener io.github.devterm/io.github.devterm.MediaListener

# 3. Probarlo ya, sin esperar a que la TV quede inactiva
adb shell am start -n io.github.devterm/.PreviewActivity
```

<details>
<summary><b>🔧 Problemas comunes y trucos por marca</b></summary>

**"Ajuste restringido" o no se puede activar el permiso de música (Android 13+, TCL, Hisense, Philips…)**
Android 13 y posteriores bloquean el acceso a notificaciones de las apps instaladas por fuera de la tienda. Desbloquéalo una vez con `appops` y luego concede el permiso:

```bash
adb shell appops set io.github.devterm ACCESS_RESTRICTED_SETTINGS allow
adb shell cmd notification allow_listener io.github.devterm/io.github.devterm.MediaListener
```

**Android 5 a 7 (no existe `cmd notification`)**

```bash
adb shell settings put secure enabled_notification_listeners io.github.devterm/io.github.devterm.MediaListener
```

**La TV vuelve al modo Ambiente o a su propio protector tras reiniciar o actualizar**
Algunos firmwares (TCL y algunas versiones de Sony o Philips) borran el ajuste. Repite el comando `screensaver_components`.
Revisa también que *Ajustes → Sistema → Energía* no esté apagando la pantalla antes de que arranque el protector.

**Cambiar cuándo arranca** (milisegundos; aquí 5 min)

```bash
adb shell settings put secure screensaver_activate_on_sleep 1
adb shell settings put system screen_off_timeout 300000
```

**Ver qué está activo o deshacer**

```bash
adb shell settings get secure screensaver_components
adb shell settings delete secure screensaver_components     # vuelve al de la TV
adb uninstall io.github.devterm
```

</details>

### Opción C: compilar desde el código

Requisitos: **JDK 17** y el **Android SDK** (plataforma 35).

```bash
git clone https://github.com/Err0r404NotFound/devterm.git && cd devterm
./gradlew assembleRelease        # → app/build/outputs/apk/release/devterm-1.0.0-release.apk
```

Sin keystore de release, el APK se firma con tu clave debug, y eso basta para tu propia TV.

## 🎛️ Personalización

Abre **DevTerm** desde la fila de apps (o *Protector de pantalla → DevTerm → ⚙*). Usa **◀ ▶** para cambiar un valor y **OK** para editar un texto o ejecutar una acción.

| Ajuste | Opciones |
|---|---|
| **Modo** | Terminal · Editor (VS Code) · Visualizador de música · Chat con IA · Lluvia de código · Monitor (htop) · Mensajes · Reloj minimalista · Aleatorio |
| **Tema de color** | GitHub Dark · Ember · Dracula · Monokai · Nord · Phosphor · Amber · CMD |
| **Efecto CRT** | Sí · No (líneas de barrido y viñeta) |
| **Mis mensajes** | Una frase por línea, las muestra el modo Mensajes |
| **Velocidad de escritura** | Lenta · Normal · Rápida · Turbo |
| **Tamaño de fuente** | Pequeña · Mediana · Grande · Muy grande |
| **Reloj** | 24 h · 12 h |
| **Tarjeta de música** | Sí · No |
| **Usuario y host** | Se muestran en el prompt (`dev@android-tv`): letras, números, `.`, `_`, `-` |
| **Idioma** | Automático · Español · Inglés |
| **Escenas** | Activa o desactiva cada una |

También puedes sobrescribir cualquier ajuste para una vista previa puntual, algo útil para probar en una TV:

```bash
adb shell am start -n io.github.devterm/.PreviewActivity \
  --es mode vscode --es theme dracula --es speed fast --es lang es --ez clock24 false --ez demo true
```

### Tus propios mensajes

Escríbelos en la TV en *Ajustes → Mis mensajes* (una frase por línea), o escríbelos en el computador y súbelos:

```bash
adb push messages.txt /sdcard/Android/data/io.github.devterm/files/messages.txt
```

Las líneas que empiezan con `#` se ignoran. Las dos fuentes se combinan.

## 🎬 Crea tus propias escenas

Las escenas son pequeños guiones en JSON:

```json
{
  "id": "hola-kotlin",
  "title": "Hola mundo en Kotlin",
  "project": "hola-kt",
  "script": [
    "$ code src/Main.kt",
    "# src/Main.kt",
    "@ fun main() = println(\"¡Hola, TV!\")",
    "$ ./gradlew run",
    "% Compilando|18",
    "+ BUILD SUCCESSFUL"
  ]
}
```

`$` comando · `>` salida · `@` código · `%` barra de progreso · `+` éxito · `-` aviso · `#` abrir archivo · `~` pausa.
Súbela a la TV sin recompilar:

```bash
adb push hola-kotlin.json /sdcard/Android/data/io.github.devterm/files/scenes/
```

➡️ Referencia completa (incluye las **conversaciones del chat**): **[docs/SCENES.md](docs/SCENES.md)**. Las escenas integradas están en [`app/src/main/assets/scenes/`](app/src/main/assets/scenes). ¡Se aceptan PR!

## 📺 Compatibilidad

DevTerm es un [`DreamService`](https://developer.android.com/reference/android/service/dreams/DreamService) estándar de Android, así que funciona en cualquier Android TV o Google TV **5.0 o superior**.

| Marca o dispositivo | Estado | Notas |
|---|---|---|
| **Kalley** (Google TV 14, Realtek, 2 GB) | ✅ Probado a diario | Requiere ADB para elegir el protector |
| **Chromecast con Google TV**, Google TV Streamer | 🟢 Debería funcionar | Google TV esconde los protectores de terceros → ADB |
| **TCL** (Google TV / Android TV) | 🟢 Debería funcionar | ADB + truco `appops` para el permiso de música; puede resetearse al actualizar |
| **Hisense** (Android TV / Google TV) | 🟢 Debería funcionar | ADB en modelos recientes. *Los modelos VIDAA no son Android* ❌ |
| **Sony Bravia** (Android TV / Google TV) | 🟢 Debería funcionar | En versiones viejas aparece directo en *Protector de pantalla* |
| **Philips** (Android TV) | 🟢 Debería funcionar | — |
| **Xiaomi** Mi Box / TV Stick / Mi TV | 🟢 Debería funcionar | — |
| **NVIDIA Shield TV** | 🟢 Debería funcionar | Normalmente se elige desde *Ajustes → Protector de pantalla* |
| **Amazon Fire TV** | ⚪ Sin probar | Fire OS reemplaza el sistema de protectores; es poco probable que funcione |
| Samsung (Tizen), LG (webOS), Roku | ❌ | No son Android |

**¿Lo probaste en tu TV?** [Envía un reporte de compatibilidad](https://github.com/Err0r404NotFound/devterm/issues/new?template=tv_compatibility.yml). Toma un minuto y ayuda a todos.

### ¿Por qué `minSdk 21`?

Android 5.0 (API 21) es la primera versión de Android TV, y todo lo que usa DevTerm (`DreamService`, `MediaSessionManager`,
los listeners de notificaciones y `Canvas`) existe desde entonces. Así, `minSdk 21` no cuesta nada y cubre todas las Android TV vendidas,
incluidos los sticks más viejos de 1 GB. `targetSdk` y `compileSdk` son 35.

## ❓ Preguntas frecuentes

<details><summary><b>¿Graba audio para el visualizador?</b></summary>
No. No tiene permiso de micrófono ni <code>RECORD_AUDIO</code>. El espectro es sintético y solo se mueve mientras suena música; los colores salen de la carátula.
</details>

<details><summary><b>¿Por qué pide acceso a notificaciones?</b></summary>
Es la única forma en que Android deja ver la <i>sesión de medios activa</i> (título, artista y carátula). El listener de DevTerm está vacío y nunca lee el contenido de las notificaciones. Sin el permiso todo lo demás funciona; solo se oculta la tarjeta de música.
</details>

<details><summary><b>¿Quemará mi pantalla OLED?</b></summary>
DevTerm atenúa la pantalla, desplaza toda la imagen unos píxeles cada minuto, mantiene el texto en movimiento y la carátula orbita despacio. Está pensado para ser más amable que una foto estática, pero ningún protector garantiza cero riesgo en OLED: prefiere los temas más oscuros (CMD, GitHub Dark).
</details>

<details><summary><b>¿Es pesado para mi TV de 1 GB?</b></summary>
El APK pesa unos 64 KB, no usa librerías, dibuja a unos 12 fps con el <code>Canvas</code> estándar, y la lluvia de código usa un único búfer a media resolución (4 MB en 1080p).
</details>

<details><summary><b>¿Puede mostrar mis proyectos reales?</b></summary>
No de forma automática (por diseño no tiene internet), pero puedes escribir escenas basadas en tu flujo de trabajo y subirlas por ADB.
</details>

<details><summary><b>El protector nunca arranca.</b></summary>
Revisa <code>adb shell settings get secure screensaver_components</code> y que los ajustes de energía no apaguen la pantalla antes. Consulta la sección de problemas comunes.
</details>

## 🗺️ Roadmap

- [x] **Modo Mensajes**: tus propias líneas (frases, recordatorios, saludos de cumpleaños), *1.1*
- [x] Reloj minimalista, temas retro Phosphor y Amber, y efecto CRT, *1.1*
- [ ] **Temas propios en JSON** y color de acento a elección
- [ ] Mostrar u ocultar cada elemento (reloj, fecha, uptime, tarjeta de música)
- [ ] Paquetes de escenas temáticas sin código: hacker de película, centro de control, servidor de juegos…
- [ ] Más modos: **grafo de Git**, **panel de Kubernetes**, **pipeline de CI**, **reloj mundial**
- [ ] Más temas: Catppuccin, Tokyo Night, Solarized Dark, Gruvbox
- [ ] Más idiomas (PT, FR, DE…)
- [ ] Estadísticas reales del sistema donde Android lo permita
- [ ] Ajustes por modo (minimapa sí o no, número de barras…)
- [ ] Publicación en F-Droid / IzzyOnDroid

¿Tienes una idea? [Abre una propuesta](https://github.com/Err0r404NotFound/devterm/issues/new?template=feature_request.yml).

## 🤝 Contribuir

Se agradecen escenas, temas, modos, traducciones y reportes de compatibilidad. Lee **[CONTRIBUTING.md](CONTRIBUTING.md)** para empezar.
Respeta el [Código de Conducta](CODE_OF_CONDUCT.md). Para temas de seguridad, mira [SECURITY.md](SECURITY.md).

## 📄 Licencia

[MIT](LICENSE). Sin relación con Microsoft, Visual Studio Code, GitHub, Spotify ni Google. El modo chat es una simulación offline y guionizada con un asistente ficticio, que no se conecta a ningún servicio de IA; los nombres solo describen estilos visuales y apps compatibles.

<div align="center"><sub>Hecho con ☕ y <code>while (true) { type(); }</code></sub></div>
