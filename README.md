# APK Extractor for Android

<p align="center">
  <img src="docs/images/store/feature-graphic.png" width="720" alt="APK Extractor: back up, share and install apps" />
</p>

Extract, back up, share and install Android apps. Save any installed app as an APK, keep split apps as `.apks` bundles, back apps up automatically when they update, and install `.apk`, `.apks`, `.xapk` and `.apkm` files with the built-in installer. Free and [open source](LICENSE), with no ads and no tracking. The internet is only used to update the app itself, and you can turn the automatic check off.

**[Website](https://shayorforyou.github.io/apk-extractor/)** · Guides: [extract a split APK](https://shayorforyou.github.io/apk-extractor/extract-split-apk/) · [back up apps automatically](https://shayorforyou.github.io/apk-extractor/auto-backup-apps/) · [install APKS, XAPK and APKM files](https://shayorforyou.github.io/apk-extractor/install-apks-xapk-apkm/)

<p align="center">
  <img src="docs/images/store/01-apps.png" width="200" alt="Back up any app: the app list with filter chips" />
  <img src="docs/images/store/02-details.png" width="200" alt="Split apps, your way: save as one APK or an APKS bundle" />
  <img src="docs/images/store/03-batch.png" width="200" alt="Many apps at once: batch backups with live progress" />
  <img src="docs/images/store/04-share.png" width="200" alt="Share in seconds: as an APK or an APKS bundle" />
</p>
<p align="center">
  <img src="docs/images/store/05-install.png" width="200" alt="Install APK, APKS, XAPK and APKM files" />
  <img src="docs/images/store/06-history.png" width="200" alt="Every backup, kept: History keeps older versions of each app" />
  <img src="docs/images/store/07-search.png" width="200" alt="Find apps fast: search by name or package from beside the tab bar" />
  <img src="docs/images/store/08-settings.png" width="200" alt="Make it yours: light, dark, pure black and any accent colour" />
</p>

**[Website and guides](https://shayorforyou.github.io/apk-extractor/)** · **[Download the latest APK](../../releases/latest)**

## Features

**Extract and share**
- Save installed and system apps as APK files, one at a time or many at once.
- Split apps (most Play Store apps) are kept as an `.apks` bundle by default, or merged into one APK. Choose per app, or change the default. When extracting several apps at once, you pick the format for the split ones.
- Share any app as one APK or as an APKS bundle, or swipe an app to the right to share it with your default. The file is prepared in the background and the share sheet opens when it's ready.

**Back up automatically**
- Turn on auto-backup for an app and every new version is saved when it updates, even while APK Extractor is closed. Split apps are backed up in the format you chose for them.
- Settings → Auto-Backup lists every app you back up, with its format and when it was last saved. Apps with auto-backup on show a small refresh arrow in the app list.
- History groups saved files by app and keeps older versions, so you can share or reinstall a previous version at any time. Search it by app, package, version or file name.
- Saving the same version twice replaces the old copy instead of piling up duplicates. Deleting a file or clearing History can be undone for a few seconds.

**Install**
- Install `.apk`, `.apks`, `.xapk` and `.apkm` files from the Install tab, or open or share them with the app from any file manager. Split bundles install in one go.
- Files open almost instantly and are never copied first: only the app's name, version, icon and signature are read, and the app is streamed from the file when you tap Install.
- XAPK game data (OBB) is copied to `Android/obb` straight from the file, without a temporary copy, and only after you tap Install. Large bundles open fast: only the parts your phone needs are read.
- When the app is already installed, shows the installed and new versions side by side, highlights what changed, and says whether it's a major, minor or patch update.
- Warns before installing over an app signed with a different key or a newer version, and explains when a copy in Secure Folder, Dual Messenger or another user is in the way.

**Uninstall**
- Uninstall an app from its details, where a small card rises to ask first, or several at once from the selection toolbar.
- A copy is saved to History first, unless that version is already there, so you can reinstall the app later (without its data). Turn this off with Settings → Save before uninstalling.
- System apps that were updated can go back to their factory version. Apps Android can't remove don't offer it.

**Stay up to date**
- Checks GitHub for a new version when you open the app, at most once a day, or whenever you tap Settings → Check for updates. Read what's new, then download and install it without leaving the app. Each download is checked against its published SHA-256.

**Find and inspect**
- Search from the round button beside the tab bar: the search field washes in over the tabs, and ✕ brings them back. Search by name or package, and matches are highlighted.
- Filter installed or system apps, tap a chip to show only split or single APKs, and sort by name, size, install date or last update.
- A fast scroller for long lists, with a letter or date bubble while you drag.
- App details show the version code, supported Android versions, install source and signing certificate (SHA-256).

**Make it yours**
- A frosted-glass design: the Outfit typeface, translucent panels over soft coloured light, a floating tab bar and smooth animations that cost almost no battery.
- Light, dark and pure black themes, five two-colour accents, or your own from one or two colours in the built-in picker.
- Saves to `Download/APK Extractor` or any folder you choose. When you change the folder in Settings, you can move your existing saved files there too. Moves can be stopped part way, and files that can't move stay where they were.
- Long-press the app icon for shortcuts: **Install APK** and **Back up apps**.

Small (about 1.8 MB) and quick to open: the app list is cached between launches and the code is precompiled with a Baseline Profile.

## APK or APKS?

| Save as | What you get | Install with |
|---|---|---|
| **APKS** (default) | The original parts with their original signature | APK Extractor's Install tab, or any split installer |
| **APK** | All parts merged into one APK, re-signed on your device | Any phone, like a normal APK |

APKS keeps the original signature, so a saved copy can later update the Play Store version. A merged APK has a new signature, so uninstall the original app before installing it, and it won't receive Play Store updates. Some apps may not open after being merged; save those as APKS instead.

## Download

Get the latest APK from [Releases](../../releases). Requires Android 7.0 or newer.

## Building

Open the project in Android Studio, or run `./gradlew assembleDebug`.

### Store assets

Everything for a Play Store listing is in [`docs/images/store`](docs/images/store):

- `01-apps.png` … `08-settings.png`: eight captioned phone screenshots (1080×1920, 9:16), in listing order.
- `feature-graphic.png`: the feature graphic (1024×500).
- [`screens/`](docs/images/store/screens): the plain screenshots they were made from (1080×1920, clean status bar), for listings or pages that want them without captions.

The screenshots show well-known public apps on a test device, never personal apps.

Everything happens on one branch, `main`. Every push to it is tested and built by GitHub Actions. When `versionName` in `app/build.gradle.kts` is new, a signed APK is published as a GitHub release. See [`.github/workflows/release.yml`](.github/workflows/release.yml).

### Releasing a new version

1. Bump `versionName` and `versionCode` in `app/build.gradle.kts` (`versionCode` must go up by one each release).
2. Add release notes at `.github/release-notes/v<versionName>.md`.
3. Push `main`. The workflow builds, signs and publishes the release.

Pushing without a new `versionName` publishes nothing: the signed APK is attached to the workflow run instead. Changes to only `.md` files, `docs/` or `LICENSE` don't start the workflow.

### Website

The [website](https://shayorforyou.github.io/apk-extractor/) is plain HTML in [`docs`](docs), served by GitHub Pages. Its styles, icons and images are in [`docs/site`](docs/site).

## License

Copyright 2026 ShayorForYou

Licensed under the [Apache License 2.0](LICENSE). The Outfit font is under the [SIL Open Font License](docs/licenses/Outfit-OFL.txt).
