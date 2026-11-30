# Fantom 👻

Application Android (Kotlin + Jetpack Compose) inspirée de Snapchat, **sans Stories ni Spotlight**.

## Fonctionnalités

- **Caméra** (CameraX) : photo avant/arrière, flash, capture de snaps
- **Envoi de snaps éphémères** : sélection multiple d'amis, expiration au bout de 24 h, visualisation unique avec compte à rebours de 5 s
- **Discussions** : messages texte et snaps, badges de messages non lus
- **Carte des amis** (osmdroid, OpenStreetMap) : positions des amis, appui sur un ami pour ouvrir la discussion

## Volontairement absent

- Stories
- Spotlight
- Contenus publics, découverte et publicité

## Stack technique

- Kotlin 2.0, Jetpack Compose (Material 3)
- CameraX pour la caméra
- Room pour le stockage local (amis, messages, snaps)
- osmdroid pour la carte (aucune clé API requise)
- Coil pour l'affichage des images

## Compilation

Ouvrir le projet dans Android Studio (ou `./gradlew assembleDebug`). SDK Android 35 requis.
