# ut99 - Unreal Tournament 99 GOTY: how the seat loads it and opens it

## What this package installs

    /gamedata/ut            the GOTY CD1 data (Maps/, Textures/, Sounds/, Music/)
                            under OldUnreal's 469f arm64 engine in System/
    /gamedata/ut/System/ut-bin   the engine: an aarch64 PIE, the same binary the
                                 ut99 and unreal-gold recipes both ship
    /gamedata/ut/System/xgl-shim.so  the clamp the launcher preloads for XOpenGLDrv
    /usr/bin/ut99           the launcher

The tree is 686 MB, so it does not go under `/usr`: the seat's 4.2 GB root
filesystem cannot hold it, and `/gamedata` is its 8 GB data partition.

## How to load it on the seat

The deb is built on the build host and relayed host → local → seat. Because the
game lives on the `/gamedata` mount rather than in `/usr`, it is unpacked there
rather than installed with `dpkg -i`:

    dpkg-deb --fsys-tarfile ut99_469f-r0.01.deb | tar x -C /
    chown -R weston:weston /gamedata/ut

The `chown` is what makes the game playable: the package puts the tree up as
`root:root`, and the engine writes logs, `Cache/` and its save games into it
from `~/.utpg` side, so weston rather than root has to own it.

## How to run it

    ut99                        # DM-Deck16][ deathmatch against bots
    ut99 'DM-Deck16][.unr?game=BotPack.DeathMatchPlus?difficulty=5'
    ut99 '<a map URL from Maps/>'   # any of the tree's own maps

    UT99_DIR=/gamedata/ut        # the tree
    UT99_MAP=<map URL>          # default DM-Deck16][.unr?game=BotPack.DeathMatchPlus?difficulty=3
    UT99_RES=640x360            # internal render size, WxH
    UT99_SOFT=1                 # draw on the CPU instead, SoftDrv
    UT99_ARGS=...               # extra engine arguments
    UT99_SYSTEM_SDL3=0          # put the engine's bundled SDL 3.4.10 back
    XGL_MAX_UNIFORM_BLOCK_SIZE=4096  # the size the shim reports to the driver
    XGL_SHIM_LOG=/tmp/xgl.log   # optional: link timings, one line per frame

The engine is started from inside its own tree, so the map URL may also be the
first argument. `-log` is always passed: the run's `UnrealTournament.log` and
its crash dumps land in `~/.utpg/System` next to the save games.

The renderer is `XOpenGLDrv`, the GPU path, named in the shipped `System/UnrealTournament.ini`
at 640x360 with `StartupFullscreen=True`, which makes SDL size the window to the desktop itself,
so the 3D fills the panel. Two things had to be fixed for this card, and the package fixes them:
the recipe rewrites the driver's own shaders so Vivante's GLSL ES 3.10 accepts them, and the
launcher preloads `xgl-shim.so` so the driver sizes its per-program uniform block within what
the card can link quickly. `SoftDrv.SoftwareRenderDevice` is one variable away, `UT99_SOFT=1
ut99`, and it is also the commented fallback line in the ini.

640x360 is chosen for its shape, not as a preference: SDL draws at `UT99_RES` and shows it over
the whole 1920x1080 panel, so a 4:3 buffer such as 640x480 is stretched sideways into the 16:9
panel and reads as zoomed in, while 640x360 is the same pixel class in the panel's own shape and
scales evenly. The other look was measured: with `StartupFullscreen=False` SDL answers
`ResizeViewport: 640 x 480 Pixels - RequestFullscreen 0` and weston composites a real 640x480
window, correct scale and crisp but small in the middle of the screen, which is why the shipped
setting is the fullscreen one.

The heat ceiling applies at any size. 1920x1080 froze the board within three minutes, 800x600
about two minutes in on a loaded map, and 640x480 kept that map alive for 22.7 minutes; every
death landed near 62 C on the two thermal zones, while the card's `VideoMemory` records and
`CmaFree` stayed flat, so nothing leaks. At 640x360 the GPU run reached 60.5/61.9 C inside 100 s.
SoftDrv never freezes, has no ceiling, and draws about 10 fps against the GPU's 25 fps at the
same size. The viewport is rewritten in the ini before the first frame and never at runtime,
because a size change after the engine has drawn crashes it in `USDLViewport::Repaint`.

