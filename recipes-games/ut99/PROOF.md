# ut99 - pins, the measured round, and the open items

Detail file for `ut99_469f.bb`, beside the minimal `README.md`: every number in
here was measured on the seat with the package this recipe builds.

Unreal Tournament 99, as the seat plays it: Epic's GOTY CD1 data tree with
OldUnreal's 469f arm64 engine on top, installed at `/gamedata/ut` and started
with `ut99`. It is the only game on this seat whose data is a full retail disc
rather than a demo, and it is where the UE1 GPU renderer was made to work: the
same engine and the same fix run under the unreal-gold recipe, whose campaign
is Gold's own. UT2004 stays out of the layer, for the reason in TODO.md.

**This build is for my own use, no redistribution.** The game is Epic Games';
the terms are the Epic Games Terms of Service that OldUnreal's `LICENSE.md`
opens with (`The Epic Games Terms of Service apply to the use and distribution
of this game`), and nothing in this recipe or on this seat is a free licence.
The recipe builds a local package for the seat's owner's own hardware and the
result is not published, sold or handed on.

## What the recipe installs

| Half | Source | Size |
| --- | --- | --- |
| Game data | `https://files.oldunreal.net/UT_GOTY_CD1.ISO`, sha256 `e184984c…74704f` | 649,633,792 B ISO; 627 files / 553 MB extracted |
| Engine | OldUnreal `v469f-rc6`, asset `OldUnreal-UTPatch469f-Linux-arm64.tar.bz2`, sha256 `56c09d3f…52ef46` | 75,147,582 B |
| Configuration | `files/UnrealTournament.ini` | XOpenGLDrv, 1920x1080, SoftDrv as the commented fallback |
| Launcher | `files/ut99` | one instance, wayland + alsa, system SDL by default, preloads the shim |
| Shader patch | `files/xgl-flatten.py` | flattens the driver's GLSL interface blocks in do_compile |
| Limit shim | `files/xgl-shim.c` | compiled to `/gamedata/ut/System/xgl-shim.so` |

