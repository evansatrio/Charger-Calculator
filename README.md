# EV Charging Calculator

A practical companion app for EV drivers in Indonesia. Estimates charging time and reachable battery levels across the 44 EV variants currently on sale, accounting for each vehicle's maximum acceptance power and the charger's rated output. Designed and developed by Evan Satrio. Version 1.0 (V1), 2026.

## Architecture

The entire user interface — every screen, slider, animation, and the full 44-variant catalogue — is implemented as a single self-contained HTML file at `app/src/main/assets/index.html`, with persistence handled by the browser's `localStorage` API. The Android side is a deliberately minimal wrapper consisting of one Activity (`MainActivity.kt`) that hosts a system WebView, points it at the bundled HTML, intercepts `mailto:` links so the About-screen email link opens the system mail composer, and routes the system Back button through a JavaScript bridge so the app navigates between in-app screens before the OS decides to close it. Building the project requires no Compose artifacts, no AndroidX UI libraries beyond `activity-ktx`, and no Material themes — the visual identity lives entirely inside the HTML and CSS so iterating on the UI never requires a Kotlin recompile.

## How to get an APK using GitHub Actions

The workflow at `.github/workflows/build-apk.yml` is the heart of the GitHub-based build pipeline. The first time you push this project to a fresh GitHub repository (on the `main` or `master` branch), GitHub spins up an Ubuntu runner, installs JDK 17, installs the Android command-line SDK, installs Gradle 8.5, runs `gradle assembleDebug`, and uploads the resulting APK as a downloadable artifact attached to that workflow run. The same thing happens on every subsequent push, so editing `index.html` and pushing will regenerate a fresh APK within a few minutes.

To set this up the first time, create a new repository on GitHub (private or public, both work), upload everything in this folder including the hidden `.github` directory (this is essential — without it there is no workflow), and push. GitHub will detect the workflow and start running it automatically. Open your repository's Actions tab in the browser, click on the most recent workflow run titled "Build Debug APK", scroll to the Artifacts section at the bottom of the run summary, and download the file called `ev-charging-calculator-debug-apk.zip`. Inside that zip is `app-debug.apk`, which is the installable file. GitHub keeps each artifact for 30 days. If you want a permanent download link you can also create a release in the GitHub UI and upload the APK as a release asset.

If the workflow fails on the first run, the most common cause is GitHub Actions not being enabled for your account or the repository — check the Actions tab and click any "Enable workflows" button you see. The second most common cause is the repository being a fork, in which case GitHub disables Actions on forks by default and you need to enable them manually. Build logs are visible in the Actions tab and usually point at the exact line that failed.

## Installing the APK on Android

Transfer `app-debug.apk` to your Android device via Drive, email, USB, or any other method, then tap the file in your file manager to begin installation. Android will warn that the file is from an unknown source — this is normal for any sideloaded APK and you'll need to grant your file-manager app permission to install unknown apps via the prompt that appears. The app installs as "EV Charging Calculator" with the charger-station logo. The first launch shows an empty garage; tap Add Car, walk through the brand → model → variant cascade, and the saved car appears on the home screen. Subsequent launches retain the garage because `localStorage` survives between app sessions.

## Iterating on the app

Because the UI is pure HTML, almost every change you'll want to make happens in `app/src/main/assets/index.html`. Changing colors, layout, copy, the catalogue of cars, the charger preset list, or the calculation formulae is a single-file edit. After editing, commit the change, push to GitHub, wait for the Actions workflow to finish (typically two to four minutes), and download the new APK from the run's Artifacts section. The Android Kotlin side never needs to change unless you want to add platform-level features such as background notifications, system-shared garage data, or hardware integrations.

## Project layout

The repository contains a top-level Gradle settings file (`settings.gradle.kts`) and a root build script (`build.gradle.kts`) that declares the Android Application and Kotlin plugins at versions 8.2.2 and 1.9.22 respectively. The `app/` module contains its own `build.gradle.kts` declaring `compileSdk 34`, `minSdk 24`, `targetSdk 34`, and a single dependency on `androidx.activity:activity-ktx:1.8.2`. The `app/src/main/` tree holds the manifest, the Kotlin source under `java/com/evansatrio/evcharging/`, the HTML and logo bundled under `assets/`, and the multi-density launcher icons and theme XML under `res/`. The `.github/workflows/build-apk.yml` file at the repository root tells GitHub Actions how to build the project. The `gradle/wrapper/gradle-wrapper.properties` file pins the Gradle version used for builds.

## Calculation methodology

Both calculations live in `index.html` and are pure JavaScript functions. Plan A computes the energy required as `kWhToAdd = batteryKwh × (targetPct − currentPct) ÷ 100`, derives the effective charging power as `min(chargerKw, car.maxKw)`, and reports the duration as `kWhToAdd ÷ effectivePower`. Plan B reverses the relationship: it computes how much energy the charger would deliver in the requested time window, caps that against the headroom remaining in the pack, and reports the resulting state-of-charge alongside a flag indicating whether the window is more than enough to top up to 100%. Both functions handle the special case of the two DFSK Seres E1 trims, which are listed in the source data as AC-only without a specific maximum kW figure, by using the charger's rated power directly and surfacing a notice in the UI. The model is intentionally linear and does not attempt to simulate the taper that real packs exhibit above roughly 80% state-of-charge, which means real-world durations from 80% to 100% on DC fast chargers will run longer than the app predicts.

## Data source

The 44-variant catalogue was compiled from brand-published battery and charging specifications as of early 2026, covering BYD, Denza, Wuling, Chery, GAC Aion, Geely, Hyundai, Kia, Toyota, MG, Neta, DFSK, Smart, BMW, and Tesla. Two DFSK Seres E1 trims appear with a null maximum-kW value because the source data did not specify one. Adding a new variant requires only one entry in the `EV_CATALOG` array near the top of `index.html`.

## Brand assets

The launcher icon is delivered as multi-density raster `ic_launcher.webp` and `ic_launcher_round.webp` files at 48, 72, 96, 144, and 192 px under `app/src/main/res/mipmap-{mdpi,hdpi,xhdpi,xxhdpi,xxxhdpi}`, and a 200-px version of the same image is bundled at `app/src/main/assets/logo.webp` for the About screen inside the WebView. The brand palette is navy `#19193D` and red `#FF3131`, applied uniformly through the HTML and matched by the Android system status bar via the theme.
