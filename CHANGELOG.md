# Changelog

All notable changes. Versions follow [SemVer](https://semver.org/); the notes of each release are published with it.

## [Unreleased]

### Added
- A link to the source code, in Settings. The code is public again.

## [0.13.8] - 2026-12-31

### Changed
- The app targets Android 16, as Google Play asks of new apps.
- About no longer links to the source code.

## [0.13.7] - 2026-12-30

### Changed
- Built, signed and published from the project's own server.

## [0.13.6] - 2026-12-29

### Changed
- New package name: `com.alforjadigital.ultimatefiles`. Android sees a new app: it installs next to the old one and does not take its data.

## [0.13.5] - 2026-12-27

### Security
- When another app asks UltimateFiles to open or receive a file, it can no longer be one of the private files of UltimateFiles.

## [0.13.4] - 2026-12-27

### Changed
- Panels are closed with an X on their own tab, and the app asks before closing. The panel menu is gone; side by side, swapping the two sides is now a button.

## [0.13.3] - 2026-12-26

### Changed
- The notification icon is now the two folders of the app icon.

## [0.13.2] - 2026-12-26

### Changed
- The name under the icon follows the phone's language: Archivos in Spanish.

## [0.13.1] - 2026-12-26

### Changed
- The icon on the home screen now says Files. The app keeps its full name, UltimateFiles, in the system settings and inside the app.

## [0.13.0] - 2026-12-25

### Added
- "Copy to…": while items are selected, a button in the color of another panel copies them straight to the folder open there. With more than two panels you can choose which one.
- Green accent color, now the default. If you had chosen another accent, it stays.
- Side by side, the panel menu swaps the two sides.

### Changed
- New look: each panel is a folder with its own colored tab. The rows form one block, selected items stand out in the strong color of their panel, and each kind of file has its own shape.
- The folder's name, its path and the order of the list are inside the folder; the volume and its free space are above.
- Side by side, each side has tabs instead of a drop-down list.
- While selecting, the size of the chosen files is shown.

## [0.12.1] - 2026-12-25

### Changed
- New app icon: two folders, one for each panel, on a darker green. Themed icons get their own version.

## [0.12.0] - 2026-12-16

### Added
- Save files from other apps: share a file, or open it (an e-mail attachment, say), with UltimateFiles, go to a folder and tap "Save here".

### Fixed
- Building the same source twice now gives the same release APK.

## [0.11.0] - 2026-11-28

### Added
- Text editor: edit and save, undo and redo, find and replace, line numbers and word wrap, with syntax highlighting and Markdown preview.
- PDF viewer with zoom, page counter, go to page and last position remembered.
- Image viewer: swipe between the pictures of a folder, double-tap zoom, rotate and information.
- New audio and video player.
- "Open as" for files of unknown type.
- Favourite folders, categories (images, video, audio, documents, APK) and recent files in the side menu.
- Settings shows whether the app may install APKs, with a button to allow it.

### Changed
- New look, with cyan as the default accent (blue, purple and slate in Settings); dynamic colour is now off by default.
- Coloured top bar, panels as tabs in portrait, file type tiles, richer list and grid, and selection actions at the bottom.
- The "+" button of the panel bar is gone; "New folder" is now visible in the top bar.
- Updated build tools and libraries.

## [0.10.3] - 2026-11-12

### Fixed
- On foldables and tablets with a taskbar or dock, the pause and cancel buttons of a running transfer ended up behind it. The transfer bar, the paste bar and the panel bar now keep clear of it.

### Changed
- Updated build tools and libraries: Android Gradle Plugin 9.5.1, Kotlin 2.4.21, Gradle 9.8.2, DataStore 1.3.0, OkHttp 5.5.1, Apache SSHD 2.20.1 and sshj 0.41.2.

## [0.10.2] - 2026-10-29

### Changed
- Transfers ask for the Wi-Fi low latency lock on Android 10 and later instead of the deprecated high performance one (the system already mapped it to that mode).

## [0.10.1] - 2026-10-28

### Fixed
- The app closed when swiping to a panel that had not been shown yet (the third one, for example). It was a bug of Compose 1.12 triggered by the breadcrumb inside Material's top bar; the panels now use a top bar of their own that avoids it.

### Changed
- Updated libraries: OkHttp 5.5, sshj 0.41.1, smbj 0.15, Commons Compress 1.28, XZ 1.12 and Bouncy Castle 1.86 (kept on one version because sshj and smbj ask for different ones).

## [0.10.0] - 2026-10-09

### Added
- **Notices when a server is not available.** Opening, refreshing or copying with a Nextcloud, SFTP or SMB account that cannot be used now says why (no network, no answer, sign-in rejected, certificate or host key changed, address not found), naming the account, with **Retry** and **Edit account** buttons. The drawer marks the account with a warning until it works again, and a copy that fails for that reason says so in the notice, the history and the notification. Nothing checks servers in the background.

## [0.9.0] - 2026-10-09

### Added
- **Edit a network account** from the three-dot menu of the account in the drawer: server, port, share, domain, user, password or key, with the same form as when adding. The password or key can be left empty to keep it, the connection is checked before saving (a failed edit changes nothing) and the account keeps its identity, so open panels and history keep working. An SFTP server at another address asks to confirm its host key again, and a Nextcloud account at another address signs in again in the browser.

## [0.8.0] - 2026-10-08

### Added
- **Analyze size**, in a panel's menu (for its folder) and on each volume in the drawer: where the space went, with the entries from the biggest down, their share of the folder and a bar, and a tap to go down into a folder. A long press shows an entry in a panel, selected, to copy, move or delete it. It works on this device (internal storage, USB, SD, added folders), not on servers or in archives.

### Changed
- App icon: the folder drawing is smaller inside the icon, so it no longer touches the edge of the shape the launcher cuts out and has room to breathe, in the launcher, the F-Droid listing and the app's own header.

## [0.7.0] - 2026-10-08

### Changed
- Refined interface: Settings in grouped cards with an app header that shows the version and a fuller About (version, licence, source code); a drawer with the app icon and version and the free space of each volume; file and folder icons on rounded tonal tiles by type, rounded rows and an animated selection; empty folders, searches without results, errors (with a **Try again** button) and an empty History now have an icon and an explanation; larger collapsing top bars in Settings and History; rounder shapes and heavier titles.

## [0.6.2] - 2026-10-07

### Fixed
- After cancelling a copy, the notification of the copy (paused or part-way) could stay next to the "cancelled" one. It is now always removed when the transfer ends.

## [0.6.1] - 2026-10-07

### Changed
- The copy bar in the app has the file name and the figures on one line, the progress bar below them, and the Pause and Cancel buttons on a line of their own, as outlined buttons with an icon. A long name or longer figures can no longer push the buttons onto several lines.

## [0.6.0] - 2026-10-06

### Added
- An **About** section at the end of Settings with the version of the app.

### Changed
- USB drives and SD cards that Android has mounted now show up in the drawer by themselves and are read and written directly (Android 11 and later), instead of through a folder granted with **Add USB / SD folder**. It is faster, keeps file names as they are, and a folder you had granted for the same drive is no longer listed twice. Before Android 11, or for drives Android does not mount, the folder grant still works.

### Fixed
- Copying a big file (64 MB or more) into a folder added with **Add USB / SD folder** failed with "Temporary file … vanished": the storage renamed the temporary file while it was being written. The temporary file now uses the generic type, and is still found if a backend renames it anyway.

## [0.5.0] - 2026-10-05

### Added
- Thumbnails of photos and videos in the list and grid, so you can tell what you are about to copy. Videos show a frame and a play badge. Photos on network accounts only get them when you turn on **Thumbnails on network accounts** in Settings (off by default; small photos only).
- The menu of a file or folder keeps it highlighted and has a **Select** entry that starts selecting, so you can add more items.
- Rename a network account: three-dot menu of the account in the side drawer.

### Fixed
- The Connect a server dialog squeezed the SMB option into a column of letters; the options now wrap, the form scrolls on short screens and SFTP and SMB confirm with **Connect** instead of "Sign in with browser".

## [0.4.1] - 2026-10-04

### Fixed
- With two panels side by side, tapping a folder in a side where you had chosen another panel sent it back to the previous panel.

## [0.4.0] - 2026-10-04

### Added
- Dynamic panels: add as many as you need with **+** and close them from the panel menu (with undo). Panels and their folders are remembered.
- Panel bar showing each panel's folder, with a drop-down to pick which panel a side shows; the active panel is highlighted.
- Setting to put the panel bar at the top or the bottom.

### Changed
- Landscape shows two fixed panels; portrait still swipes between panels.

## [0.3.0] - 2026-10-03

### Added
- Copies keep running with the screen off (battery exemption, Wi-Fi lock, journal of interrupted copies); reliability checks in Settings.
- Self-signed servers with a pinned certificate fingerprint per account, and plain HTTP behind an explicit confirmation.
- Compress to ZIP; browse ZIP, 7z, TAR and TAR.GZ as read-only folders; extract them; open archives sent by other apps.
- Built-in viewers for images, text, PDF, audio and video.
- SFTP accounts (password or private key, host key pinned per account) and SMB accounts.
- Instrumented UI tests.

### Changed
- Official releases come from `vX.Y.Z` tags and are signed with the project key; master builds are nightlies with their own application id.
