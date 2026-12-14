# Diablo on DevilutionX

DevilutionX is the open-source reimplementation of Blizzard's *Diablo* (1996).
This recipe builds the engine; the game data is the free shareware demo MPQ and
is placed on the seat's `/gamedata` partition by hand. Nothing under this recipe
downloads or installs game data.

| what | where |
| --- | --- |
| engine | `devilutionx_git.bb`, upstream `diasurgical/devilutionX` at `080011e4c8` (10 Dec 2026) |
| engine licence | `LICENSE.md` at the repository root: the Sustainable Use License, pinned as `LicenseRef-Sustainable-Use` |
| game data | `spawn.mpq` from the project's own `devilutionx-assets` v5 release, 25,448,219 B, sha256 `64427cd7c1ba904eaa2e0031c16a6b136d0ecef9abc888c5ff8344b459356e38` |
| panel | SDL2 over the weston session's `wayland-1`, 1920x1080 |

## Build it

```bash
bitbake devilutionx
```

The recipe pins all nine dependencies the engine would otherwise fetch with
CMake's `FetchContent`, and passes `FETCHCONTENT_FULLY_DISCONNECTED=ON` so a
stray network read is a hard configure error rather than a silent fetch.
`DISABLE_ZERO_TIER=ON` keeps libzt - the ZeroTier network stack, which only the
join-code multiplayer needs - out of the build. The build is green on 14 Dec
2026 and the package is

```
tmp/deploy/deb/cortexa35/devilutionx_0.0+git0+080011e4c8-r0.01_arm64.deb   4.7 MB
```

It installs `/usr/bin/devilutionx` and the engine's own loose interface assets
under `/usr/bin/assets/`. It does **not** install a `devilutionx.mpq`: the v5
release MPQ is from an older asset layout, and this engine commit asks for files
it does not carry. The assets generated from the same pinned source are the
right ones; the exact failure is recorded in [PROOF.md](PROOF.md).

## Put the engine on the seat

The deb declares `libsodium26`, which the current rootfs does not carry, so both
files go over together:

```bash
# on the build host
cd tmp/deploy/deb/cortexa35
scp devilutionx_0.0+git0+080011e4c8-r0.01_arm64.deb \
    libsodium26_1.0.22-r0.0_arm64.deb operator@DESK:

# on the desk, then to the seat
scp devilutionx_*.deb libsodium26_*.deb root@SEAT:/tmp/
ssh root@SEAT 'dpkg -i /tmp/libsodium26_*.deb /tmp/devilutionx_*.deb'
```

`dpkg -i` works for this package; unlike `librequake`, it does not need to be in
the image.

## Put the game data on the card

The free content is the shareware portion, which upstream ships as `spawn.mpq`:

```bash
mkdir -p /gamedata/games/diablo
curl -L -o spawn.mpq \
    https://github.com/diasurgical/devilutionx-assets/releases/download/v5/spawn.mpq
sha256sum spawn.mpq
# 64427cd7c1ba904eaa2e0031c16a6b136d0ecef9abc888c5ff8344b459356e38  spawn.mpq
scp spawn.mpq root@SEAT:/gamedata/games/diablo/
```

The retail `DIABDAT.MPQ` is not free to download and this layer never carries
it. A re-flash replaces `/gamedata`; copy `spawn.mpq` back afterwards, as the OS
layer's README describes for every card payload.

## Play it

```bash
export HOME=/home/weston XDG_RUNTIME_DIR=/home/weston WAYLAND_DISPLAY=wayland-1
export SDL_VIDEODRIVER=wayland SDL_AUDIODRIVER=alsa
/usr/bin/devilutionx --data-dir /gamedata/games/diablo --spawn -n
```

`--data-dir` is the engine's own name for the game-data directory; it is not
`--datapath`. `--spawn` forces the shareware content, and `-n` skips the startup
videos. Add `--verbose` to see the base, save and config paths and the MPQ
search list. Saves and `diablo.ini` land in
`/home/weston/.local/share/diasurgical/devilution/`.

Start it only when no other game or application is running, and close it before
the next one; every row of this layer follows that rule.

## What was measured

The seat round on 14 Dec 2026, with nothing else on the panel:

| fact | value |
| --- | --- |
| engine version | `DevilutionX v1.6.0-dev--080011e4c` |
| CPU / RSS | 54.6 % of a core and 48,676 KiB at 10 s; 53.4 % and 48,676 KiB at 39 s |
| panel | 1920x1080, SDL2 Wayland, [shot](../../shots/devilutionx.png) |
| after close | no `devilutionx` process, `weston=1`, 435 MiB used |

The engine's own verbose log names the paths exactly:

```
base: /gamedata/games/diablo/
assets: /usr/bin/assets/
VERBOSE: MPQ search paths:
     1. '/gamedata/games/diablo/'
     2. '/home/weston/.local/share/diasurgical/devilution/'
     3. '/usr/local/share/diasurgical/devilutionx/'
     4. '/usr/share/diasurgical/devilutionx/'
     5. ''
```

The dependency pins, the two build failures that were fixed, the package
contents and the whole seat probe are in [PROOF.md](PROOF.md).

## Files

```
devilutionx_git.bb   the engine, the nine source pins and the install
README.md            this file
PROOF.md             pins, build, seat round, failure modes
```
