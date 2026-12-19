# Open Diablo II - the Diablo II engine, without the game

Diablo II is a 2000 Blizzard game. Its executable cannot run here, and **OpenDiablo2**
is the free-code engine that reimplements it in Go: it reads the original `.mpq` archives
as they are, so the game comes back whole once the owner's own files are in place.

The project stopped in 2021, and its own README says the work is being split into an
engine plus toolset called **Abyss Engine**, which is where the same game continues. So
treat this row as the last build of the original engine.

This recipe builds the engine and nothing else. No game data is downloaded or installed.

## Build it

```bash
bitbake opendiablo2
```

The package holds one file: `/usr/bin/opendiablo2`.

## Install it on the seat

```bash
dpkg -i opendiablo2_…_arm64.deb
```

The engine draws through the seat's own Wayland and EGL libraries (`wayland`,
`libegl-gcnano`), which the install pulls with it. Nothing else is added to the image:
the seat already carries `libxkbcommon.so.0`, which the window layer opens when it sets
up keyboard input, and `libasound.so.2`, which the engine's sound layer uses on Linux.
Sound therefore needs no settings of its own: it goes to the seat's default ALSA device.

## Play it

Run it as the weston session user, one game at a time, closed before the next one starts:

```bash
export HOME=/home/weston XDG_RUNTIME_DIR=/home/weston WAYLAND_DISPLAY=wayland-1
/usr/bin/opendiablo2
```

It opens an 800x600 window titled `OpenDiablo2 (local)` - the branch name in the title
comes from upstream's build script, which this recipe does not imitate, so the word is
`local`. `-v` prints the version and quits without opening anything, `-h` lists the
switches, `-l 4` turns the logging up (1 fatal … 5 debug). There is no data argument and
no launcher script.

The engine reads one file, `~/.config/OpenDiablo2/config.json`, and writes a default
copy there the first time it runs, so the setup is: let it write the file, then edit two
lines.

| Key in config.json | What it does |
| --- | --- |
| `MpqPath` | the directory holding the `.mpq` files |
| `MpqLoadOrder` | which files to read, and in which order |
| `FullScreen` | `true` to open on the whole panel |
| `SfxVolume`, `BgmVolume` | sound, 0.0 - 1.0 |
| `TicksPerSecond`, `FpsCap`, `VsyncEnabled`, `RunInBackground`, `Backend` | leave as installed |

## Where the game files go

The default `MpqPath` on Linux is a Wine prefix, `~/.wine/drive_c/Program Files (x86)/Diablo II`,
which is where a Windows install of the game would have landed. Point it at wherever
the owner's own copy of the archives is, as an absolute path:

```json
    "MpqPath": "/home/weston/gamedata/diablo2",
    "MpqLoadOrder": [
        "patch_d2.mpq",
        "d2exp.mpq",
        "d2xmusic.mpq",
        "d2xtalk.mpq",
        "d2xvideo.mpq",
        "d2data.mpq",
        "d2char.mpq",
        "d2music.mpq",
        "d2sfx.mpq",
        "d2video.mpq",
        "d2speech.mpq"
    ],
```

Those names are the engine's own defaults: the game archive, the *Lord of the Restoration*
expansion, then three expansion add-ons and the data, character, music, sound-effects,
video and speech archives. Keep the spelling exactly as above - the engine says so itself,
*capitalization in the file name matters*. Files are read in the listed order, so a patch
archive listed first overrides what the data archive behind it defines.

The engine's own menu art lives inside those same archives, which is why nothing of the
game can be shown without them.

If a file of that list is not there, the engine opens its window, prints the missing name
on that window, and stops:

```
file not found: "…/patch_d2.mpq"
Please check your config file at "…"
Also, verify that the MPQ files exist at "…"
Capitalization in the file name matters.
```

That message goes to the window only: the terminal stays empty and the exit code is 0,
because upstream's `main.go` throws the error away rather than printing it. Measured on
this seat, the window closes itself after about two seconds, so with no data installed the
engine is proved only as far as its own window and its first archive lookup - `PROOF.md`
keeps that measurement.

Keep the config tree owned by the session user: run as uid 1000 and, if an older run left
root-owned directories behind, `chown -R 1000:1000 /home/weston/.config`.

## Why no game data is here

The archives above are the retail game's own files, and the engine asks for the whole final
set: upstream's own README requires Diablo II with Lord of Destruction, and its install
notes ask for version 1.14b; the tables it loads are newer than the classic release.

There is a free shareware Diablo II 1.04 installer from 2000 that Blizzard's archive still
mirrors under its non-commercial mirroring terms. Measured on this seat, it cannot drive
this engine: it carries six classic archives and no expansion archive, so the default load
order stops at the missing `d2exp.mpq`; even with the load order trimmed to the six archives
that are present, the engine starts and then stops on the missing
`data/global/excel/ItemTypes.txt`, and many of the later dictionary files and the
expansion string table are absent with it. So no shareware recipe is shipped and nothing
here fetches, carries or redistributes any game data; the owner's own retail Diablo II and
Lord of Destruction files are required, as `PROOF.md` records. The engine's own licence is
GNU GPL v3, and the engine can be shipped freely.

## Files

| File | What it is |
| --- | --- |
| `opendiablo2_git.bb` | the engine: the pin, the Go module list, the Wayland/EGL build tags |
| `README.md` | how to build, install, place the archives, play |
| `PROOF.md` | the measurements behind this file |
