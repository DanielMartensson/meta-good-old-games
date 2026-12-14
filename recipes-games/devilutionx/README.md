# Diablo on DevilutionX

DevilutionX is the reimplementation of Blizzard's *Diablo* (1996): the engine
half of the shelf row. Nothing in this recipe directory downloads, builds in or
installs any game data, and the seat's own data directory is the operator's.

| Engine | Recipe | Upstream |
| --- | --- | --- |
| DevilutionX | `recipes-games/devilutionx/devilutionx_git.bb` | [diasurgical/devilutionX](https://github.com/diasurgical/devilutionX), pinned to a commit of `master` |

## The licence of the engine, in its own words

`LICENSE.md` at the repository root is not a GPL text: it is the **Sustainable
Use License**, and the two clauses that decide what this layer may do with the
engine are

> You may use or modify the software only for your own internal business
> purposes or for non-commercial or personal use.
>
> You may distribute the software or provide it to others only if you do so
> free of charge for non-commercial purposes.

This layer is a personal build for one seat and the image is handed over without
charge, so the recipe pins `LICENSE = "LicenseRef-Sustainable-Use"` with
`NO_GENERIC_LICENSE[LicenseRef-Sustainable-Use] = "LICENSE.md"` and the checksum
of that file, and the text travels with the package.

## Where the build stands, measured on wrynose

`bitbake devilutionx` on 14 Dec 2026 reached `do_configure` and stopped there.
What the log says, in order:

```
-- Suitable system Lua package not found, will use Lua from source
CMake Error at 3rdParty/sol2/CMakeLists.txt:24 (target_include_directories):
  Cannot specify include directories for target "sol2" which is not built by this project.
-- Suitable system SDL_audiolib package not found, will use SDL_audiolib from source
CMake Error at 3rdParty/SDL_audiolib/CMakeLists.txt:56 (add_library):
  add_library cannot create ALIAS target "SDL_audiolib::SDL_audiolib" because target "SDL_audiolib" does not already exist.
Could NOT find sodium (missing: sodium_LIBRARY_RELEASE sodium_LIBRARY_DEBUG) (found version "1.0.22")
```

Read against the project's own `CMake/Dependencies.cmake`, the engine answers from the
sysroot for SDL2, SDL2_image, SDL2_mixer, the audio decoders and libsodium - with
`inherit cmake pkgconfig` in the recipe the log now carries
`Found PkgConfig: .../recipe-sysroot-native/usr/bin/pkg-config (version "2.5.1")` and
`libsodium: dynamic system library`, and the two
`Could NOT find PkgConfig (missing: PKG_CONFIG_EXECUTABLE)` lines and the
`Could NOT find sodium (missing: sodium_LIBRARY_RELEASE ...)` line that the build
without it produced are gone. Six of its dependencies still have no system package
to answer, and each of them is then handed to CMake's `FetchContent`, which has no
network at `do_configure`, so the source never arrives and the target never exists:

| Dependency | What the log says |
| --- | --- |
| Lua | `Suitable system Lua package not found, will use Lua from source` |
| sol2 | `CMake Error at 3rdParty/sol2/CMakeLists.txt:24 (target_include_directories): Cannot specify include directories for target "sol2"` |
| SDL_audiolib | `Suitable system SDL_audiolib package not found, will use SDL_audiolib from source`, then `3rdParty/SDL_audiolib/CMakeLists.txt:56 (add_library): add_library cannot create ALIAS target "SDL_audiolib::SDL_audiolib" because target "SDL_audiolib" does not already exist` |
| SheenBidi | `Suitable system SheenBidi package not found, will use SheenBidi from source` |
| magic_enum | `Suitable system magic_enum package not found, will use magic_enum from source` |
| libzt | `CMake Error at 3rdParty/libzt/CMakeLists.txt:38 (target_include_directories)` |

`sol2`, `SDL_audiolib` and `libzt` are the ones that already error; Lua, SheenBidi
and magic_enum sit behind them and would error the same way. Each of the project's
`3rdParty/<name>/CMakeLists.txt` names its dependency with a `FetchContent_Declare`
carrying a URL and a `URL_HASH`, so the offline route is the same for all six: the
same source pinned as an `SRC_URI` entry beside the engine and handed to CMake as
`-DFETCHCONTENT_SOURCE_DIR_<NAME>`. SDL_audiolib adds one wrinkle: the project
replaces that dependency's `aulib_log.h` with a file of its own
(`PATCH_COMMAND` with `copy_if_different`), and the replacement lives in the
engine's `3rdParty` tree, so a pre-populated source directory has to carry it.
Two of the six have no OE recipe to reuse (`sol2`, `libzt`), and `magic_enum`
and `SheenBidi` are header-only, so the pins are cheap there.

Until those pins exist the recipe is in no image, and the row sits on the sheet
in the column that says why.

## How the game data would go on the seat

The engine needs MPQ files, and the free part of the game is enough to play it.
The engine's own README spells the two free carriers out:

> you can use `spawn.mpq` from the [shareware] version, in place of
> `DIABDAT.MPQ`, to play the shareware portion of the game

| File | Where it comes from | What it is |
| --- | --- | --- |
| `spawn.mpq` | `https://github.com/diasurgical/devilutionx-assets/releases/latest/download/spawn.mpq` | the project's own asset release, the shareware demo in MPQ form |
| `diablosw.exe` | `http://ftp.blizzard.com/pub/demos/diablosw.exe` | Blizzard's own shareware demo carrier for the same content (the FTP no longer answers; the same demo is on the usual archives of the era) |
| `devilutionx.mpq` | the engine release, or built by the recipe's own `BUILD_ASSETS_MPQ` with `smpq` present | the interface art the engine ships with itself |

So the install on the seat is a directory of the operator's own, and the
command is one line once the engine exists:

```
mkdir -p /gamedata/games/diablo
cp spawn.mpq devilutionx.mpq /gamedata/games/diablo/
devilutionx --datapath /gamedata/games/diablo
```

Nothing of that is fetched by this layer, and the retail `DIABDAT.MPQ` is not
free to download, so the shareware demo is the only content this row would
ever carry.

## Files

```
devilutionx_git.bb   the engine, with the wall above in its comments
README.md            this file
```
