# unreal-gold - pins, the measured round, and the open items

Detail file for `unreal-gold_1.0.bb`, beside the minimal `README.md`. Every
number here was measured on the seat with the package this recipe builds; the
load/use half lives in `README.md`, the still-open half is the `TODO` section at
the bottom.

Unreal / Unreal Gold (Epic's 1998 first-person game, the Gold CD of August
2000) as the seat actually plays it, which is a hybrid: the content is Gold's
and the engine is OldUnreal's 469f arm64 Unreal Tournament binary. The tree
sits at `/gamedata/ugt` and `unreal-gold` starts it.

**This build is for my own use, no redistribution.** The game is Epic Games';
the terms are the Epic Games Terms of Service that OldUnreal's `LICENSE.md`
opens with (`The Epic Games Terms of Service apply to the use and distribution
of this game`), and nothing in this recipe or on this seat is a free licence.
The recipe builds a local package for the seat's owner's own hardware, and the
result is not published, sold or handed on.

## Why it is a hybrid

Unreal Gold's own engine does not draw on this seat, and that was measured
before any of this was written down:

- The 227k arm64 Unreal patch ships `OpenGLDrv.so` and `XOpenGLDrv.so` and
  nothing else. Started stock, its log walks through
  `TryRenderDevice ini:Engine.Engine.GameRenderDevice`, OpenGLDrv dying on the
  undefined symbol `NvOptimusEnablement`, SDL answering
  `SDLDrv.Errors.Failed3D` and the engine stopping at
  `Assertion failed: RenDev [SDLViewport.cpp] [Line: 1068]` with a SIGSEGV;
  XOpenGLDrv answers `XOpenGL: No Window found!`. The stock install reached
  `LoadMap: Entry` and possessed `UPakFemaleOne`, so the data and the scripts
  were fine - only the renderer was dead.
- The 227k Linux engine reads `System/UnrealLinux.ini`, not the `System/Unreal.ini`
  the Windows one uses; the renderer matrix was re-run against the right file
  before any conclusion was drawn.
- The seat's filesystem carries no `libGL.so.1` at all, in any arch directory:
  only `libEGL.so`, `libGLESv2.so`, `libGLESv1_CM.so` and Vivante's `libGLSLC.so`.
  So `OpenGLDrv` has nothing to dlopen, and 227k's own `XOpenGLDrv` reaches a
  GLES 3.1 context (`Vivante GCNANOULTRA31_VIP2`, GLSL ES 3.10) and answers
  `XOpenGL: No Window found!` before it can draw anything either.
- 227k's shaders are written with interface blocks too, and that part did turn
  out to be fixable - on the 469f driver, which is the one this recipe runs:
  the Vivante GLSL ES 3.10 compiler answers `Unrecognizable interface block
  qualifier` for `out`/`in` blocks in the OES and in the EXT spelling, and
  `files/xgl-flatten.py` rewrites those blocks inside the driver at identical
  byte length. The second half of that verdict - "a 2.8 kB-per-stage `DrawTile`
  uniform block over GL ES 3.1's budget" - was not a compiler limit at all:
  the driver batches 1024 draw-call structs when the card reports a 65536
  uniform-block maximum, and Vivante's program linker then takes 33.7 s for
  the first link, which is what made it look impossible. See the renderer
  section below and `../ut99/PROOF.md`, where the clamp was scanned.
- 469f's `SoftDrv.so` cannot be carried over to the 227k engine: it needs `Render.so`,
  `Engine.so`, `Core.so` and `libSDL3.so.0` by soname, and the symbols it asks those
  for (`appPowdd`, `appSqrtd`, `FMemStack::GetThreadMem()`, `GMemThreaded`,
  `UObject::QueryInterface`, `UObject::AddRef`, `UObject::Release`, 469's
  `appFailAssert(char const *, int)` overload) are not in 227k's, and `GMemThreaded`
  plus the `UnGuardBlockTLS` guard are TLS/data relocations that must resolve at
  `dlopen`. 39 missing symbols in total, so the module dies before it can draw.
- SoftDrv being acceptable was settled with the owner on 14 Nov - a game that
  only works through SoftDrv is fine - and it is still packaged as the fallback
  here, but the shipped renderer is now XOpenGLDrv, so SoftDrv is not what
  runs by default any more.