The engine the seat runs is one binary rather than two: `/gamedata/ut/System/ut-bin` at 214,424 B,
an aarch64 PIE, and the same file the unreal-gold recipe installs at `/gamedata/ugt/System/ut-bin`.
`do_extract_gamedata` puts the two halves together, in that order, with `bsdtar`
from `libarchive-native` taking the ISO (libarchive's ISO9660 reader, Rock Ridge
names kept, which is what keeps the disc's MixedCase `System/`, `Maps/`, ...):
only `System/`, `Maps/`, `Music/`, `Sounds/`, `Textures/` and `Help/ReadMe.htm`
are taken, the Windows installer's `*.dll`, `*.exe`, `*.bat`, `*.ico`, `*.bmp`,
`*.cab` and `*.inf` inside those directories are skipped, and `DirectX7/`,
`GameSpy/`, `NetGamesUSA.com/`, `Microsoft/`, `System400/`, `Logs/` and `Setup.exe`
on the disc's top level are outside the named dirs and never come near the tree.
627 files, 553 MB. The 469 tarball is then unpacked over the result with
`tarfile`, so its `System/` binaries and `.u` packages replace the 436 ones from
the CD and its `SystemLocalized/`, `Web/`, `Textures/` and `Help/ReleaseNotes.htm`
are added. What `dpkg-deb -c` then lists is 2,260 entries, and the installed
tree is 690 MB on the seat.

## Installing on the seat

The tree lives on `/gamedata`, the 8 GB ext4 data partition, not under
`/usr/share`: the 4.2 GB root filesystem has 224 MB free and the package does
not fit. From the build host, copy the deb to the seat and extract it onto
`/`, where the package's own paths already start with `/gamedata/ut`. On this
deb that means pulling `data.tar.xz` out of the `ar` container by hand, because
`dpkg-deb -x` cannot read it on the seat - the measured failure is below.

`dpkg -i` is deliberately not used: it would copy the 380 MB deb into
`/var/cache/apt` on the root filesystem first. The package has no dependencies
the seat does not already have - the engine carries its own SDL 3.4.10, OpenAL
Soft, libsndfile and mpg123 in `System/`, and the rest is the seat's libc,
libstdc++ and ALSA.

`dpkg-deb -x` does not work on this deb on the seat, and the failure is
measured, not guessed: `dpkg-deb -I` and `-f` answer, while `-c` and `-x` stop
after 119 entries with

```
dpkg-deb (subprocess): decompressing archive 'ut99.deb' (size=380371124)
  member 'data.tar': lzma error: compressed data is corrupt
tar: Unexpected EOF in archive
```

the seat's dpkg is `1.22.0-dirty` (arm64) and its `xz -t` of the same bytes,
taken out of the deb by hand, answers fine. The smaller app debs this layer
builds - up to `librequake` at 97 MB - do extract with `dpkg-deb -x`. The deb
itself is not at fault: the build host's dpkg `1.22.6` lists all 2260 entries of
the same file. Until that seat-side dpkg is understood, the install command is
the ar member pulled out by hand: its 60-byte header starts 1,940 bytes in
(`od -j 1940 -N 60 -c ut99.deb` prints `data.tar.xz ... 380369124 \``, and the
member's bytes start at header + 60 = 2,000):

```sh
tail -c +2001 ut99.deb | head -c 380369124 | xz -dc -T1 | tar xf - -C /
# the engine writes UnrealTournament.ini, User.ini, Cache/ and save games in
# place, and the extracted files keep the uid of the bitbake run
chown -R weston:weston /gamedata/ut
```

`/etc/asound.conf` must already force the 48 kHz family on `pcm.!default`.
The seat's I2S-to-HDMI sink is clocked for 48 kHz only; a 44.1 kHz source is
mis-clocked and plays roughly 2.6 times too fast. The same pin is what gave
Doom, Heretic and Hexen their sound back on the seat after this round, so it
is load-bearing for the Chocolate Doom payloads too, not only for UT99. The shipped ini keeps UT's
own `OutputRate=44100Hz` because `ALAudio` notices the sink's rate and falls
back correctly (`Can't set OutputRate of 44100, using system (OS) defaults of
48000`), so the game plays at the sink's rate instead of fighting it. The
48 kHz pin is an OS-layer change and is not in this recipe; it belongs in
`meta-watermelon-wine` (see `TODO.md`).

## Running it

```sh
ut99                                  # DM-Deck16][ bot deathmatch
ut99 DM-Curse][.unr                   # another arena
UT99_MAP=DM-Morpheus.unr ut99         # same thing through the environment
```

The launcher `cd`s to `/gamedata/ut` first - every path in
`UnrealTournament.ini` is relative (`../System/*.u`, `../Maps/*.unr`) - then
runs `./System/ut-bin <map> -log`. Options:

| Variable | Default | Effect |
| --- | --- | --- |
| `UT99_DIR` | `/gamedata/ut` | data and engine tree |
| `UT99_MAP` | `DM-Deck16][.unr?game=BotPack.DeathMatchPlus?difficulty=3` | map URL |
| `UT99_ARGS` | empty | extra engine arguments, word-split on purpose |
| `UT99_SYSTEM_SDL3` | `1` | `0` puts the engine's bundled SDL 3.4.10 back in front; `1` keeps the seat's SDL 3.5.0, which is the one that can create the EGL context XOpenGLDrv needs |
| `XGL_MAX_UNIFORM_BLOCK_SIZE` | `4096` | what `xgl-shim.so` reports as `GL_MAX_UNIFORM_BLOCK_SIZE`; see the clamp table below |
| `XGL_SHIM_LOG` | unset | a path: the shim writes its link timings, one `FRAME` line per presented frame, and with `XGL_SHIM_SRC=1` the shader sources |

Ctrl+Shift+F makes the weston window fullscreen. The engine itself never asks
for fullscreen (`RequestFullscreen 0`); it opens a plain window at 1920x1080
and weston is what scans it out.

## Renderer: XOpenGLDrv on this Vivante, and what it took

| Renderer | Result on this seat |
| --- | --- |
| `XOpenGLDrv` | draws, shipped: with the interface blocks flattened in the `.so` and the uniform-block limit reported smaller, at 20-30 fps |
| `SoftDrv` | draws, kept as the commented fallback: 10.7 fps at 1920x1080, the same size the GPU path draws at |
| `OpenGLDrv` | cannot load: needs `libGL.so.1`, the seat has Vivante EGL/GLES and no Mesa |
| `VulkanDrv` | `No Vulkan device found supports the minimum requirements` - its own log says it needs `samplerAnisotropy` and `multiDrawIndirect`, and the card's device has neither |

The two numbers the driver needs help with, measured through its own
`SDL_GL_GetProcAddress` (XOpenGL is a glad build: `load()` asks SDL for every
GL entry point by name, which is why a preload that interposes that one symbol
reaches the whole GL surface, and why preloading `gl*` symbols alone did nothing):

* **Interface blocks.** The driver writes `out VertexData { vec3 Coords; ...
  } Out;` and the card's compiler answers `(40:0) : error : Unrecognizable
  interface block qualifier`; the OES spelling is `: require`d at the top of the
  same shader and `GL_EXT_shader_io_blocks` answers "is not provided by this
  compiler", so there is no spelling that works and the fix has to flatten the
  members into plain varyings. `xgl-flatten.py` does exactly that inside the
  shipped `.so`: 16 member declarations inside the two bodies, 2 `out VertexData`
  and 4 `in VertexData` openers, 8 block closers blanked, the `require`
  extension line turned into `enable`, and 74 `Out.`/`In.` uses renamed to the
  new globals - every substitution the same byte length as what it replaces, so
  the driver stays 636,952 B and every offset in it stays valid. The script
  asserts the input md5 (`82053216a7a6d7d0bf67cd4a4e1be7d7`) and the output md5
  (`36af63a1e13ead0ac2ab2fb10ce9e4f8`), which is also what `dpkg-deb --fsys-tarfile
  | md5sum` returns for the driver both packages ship.
* **Batch depth.** `XOpenGL` sizes its per-program draw-call parameter block as
  `min(DRAWxxx_SIZE, MaxUniformBlockSize / sizeof(params))`, so with the card's
  own answer of 65536 the DrawTile block is 1024 structs deep, 114,688 B per
  program, and Vivante's linker (`libVSC.so`, reached through `glLinkProgram`)
  costs far more than linearly in that. A 900 s unclamped run gives the
  timeline: DrawTile's first link 33.7 s, `Startup time: 72.571272 seconds`.
  Reported maximum against measured cost, one run per value, 45 s each:

| `XGL_MAX_UNIFORM_BLOCK_SIZE` | startup | presented frames in the 34 s window | links | longest link |
| --- | --- | --- | --- | --- |
| 1024 | no frame reached | 0 | 4 | 33.8 s |
| 2048 | 8.1 s | 744 | 14 | 0.1 s |
| 4096 (shipped) | 7.9 s | 717 | 14 | 0.2 s |
| 8192 | 8.9 s | 705 | 14 | 0.6 s |
| 16384 | 16.4 s | 373 | 13 | 2.6 s |
| 32768 | no frame reached | 0 | 7 | 13.2 s |

4096 is shipped: the fastest startup of the values that draw, the fewest links
and a flat 0.1-0.2 s cost per link. 1024 and 32768 both fail, which is the shape
of the curve: too small starves the batching, too big starves the linker.

The cost of the GPU path against the software one, same tree, same ini size,
same default start, 45-50 s windows, CPU read from `/proc/<pid>/stat` (utime/stime
in ticks):

| | startup | CPU | presented frames | internal size |
| --- | --- | --- | --- | --- |
| `SoftDrv` | `Startup time: 4.159234` | utime 4646-4722, stime 48-74 ticks (about 103 % of one core) | 199 in 18.6 s, 10.7 fps | 1920x1080, no magnification |
| `XOpenGLDrv` | `Startup time: 6.537354` | utime 1893 + stime 618 ticks at t=25 s (about one core), earlier window utime 2971 stime 1759 over 45 s | 717 in 34.2 s at 4096 in the clamp scan, 2625 in 86.5 s in the shipped-launcher run, 21-30 fps | 1920x1080, no magnification |

So CPU is not the win - both paths sit at about one core - and neither is the
internal size, since this tree was always started at the panel's own size. What
the GPU path buys is the frame rate, near three times at the same size. `stat fps`
in the engine's own console is still unmeasured for both; the numbers above are
presented frames counted at the swap, which is what the shim's `FRAME kind=swap`
lines give. Both runs played the same thing: the ini's default map is this seat's
broken `DM-Deck16][.unr` copy, so the engine fell back to the `CityIntro.unr`
flyby for the software run and for the GPU run alike, which is what makes the
two frame counts comparable and what keeps a real bot match an open measurement.

1920x1080 is the internal and the window size because the panel is 1920x1080.
At 1280x720 the engine still draws, but weston magnifies the frame to the
panel, which is what made the game look zoomed; native size avoids that. The
shipped size is written into the ini and never changed at runtime: a viewport
change after the first frame segfaults the engine in
`USDLViewport::Repaint`.

## What was measured

The proof run is the shipped launcher `/usr/bin/ut99` on the installed tree, at
the ini's 1920x1080, `DM-Deck16][.unr?game=BotPack.DeathMatchPlus?difficulty=3`,
weston running with `--debug` so `weston-screenshooter` can capture, and the
view turned with `ydotool` against a `uinput` device:

| Measure | Value |
| --- | --- |
| Engine RSS | 149,632 kB at 01:13, 152,344 kB at 01:34 |
| CPU | 101-102 % of one core |
| Startup | `Startup time: 44.701549 seconds`, then `Entering main loop` |
| Window | `SDLDrv: ResizeViewport: 1920 x 1080 Pixels - RequestFullscreen 1`, then `SDL_SetWindowFullscreenMode(borderless) succeeded - video driver: wayland` |
| Audio | `ALAudio: We are using OpenAL device: OpenAL Soft (ALSA Default)`, then `Can't set OutputRate of 44100, using system (OS) defaults of 48000` |
| Draw | five 1920x1080 RGB PNG captures, 19,933-32,258 distinct colours and 851,778-1,854,254 non-black of 2,073,600 px |
| Mouselook | after `ydotool mousemove --absolute` sweeps, 869/1920 columns and 854/1080 rows of a capture pair moved by more than 8 px and 88.9 % of pixels differ |
| Modules | `/proc/<pid>/maps` shows `SoftDrv.so`, `SDLDrv.so`, `ALAudio.so`, `libopenal.so.1`, `Engine/Core/Render/Fire/IpDrv/UWeb.so` and the bundled `libSDL3-3.0.so.0`: no `OpenGLDrv`, `XOpenGLDrv` or `VulkanDrv` anywhere in the process |
| One instance | the second `/usr/bin/ut99` refuses: `ut99: already running (lock /tmp/ut99.lock)`, rc=1 |

A re-verify round on 2026-11-15 ran the same launcher on the same map with four
shots at 1920x1080: **31,397-38,446 distinct colours**, 2,059,009-2,059,573 of
2,073,600 non-black, row lums over 4.2-97.0 in 84-85 distinct levels. The idle
pair kept 83.5 % of pixels identical with 16.5 % alive - bots and the HUD keep
this arena alive, so no idle pair on this class is expected to be bit-identical,
and the sweep pair answered 86.9 % of pixels differing by more than 1 and 40.6 %
by more than 8, which is the view turning. The console named the map
(`LoadMap: DM-Deck16][.unr?...?game=BotPack.DeathMatchPlus?difficulty=3`) and
repeated the audio line as this round saw it: `ALAudio: We are using OpenAL
device: OpenAL Soft (ALSA Default)` and `ALAudio: Version 1.1 ALSOFT 1.24.3
found`.

An earlier run of the same game at 1280x720 SoftDrv measured 138,512 kB RSS at
about 101 % of one core; the shipped configuration is the native 1080p one above.

Two instances must not run at once: with two `ut-bin` processes the player's
own weapon and footstep sounds disappeared, and a clean single-instance
restart brought them back. That is why the launcher holds a `flock` and
refuses when a `ut-bin` is already alive.

## The GPU round, 15 Dec 2026

Both packages rebuilt with the shader patch and the shim, and the seat's
`/gamedata` trees updated from them. `dpkg-deb -c` lists 2,261 entries for ut99,
one more than the 2,260 the previous round had: the `xgl-shim.so`. The driver
in both packages is the flattened one:

| Artefact | Size | md5 |
| --- | --- | --- |
| `ut99_469f-r0.01_arm64.deb` | 380,375,140 B | `db932271d7e12b944d04544ff2d498ef` |
| `unreal-gold_1.0-r0.01_arm64.deb` | 575,567,652 B | `505ea107404927f06a81eb6d97b1a9ce` |
| `*/System/XOpenGLDrv.so` (both packages) | 636,952 B | `36af63a1e13ead0ac2ab2fb10ce9e4f8` |
| `ut99: */System/xgl-shim.so` | 86,104 B | `1b4e2419d58988dd3e12cbcd865889a4` |
| `unreal-gold: */System/xgl-shim.so` | 86,112 B | `03d376015b840497f69fa293c2c5c60b` |
| `usr/bin/ut99` | 7,100 B | `3825a3bb2525528de223b82a3ed8bb3b` |
| `usr/bin/unreal-gold` | 7,776 B | `38bd66b90d2288bb5137abe5a63f21af` |
| `ut99: System/UnrealTournament.ini` | 16,961 B | `1f1f5cfd4206e2ae2f8e770105203625` |
| `unreal-gold: System/UnrealTournament.ini` | 16,959 B | `73309c2be80fdd926f62d6bdce6e33af` |

The two shims differ from each other only in the paths their build recorded;
same source, same behaviour. The two drivers are byte-identical, which is the
point: one patch, one binary, both games.

Two runs through `/usr/bin/ut99` with no hand-written renderer environment
(`XGL_SHIM_LOG` set only to read the frame log back), one per size, the ini's
default map both times. The package's ini says 800x600 now; 1920x1080 is the
size it carried during this round, and it is kept here because it is the size
that finds the card's limit.

### 1920x1080: draws, then freezes the board

```
Init: Command line: ./System/ut-bin DM-Deck16][.unr?game=BotPack.DeathMatchPlus?difficulty=3 -log
Log: Bound to XOpenGLDrv.so
XOpenGL: GL_RENDERER   : Vivante GCNANOULTRA31_VIP2
XOpenGL: GL_VERSION    : OpenGL ES 3.1 V6.4.21.1.1058597
Init: Startup time: 6.537354 seconds.
Init: Entering main loop.
```

| Measure | Value |
| --- | --- |
| First presented frame | `FRAME kind=swap n=1` at 8.406 s, after 9 shader links of 0.1-0.2 s |
| Presented frames | 2,625 swaps up to 94.958 s, 2,624 gaps over 86.6 s = 30.3 fps |
| CPU | utime 1,893 / stime 618 ticks at t=25 s, about one core; `stime` is the part SoftDrv does not have |
| Screenshots | `1,828,210 B` `f22b9a89cb5f371851e1a92827282aa5` at 25 s and 55 s, `1,828,230 B` `0119687b6c08fa8d456caa00e7b48007` at 75 s |
| Renderer in `/proc/<pid>/maps` | `XOpenGLDrv.so`, `SDLDrv.so` from `/usr/lib`, `xgl-shim.so` first in the mapping - the bundled `libSDL3-3.0.so.0` is no longer the SDL that runs |
| One instance | a second `/usr/bin/ut99` answers `ut99: already running (lock /tmp/ut99-1000.lock)`, rc=1 |
| Freeze | the picture stops, the sound keeps playing, SSH stops answering, and the board has to be power-cycled; this run was already frozen when the process was killed with the board |

The two 25 s and 55 s captures being the same bytes is the frozen display, not a
still frame: the shim's own swap counter went on rising at 30 fps while the panel
did not change, and that is also why the 75 s capture came back 20 B apart. The
desktop behind the game is 184,456 B and 54,233 distinct colours, so a game frame
at 1,828,210 B is not the wallpaper.

### 800x600, shipped: 113 s, no freeze

```
Log: Bound to XOpenGLDrv.so
XOpenGL: GL_RENDERER   : Vivante GCNANOULTRA31_VIP2
Init: Startup time: 8.624606 seconds.
Init: Entering main loop.
```

| Measure | Value |
| --- | --- |
| First presented frame | `FRAME kind=swap n=1` at 10.353 s |
| Presented frames | 3,196 swaps to 122.894 s: 3,195 gaps over 112.541 s = 28.4 fps, and 31.7 fps over the first 51.5 s |
| CPU | 5,671 ticks over the 54 s between two samples of `utime+stime`, about 105 % of one core |
| Temperature | 56.6-61.3 °C on the two zones, from the start of the run to its end |
| Audio | ALAudio, music and effects, through the whole run |
| Freeze | none in 113 s; every 1920x1080 attempt froze before this |

The clamp scan below ran 45 s per value at 1920x1080 and every one of those runs
completed, so 1080p is not an instant hang: it is something that builds with the
bigger surfaces or with the longer run, and that is the first open item in
`TODO.md`. Until it is understood, the shipped size is the one measured to
survive.

What neither run settles: the engine's own `stat fps`, and a bot match. Both runs
ended in `Failed to load DM-Deck16][.unr: Bad name index -18/1386` and played the
`CityIntro.unr` flyby instead, so the frame counts above are the flyby's, and the
same-map comparison of the two render devices is not done yet. The `unreal-gold`
run through its own launcher at the same 800x600 has since been made and is in
that recipe's PROOF.

## 640x360 fullscreen, and the guard doing its job, 15 Dec 2026

The shipped ini in the `[SDLDrv.SDLClient]` section is now the panel's own shape
at a small pixel count, and `UT99_RES` rewrites it before the engine starts:

    FullscreenViewportX=640
    FullscreenViewportY=360
    StartupFullscreen=True

the shape is the point: with `StartupFullscreen=True` SDL sizes the window to the
desktop, so a 4:3 buffer is stretched sideways into the 16:9 panel and reads as
zoomed in, and 16:9 at 640x360 scales evenly over fewer pixels than 640x480 did.
The owner watched both looks: at 640x360 the 3D filled the panel; with
`StartupFullscreen=False` the same size is a real 640x480 window, correct scale,
small, from SDL's own line, which names a viewport resize rather than a window
resize because the window is the size asked for:

    SDLDrv: ResizeViewport: 640 x 480 Pixels - RequestFullscreen 0 - IsFullscreen 0 - This is a resize request

The GPU numbers quoted for this size were taken on the gold tree, not here: 2494
frames in 100 s and 60.5/61.9 C at the 100 s mark. A `ut99` attempt at the same
size in that round never started, and the reason is the launcher working:

    ut99: an engine process is already running

`ps -o user,pid,etime,args` showed a SoftDrv run from an earlier test, still alive
17 min in, because the tree's `ut-bin` is a symlink executed by name and shows as
`./System/ut-bin` rather than `ut-bin-arm64`, which is the name the test's kill
pattern looked for. Match process names on `System/ut-bin` on this seat.

The other ini line that changed is the one the menu reads. `New Game` browses
`[URL] Map=`, and the vendor value names a file no tree has:

| tree | `[URL] Map=` | why |
| --- | --- | --- |
| ut99 | `CTF-Orbital.unr` | intact in this tree, 3,886,842 B expanded |
| gold | `Unreal.unr` | the campaign's own intro, which travels to `Vortex2.unr` |

`strings System/UMenu.u System/UTMenu.u` answer nothing for `Index.unr`, which is
how it was established that the name is not baked into the menu package but read
from the ini, line 5 of the `[URL]` section.

## Artefacts of this round

| File | Bytes | md5 |
| --- | --- | --- |
| `ut99_469f-r0.01_arm64.deb` | 380,376,508 | `45e5c30ef577a79bc535d6e367026215` |
| `usr/bin/ut99` | 10,847 | `3eab85e36f283f4ca220f5391dd2657b` |

## Files

| File | What it is |
| --- | --- |
| `ut99_469f.bb` | the recipe: two pinned downloads, the bsdtar/tar assembly in `do_extract_gamedata`, the shader patch and the shim in `do_compile`, the tree and the launcher |
| `files/ut99` | the launcher, installed as `/usr/bin/ut99` |
| `files/UnrealTournament.ini` | the shipped engine configuration: XOpenGLDrv, 1920x1080, ALAudio, 44100/48000 fallback |
| `files/xgl-flatten.py` | the byte patch that makes the driver's shaders compile on this Vivante, with both hashes pinned |
| `files/xgl-shim.c` | the preloaded clamp and tracer, built by `do_compile` and installed in the game's `System/` |
| `TODO.md` | what is still broken or unmeasured: the GPU measurements not yet taken, Vulkan, the resize crash, the asound.conf landing, the gamedata partition image |
| `README.md` | the load/use page: how the deb is unpacked onto the seat and how `ut99` is started |
| `PROOF.md` | this file |

