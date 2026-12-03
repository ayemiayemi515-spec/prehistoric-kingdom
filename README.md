# Prehistoric Kingdom — Java / LibGDX starter

An original Android-friendly prehistoric tribe-management prototype inspired by classic dinosaur survival/settlement games.

## Prototype controls
- Tap a villager to select it.
- Tap a tree, berry bush, or stone deposit to send the selected villager to gather.
- Tap open ground to move the selected villager.
- Tap **RECRUIT** to spend 10 food and add a villager.
- Tap **BUILD HUT** to spend 15 wood and 5 stone (prototype feedback only; full building placement is a next milestone).
- The dinosaur currently wanders as a visual ambient creature.

## Build
Open this folder in Android Studio with JDK 17 and Android SDK 35 installed, then build the `android` app module.
This source package does not include a prebuilt APK. The first Android Studio Gradle sync needs internet access to download LibGDX and Android Gradle dependencies.

## Next milestones
1. Add real hut placement and population/capacity.
2. Add hunting, dinosaur threat AI, health and combat.
3. Add camera pan/zoom and larger maps.
4. Add saving/loading and proper pixel-art sprites/animations.

## Android build

The Android module is configured for Java 17. A GitHub Actions workflow is included at `.github/workflows/android.yml`.
Push to `main` or run the workflow manually from the Actions tab to build a debug APK. The resulting APK is uploaded as a workflow artifact.