So the engine is the 469 line, the only arm64 UE1 binary on this seat that ships
a renderer which draws on this card. Its `System/` is what the seat runs - `ut-bin`,
`XOpenGLDrv.so` flattened, `xgl-shim.so`, `SoftDrv.so`, `ALAudio.so`, SDL 3, OpenAL
Soft, and the `.u` packages - and the game is Gold's `Maps/`, `Textures/`, `Sounds/`
and `Music/`. The Unreal 1 classes 469 needs come from the `UnrealShare.u` and
`UnrealI.u` that ship inside 469: 469's linker SIGSEGVs on Gold's own 2000-era
packages, so those two are UT99's and Gold's `UPak.u` is not used at all (UT99
has no such package).

## What the recipe installs

| Half | Source | Size |
| --- | --- | --- |
| UT99 tree | `https://files.oldunreal.net/UT_GOTY_CD1.ISO`, sha256 `e184984c…74704f` | 649,633,792 B ISO; `System/` and the UT content under it |
| Engine | OldUnreal `v469f-rc6`, asset `OldUnreal-UTPatch469f-Linux-arm64.tar.bz2`, sha256 `56c09d3f…52ef46` | 75,147,582 B |
| Gold content | `https://files.oldunreal.net/UNREAL_GOLD.ISO`, sha256 `7e360d0c…42cbca` | 676,734,976 B ISO; its `MAPS/`, `MUSIC/`, `SOUNDS/`, `TEXTURES/` |
| Gold additions | OldUnreal `v227k_15`, asset `OldUnreal-UnrealPatch227k-Linux.tar.bz2`, sha256 `b04eba6d…3f7a1` | 131,414,620 B; only its `Maps/`, `Music/`, `Sounds/`, `Textures/` |
| Configuration | `files/UnrealTournament.ini` | XOpenGLDrv, 800x600 internal, SoftDrv as the commented fallback |
| Launcher | `files/unreal-gold` | one instance, wayland + alsa, system SDL by default, preloads the shim |
| Shader patch | `files/xgl-flatten.py` | the same patch the ut99 recipe runs, on the same driver |
| Limit shim | `files/xgl-shim.c` | compiled to `/gamedata/ugt/System/xgl-shim.so` |

The engine is the one binary both UE1 recipes ship: `/gamedata/ugt/System/ut-bin` at 214,424 B, an
aarch64 PIE, identical to the ut99 recipe's `/gamedata/ut/System/ut-bin`.

`do_extract_gamedata` puts the four together in a written order rather than in
bitbake's: the UT99 disc's `System/`, `Maps/`, `Music/`, `Sounds/`, `Textures/`
and `Help/ReadMe.htm` first (`bsdtar` from `libarchive-native`, whose ISO9660
reader keeps Rock Ridge names, and the Windows installer's `*.dll`, `*.exe`,
`*.bat`, `*.ico`, `*.bmp`, `*.cab` and `*.inf` inside those dirs are skipped),
then the 469 release over that with `tarfile` so its binaries and packages win
over the disc's 436-era ones, then the Gold CD's four data dirs over that, then
the 227k patch's data additions last - its `System/` is deliberately not taken,
since that is the 227 engine and the class layout 469 refuses.

Two details of the merge are load-bearing. The Gold CD's own top-level dirs are
uppercase on the disc (`MAPS/`, `MUSIC/`, `SOUNDS/`, `TEXTURES/`) while the ini
and the engine use `Maps/`, `Music/`, `Sounds/` and `Textures/`, so the merge
renames them. And where both CDs carry one package name the Gold CD's copy
replaces the UT99 one rather than sitting next to it as a second spelling -
matched case-insensitively, because the tree is later installed onto a partition
that may not be case-sensitive. This is how the tree the seat was proven with was
built: its `Textures/Castle1.utx` is the CD's 4,533,635-byte package, not the
177,545-byte UT99 one.

The last step of the task is the byte patch the campaign needs. Gold's travel and
restart URLs are Windows paths, so the eight bytes two-dots/backslash/`maps`/backslash
are rewritten in place to two-dots/slash/`Maps`/slash, which is the same length, so
no offset inside any package moves. Measured on the tree: one occurrence each in
`System/UMenu.u` and `System/UnrealShare.u`, and none in the `.unr` maps, which keep
their travel targets as plain relative names. With the patch, `Unreal.unr` travels to
`Vortex2.unr` on Linux; without it the campaign stops at the first travel.

## Installing on the seat

