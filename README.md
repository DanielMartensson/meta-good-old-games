# meta-good-old-games

The good old games that run on embedded systems e.g STM32MP25x. The repository is
**one branch per Yocto release**: the branch carries the whole layer for that
series, and `main` is only this index page.

## Branches

| Branch | What is in it |
| --- | --- |
| `main` | this index page, and the sheet of every start frame below |
| `scarthgap` | the whole layer for Yocto `scarthgap`: the engines, their patches, the free payloads, and each recipe's `README.md` plus its `PROOF.md` |
| `wrynose` | the whole layer for Yocto `wrynose`: the same engines and payloads, plus the OpenDiablo2 and Jazz² Resurrection engines and the GPU round on the two Unreal trees |

No other release branch exists yet; a new Yocto release gets a branch of its
own under its release name.

## The games

No game data at all is distributed in this git repository: what this layer
carries are Yocto recipes - the game engines, the emulators, the free
payloads and the two streaming clients - and the documents that tell a human
where to put a game's own data on the seat and what command runs it.

![Every game at the frame it opens on](shots/meta-good-old-games-all-starts.jpg)

| Game | What it is | Licence | Branch |
| --- | --- | --- | --- |
| DOOM shareware 1.9 | id's first episode, on Chocolate Doom over a `doom1.wad` installed by hand at `/gamedata/games/doom` | free: the shareware episode, id Software's own release | `scarthgap` |
| Freedoom Phase 2 | the free DOOM II-compatible episode, on Chocolate Doom over Freedoom's own 0.13.0 `freedoom2.wad`, by hand | free, Freedoom's own licence | `scarthgap` |
| Heretic shareware episode | id/Raven's first Heretic episode, on Chocolate Doom over `heretic1.wad`, by hand | free: the shareware episode, id Software's own release | `scarthgap` |
| Hexen demo | the four-level Hexen demo, on Chocolate Doom over `hexen.wad`, by hand | free: the demo release, id Software's own release note | `scarthgap` |
| Hexen II shareware | the limited Hexen II set, on FTEQW over a `data1` tree, by hand | free: the shareware set, Activision's limited-use release | `scarthgap` |
| Quake 1 shareware | id's first Quake episode, on FTEQW over an `id1` tree, by hand | free: the shareware episode, id Software's own release | `scarthgap` |
| QuakeWorld (2.30) | id's QuakeWorld gamecode over that same `id1` data, on FTEQW, the `qw` pair beside it, by hand | free: shareware data plus GPL-2 gamecode, id Software's own release | `scarthgap` |
| Quake II demo (3.14) | the Quake II demo, on FTEQW over a `baseq2` tree, by hand | free: the demo release, id Software's own release note | `scarthgap` |
| Quake III Arena demo (1.11) | the `demoq3` arena, on ioquake3 or on FTEQW over a `demoq3` tree, by hand | free: the demo release, id Software's own release note | `scarthgap` |
| Quake III: Team Arena | the `ta` missionpack, on ioquake3 over the owner's own copy, by hand | the owner's own copy, and nothing distributed here | `scarthgap` |
| Duke Nukem 3D Episode One (v1.3d) | the first Duke episode, on EDuke32's CLASSIC software renderer under `-j` over `DUKE3D.GRP`, by hand | free: the shareware episode, 3D Realms' own release | `scarthgap` |
| Jazz Jackrabbit 1, Holiday Hare '94 | Epic/Apogee's platformer episode, on OpenJazz over Epic's original data directory, by hand | free: the shareware episode, Epic's own LICENSE.DOC | `scarthgap` |
| Descent 1 shareware (v1.4) | Parallax/Interplay's DOS game on DOSBox-X, its DOS tree mounted in the emulator's own `[autoexec]`, by hand on the seat's `/gamedata` mount | free: Interplay's shareware release, from the owner's own copy | `scarthgap` |
| Descent 2 Interactive Demo (v1.0) | the three-level Descent II demo, same route | free: Interplay's demo release, same note | `scarthgap` |
| Half-Life: Up-link | Sierra/Valve's 1999 GoldSrc mission on Xash3D FWGS as an OpenGL ES client, at `/gamedata/games/half-life-uplink`, by hand | none: the release carries copyright lines and no grant at all | `scarthgap` |
| Sven Co-op 4.8 | the free co-op mod on that same Xash3D route, needing no retail game | free, the mod's own release | `scarthgap` |
| LibreQuake v0.09-beta | the free Quake data, installed by a recipe as an `id1` tree FTEQW reads | free, BSD-3 plus GPL-2 | `scarthgap` |
| OpenArena 0.8.8 | the free Quake III-style game, played by FTEQW | free, GPL-2 for program and data | `scarthgap` |
| Unreal Tournament 99 | Epic's game, on OldUnreal's 469f arm64 engine, drawn by `XOpenGLDrv` at 640x360 on the card, installed at `/gamedata/ut` and run by `ut99` | free to download from OldUnreal's own release on oldunreal.com, and no data in this repo | `scarthgap`, `wrynose` |
| Unreal / Unreal Gold | Epic's 1998 campaign, run by that same 469f binary and drawn by `XOpenGLDrv` on the card, at `/gamedata/ugt` and run by `unrealgold` | free to download from OldUnreal's own release on oldunreal.com, and no data in this repo | `scarthgap`, `wrynose` |
| DevilutionX | the open-source engine for Diablo (1996), built by a recipe and installed with no game data at all | free to build under DevilutionX's own Sustainable Use License, and no data in this repo | `wrynose` |
| OpenDiablo2 | the Diablo II engine, built by a recipe with no game data at all | free, GPL-3 | `wrynose` |
| Jazz² Resurrection | the Jazz Jackrabbit 2 engine, built by a recipe with no game data at all, run by `jazz2` | free, GPL-3 | `wrynose` |
| Dark and Darker | streamed by OpenNOWLite off the host's CloudMatch servers, so nothing is ever downloaded here | free to play, never downloadable: streamed at run time | `scarthgap` |
| Destiny 2 | the same stream, the same reason | free to play, never downloadable: streamed at run time | `scarthgap` |

## Where the instructions are

Each recipe have their own unique instructions how to play the game or add the game.

## Start here

```bash
git checkout scarthgap      # or wrynose, the branch the newest recipes are on
```

Whichever release branch you check out, that branch's `README.md` carries the build commands, and every recipe on it carries its own `README.md` and `PROOF.md`.
