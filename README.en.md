<p align="center">
  <img src="assets/xplayer_logo.png" alt="X-PLAYER" width="340">
</p>

# X-PLAYER-Mobile

[Versión en español](README.md)

**A simple, lightweight local audio player for mobile, with a Serato-style waveform, BPM, key and real-time visualizers.** The installable version today is the Android one; in addition, the code for the iPhone/iOS port is already in this same repository, in the [`ios/`](ios/) folder, as a Swift package in development (see [ios/README.md](ios/README.md)). It is not an installable iOS app yet.

I am a musician, not a programmer. I don't know how to program and I didn't have the resources to pay a developer, so I made this program with artificial intelligence, as best I could, from an idea I had had for a long time: I didn't want to open MiniMeters, Serato and OBS just to record the spectrum of a song. What mattered most to me was reconstructing the waveform in Serato style, and that is the heart of X-PLAYER. The rest — the Rekordbox style, the MiniMeters-style meters and the Mega Oscilloscope — is a plus. The meters are generic: they work, but they are not an exact copy of anything. It is open source because that is how it should be. Use it, improve it, make it yours.

## What is X-PLAYER-Mobile?

X-PLAYER-Mobile is the repository for the mobile version of X-PLAYER: the installable version today is the Android one —the iOS port is in development under `ios/`—, reduced and lightweight compared with [X-PLAYER for PC](https://github.com/cxbxcore/X-Player). It is a simpler, more streamlined player: it does not try to replace generic players or to be a full DJ program. It does practically the same job as X-PLAYER on PC — listen to your local music while seeing its waveform, BPM, key and visualizers — but adapted to a phone's screen and way of use.

It is entirely local: your music is not uploaded anywhere. It has no playlist and uses no YouTube or Spotify APIs. On purpose, it is a small, direct tool for looking at and listening to your songs.

> X-PLAYER is an independent project. It does not use code from Serato, MiniMeters or Rekordbox and is not affiliated with those brands; it is only inspired by their way of showing music.

## Features (Android version available today)

- **Serato-style waveform** in a static color: it does not change colors.
- **Static waveform zoom**: a tap on the waveform switches from 1x to 2x, and another tap returns to 1x. No dragging.
- **Real-time visualizers**: spectrogram, stereoscope, spectrum, oscilloscope and waveform.
- **Non-resizable meter windows**: on the phone they have a fixed size, designed so everything fits and stays readable without adjusting panels.
- **BPM and key detection**, editable: a quick double tap where the key or BPM is shown lets you correct them by hand.
- **Repeat** function to repeat the song.
- **Library analysis without saving cache**, to save cache space on the phone. Scan progress is shown to the right of the next-track button, and analysis takes a few seconds of waiting per song.
- **No built-in recorder**: every phone already records its screen, so there is no need to duplicate that inside the app. Record your screen with your phone's own tool while the song plays.
- **No playlist** and **no YouTube or Spotify APIs**: entirely local.

## Differences from the PC version

The Android version is reduced and lightweight on purpose. Compared with [X-PLAYER for PC](https://github.com/cxbxcore/X-Player):

| | PC (Windows and macOS) | Android |
| --- | --- | --- |
| Built-in video recorder | Yes | No: use the phone's screen recording |
| Meter windows | Resizable, floating | Fixed size, not resizable |
| Waveform | Several styles and colors | Static Serato-style color, no color changes |
| Waveform zoom | Adjustable | Static: tap to toggle 1x / 2x, no dragging |
| Playlist | Library with folders | No playlist |
| Library analysis | With a local cache | No cache saved, to save space |

## Download and installation

**Android:** download the APK of the latest version, **the Android version, v1.0.0**, from [Releases](https://github.com/cxbxcore/X-PLAYER-Mobile/releases): the file is **`X-PLAYER-Android.apk`** (21.5 MB, debug APK). Open it on your phone and follow the installation (Android may ask for permission to install apps from that source).

You can also build the Android app from this repository's source code with Android Studio, or clone it and make it your own (see “From an artist for artists”).<br><br>**iPhone/iOS:** the port is already in the repo, under [`ios/`](ios/), as a Swift package (`XPlayerCore`) with CI in GitHub Actions ([.github/workflows/build-ios.yml](.github/workflows/build-ios.yml)), but there is no installable app yet: there is no iOS release or `.ipa`, and this repository does not link to any App Store listing. What you can do today is clone the repo and build and test the Swift core on a Mac with `cd ios`, `swift build` and `swift test` (see [ios/README.md](ios/README.md)). Turning it into an installable iPhone app still requires creating the Xcode project, completing the interface and playback, and building and signing it on a Mac with Xcode; the plan is in [docs/IOS_PORT_PLAN.md](docs/IOS_PORT_PLAN.md).

 

## Usage and controls (Android)

- **Changing the BPM and key:** if the BPM or the key is not detected correctly, quickly double-tap where the key is or where the BPM is and change it as you like.
- **Waveform zoom:** the zoom is static: a tap on the waveform switches it from 1x to 2x, and another tap switches it back to 1x. You cannot drag the waveform or adjust the zoom much.
- **Repeat:** use the repeat function to play the song on repeat.
- **Library analysis:** it analyzes the library without saving cache, to save cache. Each song waits a few seconds while it is scanned, with the scan progress shown to the right of the next-song button; once scanning finishes, that's it. The same goes for every song.


## PC version

The full version for Windows and macOS lives in its own repository: **https://github.com/cxbxcore/X-Player**

## From an artist for artists

X-PLAYER was made by an artist, for artists. It is not a big company's product: it is a personal idea, made with care and with AI's help, to solve something I needed myself when making my music and my content.

If it helps you, use it. And if you want to go further, **clone it and make it your own**: change whatever you want, add what you miss, give it your own style. I only ask one thing: **share it with me**. I want to see how much love and development you give my idea, what you come up with and how far you take it. Watching this idea grow in other artists' hands is the best part of having shared it.

## License

This project is under the MIT License. See the [LICENSE](LICENSE) file for more details.

## Author

Made by **CXB & Dark Lord Releases**.

- Instagram: https://instagram.com/cxb.core
- SoundCloud: https://soundcloud.com/cxbxcore
- Spotify: https://open.spotify.com/artist/5gcwcJitEUrfcz32kiSyIp
- Linktree: https://linktr.ee/cxbxcore
- TikTok: https://tiktok.com/@cxbxcore
- X: https://twitter.com/Iamcxb
- YouTube: https://www.youtube.com/channel/UCDb-eTr3iWKXv0ukQEW-Azg
- Discord: https://discord.gg/AdPUXS4cKF
 


Support the project: http://paypal.me/saul.dxsgn