The tree is 882 MB, so it lives on `/gamedata` and not under `/usr`: the seat's
4.2 GB root filesystem has 69 MB free. Install it the way `ut99` is installed,
by expanding the deb's payload onto `/` (`dpkg-deb --fsys-tarfile … | tar x -C /`
- the package's own paths already start with `/gamedata/ugt`) and not with
`dpkg -i`, which would first copy a ~900 MB deb onto the root filesystem. The
pipe form is not decoration: the seat's own `dpkg-deb -x` refuses this payload
after 119 entries, the measurement is written up in `../ut99/PROOF.md`. Only
one big payload at a time fits: with `ut99`'s tree and this one installed, `/gamedata`
holds 2 of its 7.8 GB, and
`/gamedata/ug`, the stock 227k tree the seat tried Unreal Gold with first, is
815 MB more that nothing needs any more.

## How it runs

`unreal-gold` starts the game at Gold's own intro map (`Unreal.unr`); the first
screen is the flyby with `PRESS ESC TO BEGIN`.

```
unreal-gold                     # Gold's intro, 800x600 internal
UG_MAP=Vortex2.unr unreal-gold   # a named Gold map
unreal-gold Vortex2.unr          # same, as an argument
UG_RES=1920x1080 unreal-gold    # internal size, native to the panel
UG_RES=1280x720 unreal-gold     # what the seat used before the GPU round
XGL_SHIM_LOG=/tmp/ugt.log unreal-gold  # link timings + one line per frame
```

The launcher holds one instance: `flock /tmp/unreal-gold-<uid>.lock`, plus a
process guard that reads `ps -e -o args` (the seat's busybox has no `pgrep`, and
the tree's `ut-bin` is a symlink to `ut-bin-arm64`, so the process is named after
the target). Two UE1 processes on this seat played music and other players'
sounds while the player's own weapon and footsteps went silent. It also writes
the internal size into `[SDLDrv.SDLClient]` before the engine starts, because a
viewport change after the first frame crashes the engine in
`USDLViewport::Repaint`.

To open a Gold map from inside a running game, use the console: press `~` and
type `open Vortex2.unr`. That is the reliable route - see the note below about
what UT99's menu can and cannot start.

## What was measured on the seat

The hybrid draws, with audio and mouselook, at SoftDrv, at 800x600 internal,
inside a 1920x1080 window, and the log says so in the same run. That was the
renderer of the first rounds; the GPU round below supersedes it as the shipped
configuration. Its own log line for it:

```
Bound to SoftDrv.so
SDLDrv: Set physical window size to 1920 x 1080 px - Internal resolution is 800 x 600 px
LoadMap: Unreal.unr?Name=Player?Class=Botpack.TMale2?team=255?...
Browse: Vortex2.unr?...
LoadMap: Vortex2.unr?Name=Player?Class=Botpack.TMale2?team=255?...
```

Screenshots and their measurements (`tools/shotstat.py` over the pulled shots):

| Shot | What it shows | Measurement |
| --- | --- | --- |
| 10:07 `vortex2-live.png` | `Vortex2.unr` from the console, HUD `+12`, `Translator` message, the level's own geometry | 39,105 distinct colours, 1,466,285 of 2,073,600 pixels non-black, 14 brightness jumps across the middle row, md5 `8e47ba10…d5f3d9` |
| 10:03 `live1.png` | Gold's intro flyby with `PRESS ESC TO BEGIN`, the Epic / Digital Extremes / GT logos | 46,473 distinct colours, 1,728,818 of 2,073,600 non-black |
| 09:56:30 / 09:56:41 | `Unreal.unr` travelling into `Vortex2.unr` | 25,680 and 20,889 distinct colours, 2,028,277 and 2,050,529 of 2,073,600 non-black |
| 12:19:14-12:19:41, 2026-11-15 re-verify | the launcher default: `Bluff.unr?game=DeathMatchUnrealI`, botmatch, four shots | 2,345-21,453 distinct colours, 2,041,258-2,073,600 non-black |

The pairs of that 2026-11-15 round: the idle pair answers 99.2 % of pixels
differing by more than 1 - expected, because a botmatch on Bluff has the bots
fighting and their flashes lighting the arena; one shot catches a white muzzle
flash of 11,557 pixels at `(254,254,255)` on top. Pair 1 vs 3 returns 60.6 %
identical with only 4/1920 columns of mean luminance moved, the same view with
the fight still alive in it, and the sweep pairs answer 98.8-99.2 % of pixels
differing. The console named the class (`LoadMap: Bluff.unr?...?game=DeathMatchUnrealI`)
and repeated the audio line as this round saw it: `ALAudio: We are using OpenAL
device: OpenAL Soft (ALSA Default)`, `ALAudio: Version 1.1 ALSOFT 1.24.3 found`.

