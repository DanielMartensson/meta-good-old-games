# DevilutionX - offline build, package and the seat round

This is the record behind [README.md](README.md): what is pinned, what broke,
what the package holds, and what the seat measured. The engine is
`diasurgical/devilutionX` at commit 
(10 Dec 2026); the game data is the free shareware `spawn.mpq`, placed on the
card by hand.

## The nine dependencies, pinned

The engine's `3rdParty/<name>/CMakeLists.txt` files hand nine dependencies to
CMake's `FetchContent`. `do_configure` has no network here, so each one is
fetched by the recipe as an archive and handed over with
`-DFETCHCONTENT_SOURCE_DIR_<NAME>=${UNPACKDIR}/<top directory>`; every archive
carries a check pin:

| dependency | upstream | pin |
| --- | --- | --- |
| Lua | `walterschell/Lua` |  |
| sol2 | `diasurgical/sol2` |  |
| SDL_audiolib | `realnc/SDL_audiolib` |  |
| SheenBidi | `Tehreer/SheenBidi` | `v2.9.0` |
| magic_enum | `Neargye/magic_enum` | `v0.9.7` |
| unordered_dense | `martinus/unordered_dense` | `v4.4.0` |
| asio | `diasurgical/asio` |  |
| libsmackerdec | `diasurgical/libsmackerdec` |  |
| mpqfs | `diasurgical/mpqfs` |  |

`libsmackerdec` and `mpqfs` are unconditional additions in this upstream tree;
`asio` is needed because the ordinary TCP path is enabled. The one dependency
that is not pinned is `libzt`, the ZeroTier stack: `DISABLE_ZERO_TIER=ON` leaves
it out, and it is only used by the join-code multiplayer.

They are archives rather than `git://` entries because one pin cannot be fetched
by the git protocol: `diasurgical/sol2`'s commit is not reachable from
any branch or tag in the fork, while GitHub's archive endpoint serves it. With
the check check the recipe has the same guarantee the git fetcher would give,
so recipe QA's `src-uri-bad` is skipped for this recipe
(`INSANE_SKIP += "src-uri-bad"`; the plain variable, because `test_srcuri` reads
`d.getVar('INSANE_SKIP')`, not the package-specific override).

## Two build failures, and what closed them

### `Source/menu.h` shadowed by ncurses' `menu.h`

The first full build stopped at

```
Source/DiabloUI/multi/selgame.cpp:296:34: error: 'gSaveNumber' was not declared in this scope
```

`Source/menu.h` has the same basename as ncurses' header. The compile line
carried `-I.../recipe-sysroot-native/usr/include` before the engine's own
`Source` directory, and that directory has ncurses' `menu.h`. The engine's
`selgame.cpp` therefore included the wrong header and never saw
`extern uint32_t gSaveNumber`.

The native include directory did not come from the engine: `find_package(Lua
5.4)` answered a **native Lua 5.5** tree in `recipe-sysroot-native` and put its
include directory on the cross compile line. The recipe now disables the system
lookup for all five dependencies that have a vendored copy
(`CMAKE_DISABLE_FIND_PACKAGE_Lua`, `..._SDL_audiolib`, `..._SheenBidi`,
`..._unordered_dense`, `..._magic_enum`) and prepends `-I${S}/Source` to
`CXXFLAGS` as a guard. The vendored trees are the only answer now, which is what
the pins were for.

### `buildpaths` QA from the FetchContent trees

`__FILE__` strings and DWARF from `${UNPACKDIR}/<dep>` still named the build
tree after staging. OE's default `DEBUG_PREFIX_MAP` rewrites `${S}` and `${B}`
only, so the recipe adds

```
DEBUG_PREFIX_MAP_EXTRA:append = " -ffile-prefix-map=${UNPACKDIR}=${TARGET_DBGSRC_DIR}"
```

and the package QA finishes with only the deliberate `src-uri-bad` skip.

Two smaller points that are in the recipe as comments: `SDL_audiolib` replaces
its own `aulib_log.h` through a FetchContent `PATCH_COMMAND`, which is not run
for a pre-populated source directory, so `do_configure:prepend` copies the
engine's `3rdParty/SDL_audiolib/aulib_log.h` into place first. And upstream's
`install()` rules are gated on `CPACK` plus `BUILD_ASSETS_MPQ`/`smpq`, so
`do_install:append` installs the binary and the generated `assets/` tree itself.

## The release MPQ is not this engine's asset set

The first packaged attempt installed `devilutionx.mpq` from the project's v5
asset release under `/usr/share/diasurgical/devilutionx/`. The engine found it
(`VERBOSE: Found: devilutionx in /usr/share/diasurgical/devilutionx/`), the
version gate passed (`ASSETS_VERSION` is `1\n` in both), and then startup died:

