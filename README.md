# On S'En Bat 🥚

**Le bouton qui s'en bat.** Appuie. Ça règle tout.

Petite application Android sans autre ambition que de rappeler que la vie est
trop courte : un gros bouton, un chant, un widget d'écran d'accueil, et un
compteur qui persiste.

## Ce que ça fait

- **Un écran, un bouton** — `ON S'EN BAT LES COUILLES`. Le son se joue à
  l'instant (chargé en mémoire via `SoundPool`), en boucle tant que le doigt
  reste appuyé.
- **Retour sensoriel** — le bouton vibre, se dandine, et fait pleuvoir des
  emojis aléatoires.
- **Compteur persistant** — le nombre d'appuis est stocké dans
  `SharedPreferences` et le ton monte avec les paliers :
  - `0` → « Le compteur de foutage de raie : 0 »
  - `< 10` → « On s'en bat depuis N fois »
  - `< 100` → « Foutage de raie accumulé : N — bravo. »
  - `≥ 100` → « N fois qu'on s'en bat. C'est devenu un mode de vie. »
- **Phrases aléatoires** — dix formulations, tirées au sort à chaque appui.
- **Widget d'écran d'accueil** — lance ou arrête `PlayerService`, qui joue le
  chant en boucle en service de premier plan (notification « Hymne officiel »).
  Le widget bascule lui-même entre icône lecture et icône arrêt.

## Structure

```
app/src/main/java/fr/delaguila/onseenbat/
├── MainActivity.kt            # écran, SoundPool, compteur, emojis, vibration
├── PlayerService.kt           # service mediaPlayback, MediaPlayer en boucle
├── OnSEnBatWidgetProvider.kt  # widget AppWidgetProvider + rendu des états
└── WidgetClickActivity.kt     # activité NoDisplay : pont widget → service
app/src/main/assets/chant.mp3  # l'hymne
chant_full.mp3                 # source complète de l'hymne
transcript.json                # transcription (faster-whisper) ayant servi aux textes
```

## Prérequis

| Outil | Version |
|---|---|
| JDK | 17 |
| Gradle | 8.7 |
| Android Gradle Plugin | 8.3.1 |
| Kotlin | 1.9.22 |
| SDK Android (compile / target) | 34 |
| `minSdk` | 24 (Android 7.0) |

## Build

```bash
# local.properties doit pointer sur le SDK :
echo "sdk.dir=/opt/android-sdk" > local.properties

export ANDROID_HOME=/opt/android-sdk
gradle assembleDebug --no-daemon
# → app/build/outputs/apk/debug/app-debug.apk
```

Le dépôt n'inclut pas le wrapper Gradle : utilisez un Gradle d'installation
(8.7), ou générez-le une fois (`gradle wrapper --gradle-version 8.7`).

## Installation sur un téléphone

Les APK publiés sont signés en **debug** : suffisant pour installer en
`adb install` ou en copiant le fichier, à désinstaller/réinstaller si la
signature change. Les binaires sont dans [Releases](../../releases).

## Notes techniques (les pièges qui ont coûté cher)

- `assets.openFd()` exige un fichier **non compressé** dans l'APK — mp3 et wav
  sont dans la liste `no-compress` par défaut, d'où le choix du mp3.
- Sans `<uses-permission android:name="android.permission.VIBRATE"/>`, vibrer
  lève une `SecurityException` **au clic** sur Android récent.
- Un clic de widget **ne peut pas** appeler `startForegroundService()` en
  direct (Android 12+ : rejet silencieux). D'où `WidgetClickActivity`, une
  activité `Theme.NoDisplay` qui démarre le service puis `finish()`.
- `startForeground()` doit être appelé **tout en haut** de
  `onStartCommand()`, sinon crash quand le service redémarre en lecture.

## Historique

Voir [CHANGELOG.md](CHANGELOG.md) et [Releases](../../releases) : un binaire par version,
de la v1.0 (premier build) à la v1.5 (finale).

## Licence

Fait pour le plaisir. L'hymne appartient à ses auteurs.
