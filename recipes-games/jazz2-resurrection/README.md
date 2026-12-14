# Jazz² Resurrection - the Jazz Jackrabbit 2 engine

Jazz Jackrabbit 2 is a 1998 Apogee Games platformer. Its Windows executable cannot run
here, and OpenJazz's own Jazz 2 branch does not compile, so the game comes back through
**Jazz² Resurrection**: a from-scratch reimplementation of the same engine, GPL-3.0,
that reads the original data files as they are.

This recipe builds the engine and nothing else. No game data is downloaded or installed.

## Build it

```bash
bitbake jazz2-resurrection
```

The recipe pins tag `3.9.0` and builds against the libraries already in the layer:
SDL2 for the window, OpenAL for the sound, libvorbis, mpg123 and libopenmpt for the
audio formats. It fetches nothing of its own - everything else the engine needs is
vendored in the upstream tree.

The package holds:

| Path | What it is |
| --- | --- |
| `/usr/bin/jazz2` | the engine |
| `/usr/share/jazz2/Content/` | its own menu art: sprites, shaders, fonts, translations |
| `/usr/share/applications/jazz2.desktop`, `…/icons/hicolor/` | desktop entry and icon |

## Install it on the seat

The seat lacks three of the engine's libraries, so they go in beside it:

```bash
dpkg -i jazz2-resurrection_…_arm64.deb openal-soft_…_arm64.deb \
        libopenmpt_…_arm64.deb glibc-gconv-iso8859-15_…_arm64.deb
```

The last one is libopenmpt's own dependency. SDL2, libvorbis, libogg, mpg123 and zlib
are already in the image, and so is the GL stack the engine renders through
(`libegl-gcnano`, `libgles2-gcnano`).

## Play it

Run it as the weston session user, one game at a time, closed before the next one starts:

```bash
export HOME=/home/weston XDG_RUNTIME_DIR=/home/weston WAYLAND_DISPLAY=wayland-1
export SDL_VIDEODRIVER=wayland SDL_AUDIODRIVER=alsa
/usr/bin/jazz2 /fullscreen
```

`/fullscreen` is the engine's own switch; `/windowed` is the other way round, and `F11`
or `Alt+Enter` toggle it while a window is open. `--version` prints the version and quits
before any window appears, and `/log:file:<name>` writes the log next to the config file.

There is no launcher script and no data argument: the data directory is fixed by the
install layout, which is upstream's own layout for a packaged Linux install.

## Where your own episode goes

| What | Where |
| --- | --- |
| `Content/` | `/usr/share/jazz2/Content/` - installed by this recipe |
| `Source/` | `~/.local/share/jazz2/Source/` - your own copy of the game files |
| `Source/` fallback | `/usr/share/jazz2/Source/`, used only if the per-user tree has no animation file |
| `Cache/` | `~/.local/share/jazz2/Cache/` - the engine's own converted package, made from `Source/` on first start |
| config | `~/.config/Jazz² Resurrection/Jazz2.config` |

So the whole job is to drop the game files in **`/home/weston/.local/share/jazz2/Source/`**
and start the game. The engine converts them itself.

Keep that tree owned by the session user: if it belongs to someone else the engine cannot
make its directories there and plays with no game art. Run it as uid 1000, and
`chown -R 1000:1000 /home/weston/.local` if an older root-owned run left that behind.

Inside `Source/` the names are the original game's own: the animation file is required,
then the levels, tilesets, episodes, music modules and cinematics follow by name
(`.j2l`, `.j2t`, `.j2e`, `.j2m`, `.j2b`, `.j2v`, `.j2s`). A renamed tree reads as a
different game.

## Why no data here

The shareware episode is free both ways - Apogee's own agreement permits distributing it,
and copies are downloadable - but every carrier of it is a Windows program rather than an
archive:

- The shareware installers are Windows self-extractors ("Digital Dimensions Install");
  no unpacker present here can open them, and 7-Zip calls them "not an archive".
- The macOS demo carrier unpacks, but its animation file has a header this engine
  rejects, so the game would refuse it.

The data therefore stays a hand install, from whichever carrier the owner has. This build
is for my own use and is not redistributed; the engine is GPL-3.0 and can be shipped freely.

## Files

| File | What it is |
| --- | --- |
| `jazz2-resurrection_git.bb` | the engine: pin, option list, sysroot dependencies |
| `README.md` | how to build, install, place the episode, play |
| `PROOF.md` | the measurements behind this file |