One instance at a time: the launcher holds `flock /tmp/ut99-<uid>.lock` and refuses a
second one, and a second `ut-bin` started without the script is caught by a
`ps -e -o args` guard (the seat's busybox has no `pgrep`). That is not cosmetic - with
two UE1 processes on this seat the player's own weapon and footstep sounds went
silent.

## The main menu, and what opens a map

Press ESC in a running game for the menu. `New Game` reads the map name out of the ini's
`[URL]` section, so that line is what the button browses: the shipped ini names
`CTF-Orbital.unr`, an intact arena in this tree, and `Index.unr`, the name the vendor ini
carries, exists nowhere, which is why New Game used to answer with nothing at all.
For a specific map one argument is quicker: `ut99 CTF-Face.unr`. The menu's own skin -
the blue window set and the `Uttitle` title music - is baked into 469's menu package and is
the same for both games these recipes run; only what the menu offers comes from the ini and
from the tree's own `Maps/`.

## Licence

Epic's Terms of Service, pinned as
`LicenseRef-Epic-Games-Unreal-Tournament-ToS` out of the engine tarball's own
`LICENSE.md` (`The Epic Games Terms of Service apply to the use and
distribution of this game`). The game is not free to download and this build is
the seat's owner's own copy, not redistributed.

## Measured

The pins, the sizes and checksums of both halves, the measured round and the
failure modes are in [PROOF.md](PROOF.md); what is still broken or unmeasured is
in [TODO.md](TODO.md).


## Both launchers on wrynose, one at a time, 14 Dec 2026

`/usr/bin/unreal-gold` and `/usr/bin/ut99` are the two scripts these recipes
ship, and each was run with no hand-written environment at all: the launcher
finds the runtime directory and the socket itself, so what ran is the sheet's
line rather than a probe's line.

```
unreal-gold           -> ut-bin alive, 142 MB, and its own flyby starts:
          StartMusic flyby Flightcastle ... ALAudio: playing flyby Flightcastle
          (Impulse Tracker 2.14v3 IT 1.00)

ut99 CTF-Orbital.unr  -> ut-bin alive, 159 MB, SoftDrv at ~100 % of one core,
          StartMusic SaveMe / ALAudio: playing SaveMe (Impulse Tracker 2.14v3 IT 1.00)
```

That gallery round ran before the GPU round, when the ini still said SoftDrv;
run the same way now, the launcher draws on the card, at the same CPU and about
three times the frames, with the audio and the music identical.

The iconv probe these two engines run at startup names `WINDOWS-1252`, and the
image now carries `glibc-gconv-cp1252` for it; without that package both stop
at `Could not initialize iconv. You are probably missing the iconv libraries.
UT cannot start without them` (the OS layer's commit is the fix).

## The default map, and what a bad copy of it answers

The launcher's default is the GOTY's own first map,
`DM-Deck16][.unr?game=BotPack.DeathMatchPlus?difficulty=3`. On this seat's
tree that one file will not expand:

```
Failed to load DM-Deck16][.unr: Bad name index -18/1386.
Failed to enter DM-Deck16][.unr?game=BotPack.DeathMatchPlus?difficulty=5: ...
```

`Maps/DM-Deck16][.unr.uz` is there (293,161 B) and every other map in the same
directory expands, several of them already expanded on disk from an earlier
round (`CTF-Orbital.unr` at 3,886,842 B, `CTF-HallOfGiants.unr` at 1,648,699 B),
so this is that one copy on the card, not the engine and not the map's format.
The engine's `.uz` expansion is where the name table is read, and a truncated
or re-saved file answers with a name index outside the table.

What to do when a map answers that way, in order:
1. name a map that is intact instead, which is one argument:
   `ut99 CTF-Orbital.unr`, `ut99 'AS-Frigate.unr'`; the launcher takes the map
   URL as `$1` and `UT99_MAP` holds the same value;
2. re-copy that one `.unr.uz` (and delete the half-expanded `*.unr` beside it,
   if a previous attempt left one - the engine prefers the expanded file and
   will keep the broken result), then the launcher's default works again.

A run that ends `Exiting due to error` with nothing but
`Unreal engine initialized`, `SDLClient initialized.`, `Lighting subsystem
initialized`, `Rendering initialized` above it is this: the engine, its SDL
window and its renderer came up, and the map refused to load.


## The renderer ladder on wrynose, from the engine's own log

The tree on the seat carries every driver the patch ships, so this is not a
missing-file story:

```
/gamedata/ut/System/  SoftDrv.so  OpenGLDrv.so  XOpenGLDrv.so  VulkanDrv.so
```

Both alternative renderers were asked for by name, one run at a time, and in
both runs the engine's log (`~/.utpg/System/UnrealTournament.log`) answers with
the software renderer instead, without one word about the driver that was asked
for:

```
Init: Command line: CTF-Orbital.unr -video XOpenGLDrv
Log: TryRenderDevice ini:Engine.Engine.GameRenderDevice
Log: Bound to SoftDrv.so                      <- the request is dropped here
Init: SDLDrv: Loaded render device class.
Init: SDLDrv: ResizeWindow(1920, 1080) succeeded
Init: SDLDrv: borderless desktop fullscreen (UseVirtualModeSwitching=1)
Log: SDLDrv: SetWindowFullscreen(1) success

Init: Command line: CTF-Orbital.unr -video VulkanDrv
Log: TryRenderDevice ini:Engine.Engine.GameRenderDevice
Log: Bound to SoftDrv.so                      <- same
```

The run behind the Vulkan request sits at 102 % of a core and 175 MB, which is
SoftDrv's software path working, and the window and the audio are the ones a
player would use: SDL on the wayland socket, 1920x1080 borderless fullscreen,
`OpenAL device: OpenAL Soft (Built-in Audio Digital Stereo (HDMI))` and the
full extension list behind it.

What the two drivers did is the useful part: neither ever registers its render
device class, so the engine's `Engine.Engine.GameRenderDevice` mapping lands on
SoftDrv and the request vanishes silently. There is no shader log and no
"Found 0 devices that meet minimum requirements" line at all this round,
because the driver code is never reached, and no `libGL.so.1` exists on the
seat for the stock `OpenGLDrv.so` to load either. That was the state of play
before the GPU round below: `XOpenGLDrv` had never been asked for with the
system SDL in front of it, and the two OldUnreal forks worth watching are
[XOpenGLDrv](https://github.com/OldUnreal/XOpenGLDrv),
[UT99VulkanDrv](https://github.com/OldUnreal/UT99VulkanDrv) and
[UnrealTournamentPatches](https://github.com/OldUnreal/UnrealTournamentPatches)
- the patch levels they publish decide which `XOpenGLDrv.so`/`VulkanDrv.so`
this experiment runs against.

## The GPU renderer, and what the package does about it

The seat's card turned out to be the least of the three problems, and `XOpenGLDrv`
now draws on it. What was actually in the way, and where each half is fixed:

* **The driver's shaders are written with interface blocks** (`out VertexData {
  ... } Out;`), and this Vivante's GLSL ES 3.10 compiler has no interface blocks
  at all, in either the OES or the EXT spelling, so every program the driver
  writes failed to compile and it drew nothing. `xgl-flatten.py` rewrites those
  blocks - and only those - inside the shipped `XOpenGLDrv.so`, at identical
  byte length, so the driver keeps its offsets and its size. The script pins the
  hash of the driver going in and the hash of the flattened driver coming out:
  a different engine tarball fails the build rather than installing a driver
  nobody measured.
* **The driver batches too deeply for this card's linker.** The card reports a
  uniform block limit of 65536, the driver then puts 1024 draw-call structs in
  one program's block, and Vivante's linker takes 33.7 s for the first such program
  and 72.6 s for the set - which is why an unpatched run looked like a hang.
  `xgl-shim.so` reports a smaller limit (4096), so the driver batches 36 deep and
  each link costs 0.1-0.2 s. It is `LD_PRELOAD`ed because the driver looks its
  GL functions up by name through `SDL_GL_GetProcAddress`.
* **The seat's SDL 3.4.10 that ships with the engine cannot create the EGL context
  at all**, so the launcher now prefers the seat's SDL 3.5.0 by default;
  `UT99_SYSTEM_SDL3=0` goes back to the bundled one, where only SoftDrv draws.
* **1920x1080 draws and then freezes the board.** Every long 1080p run ended with
  the picture stopped, the sound still playing and SSH gone, so the board had to
  be power-cycled; the two byte-identical screenshots taken 35 s apart in the
  first of those runs were a frozen display, not a still frame. The 45 s clamp
  scans at 1080p all completed, so it is not the first frame: it looks like
  pressure that builds with the bigger surfaces (the card has a 64 MB reserved
  GPU region) or a power/OPP limit, and it is the first item in `TODO.md`. The
  shipped size is therefore 800x600, the size the same binary was run at for
  113 s without a freeze.

Measured on the seat with the launcher as the owner runs it, at the shipped
800x600: startup 8.6 s against SoftDrv's 4.3 s, first frame at 10.35 s, 3,196
frames in 112.5 s - 28.4 fps, 31.7 fps over the first 51 s - and about one core
of CPU, the two thermal zones at 60 °C, audio and music through ALAudio. SoftDrv
on this tree drew 199 frames in 18.6 s, 10.7 fps, at the ini's old 1920x1080.
CPU did not get cheaper, so what the GPU path buys is the frame rate at a size
weston can scale; the 1080p picture that stays up is the open problem.
`VulkanDrv` still finds no device that meets its minimum and `OpenGLDrv`
still has no `libGL.so.1` to load, so those two stay out.

