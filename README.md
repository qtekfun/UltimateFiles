<div align="center">

<img src="docs/icon.svg" alt="UltimateFiles icon" width="112" height="112">

# UltimateFiles

**A free, dual-panel file manager for Android, built for huge files and for moving things to your own cloud.**

[![CI](https://github.com/alforjadigital/UltimateFiles/actions/workflows/ci.yml/badge.svg)](https://github.com/alforjadigital/UltimateFiles/actions/workflows/ci.yml)
[![Latest release](https://img.shields.io/github/v/release/alforjadigital/UltimateFiles?sort=semver)](https://github.com/alforjadigital/UltimateFiles/releases/latest)
[![License: GPL v3+](https://img.shields.io/badge/license-GPL--3.0--or--later-blue.svg)](LICENSE)
![Android 8.0+](https://img.shields.io/badge/Android-8.0%2B-3DDC84.svg)

<p align="center">
  <a href="https://github.com/alforjadigital/UltimateFiles/releases/latest"><img src="https://raw.githubusercontent.com/rubenpgrady/get-it-on-github/refs/heads/main/get-it-on-github.png" alt="Get it on GitHub" height="80"></a>
  <a href="https://apps.obtainium.imranr.dev/redirect?r=obtainium://add/https://github.com/alforjadigital/UltimateFiles"><img src="https://raw.githubusercontent.com/ImranR98/Obtainium/main/assets/graphics/badge_obtainium.png" alt="Get it on Obtainium" height="80"></a>
</p>

<img src="fastlane/metadata/android/en-US/images/phoneScreenshots/1.png" alt="A folder of large video files with thumbnails and sizes" width="30%">&nbsp;
<img src="fastlane/metadata/android/en-US/images/phoneScreenshots/2.png" alt="The actions for a file: open with, copy, cut, compress to ZIP, rename, delete, properties" width="30%">&nbsp;
<img src="fastlane/metadata/android/en-US/images/phoneScreenshots/3.png" alt="The built-in video viewer" width="30%">

</div>

UltimateFiles is made for people who shuffle large files around: video footage, backups, whole photo libraries. It is
**F-Droid friendly by design**: no Google Play Services, no analytics, no closed-source dependencies, and nothing is ever
sent to third parties.

## Highlights

| | |
|---|---|
| **Panels** | As many panels as you need: two side by side on wide screens, one at a time on phones, a colored tab for each one |
| **Huge files** | Resumable, verified copies that survive the screen turning off |
| **Your own cloud** | Nextcloud/WebDAV, SFTP and SMB as first-class locations |
| **See what you copy** | Thumbnails of photos and videos in the list and the grid |
| **Archives as folders** | Browse ZIP, 7z, TAR and TAR.GZ without extracting them |
| **No FABs** | Contextual action bar on top, docked bars at the bottom |

## Features

### Browsing
- **Panels:** open as many as you need with **+** next to the tabs (a new panel starts in the folder of the
  active one) and close them from the same menu, with undo. They and their folders are remembered. In portrait you swipe from one to the next; in
  landscape and on wide screens two fixed panels show side by side, with drag and drop between them and a "Copy or move?"
  confirmation.
- **New folder and file:** the folder-with-plus button in a panel's top bar creates a folder; **New file** is in the menu
  next to it.
- **Panel tabs:** each open panel is a folder with a tab in its own color, named after where it is. **+** adds a panel, and the
  button next to it closes the current one. Side by side, each side has its own tabs to choose what it shows, and the menu
  swaps the two. Tabs can sit at the top or the bottom (Settings).
- **Copy to another panel:** while items are selected, a button in the color of another panel copies them to the folder open
  there; with more than two panels, the arrow next to it lets you choose another.
- **Header:** the name and free space of the volume, with the path as chips underneath.
- **Lists and grid:** each kind of file has its own colored tile, rows show size (or, on local storage, how many items a
  folder holds) and date, and a header shows the count and changes the order. While selecting, the actions are docked at
  the bottom.
- **Thumbnails:** photos and videos show a picture instead of an icon in the list and the grid, so you can tell what you
  are about to copy. Photos are read through the file backend at a reduced size, videos show a frame. On network accounts
  they are off by default (Settings), because each photo has to be downloaded.
- **Size analysis:** **Analyze size** in a panel's menu (for its folder) or on a volume in the drawer works out where the
  space went, TreeSize style: the entries from the biggest down, each with its size, its share of the folder and a bar, and
  a tap goes down into a folder. A long press shows the entry in a panel, selected, so copy, move and delete apply to it.
  It works on this device (internal storage, USB, SD, folders added through the system picker), not on servers.
- **Categories:** images, video, audio, documents, APKs and recent files from the drawer, gathered from the system's media
  index. They are browsed like a folder, but nothing can be created or pasted in them.
- **Favorites:** add a file or folder from its menu and reach it from the drawer.
- **Navigation:** breadcrumb path bar, search by name, sorting, list or grid view, and a side drawer with volumes (internal
  storage, USB drives and SD cards, with their free space) and shortcuts. Drives that Android has mounted are used
  directly from Android 11; before that, or for a drive Android does not mount, add the folder with **Add USB / SD
  folder**.
- **No floating buttons:** a contextual top bar while selecting, a per-item menu that keeps its item highlighted and has a
  **Select** entry to start selecting more, and a docked paste bar at the bottom.
- **Properties** with permissions and MD5/SHA-256 hashes.
- **Built-in viewers** for images (with zoom), text, PDF, audio and video; "Open with…" hands off to other apps.
- **Open APKs:** the first time, explains the "install unknown apps" permission and takes you to it; back with it granted,
  the system installer opens. Settings shows whether it is granted. APKs are recognised by type or `.apk` extension.

### Copying and moving
- **Background transfers** run in a foreground service with a notification showing progress, speed and time left. It is
  visible on the lock screen and supports **pause/resume** and cancel. In the app, a bar shows the file name and the figures,
  the progress, and Pause and Cancel buttons on a line of their own.
- **Huge files** are written under a temporary name (`*.ultimatefiles-part`) and renamed when done. Optional SHA-256
  verification runs before the source is deleted in a move. Conflicts can be overwritten, skipped or renamed, with
  "apply to all".
- **Task history**, including running and queued tasks.

### Remote locations
- **Nextcloud / WebDAV:** sign in with *Login Flow* in your browser, so you never type or store your real password, only a
  revocable app password encrypted with the Android Keystore. Uploads are chunked and resumable, downloads use `Range`.
  HTTPS is the default. For self-hosted servers you can trust a self-signed certificate (its SHA-256 fingerprint is pinned
  per account, "accept everything" is never an option) or allow plain HTTP after an explicit confirmation.
- **SFTP:** password or private key (PEM, with optional passphrase). The first time, you see the server's `SHA256:` host key
  fingerprint and pin it per account; if it ever changes, the connection is refused. Copies cannot be resumed.
- **SMB** (Windows, Samba, NAS): accounts with optional domain, user and password. **Not tested against a real server yet**
  (it compiles and its paths are unit-tested); no explicit encryption and no resuming.

- **When a server is not available:** a notice says why (no network, no answer, sign-in rejected, certificate or host key
  changed, address not found) naming the account, with **Retry** and **Edit account**; the drawer marks the account with a
  warning until it works again, and a copy that fails for that reason says so in the notice, the history and the
  notification. Nothing checks servers in the background: it only happens when you open, refresh or copy.

### Archives
- Tap a **ZIP, 7z, TAR or TAR.GZ** to open it as a read-only folder, even when it lives on a remote server or inside another
  archive. Copying out of it works like any other copy.
- **Extract here** and **Compress to ZIP** live in each file's menu and in the selection menu, and go through the same
  queue as copies (progress, pause, history). Extraction creates a new folder, is rolled back entirely if it fails, and
  rejects `../` entries.
- Other apps can open archives with UltimateFiles ("Open with"). Encrypted 7z is not supported, and 7z files cannot be
  created.

### Settings
- Theme (system, light, dark, AMOLED), accent color (green, cyan, blue, purple, slate) or dynamic colors (off by default), the position of the panel bar, thumbnails on network accounts and
  copy verification.
- **Accounts:** edit a network account from the three-dot menu of the drawer: the same form as when adding, filled in, with
  the password or key left empty to keep the one stored. The connection is checked first and the account is only changed if
  it works; it keeps its identity, so open panels and history keep working. An SFTP server at another address asks you to
  confirm its host key again, and a Nextcloud account at another address signs in again in the browser. You can also rename
  or remove it from that menu.
- **Backup:** export and import settings and accounts. Passwords are encrypted with a passphrase you choose.
- **About:** the version, the license and a link to the source code.

## Long copies with the screen off

Android may cut the network or stop an app when the screen turns off (Doze, each vendor's battery saver). To make long
copies survive, UltimateFiles keeps the CPU and Wi-Fi awake while copying, asks you once to exclude it from battery
optimization (Settings, in the battery check) and keeps a journal of unfinished work. If the system kills the
app, it offers to resume when you come back (on Nextcloud, the upload continues where it stopped). Some vendors have an
extra battery manager of their own; if copies still stop, look for UltimateFiles there. More at
[dontkillmyapp.com](https://dontkillmyapp.com).

## Permissions

| Permission | Why |
|---|---|
| `MANAGE_EXTERNAL_STORAGE` | Access to all files |
| Foreground service (data sync) | Long copies with a persistent notification |
| Notifications | Progress and results |
| `WAKE_LOCK` | Long copies with the screen off |
| `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS` | Same, asked once |
| `INTERNET` | Only for Nextcloud/WebDAV, SFTP and SMB accounts |
| `REQUEST_INSTALL_PACKAGES` | Opening APKs |

## Install

- **Releases:** download the signed APK from [GitHub Releases](https://github.com/alforjadigital/UltimateFiles/releases/latest).
  Releases are signed with the project key; check the certificate with
  `apksigner verify --print-certs UltimateFiles-X.Y.Z.apk`.
- **F-Droid:** the build recipe lives in [`fdroid/`](fdroid) and is being submitted. See [docs/FDROID.md](docs/FDROID.md).

## Development

```
./gradlew testDebugUnitTest lintDebug assembleDebug
```

Java 21, Kotlin 2.x, Jetpack Compose with Material 3, Koin, DataStore and OkHttp. See [PRD.md](PRD.md) and
[ARCHITECTURE.md](ARCHITECTURE.md).

The Nextcloud tests run against an in-memory fake server, and the 8 GiB copy test against a generated stream: they are no
substitute for a real test on a device.

## CI/CD

- `ci.yml`: tests, version check, lint, debug APK and a release build on every PR and push to `master`.
- `ci.yml` also looks for known vulnerabilities in the libraries, analyses the APK and searches the history for secrets.
- The instrumented Compose UI tests need a device or an emulator, which the CI does not have: `./gradlew connectedDebugAndroidTest`.
- `release.yml`: a `vX.Y.Z` tag publishes the **official release** (`UltimateFiles-X.Y.Z.apk`, signed with the project key,
  notes taken from `CHANGELOG.md`; it fails without the `UF_*` secrets).
  How to sign and publish: [RELEASING.md](RELEASING.md).
- `reproducible.yml`: every week and by hand, builds the release twice from different directories and compares the APKs.
- Renovate: libraries, Gradle and the actions and tools of the CI, weekly.
- Versioning: `appVersion` in `gradle.properties`; `versionCode` is derived from it.

## Name and package

The app is called **UltimateFiles**, its application id is `com.alforjadigital.ultimatefiles`.

Versions published before the rename used a different application id, so Android treats them as another app: the new one
installs next to it and does not inherit its settings or accounts. To carry your data over, export a backup from the old
version first (Settings → Backup) and import it into the new one.

## License

[GPL-3.0-or-later](LICENSE)
