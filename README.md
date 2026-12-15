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

No licensed game data assets are redistributed in this repo.

| Game | Licence | Branch |
| --- | --- | --- |
| DOOM shareware 1.9 | free: shareware release | `scarthgap` |
| Freedoom Phase 2 | free, Freedoom's own licence | `scarthgap` |
| Heretic shareware episode | free: shareware release | `scarthgap` |
| Hexen demo | free: demo release | `scarthgap` |
| Hexen II shareware | free: shareware release | `scarthgap` |
| Quake 1 shareware | free: shareware release | `scarthgap` |
| QuakeWorld (2.30) | free: shareware plus GPL-2 code | `scarthgap` |
| Quake II demo (3.14) | free: demo release | `scarthgap` |
| Quake III Arena demo (1.11) | free: demo release | `scarthgap` |
| Quake III: Team Arena | the owner's own copy | `scarthgap` |
| Duke Nukem 3D Episode One (v1.3d) | free: shareware release | `scarthgap` |
| Jazz Jackrabbit 1, Holiday Hare '94 | free: shareware release | `scarthgap` |
| Descent 1 shareware (v1.4) | free: shareware release | `scarthgap` |
| Descent 2 Interactive Demo (v1.0) | free: demo release | `scarthgap` |
| Half-Life: Up-link | no grant at all | `scarthgap` |
| Sven Co-op 4.8 | free, the mod's own release | `scarthgap` |
| LibreQuake v0.09-beta | free, BSD-3 plus GPL-2 | `scarthgap` |
| OpenArena 0.8.8 | free, GPL-2 | `scarthgap` |
| Unreal Tournament 99 | free: OldUnreal's own release | `scarthgap`, `wrynose` |
| Unreal / Unreal Gold | free: OldUnreal's own release | `scarthgap`, `wrynose` |
| DevilutionX | free: Sustainable Use License | `wrynose` |
| OpenDiablo2 | free, GPL-3 | `wrynose` |
| Jazz² Resurrection | free, GPL-3 | `wrynose` |
| Dark and Darker | free to play, streamed only | `scarthgap` |
| Destiny 2 | free to play, streamed only | `scarthgap` |

## Where the instructions are

Each recipe carries its own instructions for playing the game or adding it: the
`README.md` and `PROOF.md` beside it on the release branch.

## Start here

```bash
git checkout scarthgap      # or wrynose, the branch the newest recipes are on
```

Whichever release branch you check out, that branch's `README.md` carries the
build commands, and every recipe on it carries its own `README.md` and `PROOF.md`.
