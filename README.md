# meta-good-old-games

The good old games that run on embedded systems e.g STM32MP25x, on the `wrynose` branch.

Three rules, and they decide everything below:

- a game is in only if it is free to download **and** free to play, on the
  rights holder's own words, pinned as a `LicenseRef` in the recipe e.g shareware/freeware/demo;
- a game counts as playable only with proof that it draws, plus working audio
  and working control;
- payloads install one at a time, because the seat's root filesystem is nearly
  full.
- No game data is available in this repo. This only contains installation instructions and open source emulators

## The engines, and the games each one's README teaches

No game data is included

| Engine (its own recipe) | Its README's instructions add | Games the seat plays this way |
| --- | --- | --- |
| Chocolate Doom | Doom-family game engine, under the name the engine spells | id's DOOM shareware 1.9, Freedoom Phase 2 (the free DOOM II game), id's Heretic episode, the Hexen demo |
| FTEQW | Quake-family game engine, named by `-basedir` and `-game` | id's Quake 1 shareware, QuakeWorld 2.30, the Quake II demo, the Quake III demo, Hexen II shareware |
| ioquake3 | Quake III game engine, `baseq3`, `demoq3`, `missionpack`, `ta` | the Quake III Arena demo 1.11, Quake III: Team Arena |
| EDuke32 | Duke Nukem 3D game engine, `-j <dir>` over `DUKE3D.GRP` | Duke Nukem 3D Episode One shareware |
| OpenJazz | Jazz Jackrabbit 1 game engine | Jazz Jackrabbit 1 Holiday Hare '94 (Jazz 2 is not drawn by this engine, see the sheet) |
| DOSBox-X | DOS tree, mounted in the emulator's own `[autoexec]` | Descent 1 shareware v1.4, Descent 2 Interactive Demo v1.0 |
| DevilutionX | Diablo 1 game engine with the shareware `spawn.mpq` (not included), opened with `--data-dir` | Diablo (1996) shareware demo |
| Xash3D FWGS | GoldSrc game engine  plus its two aarch64 game libraries | Half-Life: Up-link (not included), Sven Co-op 4.8 (not included) |
| Jazz2 Resurrection | Jazz Jackrabbit 2 game engine | Jazz Jackrabbit 2 Demo |
| OpenDiablo2 | Diablo 2 game engine, `MpqPath` plus `MpqLoadOrder` in `~/.config/OpenDiablo2/config.json` (the retail MPQ set, not included) | nothing playable from this repo: the eleven archives are the retail game's own files - the engine itself is proved as far as its Wayland window and its first archive lookup, see the sheet |

## The games that ship as payloads

| Game | Recipe | Licence |
| --- | --- | --- |
| LibreQuake v0.09-beta, the free Quake data | `librequake` | free: BSD-3 for the data, GPL-2 for the gamecode |
| OpenArena 0.8.8, the free Quake III-style game | `openarena` | free: GPL-2 for program and data |
| Unreal Tournament 99 GOTY, on OldUnreal's 469f arm64 engine at `/gamedata/ut` | `ut99` | free to download and play only: Epic's Terms of Service, a personal build of the owner's own copy, not redistributed |
| Unreal / Unreal Gold at `/gamedata/ugt`, the same 469f binary | `unreal-gold` | free to download and play only: Epic's Terms of Service, personal use only |

Both Unreal recipes fetch the engine from OldUnreal's own releases on
`github.com/OldUnreal`, which is where the patches keep getting updated, and the
engine's own `LICENSE.md` is the licence pin.

## The clients that reach the vendor's servers

| Recipe | What it does | Licence |
| --- | --- | --- |
| `opennow` | signs the seat into the CloudMatch account and keeps the account record | MIT source; the bundled FFmpeg it builds in is LGPL, the Qt it links is LGPL, the rest is permissive |
| `opennowlite` | plays the vendor's stream in its own Wayland window with its own GStreamer pipeline | MIT source; it builds in no FFmpeg at all, its H.264 side is the BSD OpenH264 decoder |

Both clients are built from the same upstream release pin, and neither downloads a
game. The OpenNOW package carries its license texts and the notices upstream
generates for its dependencies; the OpenNOWLite package's terms are stated here.
Nothing either recipe builds in is non-free.

## The games that are streamed and never downloaded

| Game | Why |
| --- | --- |
| Dark and Darker | free to **play** only: OpenNOWLite streams it off the host's CloudMatch servers, so no byte of either game is fetched here |
| Destiny 2 | the same stream, the same reason |

## Building

```bash
bitbake chocolate-doom devilutionx fteqw ioquake3 eduke32 openjazz dosbox-x xash3d-fwgs opendiablo2
bitbake librequake openarena ut99 unreal-gold opennow opennowlite
```