The proof run also walked the console (`~`), typed `open Vortex2.unr`, moved the
mouse (`ydotool`) and left the audio at the seat's 48 kHz ALSA pin; the owner
confirmed music and controls by eye on the seat.

Resolutions, measured rather than chosen by rule: 800x600 internal is what the
owner prefers and is what the shipped ini sets; 1920x1080 internal draws with no
weston scaling, 1280x720 and 960x540 draw as well but looked worse on this panel,
and no size may be asked for after the first frame.

## The GPU renderer on this tree, 15 Dec 2026

The same flattened driver and the same clamp the ut99 package ships, run against
the Gold tree with the campaign's own intro map. Environment as the launcher
will set it (system SDL 3.5.0, `LD_PRELOAD` of `System/xgl-shim.so`,
`XGL_MAX_UNIFORM_BLOCK_SIZE=4096`), driver as `do_compile` writes it:

```
Unreal engine initialized
Log: Bound to XOpenGLDrv.so
XOpenGL: GL_RENDERER   : Vivante GCNANOULTRA31_VIP2
XOpenGL: GL_VERSION    : OpenGL ES 3.1 V6.4.21.1.1058597
XOpenGL: GL_ARB_cull_distance / GL_EXT_clip_cull_distance not found.
Init: Startup time: 6.606543 seconds.
Init: Entering main loop.
```

| Measure | Value |
| --- | --- |
| Presented frames | 1,245 `SDL_GL_SwapWindow` calls, first at 9.917 s, last at 69.199 s: 1,244 gaps over 59.28 s = 21.0 fps at 800x600 internal |
| Shader links | 34 programs, every one between 0.1 and 0.6 s at the 4096 clamp |
| Screenshots | 2,631,294 B md5 `e47e8ae253f44071753af768790e8e38` at 36 s and 2,478,330 B md5 `8d8512a870bc7169a3d005768811a933` at 68 s, both full-panel game frames, not the 184,456 B desktop |
| Shutdown | `Exiting.` after the run's timeout, with the `UTexture::Lock` GP fault only after `appRequestExit`, so it is a shutdown artefact and not a play-time fault |

What that does not settle: no SoftDrv frame count exists for this tree. The
SoftDrv rounds above measured CPU, not presented frames, and the nearest software
number anywhere in these two recipes is the UT99 tree's 199 frames in 18.6 s at
1920x1080, a different tree at a different size, so it is a comparison in kind
and not a divisor. The GPU path's 21.0 fps at 800x600 on Gold therefore stands
alone, CPU still about one core. `stat fps` from the engine's own console is
still not read on this tree, and this round was hand-driven rather than started
by `/usr/bin/unreal-gold`: the launcher run is the one open item in the TODO
below.

## The front-end, which is why ESC shows UT99

Pressing ESC shows UT99's Game menu with UT99's title plate, and that is
expected rather than a bug: the engine is 469, and the menu is a package of the
engine's. Gold's own `UMenu.u` was tried in the hybrid tree rather than assumed
dead: with the 227k package in place of UT99's, the 469 engine does not get a
menu at all, it dies on the class set the 227 packages want, 30 lines of load
errors that name `UWindow.UWindowComboBoxControl`, `UWindow.UWindowSmallRestart
Button`, `Engine.ObjectShadow`, `UnrealShare.UnrealUserManager` and
`Engine.GameInfo.SavedGameInfo` among others. Every one of those classes exists
in the 227 class layout and not in 469's, so the front-end would need the whole
227 package set, which is the linker failure already recorded above. The seat
therefore runs UT99's menu - whose own `UMenu.u` carries one Windows travel
path, which is what the byte patch fixes.

What the UT99 menu can and cannot start, as measured:

- Its `New` / botmatch dialog does start Gold maps: the run that clicked through
  it logged `Browse: DKNightOp.unr?Game=UnrealI.DarkMatch`, `Game class is
  'DarkMatch'`, `Login: Player`, and the map loaded. The preview pane in that
  dialog is black because `DKNightOp` has no `LevelSummary` and no
  `Screenshot` texture on the CD (`Failed to load 'Texture DKNightOp.Screenshot'`
  and the `LevelSummary` line next to it), which is what makes a working start
  look like a failure.
- The dialog's map list is UT99's list of game types, so a Gold single-player
  map started through it runs as a deathmatch with the UT classes rather than
  as the campaign. The campaign route is the console (`open <map>`) or
  `UG_MAP`, which take the map's own game information.
