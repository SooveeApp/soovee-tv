# Soovee TV

**A clean, quick app for the aerial tuner in your Android TV.**
Channels, guide, radios and HbbTV with a plain remote. No ads, no account, nothing running in the background.

[Česky](#česky) · [Build it](#build-it) · [Does my TV allow it?](#does-my-tv-allow-it)

![Channels](docs/kanaly.png)

The app that came with the TV is often slow and full of things you never asked for. Soovee TV uses the same tuner through
Android's own TV interface and shows just television.

## What it does

- **Straight to the picture.** Opens on the channel you watched last; the list slides over the picture.
- **A guide for all channels**, remembered between starts, also when the TV keeps only the tuned channel's programme.
- **HbbTV with the red button** in the app's own browser. *(Czech stations so far.)*
- **Sound tracks and subtitles with proper names**, including audio description.
- **Favourites and radios**, and readable station names instead of "CT 1 HD T2".
- **Light.** No service, nothing at start-up, no trackers.

| | |
|---|---|
| ![List over the picture](docs/seznam.png) | ![Guide](docs/program.png) |

*The pictures are drawn by the app's own code with made-up programmes.*

## Does my TV allow it?

You need a TV with **Android 8 or newer** whose maker lets other apps use the tuner. Many do, some do not, and the only
way to know is to try. State: **early version**, so far tried on one television with a MediaTek chip and Czech DVB-T2.
[Tell us how yours did](../../issues), please.

A report for the curious, without any picture on the screen:

```sh
adb shell am broadcast -f 0x20 -n online.soovee.tv/.ReportReceiver
```

It lists your channels, so look through it before you share it.

## Build it

You need JDK 17 and the Android SDK 34.

```sh
./gradlew assembleRelease
adb install -r app/build/outputs/apk/release/app-release.apk
```

It is signed with your own debug key, or with yours from `-PsooveeKeyProperties=<file>`.

**A guide from the internet** is off. If you have the address of an XMLTV file (`.xml.gz`) you may use, build with
`-PsooveeGuide=<address>`; the app then reads it once a day while open, and the broadcast has the last word.

**Station logos** are trade marks and are not here. The app draws a coloured tile with the name, or uses pictures you put
in `app/src/main/assets/logos`.

## What it does not do

It has no channels of its own and no links to streams: it plays only what your aerial gets. It does not get around
encryption and does not tune the TV; do that in the TV's settings.

## Help

Ideas, fixes and reports are welcome, see [CONTRIBUTING](CONTRIBUTING.md). An Enigma2 receiver at home? Try
[Soovee TV Enigma](https://github.com/SooveeApp/soovee-tv-enigma). If you like the app, a star helps others find it.

Licence: [Apache 2.0](LICENSE). Parts made by others: [THIRD-PARTY](THIRD-PARTY.md).

---

## Česky

**Čistá a rychlá aplikace pro anténní tuner v televizi s Androidem.**
Kanály, program, rádia a HbbTV obyčejným ovladačem. Bez reklam, bez účtu a nic neběží na pozadí.

- **Rovnou obraz.** Otevře se na posledním kanálu, seznam se vysune přes obraz.
- **Program všech kanálů**, který si aplikace pamatuje i po vypnutí.
- **HbbTV s červeným tlačítkem** ve vlastním prohlížeči.
- **Zvukové stopy a titulky se srozumitelnými názvy**, včetně popisu pro nevidomé.
- **Oblíbené, rádia a čitelné názvy stanic.**

**Co potřebuješ:** televizi s Androidem 8 a novějším, jejíž výrobce pustí k tuneru i jiné aplikace. Pozná se to jen
vyzkoušením. Raná verze je zatím vyzkoušená na jedné televizi. [Napiš, jak to dopadlo u tebe](../../issues).

**Co nedělá:** nemá vlastní kanály ani odkazy na vysílání, přehraje jen to, co chytí tvoje anténa. Neobchází šifrování
a neladí televizi. Loga stanic tu nejsou, místo nich je barevná dlaždice s názvem.
