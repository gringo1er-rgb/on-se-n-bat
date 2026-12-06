# Historique des versions

Chaque version correspond à un itération réelle, poussée par une demande précise au téléphone.
Les binaires sont dans [Releases](../../releases) ; les tags `v1.0` à `v1.4` pointent sur l'arbre
final, la source intermédiaire n'ayant pas été versionnée à l'époque.

## v1.5 — version finale
*versionCode 6 · 6 décembre 2026, 16:08*

- **Widget réparé sur Android 12+** : un clic de widget ne peut pas démarrer un service de
  premier plan (ordre rejeté en silence). Le tap ouvre maintenant `WidgetClickActivity`, une
  activité `Theme.NoDisplay` qui a le droit de lancer la lecture puis se ferme aussitôt.
- **Crash au redémarrage du service** : `startForeground()` remonté tout en tête de
  `onStartCommand()`, avant toute logique de lecture.
- Après installation par-dessus une 1.4, retirer l'ancien widget et le reposer.

## v1.4 — widget + intro coupée
*versionCode 5 · 6 décembre 2026, 16:04*

- **Zéro temps mort** : transcription faster-whisper avec horodatage de mots pour trouver le
  premier mot chanté (« On » à 1,04 s), intro coupée — le MP3 démarre à 0,00 s sur le refrain.
- **Widget 1×1** sur l'écran d'accueil : tap = boucle, re-tap = stop, via `PlayerService` en
  service de premier plan (continue app fermée) et notification « On s'en bat, en boucle. ».
- Le widget ne connaît pas le relâchement du doigt : tap-pour-lancer / tap-pour-arrêter.

## v1.3 — push-to-talk
*versionCode 4 · 6 décembre 2026, 15:58*

- Le chant part **à l'appui** et se coupe **au relâchement** : `SoundPool` préchargé en mémoire,
  `setOnTouchListener` sur `ACTION_DOWN` / `ACTION_UP` / `ACTION_CANCEL`.

## v1.2 — correctif de crash à l'appui
*versionCode 3 · 6 décembre 2026, 15:55*

- **`SecurityException` à chaque appui** : la permission `android.permission.VIBRATE` manquait
  dans le manifest. Ajoutée.
- Vibration et chargement audio mis sous bloc protégé : l'app survit même sans audio ni vibreur.
- Fichier trombone de secours retiré, seul le MP3 reste embarqué.

## v1.1 — l'hymne embarqué
*versionCode 2 · 6 décembre 2026, 15:53*

- Les 45 premières secondes de « On s'en bat les couilles, on s'en bat » remplacent le trombone
  placeholder, en MP3 dans `assets/chant.mp3`. Le code privilégie le MP3, retombe sur le WAV.

## v1.0 — premier build
*versionCode 1 · 6 décembre 2026, 15:49*

- Gros bouton rouge, compteur de foutage de raie persistant avec paliers de ton, pluie d'emojis,
  dix phrases aléatoires, vibration et wobble.