- `Load Game` lists nine empty slots plus a `Restart <map>` line: the hybrid
  tree carries Gold's save games in `Save/`, so what is offered is Gold's.
- The benign line `Load error: Class UnrealI.ASMDAmmo was replaced with
  UnrealShare.ASMDAmmo` is UT's package set answering for Gold's, and the level
  loads with it.

## 640x360 fullscreen, GPU and CPU side by side, 15 Dec 2026

`unrealgold` with nothing set but the map, argv as the process table shows it:

    ./System/ut-bin Unreal.unr -log

the three lines that decide what is drawn, from the run's own stdout:

    Bound to XOpenGLDrv.so
    XOpenGL::SetRes 640x360 - Fullscreen 1
    SDLDrv: ResizeWindow(640, 360) succeeded

so the internal size is 640x360 and SDL sizes the window to the desktop rather
than leaving a small window for weston to place, which is the difference between
"fills the panel" and "sits in the middle of it". Frames counted from the shim's
log (`XGL_SHIM_LOG=/tmp/gold-live.log`, one `FRAME kind=swap` per presented frame):

    2494 frames in 100 s           = 24.9 fps

thermal zones were read every 10 s from `/sys/class/thermal/thermal_zone{0,1}/temp`
(millis), and the run was stopped at the ceiling rather than let to die:

    at 100 s: 60474 / 61940        = 60.5 C / 61.9 C

the same ceiling every earlier GPU run died at, near 62 C, at sizes from 1920x1080
(1-3 min) and 800x600 (~2 min on the loaded DM-Agony map) to 640x480 (22.7 min).

The CPU comparison, and how it was mistaken for the GPU once. A gold run whose
stdout is:

    Bound to SoftDrv.so
    SDLDrv: ResizeWindow(640, 480) succeeded

has no `XOpenGLDrv` line at all: it is SoftDrv, and it drew around 10 fps in the
same window. It happened because a menu test had rewritten the ini's three
renderer lines to `SoftDrv.SoftwareRenderDevice` and left them there; the ini
was set back to `XOpenGLDrv.XOpenGLRenderDevice` in the same pass. The launcher
now carries `UG_SOFT=1` for that choice, so the ini does not have to be edited
by hand and one run cannot poison the next one's renderer.

The windowed look, measured at the same moment, from a SoftDrv run with
`StartupFullscreen=False`:

    SDLDrv: ResizeViewport: 640 x 480 Pixels - RequestFullscreen 0 - IsFullscreen 0 - This is a resize request

`ResizeViewport`, not `ResizeWindow`: the window really is 640x480 then, and
weston composites it 1:1, which is why the scale looked right and the picture
looked small.

## Why ESC still shows the engine's menu, from both trees, 15 Dec 2026

Two runs with no map argument, one per tree, SoftDrv so no board was at risk,
argv `./System/ut-bin -log`, 26 s each, and the lines that say whose content and
whose chrome the menu carries:

    gold  InitGame: ?Name=Player?Class=UnrealShare.FemaleOne?team=255?skin=?Face=?Voice=BotPack.VoiceMaleTwo
    gold  StartMusic Uttitle Unreal Tournament Title Music
    ut99  InitGame: ?Name=Player?Class=Botpack.TMale2?team=255?skin=SoldierSkins.sldr?Face=SoldierSkins.Brock
    ut99  StartMusic Uttitle Unreal Tournament Title Music

Same title music in both trees, different pawn: the content comes from the tree
and the ini, the chrome and the music come from 469's own packages and from the
`Music/` copied from the UT99 CD, which both trees use. The keys the shipped
gold ini now carries, and what they replace:

| ini key | shipped value | the GOTY value it replaces |
| --- | --- | --- |
| `[Engine.Engine] DefaultGame` | `UnrealShare.SinglePlayer` | `Botpack.DeathMatchPlus` |
| `[Engine.Engine] DefaultServerGame` | `UnrealShare.SinglePlayer` | `Botpack.DeathMatchPlus` |
| `[UMenu.UMenuMenuBar] GameUMenuDefault` | `UMenu.UMenuGameMenu` | `UTMenu.UTGameMenu` |
| `[UMenu.UMenuMenuBar] MultiplayerUMenuDefault` | `UMenu.UMenuMultiplayerMenu` | `UTMenu.UTMultiplayerMenu` |
| `[UMenu.UMenuMenuBar] OptionsUMenuDefault` | `UMenu.UMenuOptionsMenu` | `UTMenu.UTOptionsMenu` |
| `[URL] Map` | `Unreal.unr` | `Index.unr`, which exists in no tree |

