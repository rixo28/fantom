# Fantom 👻 + NoShorts ▶️

Deux applications Android (Kotlin + Jetpack Compose) qui reprennent des apps
grand public **en supprimant volontairement ce qui capte l'attention** :
contenus courts verticaux, découverte infinie, publicité.

| | Fantom 👻 | NoShorts ▶️ |
|---|---|---|
| Inspirée de | Snapchat | YouTube |
| Volontairement absent | Stories, Spotlight, contenus publics, pub | **Shorts** : aucun bouton, aucun onglet, aucun scroll vertical de vidéos courtes |
| Module Gradle | `:app` | `:noshorts` |

---

## NoShorts ▶️ — YouTube sans Shorts (module `:noshorts`)

### Fonctionnalités

- **Accueil** : vidéos « À la une » et catégories (Musique, Jeux vidéo, Sciences,
  Tech, Actualités, Sport, Apprendre) via l'API YouTube Data v3
- **Recherche** de vidéos
- **Lecteur intégré** : vidéo horizontale classique (embed `youtube-nocookie`),
  titre, chaîne et suggestions — aucun lecteur vertical, aucun swipe vertical
- **Filtre anti-Shorts activé par défaut** : toute vidéo de 60 s ou moins
  (le format « vertical court ») est exclue des résultats et des catégories.
  Désactivable dans Réglages, mais **le bouton/l'onglet Shorts n'existe nulle part
  dans l'interface, par conception**
- **Réglages** : clé API YouTube (stockée localement, SharedPreferences),
  filtre anti-Shorts, pays du contenu « À la une »

### Aucun accès aux Shorts, à tous les niveaux

1. La barre de navigation ne contient que Accueil / Recherche / Réglages
2. Les chips de catégories ne contiennent pas de catégorie Shorts
3. L'app n'appelle aucun endpoint de contenu court de l'API
4. Le filtre de durée (≤ 60 s) élimine les vidéos courtes des listes existantes
5. Le lecteur est un lecteur horizontal classique, sans swipe vertical

### Obtenir une clé API YouTube (gratuit, ~2 min)

1. [Google Cloud Console](https://console.cloud.google.com/) → créer un projet
2. **API et services → Bibliothèque** → activer **YouTube Data API v3**
3. **Identifiants → Créer des identifiants → Clé API**
   (recommandé : restreindre la clé à *YouTube Data API v3*)
4. Coller la clé dans **Réglages** de l'app

Le quota gratuit (10 000 unités/jour) couvre largement un usage personnel.

---

## Fantom 👻 — Snapchat sans Stories ni Spotlight (module `:app`)

- **Caméra** (CameraX) : photo avant/arrière, flash, capture de snaps
- **Envoi de snaps éphémères** : sélection multiple d'amis, expiration au bout de 24 h,
  visualisation unique avec compte à rebours de 5 s
- **Discussions** : messages texte et snaps, badges de messages non lus
- **Carte des amis** (osmdroid, OpenStreetMap) : positions des amis, appui sur un ami
  pour ouvrir la discussion

Stack : Kotlin 2.0, Jetpack Compose (Material 3), CameraX, Room, osmdroid, Coil.

---

## Compilation

Ouvrir le projet dans Android Studio (SDK Android 35 requis), ou :

```bash
./gradlew :app:assembleDebug       # Fantom
./gradlew :noshorts:assembleDebug  # NoShorts
```

Chaque module produit son propre APK (`applicationId` distinct :
`com.fantom.app` / `com.noshorts.app`), les deux peuvent être installés côte à côte.
