# Soovee TV

**A clean, quick app for the aerial tuner in your Android TV.**
Channels, guide, radios and HbbTV with a plain remote. No ads, no account, nothing running in the background.

[Česky](#česky) · [Build it](#build-it) · [Does my TV allow it?](#does-my-tv-allow-it)

![Channels](docs/kanaly.png)

The app that came with the TV is often slow and full of things you never asked for. Soovee TV uses the same tuner through
Android's own TV interface and shows just television.

## What it does

- **Straight to the picture.** Opens on the channel you watched last; the list slides over the picture.
- **The picture never stops.** Look through channels or the guide and what you watch plays on in a small window.
- **Channels in your order.** Hold OK to pick one up, carry it with the arrows, put it down. Or sort by multiplex or name.
- **IPTV next to the other channels.** Add your own playlist by address or from a file: M3U, M3U8, XSPF, PLS, ASX, JSON,
  Enigma2 bouquets or plain text, also packed as gz, xz or zip. From a long one you pick only the groups you want.
- **A guide in XMLTV** from an address or a file: `.xml`, `.xml.gz`, `.xz`, `.zip`. It fills what the broadcast lacks.
- **A guide for all channels**, remembered between starts, also when the TV keeps only the tuned channel's programme.
- **HbbTV with the red button** in the app's own browser. *(Czech stations so far.)*
- **Sound tracks and subtitles with proper names**, including audio description.
- **Regional variants listed once**, with the one you choose. **Favourites and radios**, and readable station names instead of "CT 1 HD T2".
- **Light.** No service, nothing at start-up, no trackers.

| | |
|---|---|
| ![List over the picture](docs/seznam.png) | ![Guide](docs/program.png) |

*The pictures are drawn by the app's own code with made-up programmes.*

## Does my TV allow it?

You need a TV with **Android 8 or newer** whose maker lets other apps use the tuner. Many do, some do not, and the only
way to know is to try. State: **early version**. An older build ran on one television with a MediaTek chip and Czech DVB-T2; the
screens now in this repository are new and **have not been tried on a real tuner yet**.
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

**A guide from the internet**: add the address of an XMLTV file you may use in Settings. It is read once a day while the app
is open, and the broadcast has the last word. `-PsooveeGuide=<address>` builds one in.

**Station logos** are trade marks and are not here. The app draws a coloured tile with the name, takes the logos your TV
keeps, or uses pictures you put in `app/src/main/assets/logos`. In Settings you can also ask for one set of the same look,
which comes from two public collections, [tv-logos](https://github.com/tv-logo/tv-logos) and
[picons](https://github.com/picons/picons) (GPL-3.0). Nothing is downloaded until you ask.

## What it does not do

**IPTV and XMLTV**: no playlist and no address comes with the app, you add your own in Settings. Please add only what you
may watch. Not supported: `bz2` files, `rtmp` and `rtp` streams. Reading the formats is covered by tests; playing has not
been tried on many services yet.

It has no channels of its own and comes with no playlist and no links to streams: it plays what your aerial gets and what
you add. It does not get around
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
- **Obraz se nezastaví.** Listuješ kanály nebo programem a pořad hraje dál v malém okně.
- **Kanály podle sebe.** Podržením OK kanál vezmeš, šipkami přeneseš a položíš. Jde řadit i podle multiplexu nebo abecedy.
- **IPTV vedle ostatních kanálů.** Vlastní playlist z adresy nebo souboru: M3U, M3U8, XSPF, PLS, ASX, JSON, bouquet
  z Enigma2 i prostý text, také v gz, xz nebo zip. Z dlouhého vybereš jen skupiny, které chceš.
- **Program z XMLTV** z adresy nebo souboru: `.xml`, `.xml.gz`, `.xz`, `.zip`. Doplní, co ve vysílání chybí.
- **Program všech kanálů**, který si aplikace pamatuje i po vypnutí.
- **HbbTV s červeným tlačítkem** ve vlastním prohlížeči.
- **Zvukové stopy a titulky se srozumitelnými názvy**, včetně popisu pro nevidomé.
- **Oblíbené, rádia a čitelné názvy stanic.**

**Co potřebuješ:** televizi s Androidem 8 a novějším, jejíž výrobce pustí k tuneru i jiné aplikace. Pozná se to jen
vyzkoušením. Starší sestavení běželo na jedné televizi, nové obrazovky na skutečném tuneru ještě nikdo nezkusil. [Napiš, jak to dopadlo u tebe](../../issues).

**Co nedělá:** nemá vlastní kanály, žádný playlist ani odkazy na vysílání, přehraje to, co chytí tvoje anténa a co si přidáš. Neobchází šifrování
a neladí televizi. Loga stanic tu nejsou: vezmou se z televize, nebo si v Nastavení vyžádáš jednotnou sadu, jinak je
místo nich barevná dlaždice s názvem.
