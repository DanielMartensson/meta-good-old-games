# The licence rule of this layer, and where it stands

The rule this tree builds to: **nothing a recipe downloads may be something it is
not free to carry.** Engines are fair game, and so is any art whose own licence
says so. A commercial game's data is not: it may sit on the seat as your own copy,
and the layer's job is to build the engine that reads it.

Everything below was read off the recipes as they stand on `scarthgap`, and off
this build's own `downloads/` and the seat's partitions.

## What the recipes download

| Recipe | What it fetches | Licence as the recipe pins it | Free to carry? |
| --- | --- | --- | --- |
| `chocolate-doom` | `github.com/chocolate-doom/chocolate-doom` | GPL-2.0-or-later | yes - and the WAD stays yours |
| `dosbox-x` | `github.com/joncampbell123/dosbox-x`, branch `master` | GPL-2.0-or-later | yes - the DOS tree stays yours |
| `eduke32` | `dukeworld.com/eduke32/synthesis/latest/eduke32_src_20261211-10676-1ca05156a.tar.xz` | GPL-2.0-or-later | yes, source - `DUKE3D.GRP` stays yours |
| `fteqw` | `github.com/fte-team/fteqw` | GPL-2.0-or-later | yes |
| `ioquake3` | `github.com/ioquake/ioq3` | GPL-2.0-or-later | yes - the paks stay yours |
| `openjazz` | `github.com/AlisterT/openjazz` | GPL-2.0-or-later | yes, code only - the Jazz data stays yours |
| `xash3d-fwgs` | `github.com/FWGS/xash3d-fwgs`, submodules | GPL-3.0-or-later | yes - the Quake data stays yours |
| `opennow`, `opennowlite` | `github.com/OpenCloudGaming/OpenNOW`, at the released v1.0.6 pin (`SRCREV = f9f59c83fee5919725d3b57e1e556502853cce89`), plus `ffmpeg.org/releases/ffmpeg-9.0.tar.xz` | MIT | yes - the FFmpeg tarball is in `SRC_URI` so the bundled build does not clone github.com during configure |
| `openarena` | `download.tuxfamily.org/openarena/rel/088/openarena-0.8.8.zip` | GPL-2.0-or-later, pinned as `file://COPYING;md5=94d55d512a9ba36caa9b7df079bae19f` | yes, and this row is now **verified from the payload**: the 425 189 255 B zip this build already holds carries `openarena-0.8.8/COPYING`, 17 992 B, whose text opens `GNU GENERAL PUBLIC LICENSE / Version 2, June 1991` and whose md5 is the pinned `94d55d51…` - the licence inside the game's own zip is the one the recipe claims, art and all |
| `librequake` | `github.com/lavenderdotpet/LibreQuake/releases/download/v0.09-beta/full.zip` | BSD-3-Clause & GPL-2.0-only | yes, and **verified**: the 115 678 161 B zip carries `full/id1/docs/README-IMPORTANT-LICENCE-INFO`, which says the split in the recipe's own words - "bsd3 is permissive and is what all the models textures and sounds are under", "gpl2 … just applies to the quakec, progs.dat and pop.lmp" - and the recipe pins both texts, `file://id1/docs/COPYING;md5=da773883…` (the BSD clause) and `file://id1/docs/misc-docs/COPYING;md5=94d55d51…` (GNU's v2) |
| `devilutionx` | `github.com/diasurgical/devilutionX` at `080011e4c8`, plus nine FetchContent dependencies pinned as archives: sol2, SDL_audiolib, Lua, SheenBidi, magic_enum, unordered_dense, asio, libsmackerdec, mpqfs | `LicenseRef-Sustainable-Use` (the repository's `LICENSE.md`) | yes - engine source only, no game data; the Sustainable Use License permits personal use and free non-commercial distribution, and `spawn.mpq` stays a hand install on the card |
| `ut99`, `unreal-gold` | `files.oldunreal.net/UT_GOTY_CD1.ISO`, `files.oldunreal.net/UNREAL_GOLD.ISO`, and OldUnreal's `OldUnreal-*Patch*-Linux(-arm64).tar.bz2` release binaries | `LicenseRef-Epic-Games-Unreal-ToS` | **no** |

## How each row above was checked

A recipe's `LICENSE` line is only a claim; what makes it true is `LIC_FILES_CHKSUM`,
because BitBake fails the build when the pinned file's md5 moves. So every row
above was read at that level: the licence file named by the recipe, and where the
payload is a zip this build already holds, the licence file *inside* that zip and
its md5 - OpenArena's `COPYING` matching `94d55d512a9ba36caa9b7df079bae19f`, and
LibreQuake pinning both `da773883bf8745d2637b3a191dd24fa5` (the BSD clause) and
`94d55d512a9ba36caa9b7df079bae19f` (GNU's v2) exactly as its
`BSD-3-Clause & GPL-2.0-only` says.

`devilutionx` is the same kind of pin: its `LIC_FILES_CHKSUM` names
`file://LICENSE.md;md5=47c8990046a6b617fc6348ca69440715`, the Sustainable Use
License at the engine's root (not a GPL text), and its `SRC_URI` carries only
engine and dependency source. The shareware `spawn.mpq` and the retail
`DIABDAT.MPQ` are not in `SRC_URI`; the recipe's README says where the free
file goes on the card.

One row has no licence file for its payload at all, and that is the difference
between a licence and a permission slip: `ut99` and `unreal-gold` pin
`file://ut/LICENSE.md;md5=53f0740816ff9701ae6592cb7dafb07c` and
`file://ugt/LICENSE.md` with the same md5, which is **OldUnreal's** note on their
own patch trees. Nothing inside `UT_GOTY_CD1.ISO` or `UNREAL_GOLD.ISO` states
Epic's terms for the game data. Those two rows are the ones the section below
is about.

## The two rows that break the rule

`ut99` and `unreal-gold` pull Epic's game data straight into the build. Measured
in this build's `downloads/`, with their `.done` stamps beside them:

    UT_GOTY_CD1.ISO    649 633 792 B
    UNREAL_GOLD.ISO    676 734 976 B

1.33 GB of it. The licence the recipes carry is Epic's Terms of Service, pinned
as a `LicenseRef`, which is the honest name for "you may install your own copy,
you may not redistribute ours". So the *name* is right and the *fetch* is wrong:
every other payload of this shelf - Doom's WAD, Duke's `DUKE3D.GRP`, Jazz's data,
Quake's paks, Descent, Heretic, Hexen - arrives as your own copy on
`/gamedata/games` and is never a `SRC_URI` entry. Those two rows are the whole
of the exception.

Two ways to close it, one line each:

- **At the recipe.** Take the two `files.oldunreal.net` ISO entries out of `SRC_URI`
  and have `do_fetch:prepend` say what is missing, in the words that row already
  uses for its data tree. Nothing else changes: both ISOs are already in
  `downloads/`, where BitBake finds them without asking the network - which is
  as well as it works now, since this build host resolves nothing.
- **At the build.** `INCOMPATIBLE_LICENSE` is the knob this tree reads -
  `openembedded-core/meta/classes-recipe/license_image.bbclass` is where the
  variable is split and applied - so naming `LicenseRef-Epic-Games-Unreal-ToS`
  there keeps the two packages out of any image. That is the second half: it does
  not stop a download.

The two `OldUnreal-*-Linux*.tar.bz2` entries deserve their own line: they are
OldUnreal's freeware *binaries*, not source, so an arm64 install tree cannot be
rebuilt from source inside this layer. Free to download is not free to build, and
the row should say which one it is.

## Consoles: NES, SNES, SEGA, PlayStation

Nothing in this layer emulates a console yet. `recipes-games/` holds engines
only: `chocolate-doom`, `devilutionx`, `dosbox-x`, `eduke32`, `fteqw`, `ioquake3`, `librequake`,
`openarena`, `openjazz`, `opennow`, `opennowlite`, `unreal-gold`, `ut99`,
`xash3d-fwgs`. And "inside Kodi" is not a route either: no addon of Kodi's own
set emulates a console, and Kodi reaches addons over a network this seat has no
path to.

The shape such an addition would take, held to the rule:

- an emulator recipe carries `LICENSE` and `LIC_FILES_CHKSUM` taken from **the
  licence file inside the source this layer unpacks**. Not from a web page, not
  from memory. Emulator cores often ship with no licence file at all; a core like
  that is unlicenced rather than "probably GPL", and it does not enter this layer.
- a console's game data is never in `SRC_URI`, for any console, ever. The seat
  already keeps its own data area - `/gamedata/games`, 350 M, holding
  `doom`, `freedoom`, `duke3d`, `jazz1`, `quake1`, `descent1`, `descent2`,
  `heretic`, `hexen`, `hexen2`, `half-life-uplink` - and a cart, a cartridge
  directory or a PS1 image belongs there, placed by you, exactly as `doom1.wad`
  is placed.

No candidate list is written out here with licence fields, and that is deliberate:
nothing can be fetched or verified in this window - measured, `api.github.com`
and `youtube.com` both end in `Resolving timed out after 12000 ms` on the build
host, and the seat resolves no public name at all. An invented `LICENSE` line is
the one thing this table cannot survive, so the cores wait for a round in which
the source can be read.

## Space, measured, for when something does go in

The root partition is the tight one. `df -k` on the seat: 4 373 308 K total, 4
058 560 K used, **97 184 K free at 98 %** - and it stood at 123 MB free before
the Kodi r0.87 install went in. On `/` now, biggest first: `/usr/share/kodi` 47
M, `/usr/lib/kodi` 35 M, `/var/cache/netdata` 13 M, `/usr/share/abiword-3.0` 11
M, `/usr/lib/libabiword-3.0.so` 8 151 032 B, `/usr/share/fonts` 4.2 M.

The games are not what presses on `/`: `dpkg -l` shows `chocolate-doom`,
`eduke32`, `ioquake3`, `openjazz`, `opennow`, `opennowlite` and `vkquake`
installed (plus their `-dbg` twins), and `/usr/games` is 4.0 K - the engines are
small, and their payloads live on the data partition.

That partition, `/dev/mmcblk0p11`, is at 84 % with 1.3 G free, and holds the
reclaimable mass: `/gamedata/logs` 2.3 G, `/gamedata/ugt` 1.2 G, `/gamedata/media`
890 M, `/gamedata/ut` 693 M, `/gamedata/installs` 607 M, `/gamedata/tmp` 279 M,
`/gamedata/games` 350 M. The cheap order is `/gamedata/tmp` then `/gamedata/logs`,
then the install tree of any game you are done with. The 350 M under
`/gamedata/games` is your own game data: it is yours to delete, not this layer's
to offer.