```
ERROR: Failed to load UI resources.
ERROR: Missing file: ui_art\cursor.pcx
```

The v5 MPQ's file list is older than this engine commit; once that archive is
registered, the `ui_art\cursor` lookup no longer falls through to the shareware
`spawn.mpq`. The recipe now ships **no** MPQ. `CMake/Assets.cmake` generates the
loose `assets/` tree from the same pinned source when `smpq` is absent, and
`Source/utils/paths.cpp` puts the asset directory at `<exedir>/assets`, so the
package installs it at `/usr/bin/assets/`. `spawn.mpq` supplies the shareware
game art. This is also how a Linux development build of the engine runs; the
release MPQ is a Windows/packaging convenience, not a requirement.

## The package

```
$ bitbake devilutionx
...
NOTE: Tasks Summary: Attempted 5394 tasks of which 5374 didn't need to be rerun and all succeeded.

tmp/deploy/deb/cortexa35/devilutionx_0.0-r0.01_arm64.deb
  4.7 MB
```

`dpkg-deb -c` lists 255 entries. The binary is 4.9 MB; `/usr/bin/assets/`
holds 210 files generated from the pinned commit, including the translations
(`*.gmo`) built with the native gettext tools. The deb depends on SDL2, SDL2
image and mixer, libogg, libvorbis, bzip2 and `libsodium26`; the seat did not
have the last one, so both debs were installed in one `dpkg -i` run. Package QA
on this build has no `buildpaths`, `ldflags` or `usrmerge` failures.

## The seat round, 14 Dec 2026

The card already held the other game trees; the only new data file was

```
/gamedata/games/diablo/spawn.mpq   25 MB

```

Installed with:

```
ssh root@SEAT 'dpkg -i /tmp/libsodium26_1.0.22-r0.0_arm64.deb \
                       /tmp/devilutionx_0.0-r0.01_arm64.deb'
```

Started as the weston session user, with nothing else running:

```bash
export HOME=/home/weston XDG_RUNTIME_DIR=/home/weston WAYLAND_DISPLAY=wayland-1
export SDL_VIDEODRIVER=wayland SDL_AUDIODRIVER=alsa
/usr/bin/devilutionx --data-dir /gamedata/games/diablo --spawn -n
```

Measured process state:

| when | pid | %CPU | RSS | elapsed |
| --- | --- | --- | --- | --- |
| 10 s | 8306 | 54.6 | 49 MB | 10 s |
| 39 s | 8306 | 53.4 | 49 MB | 39 s |

The verbose probe (6 s, 186 log lines) names the base and asset directories and
has no `ERROR` or `FATAL` line:

```
VERBOSE: Paths:
    base: /gamedata/games/diablo/
    pref: /home/weston/.local/share/diasurgical/devilution/
  config: /home/weston/.local/share/diasurgical/devilution/
  assets: /usr/bin/assets/
VERBOSE: MPQ search paths:
     1. '/gamedata/games/diablo/'
     2. '/home/weston/.local/share/diasurgical/devilution/'
     3. '/usr/local/share/diasurgical/devilutionx/'
     4. '/usr/share/diasurgical/devilutionx/'
     5. ''
```

The `VERBOSE: Missing:` lines are expected in this layout: `DIABDAT`/`diabdat`
is the retail data file, `devilutionx`/`fonts` are the release MPQs the recipe
deliberately does not install, and `hfbard`/`hfbarb` are Hellfire bard sounds.
The shareware path needs none of them.

The panel image was taken with the compositor's own tool, as the session's own
user. This version takes flags only (no output path) and writes a timestamped
file:

```bash
su weston -c 'cd /tmp && XDG_RUNTIME_DIR=/home/weston \
    WAYLAND_DISPLAY=wayland-1 weston-screenshooter -v'
# /tmp/wayland-screenshot-2026-12-14_18-55-54.png, 1920x1080, 420 kB
```

The copy in this layer is `shots/devilutionx.png` (check
). The
operator at the panel confirmed the game was running.

Closed with `SIGTERM`, with `SIGKILL` held as a fallback; the fallback was not
needed. Afterwards:

```
ps -eo pid,comm | grep -i devilution   (no output)
weston=1
Mem: 1767 total, 435 used, 1329 available
```

One instance at a time is the rule for every row in this layer; the engine has
no lock file of its own, so the run scripts check for a live `devilutionx`
before starting the next game.

## Files

```
devilutionx_git.bb   the engine, the nine source pins, install and QA flags
README.md            how to build, install on the seat, place the data, play
PROOF.md             this file
```
