# unreal-gold - Unreal / Unreal Gold: how the seat loads it and opens it

## What this package installs

    /gamedata/ugt             Gold's 1998 campaign (Maps/, Textures/, Sounds/,
                              Music/) under OldUnreal's 469f arm64 engine in
                              System/ - 882 MB
    /gamedata/ugt/System/ut-bin   the engine: the same aarch64 PIE the ut99 recipe ships
    /gamedata/ugt/System/xgl-shim.so  the clamp the launcher preloads for XOpenGLDrv
    /usr/bin/unrealgold       the launcher, and the only command name

It is a hybrid on purpose: Gold's own engine cannot draw here at all, so the
content is Gold's and the binary is OldUnreal's 469f Unreal Tournament build,
the only UE1 binary on this seat with a renderer that draws on this card. That
renderer is `XOpenGLDrv` - the GPU path, made to work here by two fixes the
package carries - and the menu's window skin being 469's rather than Gold's own
is a settled consequence of the same fact, not a bug: what the menu *offers* is
Unreal's, what it *looks* like is the engine's.

## How to load it on the seat

Same relay as the other packages (build host → local → seat), and unpacked onto
the `/gamedata` mount rather than installed with `dpkg -i`, because the tree is
882 MB and the seat's 4.2 GB root filesystem has 69 MB free:

    dpkg-deb --fsys-tarfile unreal-gold_1.0-r0.01.deb | tar x -C /
    chown -R weston:weston /gamedata/ugt

The pipe form is what works: the seat's own `dpkg-deb -x` gives up on a package
this size (`lzma error: compressed data is corrupt`), so expand the payload
where it is large enough to and copy the tree across, or stream it as above
from a shell that can.

The `chown` is what makes it playable: the engine writes logs, `Cache/` and its
save games into the tree, so weston rather than root has to own it.

## How to run it

    unrealgold                       # the game's own intro map, Unreal.unr
    unrealgold Vortex2.unr           # the first playable map, not the flyby
    unrealgold NyLeve.unr            # any map in Maps/, as the first argument

    UG_DIR=/gamedata/ugt      # the hybrid tree
    UG_MAP=<map URL>          # default Unreal.unr, the intro flyby
    UG_RES=640x360            # internal render size, WxH
    UG_SOFT=1                 # draw on the CPU instead, SoftDrv
    UG_ARGS=...               # extra engine arguments
    UG_SYSTEM_SDL3=0          # put the engine's bundled SDL 3.4.10 back
    XGL_MAX_UNIFORM_BLOCK_SIZE=4096  # the size the shim reports to the driver
    XGL_SHIM_LOG=/tmp/ugt.log # optional: link timings, one line per frame

The seat's serial console logs in as root, and root cannot open weston's Wayland
socket, so `unrealgold` typed there re-execs itself under `runuser -u weston`
before anything else runs; run it from an SSH shell you already own and it stays
as you are.

`unrealgold` takes the map URL as its first argument, so `Unreal.unr` - the flyby
that travels to `Vortex2.unr` once the campaign's Windows travel paths are rewritten,
which the recipe does - is the default, and `Vortex2.unr` is the map the player
actually moves in.

`UG_RES` is what the renderer draws at, and with the ini's `StartupFullscreen=True`
SDL sizes the window to the desktop itself, so the 3D covers the panel: the log says
`XOpenGL::SetRes 640x360 - Fullscreen 1` and `SDLDrv: ResizeWindow(640, 360) succeeded`.
640x360 is the panel's own shape at a small pixel count, which is what makes the view
look correctly scaled; a 4:3 size such as 640x480 is stretched sideways into the 16:9
panel and reads as zoomed in. The other look is measured too: with `StartupFullscreen=False`
SDL answers `ResizeViewport: 640 x 480 Pixels - RequestFullscreen 0` and weston composites
a real 640x480 window - crisp and correctly scaled, but small and in the middle of the
screen. The size is rewritten in `System/UnrealTournament.ini` before the engine starts and
never at runtime, because a viewport change after the first frame crashes it in
`USDLViewport::Repaint`.

GPU or CPU, and what each costs: `UG_SOFT=1 unrealgold` picks SoftDrv, which never
freezes and draws about 10 fps. The GPU path draws about 25 fps at 640x360 and reaches
60.5/61.9 C inside 100 s, and at every size measured the board died at about 62 C on
the two thermal zones - 1920x1080 within three minutes, 800x600 about two minutes in on
a loaded map, 640x480 22.7 minutes - while the card's `VideoMemory` records and `CmaFree`
stayed flat, so nothing leaks. Play knowing the board may need a power cycle.

One instance at a time: `flock /tmp/unrealgold-<uid>.lock` plus a `ps -e -o args`
guard for a `ut-bin` started some other way (the seat's busybox has no `pgrep`, and
the tree's `ut-bin` is a symlink executed by name, so the process shows as
`./System/ut-bin` rather than `ut-bin-arm64` - match it on `System/ut-bin`). With
two UE1 processes on this seat the player's own weapon and footstep sounds went
silent.

## The main menu, and what is Unreal's

Press ESC in a running game. The ini now points the menu at Unreal rather than
Unreal Tournament: `[Engine.Engine]` carries `DefaultGame=UnrealShare.SinglePlayer`
instead of the GOTY's `Botpack.DeathMatchPlus`, the menu bar's items are `UMenu`'s
own (`UMenu.UMenuGameMenu`, `UMenuMultiplayerMenu`, `UMenuOptionsMenu`) rather than
the UT ladder with its CTF and Assault rules, and `[URL] Map=Unreal.unr` is the map
`New Game` browses. Inside a Gold map the engine's own log shows the campaign's pawn,
`Class=UnrealShare.FemaleOne`, against `Botpack.TMale2` on the UT99 tree.

What cannot be Gold's own: the window skin and the `Uttitle` title music are baked
into 469's `UMenu.u`/`UTMenu.u`, the only menu packages the 469 linker accepts -
swapping Gold's own menu package in answers with 30 lines of load errors naming
`UWindow.UWindowComboBoxControl`, `Engine.ObjectShadow` and
`UnrealShare.UnrealUserManager`, and Gold's own `UnrealMainMenu`/`UnrealGameMenu`
classes belong to the older `Menu` system the 469 binary no longer drives. The
`Music/` of both trees comes from the UT99 CD, which is why the title and menu music
sound like Unreal Tournament in both games.

## Licence

Epic's Terms of Service, pinned as
`LicenseRef-Epic-Games-Unreal-ToS` out of the 469f tarball's `LICENSE.md`.
Gold's data is Epic's, the CD is the seat owner's own, and nothing here is
under a free licence or redistributed.

## Measured

The pins, the sizes and checksums of the four fetched halves, the measured rounds
and the renderer failures are in [PROOF.md](PROOF.md), whose `TODO` section at
the bottom is what is still open here.
