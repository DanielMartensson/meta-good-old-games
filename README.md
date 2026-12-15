# meta-good-old-games

The good old games that run on embedded systems e.g STM32MP25x. The repository is
**one branch per Yocto release**: the branch carries the whole layer for that
series, and `main` is only this index page.

## Branches

| Branch | What is in it |
| --- | --- |
| `main` | this index page, and the sheet of every start frame |
| `scarthgap` | the whole layer for Yocto `scarthgap`: the engines, their patches, the free payloads, and each recipe's `README.md` plus its `PROOF.md` |
| `wrynose` | the whole layer for Yocto `wrynose`: the same engines and payloads, plus the DevilutionX, OpenDiablo2 and Jazz² Resurrection engines, and the GPU round on the two Unreal trees |

No other release branch exists yet; a new Yocto release gets a branch of its
own under its release name.

## The games

![Every game at the frame it opens on](shots/meta-good-old-games-all-starts.jpg)

No licensed game data assets are redistributed in this repo. This repo only contains:

- Open source free game engines
- Installation recipies that requires you need to have an own copy of the game data assets 
- Streaming software for `Nivida GeForce NOW` for embedded systems (`OpenNowLite` is for the streaming and `OpenNOW` is only for signing in)

These are the tested games on STM32MP25x processor. They work very well.

| Game | Engine | Licence | Branches |
| --- | --- | --- | --- |
| DOOM shareware 1.9 | chocolate-doom | ID Software shareware license | `scarthgap`, `wrynose` |
| Freedoom Phase 2 | chocolate-doom | Freedoom's own licence | `scarthgap`, `wrynose` |
| Heretic shareware episode | chocolate-doom | ID Software shareware license | `scarthgap`, `wrynose` |
| Hexen demo | chocolate-doom | ID Software demo license | `scarthgap`, `wrynose` |
| Hexen II shareware | fteqw | ID Software shareware license | `scarthgap`, `wrynose` |
| Quake 1 shareware | fteqw | ID Software shareware license | `scarthgap`, `wrynose` |
| QuakeWorld (2.30) | fteqw | ID Software shareware license | `scarthgap`, `wrynose` |
| Quake II demo (3.14) | fteqw | ID Software demo license | `scarthgap`, `wrynose` |
| Quake III Arena demo (1.11) | ioquake3 | ID Software demo license | `scarthgap`, `wrynose` |
| Quake III: Team Arena | ioquake3 | ID Software demo license | `scarthgap`, `wrynose` |
| Duke Nukem 3D Episode One (v1.3d) | eduke32 | 3D Realms shareware license | `scarthgap`, `wrynose` |
| Jazz Jackrabbit 1, Holiday Hare '94 | openjazz | Epic shareware license | `scarthgap`, `wrynose` |
| Descent 1 shareware (v1.4) | dosbox-x| Parallax shareware license | `scarthgap`, `wrynose` |
| Descent 2 Interactive Demo (v1.0) | dosbox-x | Parallax demo license | `scarthgap`, `wrynose` |
| Half-Life: Up-link | xash3d | Valve demo release | `scarthgap`, `wrynose` |
| Sven Co-op 4.8 | xash3d | free, the mod's own release | `scarthgap`, `wrynose` |
| LibreQuake v0.09-beta | own game engine and data assets | free, BSD-3 plus GPL-2 | `scarthgap`, `wrynose` |
| OpenArena 0.8.8 | own game engine and data assets | free, GPL-2 | `scarthgap`, `wrynose` |
| Unreal Tournament 1999 | Unreal engine 1 | OldUnreal's own release from Epic | `scarthgap`, `wrynose` |
| Unreal Gold | Unreal engine 1 | OldUnreal's own release from Epic | `scarthgap`, `wrynose` |
| Diablo 1 shareware | devilutionx | Blizzard free demo license | `wrynose` |
| Diablo 2 shareware | opendiablo2 | Blizzard free demo license | `wrynose` |
| Jazz Jackrabbit 2 shareware | Jazz² Resurrection | Epic shareware license | `wrynose` |
| Dark and Darker | N/A |  free to play, streamed in 1080p only from `OpenNOWLite` | `scarthgap`, `wrynose` |
| Destiny 2 | N/A | free to play, streamed in 1080p only from `OpenNOWLite` | `scarthgap`, `wrynose` |

## Where the instructions are

Each recipe carries its own instructions for playing the game or adding it: the
`README.md` and `PROOF.md` beside it on the release branch.

## Start here

```bash
git checkout scarthgap      # or wrynose, the branch the newest recipes are on
```

Whichever release branch you check out, that branch's `README.md` carries the
build commands, and every recipe on it carries its own `README.md` and `PROOF.md`.
