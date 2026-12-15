# ut99 - known issues and open work

Everything here was seen on the seat. The renderer is the one item the recipe
now fixes, and it says how; everything else below is still open, and the
recipe ships what draws.

## Renderer

- **XOpenGLDrv now draws, and the two blockers were both in the driver's
  own numbers.** The interface-block story is closed: Vivante's GLSL ES 3.10
  has no interface blocks in either spelling ("Unrecognizable interface block
  qualifier", and `GL_EXT_shader_io_blocks` "is not provided by this compiler"),
  and `xgl-flatten.py` fixes it inside the shipped `.so` at identical byte
  length, so contrary to the earlier note in this file a patched binary is
  enough and no upstream rewrite is needed. What that first round mistook for
  a shader-compiler limit was the linker: with the card's own
  `GL_MAX_UNIFORM_BLOCK_SIZE` of 65536 the driver batched 1024 DrawTile structs
  into one 114,688-byte program block and `libVSC.so` spent 33.7 s on the first
  link, 72.6 s over the set. Reported as 4096 the block is 36 structs deep and
  every link costs 0.1-0.2 s. Still open here: the clamp is a number the driver
  is *told*, so a newer 469 tarball with a different `DRAWTILE_SIZE` needs the
  clamp scanned again (the 1024/2048/4096/8192/16384/32768 table is in PROOF.md),
  and the flatten script's pinned hashes must be re-taken by hand if the tarball
  changes - that is do_compile failing loudly, which is the intent.
- **The GPU path's fps in a real match is still not measured.** The frame
  numbers in PROOF.md are presented frames at the swap: 717 in 34.2 s at 4096
  in the clamp scan, 2,625 in 86.6 s in the shipped-launcher run, whose map
  failed to load so what played was the `CityIntro.unr` flyby. Neither number
  is a bot match, and nobody has read the engine's own `stat fps` for either
  render device. Do the same-map comparison on a map that loads
  (`CTF-Orbital.unr` is intact) with both `GameRenderDevice` settings, one
  run at a time, and read `stat fps` plus the swap counter together.
- **The seat has never run the shipped `unreal-gold` launcher on the GPU.**
  The Gold numbers in that recipe's PROOF.md came from hand-set environments
  (flattened driver, clamp, system SDL), not from the launcher the package
  installs. One run through `/usr/bin/unreal-gold` with screenshots closes it.
- **VulkanDrv finds no usable device.** The engine prints
  `No Vulkan device found supports the minimum requirements`; the seat's ICD
  exists but does not meet what the driver asks for, and the driver's own
  device report names `samplerAnisotropy` and `multiDrawIndirect`, which this
  card does not offer. Worth re-checking after a newer 469, but nothing in the
  recipe can fix it, so UT99's Vulkan path stays out of the layer.
- **OpenGLDrv needs `libGL.so.1`, and the seat's blob does not ship one.** A
  filesystem-wide search on the seat finds only `libEGL.so*`,
  `libGLESv2.so*` and `libGLESv1_CM.so*` (`/vendor/lib/libGLESv2.so.2.0.0`,
  plus `libGLSLC.so`, Vivante's offline shader compiler): no desktop-GL object
  in any arch directory and no Mesa. So the classic `OpenGLDrv` renderer has
  nothing to dlopen, and this is why the 227k Unreal patch and the 3374 UT2004
  patch have no recipe at all: their `SystemARM64/` carries `OpenGLDrv.so` and
  `XOpenGLDrv.so` only, so neither has a renderer that could draw here. UT2004
  additionally has no room for its tree on `/gamedata`. A GL-on-GLES shim is an
  OS-layer project, not a game recipe, and would have to cover UE1's fixed-function
  calls as well.
- **The bundled SDL 3.4.10 cannot initialise EGL** (`SDL_GL_LoadLibrary` / EGL
  failure), and the launcher now ships the switch the other way round: the
  seat's SDL 3.5.0 is default, `UT99_SYSTEM_SDL3=0` / `UG_SYSTEM_SDL3=0` selects
  the bundled one, where only SoftDrv draws. That means the seat's SDL is a
  runtime dependency of the GPU path; if a future image ships a newer SDL,
  re-test both.
- **The 469f `SoftDrv.so` does not link into the 227k engine**, which is what
  rules out carrying the renderer across to Unreal Gold rather than leaving it
  untried. `SoftDrv.so` needs `Render.so`, `Engine.so`, `Core.so` and
  `libSDL3.so.0` by soname, and 227k ships all four, but the symbols it asks
  those for are 469's own. Diffing `readelf -sW` over both tarballs on the
  build host, the set 469f's `Render.so`/`Engine.so`/`Core.so` export and
  227k's do not is: `appPowdd`, `appSqrtd`, `FMemStack::GetThreadMem()`,
  `GMemThreaded`, `UObject::QueryInterface(FOGuid &, void **)`,
  `UObject::AddRef()`, `UObject::Release()` and 469's
  `appFailAssert(char const *, int)` overload, for which 227k only has the
  two-int and the float variants. `GMemThreaded` and the `UnGuardBlockTLS`
  guard are data and TLS relocations, so they must resolve at `dlopen` rather
  than lazily: the module fails to load before it can draw anything. The two
  patch series are different codebases - 469 for UT99, 227k for Unreal - and
  nothing a recipe does can bridge that.


## Video and compositor

- **Is the GPU frame the panel shows moving?** The shipped-launcher run
  screenshotted at 25 s and 55 s gave byte-identical PNGs (`f22b9a89cb5f371851e1a92827282aa5`,
  1,828,210 B) while the shim counted ~2,600 swaps between them, and the 75 s
  capture differs by only 20 B. The Gold run's two captures 30 s apart do differ,
  so the capture path is not frozen and the question is about what this run drew:
  a still point of the `CityIntro.unr` flyby, or one frame re-presented. Three
  captures 5 s apart with their md5s side by side settles it, and a player would
  notice either way, so this is the first thing to measure on the GPU path.
- **No runtime resolution or fullscreen change.** Asking the engine to change
  size or `RequestFullscreen` after the first frame segfaults in
  `USDLViewport::Repaint` (called from `USDLClient::Tick`). The engine must be
  started at its final size, which is why the ini and the launcher both say
  1920x1080 and fullscreen is done by weston (Ctrl+Shift+F), not by UT. Any
  in-game video-options change is a crash; that is worth a bug report with the
  seat's backtrace.
- **fps: presented frames are measured, the engine's own counter is not.** The
  GPU path drew 717 frames in 34.2 s in the 4096 clamp scan and 2,625 in 86.6 s
  in the shipped-launcher run, both at native 1920x1080; SoftDrv drew 199 in 18.6
  s at that same size, 10.7 fps. Both sit near one core of CPU, so what the GPU
  path buys is the frame rate, not a cheaper CPU. What is
  still missing is `stat fps` from the engine's own console for either device,
  and a same-map run: the launcher's default map is this seat's broken
  `DM-Deck16][.unr` copy, so both runs above played the intro flyby instead of a
  match. Sample `stat fps` on `CTF-Orbital.unr` with both `GameRenderDevice`
  settings, one run at a time, with RSS and CPU read the way the other games
  were measured.
- **The clamp is tuned on a flyby, not on a match.** Every number above comes
  from a run that loads a handful of shader programs. A bot match on
  `CTF-Orbital.unr` pulls in more programs and more geometry, so the 4096
  choice has to be re-checked there; if the match-time link cost or the
  batching shape changes, the clamp may want a different value, and the scan
  is cheap enough to redo.
- **Keyboard focus after launch.** Weston gives keyboard focus to the window
  under the pointer, and the game's console/fullscreen keys are swallowed
  until the game window is clicked. The launcher cannot force focus; the
  workaround is to click inside the game once, then Ctrl+Shift+F. Worth
  testing whether a weston activation request from the launcher helps on this
  weston 13 build.
- **`weston-screenshooter` ignores its argument.** weston 13.0.1's client writes
  `wayland-screenshot-<date>.png` (via `file_create_dated`) into
  `$XDG_PICTURES_DIR`, or into its own current directory when that variable is
  unset, and it needs the capture protocol, i.e. weston started with `--debug`.
  Set `XDG_PICTURES_DIR` to a directory on `/gamedata` when taking a proof, and
  read the shots back by name; `XDG_RUNTIME_DIR=/home/weston` and
  `WAYLAND_DISPLAY=wayland-1` are also needed from an ssh shell.

## Audio

- **The 48 kHz pin is not in the OS layer yet.** `/etc/asound.conf` on the seat
  was replaced by hand (backup `/tmp/asound.conf.orig`): the STM32MP25
  I2S-to-HDMI sink is clocked for the 48 kHz family only, and a 44.1 kHz
  source plays roughly 2.6 times too fast. The fix belongs in
  `meta-watermelon-wine` (an `alsa-state`/`asound.conf` bbappend), not in this
  recipe, and has to survive a rootfs rebuild. Until then a reflash loses it.
  Confirmed on the seat after the UT99 round: with the pin in place, Doom,
  Heretic and Hexen also play their sound effects and music correctly, so this
  one OS-layer change is the fix for all four games' audio.
- **The ini still says 44100.** `ALAudio` notices the sink and falls back
  (`Can't set OutputRate of 44100, using system (OS) defaults of 48000`), which
  is why the game sounds right. If the ini is ever switched to 48000, re-check
  music pitch and the voice/announcer rate; the 44100 setting is kept because
  it is the one that was played.
- **One instance only.** Two `ut-bin` processes on this seat silenced the
  player's own weapon and footsteps while the rest of the audio kept working;
  a clean single instance restored them. The launcher's `flock` plus `pgrep`
  guard is the fix. Do not remove it when testing a second configuration - run
  the configurations one after the other.
- **PipeWire vs OpenAL Soft.** The seat uses OpenAL Soft straight onto ALSA
  today. If PipeWire ever lands on the seat, re-test the sink rate and HRTF
  (the engine autodetects HRTF and disables it when no headphones are found);
  the fallback above is ALSA-specific.

## Packaging and the seat

- **`/gamedata` is hand-made.** The partition was created on the seat by hand
  (`sfdisk`, `mkfs.ext4 -L gamedata`, fstab mount) because the rootfs cannot
  hold the game. The OS layer needs a proper gamedata image/flash step and a
  documented `SDCARD_SIZE` that accounts for it, or the next flash loses
  `/gamedata` and every tree on it.
- **The deb is extracted, not installed, and this deb cannot be extracted with
  `dpkg-deb -x` on the seat at all.** `dpkg -i` would copy the 380 MB deb into
  `/var/cache/apt` on the 4.2 GB rootfs (224 MB free). The seat's dpkg `1.22.0-dirty`
  also fails on the 380 MB `data.tar.xz` itself: `-I` and `-f` answer, `-c` and
  `-x` stop after 119 entries with `lzma error: compressed data is corrupt` plus
  `tar: Unexpected EOF in archive`, while the same bytes taken out of the deb
  `xz -t` and `tar x` fine on the same machine, and the build host's dpkg `1.22.6`
  lists all 2,260 entries. The app debs up to 97 MB do extract. The README's
  install command is therefore the `ar` member pulled out with `tail`/`head` and
  piped through `xz` and `tar`. Root cause is still open: worth re-testing once
  the seat's dpkg is rebuilt from a newer dpkg version, and until it is
  understood, keep the hand command as the install path for UE1-sized trees.
  If a future image mounts `/gamedata` at build time, make sure `IMAGE_INSTALL`
  does not try to bake the 690 MB tree into the rootfs image.
- **Ownership after install.** The package owns the tree as `root:root`; the
  seat's user has to own it to write `UnrealTournament.ini`, `User.ini`,
  `Cache/` and saves. Today this is a manual `chown -R weston:weston
  /gamedata/ut` from the README. A small `ut99-own` helper or an installer
  step that knows the seat's user would remove the papercut; a package
  postinst must not guess a user name in general.
- **469f is a release candidate.** The recipe pins `v469f-rc6`; take later
  469 builds when they appear, re-run the renderer table above, and re-check
  whether XOpenGLDrv's GLES shader or VulkanDrv's device gate changed. The
  engine is prebuilt, so a new tarball is a checksum change and a rebuild.
- **`UT99_ARGS` is word-split on purpose.** It cannot carry an argument with a
  space; nothing UT takes needs one today, but a map URL with a space would.
- **Non-ASCII and case.** Some CD files use mixed case and long names; the
  package preserves them and the engine's relative paths are case-insensitive
  on this filesystem only by luck. Do not "tidy" the tree.