`UnrealShare.SinglePlayer` is real in the tree: `strings System/UnrealShare.u`
answers `class SinglePlayer extends UnrealGameInfo`, next to `class DeathMatchGame
extends UnrealGameInfo`, and Gold's own menu classes are also visible there -
`class UnrealMenu extends Menu;`, `UnrealMainMenu`, `UnrealGameMenu extends
UnrealLongMenu` - but they belong to the older `Menu` system the 469 binary
does not drive, and the 469 binary names no console for it either. UMenu's own
New Game window builds its map list from the filesystem (`LoadMapList`,
`UMenuMapListWindow` in `UMenu.u`), so Gold's own `Maps/` is what the dialog
lists. One script error is logged in that window and is not fatal:

    UMenuNewGameClientWindow Transient.UMenuNewGameClientWindow0 (Function UMenu.UMenuNewGameClientWindow.SkillChanged:0006) Accessed None 'SkillLabel'

## Artefacts of this round

| File | Bytes | md5 |
| --- | --- | --- |
| `ut99_469f-r0.01_arm64.deb` | 380,376,508 | `45e5c30ef577a79bc535d6e367026215` |
| `unreal-gold_1.0-r0.01_arm64.deb` | 575,568,400 | `0b0b7c8b12bb3535d06e6eded5aa9a0e` |
| `usr/bin/ut99` in both payloads | 10,847 | `3eab85e36f283f4ca220f5391dd2657b` |
| `usr/bin/unrealgold` in both payloads | 10,400 | `b6720853b9ac7a359344f25e4abee2e2` |

## TODO

- [ ] **`stat fps` still not read.** The GPU path on this tree measured 21.0
      fps by counting `SDL_GL_SwapWindow` calls at 800x600 internal; the only
      SoftDrv frame count in either recipe is the UT99 tree's 199 in 18.6 s at
      1920x1080, a different tree at a different size, so this number has no
      software partner of its own. Put `stat fps` on the console before the
      shot, and record 800x600, 1280x720 and 1920x1080 against RSS and CPU, so
      the shipped default can be argued from numbers as well as from how the
      panel looked.
- [ ] **No run through `/usr/bin/unreal-gold` yet.** Every number above was
      produced with a hand-set environment (flattened driver, clamp, system
      SDL). The launcher now sets exactly those defaults, so one run of it on
      the seat closes the loop and is the measurement to quote.
- [ ] **Single-player from the menu is UT99's shape, not Gold's.** The menu is
      469's, so `New` gives a botmatch, not the campaign with a difficulty
      choice. A `+igame UnrealI.UnrealGameInfo`-style start or a small ini/User
      Settings preset that makes the campaign route reachable from the dialog
      without the console would take the console out of the owner's way. Not
      attempted yet, and the console works today.
- [ ] **Save games and the preference directory.** The hybrid shares `~/.utpg`
      with `ut99`: logs, crash files, `Cache/` and save games of the two games
      sit in the same directory, and `~/.utpg/System/UnrealTournament.ini`
      shadows the tree's own when the engine writes it. A per-game `HOME` or a
      copied preference tree in the launcher would separate them, and until then
      a second `ut-bin` process is refused by the launcher on purpose.
- [ ] **`/gamedata` is not yet part of the image.** There is no fstab entry or
      prepared image in `layers/meta-watermelon-wine` (OS layer) for the
      partition, so the mount today is whatever the seat happens to have. Until
      that regime exists, nothing here is reproducible across a reflash, and the
      partition's size needs a note next to `SDCARD_SIZE`.
- [ ] **`/gamedata/ug`, the stock 227k tree, is dead weight.** It is 815 MB, it
      was only ever the renderer test, and removing it is what makes a third
      payload possible on the seat at all. Kept for now because it is the tree
      the failure notes were written from.
- [ ] **Registered Unreal content stays out.** Nothing here beyond the Gold CD
      (the 1998 campaign plus the 227 patch's additions) is in the payload; the
      community map packs OldUnreal offers are free content and could be a
      separate payload on top of this tree.
- [ ] **UT2004 stays out of scope**, and its reason is already settled: the 3374
      arm64 patch carries only `OpenGLDrv.so` and `SDLDrv.so`, so it has the
      same renderer death this tree works around. It gets no recipe.
