# OpenNOWLite - pins, measured rounds and the design record

Detail file for `recipes-games/opennowlite/opennowlite_git.bb`, beside its
`README.md`. It keeps what the recipe pins, the record of every round that
rebuilt or re-measured this client, the design notes that name why each switch
looks the way it does, and the failure modes that were measured on the seat.

This branch builds `opennowlite 1.0.6+release+git${SRCPV}` with `PKGR = "r2.18"`
from the same upstream pin as the `opennow` recipe - the release tag `v1.0.6` =
, the tip of `refs/heads/main` - with
this recipe's own one-patch delta applied on top of the fetched tree, the pin
`v1.0.5` = being the one the `r2.13`..`r2.17` rounds below built at. It
supersedes the vendored-source `1.0.5+release-r2.12` deb the
seat carries today and the `v1.0.4` pin
 behind it; the older pins
(`1.0.4+nightly.1515.1` and the rounds up to `r2.12`) are
recorded below as history. The rounds that changed this client carry their
numbers in the shared running log in `../opennow/PROOF.md`: the vendoring round
is item 67, the two native games beside this layer are item 66 and the pin move
is item 69, and the quote numbering in the text below resolves against that
log.

## The pins this recipe carries

```
git://github.com/OpenCloudGaming/OpenNOW.git;protocol=https;branch=main
pin "the pinned commit" (refs/tags/v1.0.5 == refs/heads/main)
patch   0001-hand-encoded-media-to-the-host.patch   applied at do_patch over the fetched tree
, 21 kB
file opennow-lite.c 210 kB (rev 3:
        --search-game-id's name->id read plus CORE_READ_MAX raised, and the two
        usage/log-line edits that came with it; rev 2 was 190 kB check
         and rev 1.2 MB check
, both quoted below)
file opennowlite-launch.sh 830 B
LICENSE MIT, LIC_FILES_CHKSUM file://${COMMON_LICENSE_DIR}/MIT
PV 1.0.5+release+git${SRCPV}    PKGR r2.14    S ${WORKDIR}/git
```

The tree this recipe builds is the fetched upstream one with one patch: the
`native/opennow-streamer` subtree at this pin is what the recipe drives, and
that subtree is byte-identical on the two release tags, which is what let the
`v1.0.4` round's whole record move to the `v1.0.5` pin unchanged: diffing the
`opennow-streamer` subtree of the `v1.0.4` and `v1.0.5` release trees on the
build host answers with no differing file, so the v1.0.5 bump moves the version
string and nothing in the source.

The equivalence that makes the fetch honest, measured on the build host over a
bare clone at and the `pristine/`
and `patched/` checkouts the same round made, both under
`/home/ubuntu/scratch/opennow-src/`: `patch -p1 --dry-run` of this recipe's
patch from the pristine repo root answers `checking file` for exactly five
files - `native/opennow-streamer/crates/opennow-streamer-ffi/include/opennow_streamer_ffi.h`,
`.../opennow-streamer-ffi/src/lib.rs`,
`.../opennow-streamer-platform/src/{lib,media,runtime}.rs` - and rc=0
(`apply-list.txt`, 430 B there); and `diff -rU0` of the `patched/` tree's
`native/opennow-streamer` against the vendored `files/native/opennow-streamer`
this recipe replaced answers 18 lines, every one of them an `Only in` line for
the fetched side: three `Cargo.toml.orig` files (`audiopus-sys`,
`ffmpeg-sys-next`, `str0m`) and the opus autotools set under
`vendor/audiopus-sys/opus` (`Makefile.am` twice, `Makefile.mips`,
`Makefile.unix` and the VS2015 `.vcproj`/`.sln` set) - all of it files
`cargo-vendor` prunes from a vendored copy and none of it content
(`equivalence.diff`, 2.3 kB). So the tree this recipe builds now is the tree
the seat's `r2.12` was built from, byte for byte, except `opennow-lite.c`.

`PV` carries a `+release+` segment so the version still sorts above the
`1.0.4+nightly.1515.1+git...` deb strings the boards already carry:
`do_packagedata`'s version-going-backwards QA check compares version segments
one by one, and bare `git0+` loses against `nightly...`.

## The patch, and what the tree therefore contains

The one patch this recipe carries is `0001-hand-encoded-media-to-the-host.patch`,
, 21 kB, applied at `do_patch` with `patch -p1`
over the fetched tree. It adds the encoded-media tap to the same native streamer
the opennow recipe builds: the `EncodedMediaKind`/`EncodedMediaPacket`/`EncodedMediaTap`
trio, `MediaSink::with_tap()`, `spawn_passthrough_linux()`, a `validate_backend()`
bypass for a device-less engine, and the `encoded_media_callback` plus
`media_passthrough` fields of `OpenNowStreamerConfig`. Upstream's streamer
decodes the media itself and only publishes decoded frames, which is what
opennow-qt needs and what this client does not want: paying for a decode here
and re-encoding for GStreamer would spend the board's VPU twice for one picture.
The tap forwards the H.264 and Opus packets the vendor sends without touching
them, while the Rust side keeps owning the NVST connection, the input protocol
and the session's lifecycle.

The header the app includes is the one that lands in the fetched tree under
`native/opennow-streamer/crates/opennow-streamer-ffi/include`, whose only file is
`opennow_streamer_ffi.h`: the layout the app fills and the layout the Rust side
validates are that one file, so they cannot drift apart, and this patch's first
hunk extends it. The ffi ABI at this pin is 18: the `v1.0.4` round moved
`OPENNOW_STREAMER_FFI_ABI_VERSION` from 16 to 18, and the patched header still
carries 18, which is what lets this client keep its link to the streamer.

## What the recipe builds and installs

```
/usr/bin/opennow-lite                                the client: this recipe's own C source
/usr/bin/opennowlite                                 the launcher this recipe writes
/usr/lib/opennowlite/libopennowlite_streamer_ffi.so   the streamer library, built from the fetched tree
```

The library is dlopened by absolute path out of this recipe's own directory and
the app links `-ldl` only, so the process has no `DT_NEEDED` entry for OpenNOW's
SONAME and can never load, shadow or replace the library the opennow recipe ships
at `/usr/lib/libopennow_streamer_ffi.so`. The FFI library is built for this
machine out of the fetched tree with no backend feature selected: the media path
here is a passthrough, so the opennow-streamer backends (VA-API, bundled FFmpeg
and its nv-codec-headers) are not needed and are not pulled in.

The build side of the cargo run is the opennow recipe's shape exactly: the
workspace is driven from `${S}/native/opennow-streamer`, one PATH export puts
the rust host toolchain first, the task's own native sysroot (which carries
cmake-native and the wrapped cross drivers) in the middle and `/usr/bin` last,
`CARGO_HOME` is the shared crate cache with `--offline --locked`, `HOST_CC=gcc`
steers the host-side C compiles and `CMAKE` names the native cmake. The aarch64
cross drivers have a dead default sysroot, so the unversioned drivers are
replaced in place with a wrapper that re-executes the real driver with the
machine flags and an absolute `--sysroot`, and the link driver is named
explicitly rather than left to PATH.

Each build-only dependency comes from a place that demands it unconditionally:
`libdrm` and `udev` because the platform crate's v4l2 module is compiled with
no `#[cfg]` at all on Linux; `vulkan-loader` and `vulkan-headers` because the
same crate's default feature is vulkan; `libsdl3` because opennow-streamer-platform
depends on sdl2 unconditionally; `cmake-native` because sdl2-sys's build script
cross-builds vendored SDL2 with cmake; `rust-1.89.0-host` because this workspace
(edition 2024) is built with that cargo/rustc and its aarch64 `rust-std`.

## The design, in the order the pieces were measured

* **The window is OpenNOWLite's own.** `opennow-lite.c` creates an xdg-shell
  toplevel (`app_id=opennowlite`, title `OpenNOWLite`, 1920x1080 by default) and
  the seat's `wl_keyboard` and `wl_pointer` listeners on the same `wl_display`.
  opennow-qt is not involved at all, and because the same connection owns the
  window, the seat's keyboard keeps focus on it: the opennow series' focus
  problem (open item 13) does not exist on this path.
* **waylandsink draws into that window** through `gst_wl_display_handle_context_new()`
  (`GstWlDisplayHandleContextType`, from `gstreamer-wayland-1.0`) for the `wl_display`
  and `GstVideoOverlay` for the `wl_surface`, the same hand-off this layer uses for
  YtGst, plus `gst_video_overlay_set_render_rectangle(0, 0, width, height)` before the
  first frame - without it the sink fails with `Window has no size set` and stops.
* **A view of that window only exists once the surface has content.** waylandsink
  renders into a *subsurface* (`gst_wl_window_new_in_surface`), and weston maps a view
  when the surface itself is painted, so nothing was visible until the app committed its
  own XRGB8888 shm frame (a dark slate, `0x00101820`) after the first configure. Stable
  xdg-shell has no `xdg_toplevel_set_size` - that call failed to link - so the size comes
  from `xdg_surface_set_window_geometry(0, 0, width, height)` plus the attached buffer.
* **The session is the shipped core's.** `opennow-core` is asked over its RPC, which is
  *two one-way pipes*, not a socketpair: the handshake is `core.hello {"protocolVersion":6,...}`
  and after `session.create` the client **must** answer `{"type":"ack","id":"lite-create"}`
  or the core never continues. Replies carry no `type` member, so they are matched by `"ok"`
  plus the id. `hello`, `game.get`, `launch.inspect`, `create` and `prepare` wait 60 s
  (`OPENNOWLITE_RPC_TIMEOUT`, because the core's own credential/Electron startup and the vendor
  round trips run before the first request is read), while `session.poll` keeps 25 s and is
  re-asked ~2 s apart; `launch.inspect` answers with `scope`/`status`, and the vendor holds
  `preparing` (`status=1`) for 100-140 s before `status` is 2 or 3. Shutdown is closing the
  request end.
* **Media tap hands over assembled units**, so each is pushed straight into its `appsrc`:
  one video packet is one complete H.264 access unit (caps `video/x-h264,stream-format=byte-stream,alignment=au`,
  and the decoder on this board is `v4l2slh264dec`, the V4L2 stateless element, which outputs
  NV12 straight into waylandsink with no `videoconvert` anywhere in the chain), one audio packet
  is one complete Opus frame already unwrapped from RFC 2198 RED by `NvstAudioReceiver::depacketize`.
  The audio chain is `appsrc ! queue leaky=downstream max-size-buffers=200 ! opusdec ! autoaudiosink`
  with caps `audio/x-opus,channel-mapping-family=0` - the channel count is left to the packet,
  since pinning `channels=2` disagreed with a mono stream and made `opusdec` report a stream error
  on the first packet - and audio is fed at 200 frames a second (5 ms) against the 60 video units
  a second. `opusdec` needed the `gstreamer1.0-plugins-base` opus split package (`gstreamer1.0-plugins-base-opus`,
  which the OS layer's bbappend turns that feature on for) and `libopus` in `RDEPENDS`.
* **An `appsrc` defaults to `GST_FORMAT_BYTES`, and that is what killed the audio.** The
  segment event it posts says "bytes", `GstAudioDecoder` answers `unsupported format;
  ignoring` and the appsrc itself posts `Internal data stream error` / `streaming stopped,
  reason error (-5)` - which reads as a video-bus error because it comes from the appsrc.
  The fix is `"format", GST_FORMAT_TIME` in `media_source_new`: the PTS on these buffers is
  already nanoseconds, so time is also the honest format. Verified offline on the seat against
  the real first packet (`/tmp/audiotest.py` plus `/tmp/opennowlite-audio1.bin`, 300 B):
  pushed with the default it errored, pushed with a time segment it decoded. `gst-launch`/`filesrc`
  tests are *not* a valid stand-in - they produce a BYTES segment anyway.
* **`block` on the appsrc stays FALSE**, and this is load-bearing: the push is made from the
  streamer's own media-callback thread, so a blocking push past `max-bytes` stops the feed for
  the rest of the session (measured on r0.3: the picture froze after 7 min, the thread named
  `opennow-media-c` sat in a `g_cond_wait` inside `libgstapp-1.0.so` under `gdb`, the tallies
  stayed at `video units=25.2k`/`audio packets=85.5k` for the next 40 min while the streamer's
  own `NVST rx-stats` kept counting 35.8k frames per 600 s). A refused push is counted instead
  (`video refused=N`), and the appsrc's own queue depth (`current-level-bytes`, not
  `gst_app_src_get_size`, which answers `uint64 -1` here) is printed beside every tally, in
  bytes: at 60 units a second a chain that keeps up holds under one unit of picture (~30 kB),
  so a growing `queued=` is what a falling-behind decoder reads as, rather than a frozen picture.
* **Audio failures must not end the session.** `drain_audio_bus` logs every message with
  `GST_MESSAGE_SRC_NAME` (the first error read is usually the appsrc's "internal data stream
  error", which only says something downstream failed), and `media_audio_teardown` sets
  `audio_ready = false` and puts the pipeline in `GST_STATE_NULL` while keeping the objects
  alive until exit, because the streamer's media thread may still be inside
  `gst_app_src_push_buffer`.
* **The seat's input numbering is evdev plus a vendor mapping.** A `wl_keyboard.key` event
  carries the Wayland code, which is the evdev code plus 8; the authoritative table is upstream's
  `PhysicalKeyMapData.h` `Layout.virtualKeys[128]` indexed by **evdev**, and the specials come from
  `StreamVideoItemInput.cpp` (Return `0x0d`, Escape `0x1b`, Backspace `0x08`, Tab `0x09`, the
  modifiers `0xa0`-`0xa5`, Super `0x5b`/`0x5c`, arrows, F-keys, keypad). The ad-hoc `evdev + 8`
  table this client had before had **no Return at all** - Enter was silently dropped - and mapped
  Escape as Tab, so the exit shortcut could never fire. Wire modifiers come from upstream's
  `inputModifiers`: `0x01` shift, `0x02` control, `0x04` alt, `0x08` meta (xkb bits 0, 2, 3, 6),
  which is why the quit shortcut mask is now `0x0d` (the old `0x7` asked for shift, caps-lock and
  control and could never fire).
* **Buttons are the seat's evdev codes, not 1/2/3.** A `wl_pointer.button` event carries BTN_LEFT
  `0x110` (272), BTN_RIGHT 273 and BTN_MIDDLE 274; the FFI validates `1..=5` and upstream's
  `windows_raw_input.rs` `BUTTON_FLAGS` maps left to 1, middle to 2 and right to 3, so this client
  maps 272 to 1, 274 to 2 and 273 to 3. Sending 0 for the left button was measured as `button
  submit refused (2)` (`INVALID_CONFIG`), and comparing the event against 1 meant the click never
  reached the game at all.
* **The pointer is absolute, not relative.** This was the measured bug: a client that sent relative
  deltas had 100 pointer buttons and 28 keys reach the FFI with no refusal and the seat's own arrow
  move, while nothing in the stream ever did. The remote sends a cursor notification
  (`NVST cursor capture tx: command=0x0308 ... reason=cursor-notification`), OpenNOW's own default is
  absolute (`relativeMouse` is an opt-in QML setting), and the FFI publishes it with
  `submit_mouse_absolute(handle, x, y, width, height)` in video pixel coordinates: upstream clamps
  the point inside the aspect-fit viewport and sends the viewport's extent in the same packet, and the
  FFI rejects `width == 0 || height == 0`. weston reports the cursor inside *the surface it hovers*, so
  the coordinates only mean something while that surface is this window (`a->pointer_surface == a->surface`),
  and the window keeps the video's aspect ratio, so window pixels need no rescaling. Upstream publishes
  a position on hover, on every button transition (press *and* release, position first, because no move
  event is guaranteed before a click) and on wheel, so the vendor's hit-testing and its clicks agree; a
  wheel step is 120 units of a turn on weston, on Windows (`WHEEL_DELTA`) and in GFN's packet, so the raw
  value goes through unchanged - dividing by 120 made the scroll invisible.
* **The client drives the cloud game's own notices** (`--auto-pilot`), and the measured shape of that
  chain is one event per notice, ~135 s apart: extra presses of one clock close the host's own windows
  and leave a bare desktop. The armed defaults are the measured offsets, `--pilot-at=63:r,212:r`: one
  Return at +63 s answers the consent notice and one Return at +212 s answers the splash's PRESS ENTER
  TO PLAY. **Every event after the notice list is a pointer jiggle, not a key** - one jiggle every
  5 s for a free-tier hour: `--pilot-gap=5`, `--pilot-times=720`, the first at +217 s and the last at
  +3812 s. In the default distance mode one jiggle is 4 px of turn alternating sides
  (`dx=4`, `dx=-4`), logged as `opennowlite-pilot: jiggle N dx=4 dy=0 at +Ns due=+Ns`; with
  `--mouse-absolute` it is an absolute submit at the window's middle plus or minus 40 px, logged with
  its `x=`/`y=`. Both are counted in the exit tally as `jiggle=%lu`. That density is the fix the r1.4
  round proved was owed: its once-a-minute clock (`--pilot-gap=60`, `--pilot-times=64`, 88 pointer
  positions over 28 1/2 min) lost the picture at 1720 s while the session stayed alive, whereas the
  r1.2 round with a human's 1734 pointer positions in the hour held 3600.6 s of media; r2.20 makes the
  dense clock the default so `--auto-pilot` alone covers the hour. Keys after the list are measured to
  fail, and the failure is the game's own: on the r1.3 round of Nov 7 the Escape armed at +270 s
  reached the corner hint that character screen carries, `Esc Exit to Desktop`, which opened Destiny
  2's own `ARE YOU SURE? ... quit your current session and exit to desktop` over the guardian (the
  witness reads it at +280 s and +290 s, the screen's build line `9.7.0.6` still in the corner), and
  the *next* Enter of the same clock, the one armed at +330 s, answered that confirm - the session
  went back to the Steam desktop (the store page at +299 s) and the vendor then sent no media at all,
  `NVST rx-stats elapsed=320.1s ... frames=18.3k` being that round's last line, while `session.poll`
  kept answering `ok` in the core's own diagnostics and the client kept taking input. A window holding
  one frame for the next ten minutes is what reads on the TV as an "extremely slow" picture rather
  than as a stopped one, which is why a pointer move - activity the host's idle timer counts -
  replaced the keep-keys in `r1.4`.
* **The clock's own gap was a bug of its own** (found and fixed between r1.2 and r1.3): the keep events
  after the list were armed on a sliding `last + gap` that the main loop re-based, so they fired at
  +282 s, +330 s, +390 s, +450 s, ... instead of exactly 60 s apart. r1.3 arms each event at its own
  `due` and the round killed from the process shows the presses at +630 s, +690 s, +750 s
  ... +1050 s, exactly 60 s apart (`stopping ... submits=34 refused=0 skipped=0 pilot=16`).
* **The window presents the game at 59.33 fps, so neither GStreamer nor the window is what makes the
  picture look slow.** `fpswin.sh` (seat copy `/tmp/fpswin.sh`) feeds `/tmp/clip-h264.h264`, a slice of
  the real 60 fps stream cut out of a witness: 1801 frames.
  Through **the client's own window** with the chain
  `filesrc location=CLIP ! h264parse ! v4l2slh264dec ! waylandsink name=sink` and `sync=true` (the sink
  waits until the compositor has taken the frame, so the wallclock is the rate the window showed):
  **1801 frames in 30 s = 59.3 fps**. The same chain through `gst-launch-1.0`'s own top-level
  waylandsink: 30 s = 59.5 fps. So the client's hand-off costs 0.2 fps of its own window. With
  `sync=false` the same client window is fed at 123 fps (15 s), so the decode is not the limit
  either. The other numbers on the table are benches of other shapes, not of the game: decode into
  `fakesink` (`fpsbench.sh`, `fpscmp.sh`: 47.33 s for 1801 frames = 38.05 fps, and 47.35 s on the
  repeat) is a chain with no element holding the decoder's output, so the stateless decoder recycles
  its own buffers and that rate is the bench's shape - the same chain with a `queue` in front of the
  sink ran 17.28 s = 104 fps - and `avdec_h264` into `fakesink` costs about the same (48 s = 37.47
  fps), so the two decoders are interchangeable here; and `--test-pattern --pipeline` demos read under
  6 fps because `videotestsrc`'s own 1080p drawing is what is in that chain (`fpsbench2.sh`: 1800 frames
  of `pattern=clock` did not finish in 600 s), not the game. What is slow on this seat is a *stopped*
  window, and the pilot of `r1.4` is the fix for it.
* **The picture is recorded so a screen nobody is looking at can still be read**
  (`--record=FILE --record-seconds=S`). The tap's units are whole access units with their start codes,
  so writing them out in order gives a raw H.264 stream: `ffprobe` reads it as 1920x1080 yuv420p at
  60 fps (a 480 s record is 270 MB) and `ffmpeg -i FILE -vf "select='eq(n\,16.2k)'" -vsync
  vfr out.png` gives a frame that can be looked at. `-ss` does not work on that file - the raw stream
  has no index, so ffmpeg answers `could not seek to position 55` - which is why the witness is
  selected by frame number in one decode pass. It stays the byte proof that the host's media arrived
  (`record closed bytes=N` closes the log), but at the v1.0.5 pin the raw witness no longer decodes:
  its SPS/PPS ride out-of-band in the SDP, every slice answers `non-existing PPS 0 referenced` and
  `decode_slice_header error`, a `-c copy` mkv remux answers `dimensions not set`, and a hand-prepared
  generic x264 SPS/PPS pair answers `illegal reordering_of_pic_nums_idc` / `illegal modification_of_pic_nums_idc 22`
  because the slices are P against the host's own out-of-band parameter set (all four answers measured
  Nov 16 2026, item 69). The picture itself is read off the seat's `weston-screenshooter` capture, which
  works once the media started; the `unauthorized` answer holds only before media start.

## The PKGR ladder and the deb records

```
r2.14 (this tree) the client source opennow-lite.c 210 kB
                      (rev 3: --search-game-id's name->id read and CORE_READ_MAX
                      262.1k -> 1M, so one page of the account's own library
                      fits a reply at all), launcher
                      opennowlite-launch.sh 830 B
                      (unchanged since r2.12: the launcher keeps the seat's Wayland
                      session and execs the client with "$@", so a name handed to
                      opennowlite is the same name the client reads)
r2.13 the client source opennow-lite.c 190 kB
                      (the banner's rev 2: the queue line is kept apart from the footer), launcher
                      as above; four deb builds stood at this counter, and all
                      four are quoted rather than installed: 3.6 MB check
                       (the re-homed tree of Nov
                      20, whose client has no
                      name read at all), 3.6 MB
                      (whose client reads a name
                      but asks the library in one request and cannot hold one
                      page of this account's library), 3.6 MB check
                       (whose client
                      pages the library at the raised bound and was the client
                      the seat ran until the last build replaced it) and 3.6 MB
                       (whose client
                       is the same read with its
                      own `usage()` de-duplicated and the new log lines written
                      into the source's header, and is the one installed)
r2.12 on the seat version 1.0.5+release-r2.12, from the vendored tree
                      /usr/bin/opennow-lite
                      /usr/bin/opennowlite
                      libopennowlite_streamer_ffi.so
                      (check'd on the seat today; the deb itself is no longer on disk,
                       so its check cannot be re-derived; that deb's client came from
                       opennow-lite.c 190 kB,
                       the banner's rev 1, and rev 2 only splits the queue line off
                       the footer: 190 kB -> 190 kB, five window_banner calls
                       and their one definition)
r2.12 at v1.0.4 pin opennowlite_1.0.4+release-r2.12_arm64.deb 3.6 MB
, /usr/bin/opennow-lite
, libopennowlite_streamer_ffi.so
                       (audit item 65: played on the seat)
item 67's build opennowlite_1.0.4+release-r2.12_arm64.deb 3.6 MB
                      /usr/bin/opennow-lite,
                      libopennowlite_streamer_ffi.so :
                      the vendored tree as it stood, with the development session's
                      edits folded in - never installed, its difference recorded
r1.4 (older) deb, client,
                      launcher, FFI library
```

The PKGR progression is r1.0 (absolute pointer) /,
r1.1 (plus `--record`) /,
r1.2 (list-based pilot clock) /,
r1.3 (per-press key letters, keep-gap fix, deduped `--help`) /,
r1.4 (pointer-jiggle keep events) /.
The r2.5..r2.11 deb records and seat binaries sit in the audit items that made them,
in `../opennow/PROOF.md`; the ladder above is only what this file's rounds
compare against. `PKGR` moves to r2.13 because the tree's client source moved:
the rev-2 banner is a different client, so the version has to sort above the
`...-r2.12` the seat carries and `dpkg -i` has to answer `over (…-r2.12)`.

## Measured rounds of this client

`/home/weston/lite-run.sh` is the reproduction that takes a seat session up and
keeps the vendor queue visible, and `/home/weston/lite-pilot.sh` (check
) is the unattended version of the same thing:
`ROUND_TIMEOUT`, `MAX_ROUNDS`, `MAX_PLAY` and `REC_SECONDS` are overridable from
the environment, and each round writes its own `/home/weston/.runs/lite-pilot-<TAG>-<round>.log`
plus its `.h264` witness, where `<TAG>` is the seat's own start time, so a
relaunch never truncates the evidence of a previous one. It moves the stale
`unresolved-allocation.json` aside to `/home/weston/backup/unresolved-allocation.json.pilot-<TAG>`
before every relaunch (the core refuses every new session while that record
exists - the Nov 7 launches left one behind at 12:06, 12:24, 12:49, 14:09,
14:35, 15:12, 16:17 and 18:24) and only ever kills the PIDs it recorded for its
own client and core, never a pattern. The marker lines the log carries are the
ones listed in the source's own header: `window ready`, `rpc <method> line=<n>`,
`reply for <id> in <n> ms`, `session ready for <id>`, `engine started for <id>`,
`encoded video unit 1` / `encoded audio packet 1` (with `bytes=290 channels=2
rate=48 kHz`), `video units=N queued=N` / `audio packets=N queued=N`, `recording
N s of picture into FILE`, `pilot armed with N events, first at +Ns`, `pilot:
press N vk=0x.. at +Ns due=+Ns`, `pilot: jiggle N x= y= at +Ns due=+Ns`, `pointer
outside the window ignored`, `<kind> submit refused (<n>)` and the exit tally
`stopping keys= motions= submits= refused= skipped= pilot= jiggle=`.

The free hour was held end to end by an unattended r1.2 round: script the process,
client the process, core the process, round 1 started 15:12:34 seat time, 3907 s of
wall, and the streamer's own counters ended at `NVST rx-stats elapsed=3600.6s
frames=213.6k` - 59.4 frames a second reaching the client for a full hour - with
the exit tally `opennowlite: stopping keys=12 motions=1734 submits=2111 refused=0
skipped=0 pilot=13`, `opennowlite: record closed bytes=358.4M`,
`opennowlite: stream reply lite-stop ok` and `opennowlite: engine stopped`. The
witness came back to this repository's own tree byte-identical
(`/tmp/opencode/work/witness-r12.h264`, check verified against the seat's copy), and
the seat's keyboard reached the client during it (`keys=12`). A human at the seat
also confirmed the picture's colours read brighter than the opennow series' own
window, which is consistent with open item 6: this client's NV12 goes from
`v4l2slh264dec` to `waylandsink` with no `videoconvert` and no tone map on the
board, so the difference is the TV's own picture processing on the SDR signal it
is handed.

The r1.4 build's own round of Nov 7 (script the process, client the process, core
the process, round 1 started 20:11:19 seat time,
`/home/weston/.runs/lite-pilot-1107-2011-1.log` plus its witness) is that pilot
fix measured: the log armed `pilot armed with 66 presses, first at +63s`,
answered the consent notice at +63 s and the splash at +212 s, and then logged
jiggles at +272 s, +332 s, ... +1532 s. At media +1550 s the tallies read `video
units=91.8k queued=0` (a third of one unit of picture held in the appsrc, so the
decoder kept up) against `NVST rx-stats elapsed=1550.2s frames=92.2k` - 59.4
frames a second arriving for 25 1/2 min, where the r1.3 round of the same day had
already stopped arriving at +320 s. That round's witness (270 MB for the
first 480 s of picture verified seat to
local) reads: Steam's store carousel at +90 s, Destiny 2's own dark network
loading art at +220 s - the PLAY answer at +212 s is what opened it - and the
character screen at +270 s, +330 s, +420 s and +470 s, the guardian standing with
its `Hunter`/`ELO` class card and the corner's only key hint reading `Esc Exit
to Desktop`, with no quit confirmation anywhere in those frames and the
guardian's idle pose different between the +270 s and the +420 s one, so the
window was advancing rather than holding a frame. The round ran to its full
3900 s cut-off and answered `SIGTERM` with
`opennowlite: stopping keys=0 motions=88 submits=164 refused=0 skipped=0 pilot=2
jiggle=58`, `opennowlite: record closed bytes=269.7M`, `opennowlite: stream
reply lite-stop ok` and `opennowlite: engine stopped`: the pilot pressed exactly
twice, moved the cursor 58 times, and 88 pointer positions rode the wire with 0
refused. The media, though, stopped on its own at 1720 s of picture - 101.8k
frames, 59.2 a second up to that line, `qosUtilPercent=3` on the `control-stats`
line after it and no further `rx-stats` line at all for the next 32 min, while
the jiggles kept logging to +3692 s and the core kept answering `session.poll:
outcome=ok` - so the unattended r1.4 round held 28 1/2 min of picture against the
r1.2 hour round's 3600.6 s, and the two rounds differ on one thing: 88 pointer
positions here against 1734 there, which is what a human's mouse makes and a
jiggle clock does not.

What a round costs, read from the client's own `/proc` record 672 s into a
Destiny 2 round at the v1.0.5 pin: `VmRSS` 36 MB (8.6 MB anonymous + 28 MB
27.5k mapped files), `%CPU` 33.0 of one core, 16 threads. The seat as a whole read
about 480 MB of its 1.7 GB pool and roughly 70 % CPU during that round, which is
mostly the shipped `opennow-core` doing catalog, auth and signalling work rather
than the client.

## The name→id read (rev 3), and the rounds that read a name

`--search-game-id` is rev 3's addition, and the read is the vendor's own list
rather than a table this layer keeps: `catalog.library.list` is the request the
OpenNOW window's own list rides on, and its items carry the title and the id as
`launchAppId`. No name→id pair is cached anywhere in this tree, so an account
that gains a title gains it in the client's next read.

What the paging costs on this account, measured 2026-11-22 on the seat: page 1 is
330 kB / 100 items in 16.9 s (the vendor's own first fetch), page 2 is
230 kB / 71 items in 0.7 s (page 1 is cached at the core), and the read
logs one line per page and one summary line, so the log says which page answered
which size and which of them carried the name:

```
opennowlite: library page 1 reply=330 kB items=100 more=1 matched=1
opennowlite: library page 2 reply=230 kB items=71 more=0 matched=1
opennowlite: library read pages=2 items=171 complete=1: the name "dark and darker" matched 1 title(s)
opennowlite: the name "dark and darker" is the title "Dark and Darker" at launchAppId 102.3M
```

The same read refuses both ways it can, on this account's own library:

- a name nothing carries (`zzz no such title zzz`) answers `no title in the
  account's library contains "zzz no such title zzz": the list it answered
  carries 171 items` at rc 1, and no session is asked for;
- a name four titles carry (`dark`) prints all four - `Dark and Darker 102.3M`,
  `Aliens: Dark Descent 103.7M`, `DOOM: The Dark Ages 103.1M` and
  `Warhammer 40,000: Darktide 102.4M` - and answers `refusing a launch
  against a guessed title: name one of the titles above with --launch-app-id=<id>`
  at rc 1 with no session asked for, so the ambiguity is a real one on the seat
  rather than a hypothetical, and the id is never guessed at;
- a name and an id together answer `... ask for one launch two ways: a name is
  resolved against the library, an id is used as it is`, and a bare
  `--search-game-id` with no word after it answers `wants the name as its next
  word or attached as --search-game-id=<name>`, both at rc 1 with no window drawn.

The first rounds that read a name on the seat, 2026-11-22, ran the launcher rather
than the client's own path, so the words a person types are the package's entry
point: `opennowlite --search-game-id="dark and darker"` at 13:41:32 seat time,
log `/gamedata/logs/onl59-dnd2.log` 506 lines, client the process and core pid
272425. The queue was visible in the window's banner for the first time in this
client's history, and the same numbers came out of the log's own lines:

```
opennowlite: 46 queues left in the vendor's queue, no eta given, after 0s of wait on attempt 1
opennowlite: 7 queues left in the vendor's queue, no eta given, after 118s of wait on attempt 50
opennowlite: queue wait=184s attempts=80 queues left at the last poll=7 lowest seen=7
opennowlite: session ready for 102.3M
```

- the name's own cost was 17.6 s of the round's wall, and the wait's own 184 s
  over 80 polls sits against the 179/181/183 s the id-keyed rounds measured, so
  reading a name costs the pages and none of the vendor's turn;
- the queue went 46 → 7 over 16 logged changes, and the window drew
  `<n> QUEUES LEFT` beside the wait clock the same times the log wrote them,
  which is what a person at the seat confirmed;
- media reached the client at 03:27 of the round (`engine started for 102.3M`
  then `NVST first H264 access unit: frame=1 B=20.2k frameType=Some(I)`), and
  the tallies walked to `video units=12k queued=461` with `NVST rx-stats
  elapsed=210.1s auth=40.2k fec=24.9k frames=12.4k` about 200 s of picture in, so
  the round held 200 s of picture against the queue's 184 s;
- what the round costs, read from `ps` over it rather than guessed: 0.5-0.9 % cpu
  at 16 MB rss through the whole queue wait - the client is waiting, not
  working, and the window is already drawn - against 2.6-9.4 % cpu at
  31 MB to 35 MB rss once the picture was moving;
- the round was closed with `pkill -TERM -x opennow-lite` at 13:51:52 and answered
  `stopping keys=0 motions=94 submits=102 refused=0 skipped=0 pilot=0 jiggle=0
  move=0` behind `opennowlite: stream reply lite-stop ok` and
  `opennowlite: engine stopped`, with the client and the core both gone after it.

The round before it, at 13:29:04 (log `/gamedata/logs/onl59-dnd.log` 687 lines,
client the process), is the allocation record's refusal measured against the new
read rather than against an id, and it reached the queue: the account, the catalog
and the paging all answered (`library read pages=2 items=171 complete=1`, `the
name "dark and darker" is the title ... at launchAppId 102.3M`) and the queue
then went 50 → 9 over 17 changes to `queue wait=183s attempts=80 queues left at
the last poll=9 lowest seen=9` before `session ready for 102.3M`. The attempt
before that one, at 13:25:3x - the same log path, truncated by this relaunch, so
its lines are only in this round's own reading - answered
`launch session.create session_allocation_recovery_required` and `session failed`
after the window had already been drawn, because a `unresolved-allocation.json`
of Nov 19 18:22 sat in the core's way; moving it to
`backup/<a unix time>-unresolved-allocation.json` is what made the next round run,
which is the same hand-move the pilot script does and nothing new about this
client.

What a person at the seat saw after the picture stopped being interesting, and
what the logs prove about it: closing Dark and Darker inside its own menus does
not end the session and does not stop the picture. After the title had closed,
the stream kept advancing at `video units=11.4k` → `12k` and `frames=11.8k` →
`12.4k` over 10 s at 6.3 % cpu, so the vendor was still handing over about 59
frames a second of whatever the title left on the panel, and `session.poll` had
already answered its last poll at `poll attempt=80 ... status=2 phase=ready`,
which is the last poll the client makes. There is therefore no "the game ended"
fact for the client to close on, and `--media-dead=S`, which ends a session whose
picture stopped advancing, is not what this case is: the tally advances. The exit
stays the window's own Ctrl+Alt+Shift+O or `kill -TERM` on the recorded pair,
which is what this round did, and a client that is still alive after its title
closed is a session that is still running rather than a client that hung.

## Failure modes, measured on the seat

| Symptom | Cause |
| --- | --- |
| `catalog.game.get authentication_required` | the core has no signed-in account; sign in with OpenNOW once |
| `session_conflict` | another client holds the core's session; wait 80-120 s for the core to release its lock |
| `session_allocation_unresolved` / `session_allocation_recovery_required` | the core wrote `unresolved-allocation.json`; a failed allocation blocks every new session while that file sits in the way. Up to item 80 the layer moved it into `backup/<epoch>-unresolved-allocation.json` by hand before each round; from r2.15 (item 81) every launch makes that same move itself at its start, so the symptom should only answer with the line naming it - `opennowlite: a failed allocation left its dead session at ...: it is moved into ...` - and a launch that answers the refusal **after** that line met a second dead allocation written mid-round |
| `media.no_allocation` / `catalog.game.get` failure on a stated id | the app id is not in this account's library; hand the client the title's name with `--search-game-id` instead, or read the ids off the library list it prints |
| `session.poll no-reply` and `session failed` in one round | the client was killed mid-poll; kill between rounds only |
| `--search-game-id` refused with `unknown argument and` after the seat's own line | the name is one word to the shell: `opennowlite --search-game-id=dark and darker` splits at the space, so the client saw `--search-game-id=dark`, then the bare words `and` and `darker`; the name has to be quoted as `"dark and darker"` |
| `opennowlite: reply for lite-library over 260 kB` then `launch catalog.library.list no-reply` then `session failed`, with a window on screen that never showed a queue line | the account's library is bigger than the reply bound: `catalog.library.list` answers its first page as 330 kB (100 of the account's 171 games, `hasNextPage` true, `nextCursor` "MTAw"), which does not fit a 260 kB read, so the round died before any `session.poll` ran and no queue number ever existed - this is why the queue clock was not visible. The bound went to 1 MB and the step became a page loop: page 1 is asked for with `{}`, and each further page with the `cursor`, `catalogRevision` and `catalogContext` the previous page published; `cursor` on its own answers `catalog_changed`, and `offset`, `after`, `first`, `limit`, `pageSize` and `search*` are ignored and answer page 1 again |
| a `library page <n> was refused: the catalog moved while it was read` line | the vendor answered `catalog_changed` mid-read, so the client keeps the matches its pages did read, reads the library once more from page 1 and refuses to launch at all if the second read is cut short as well |
| `The OpenNOW data directory is already in use` after `rpc core.hello` and `launch core.hello no-reply` | a second client was started while one was still streaming: the core has one data directory and its own lock, so only one client runs at a time on the seat and the earlier one is stopped before the next is asked for |
| `opennowlite: session failed` with only `window ready` above it and no `poll attempt` line at all | the round never reached the queue: the launch died at the catalog or at a reply too big to read, so the window on the panel is not a client that hung but a client that refused - the log's last line names which |
| a `pkill -f opennow-...` kills the ssh session itself | `-f` matches the login shell's own command line; use `pkill -TERM -x` |
| `weston-screenshooter` answers `Output capture error: unauthorized` | only while no media has started yet; once media started it captures the streamed window (item 69) |
| the recorded `.h264` witness does not decode | at the v1.0.5 pin the SPS/PPS ride out-of-band in the SDP: every slice answers `non-existing PPS 0 referenced` / `decode_slice_header error`, a `-c copy` mkv remux answers `dimensions not set` and a hand-prepared generic x264 SPS/PPS pair answers `illegal reordering_of_pic_nums_idc`; the witness stays the byte proof, the screenshot is the picture proof |
| `Window has no size set` and the sink stops | `gst_video_overlay_set_render_rectangle` was not called before the first frame |
| audio never decodes, appsrc posts `Internal data stream error` | the appsrc is left at its default `GST_FORMAT_BYTES` segment format |
| the picture freezes after minutes while `rx-stats` keeps counting | `block` on the appsrc was left TRUE: the push from the streamer's media-callback thread blocks past `max-bytes` and stops the feed |

## Open items for this client

1. **Closed by rev 8: an unattended seat now holds the free tier's hour.** What
   was owed was a keep clock that reads like a hand, and that is what
   `--pilot-gap=5 --pilot-times=720` turned out to be: the r2.22 round held
   3 579 s of delivered stream, 59 min 39 s, on 703 pointer moves one every 5 s
   with `refused=0 skipped=0`, and the media did not stop early at 1720 s any
   more - it stopped when the vendor's hour stopped. The character screen is
   not in this path at all: nothing had to be clicked, so whether a click leaves
   the game's own menus stays unmeasured and unneeded for this title. What is
   still worth knowing is that a key is not a substitute for the pointer: keys
   after the notice list are what opened the exit shortcut above, and the clock
   that works is movement.
2. **The input has no in-log proof of crossing the wire.** The FFI answers
   `OPENNOW_STREAMER_OK` for an event it dropped (the gate refuses while its owner
   is inactive or the NVST feedback `input_available` is false), and the opennow
   series' `NVST embedded input tally:`/`native input drain:` lines belong to *its*
   patch series, not this one, so a lite run's log cannot say how many presses rode
   the wire. What it can say is which calls were refused and that the input
   handshake happened (`NVST cursor capture tx: command=0x0308 enabled=true
   reason=input-activation`, `NVST remote cursor tracking tx: command=0x030d
   enabled=true`). An input tally in this recipe's own patch series is the next
   thing to land.
3. **The seat's free-tier hour and its free disk pull against each other.** A 480 s
   witness is ~270 MB and the board's root filesystem has ~1.2 GB free, so a fetched
   witness is deleted on the seat after its check has been verified against the local
   copy; that is what keeps a second round's witness inside the space.

## Files

```
opennowlite_git.bb                          the recipe
README.md                                   load it / run it
PROOF.md                                    this file
files/opennow-lite.c                        the client's source (the banner's rev 2, the name->id read at rev 3)
files/opennowlite-launch.sh                 the launcher installed as /usr/bin/opennowlite
files/README.md                             the project's own switch table and FFI contract: kept beside the recipe
files/LICENSE                               the project's own license text: kept beside the recipe
files/0001-hand-encoded-media-to-the-host.patch   the one patch, now applied at do_patch
```

## The debs this branch builds (built 2026-11-20 from this tree)

The whole layer was built again from this restructured tree at its own path: `bitbake chocolate-doom fteqw ioquake3 eduke32 dosbox-x openjazz xash3d-fwgs librequake openarena opennowlite` ran green on the build host's `stm32mp25-watermelon-wine-1a` machine, and this recipe's own task chain re-ran inside that run, so the numbers below are this tree's and not the ones an earlier round happened to record. `opennowlite` leaves the build as `1.0.5+release-r2.13`:

| deb |
| --- |
| `opennowlite_1.0.5+release-r2.13_arm64.deb` |
| `opennowlite-dbg_1.0.5+release-r2.13_arm64.deb` |
| `opennowlite-dev_1.0.5+release-r2.13_arm64.deb` |
| `opennowlite-src_1.0.5+release-r2.13_arm64.deb` |

This is the re-homed build: the client's tree is fetched and this recipe's one patch is applied to it, and the counter moved to `r2.13` because `opennow-lite.c` moved (rev 1's 190 kB became rev 2's 190 kB ). What the deb installs: `/usr/bin/opennow-lite` 130 kB, `/usr/bin/opennowlite` 830 B (byte-identical to the launcher on the seat) and `/usr/lib/opennowlite/libopennowlite_streamer_ffi.so` 11 MB. Against the seat's `...-r2.12` (deb 3.6 MB, client, library ) the deb grew 6.7 kB and both artifacts moved check while the launcher stayed: the library is built out of a fetched tree at a different path and with different mtimes, which is what its check has to answer for. The seat still runs `...-r2.12`, since replacing it means stopping the client that is streaming now.

## The three rounds that renamed the launch flags and made the client clear the core's own blocker (2026-11-23/24)

The user's complaint that started this: the two flags they had been typing at the client
were refused, and the game would not start at all because a file the core owns sat in its
data directory. Both belong to this recipe and neither was touched anywhere else: the core
and its behaviour stayed as it is, `OpenNOW` itself is untouched, and the client stayed in C.

The blocker is the core's own `unresolved-allocation.json`. When an allocation fails the
core leaves that file in `~/.config/OpenNOW` and answers every later `session.create` with
`session_allocation_recovery_required`, so no game allocates at all until the file is out
of the way. The audit's own rounds cleared it by hand before each of them, moving it to
`backup/<epoch>-unresolved-allocation.json` and never deleting it. This round makes the
client do the same move at the top of every launch, so a hand stops being part of starting
a game.

### rev 4 — the client the seat got first (r2.15)

`opennow-lite.c` 210 kB. `bitbake opennowlite`
227 s, `Attempted 5996 tasks of which 5975 didn't need to be rerun and all succeeded` (21
tasks rerun), no WARNING, no ERROR, no QA note. Deb family
`1.0.5+release-r2.15`: base 3.6 MB,
and the installed client 130 kB, over
`...-r2.14` with `dpkg -i` answering `over (...)` and rc 0.

What it did that was right, measured on the seat:

- `--help` answers rc 0 with the whole usage text; a wrong or unknown flag answers rc 2 with
  the flags list at the top alone, which is what the user of a flag-wall needs.
- the names the user types: `--launch-game-name="dark and darker"` reads the id off the
  shipped library AND starts the game, and `--launch-game-id=ID` is the id route; the two
  older names are refused rather than silently accepted.

What it did that was wrong, measured on the seat against a scratch data directory the
client's own uid could write:

```console
opennowlite: a failed allocation left its dead session at /tmp/nowprobe/unresolved-allocation.json and it could not be moved aside: No such file or directory
```

and the blocker stayed exactly where it was. The reason is in the code: `mkdir` of the
`backup` directory was never read, so a data directory with no `backup` in it failed there
and the following `rename` only reported that the name it pointed at did not exist. Two
dead allocations landing in one second also moved onto one name, which would have eaten an
older dead allocation.

### rev 5 — the same move with the `mkdir` answered (r2.16)

`opennow-lite.c` 210 kB. `bitbake opennowlite`
103 s, 20 tasks rerun, no WARNING/ERROR/QA note. Deb family `...-r2.16`: base 3.6 MB
, `-dbg` 70 kB,
`-dev` 1.5 kB, `-src` 5.8 kB check
; seat carries it (`dpkg -s opennowlite` version
`1.0.5+release-r2.16`), installed client 130 kB check
.

It names the directory it could not make when the making of it is a real refusal, keeps an
already-present `backup` (an `EEXIST` from `mkdir` is kept), and bumps a same-second
collision to `<epoch>-unresolved-allocation.json.1`. Measured, it still did not move the
blocker: the seat's scratch test answered the move-refusal line again and the file stayed
put, and the same code as a standalone replica off the layer refused three planted
blockers the same way every time. The reason: the variable that carries the destination's
directory already holds `<data-dir>/backup`, and the destination was then written through a
second `backup/` level, so the name sat under a `<data-dir>/backup/backup` that is never
created. So this is a documented failed attempt of the same audit item, kept rather than
hidden.

### rev 6 — the move that works (r2.17, the client the seat runs)

`opennow-lite.c` 210 kB. `bitbake opennowlite`
90 s, `Attempted 5996 tasks of which 5976 didn't need to be rerun and all succeeded` (20
tasks rerun), no WARNING, no ERROR, no QA note. Deb family
`1.0.5+release-r2.17`: base 3.6 MB,
`-dbg` 70 kB, `-dev` 1.5 kB check
, `-src` 5.8 kB.
`dpkg -i` over `...-r2.16` answers `over (...)` and rc 0; `dpkg -s opennowlite` answers
`Version: 1.0.5+release-r2.17`. What it installs: `/usr/bin/opennow-lite`
130 kB, `/usr/bin/opennowlite` 830 B check
 (byte-identical to the launcher the seat already ran) and
`/usr/lib/opennowlite/libopennowlite_streamer_ffi.so` 11 MB check
 (byte-identical to the library on the seat) — this round
moves the C client and nothing else.

The flag wall, run on the seat as uid 1000 (`HOME=/home/weston`):

```console
# su weston -c '/usr/bin/opennow-lite --help 2>/tmp/h-r217.txt; echo rc=$?'
rc=0
143 /tmp/h-r217.txt
# su weston -c '/usr/bin/opennow-lite --frobnicate 2>/tmp/x-r217.txt; echo rc=$?'
rc=2
10 /tmp/x-r217.txt          <- the flags list alone, no explanations
# su weston -c '/usr/bin/opennow-lite --search-game-id="dark and darker" 2>/tmp/a.txt; echo rc=$?'
rc=2   10 lines   opennowlite: unknown argument --search-game-id=dark and darker
# su weston -c '/usr/bin/opennow-lite --launch-app-id=<a game id> 2>/tmp/b.txt; echo rc=$?'
rc=2 10 lines opennowlite: unknown argument --launch-app-id=<a game id>
```

The move, against a scratch data directory the client's own uid could write:

```console
# su weston -c 'timeout 40 /usr/bin/opennow-lite --launch-game-id=<a game id> --data-dir /tmp/nowprobe2 2>/tmp/move-r217.txt; echo rc=$?'
rc=1
opennowlite: a failed allocation left its dead session at /tmp/nowprobe2/unresolved-allocation.json: it is moved into /tmp/nowprobe2/backup/<a unix time>-unresolved-allocation.json so this launch can allocate
/tmp/nowprobe2:                 no unresolved-allocation.json left in it
/tmp/nowprobe2/backup: <a unix time>-unresolved-allocation.json
```

And against the core's own directory, where a launch of the client at uid 1000 cleared the
dead allocation from the user's own failed attempt:

```console
# su weston -c 'timeout 60 /usr/bin/opennow-lite --launch-game-id=<a game id> 2>/tmp/real-r217.txt; echo rc=$?'
rc=124
opennowlite: a failed allocation left its dead session at /home/weston/.config/OpenNOW/unresolved-allocation.json: it is moved into /home/weston/.config/OpenNOW/backup/<a unix time>-unresolved-allocation.json so this launch can allocate
opennowlite: polling the allocation up to 300 times
```

The 22:56 blocker is now `backup/<a unix time>-unresolved-allocation.json`; the launch then sat
in the vendor's free-tier queue for the 60 s the test allowed and was killed there (rc 124
from the `timeout`'s own TERM), which left a fresh dead allocation that the next launch moves
the same way. `backup/` also still holds the hand-moves the earlier audit items made
(`<a unix time>-`, `<a unix time>-`, `<a unix time>-`, `<a unix time>-`, `<a unix time>-`,
`<a unix time>-`), because the client moves the blocker and never removes one.

Off the layer, the same move as a standalone replica proves the shape without a vendor in
the way: rev 5's destination format refused three planted blockers one after another, while
rev 6's moved them to `<epoch>-unresolved-allocation.json`,
`<epoch>-unresolved-allocation.json.1` and `<epoch>-...json.2` inside a single second, and
said nothing at all against a data directory that carries no blocker.

### The end-to-end game launch on the client the seat runs

The name route, run as the desktop uid with the core's own data directory, taken from the
start of the move to the point where the vendor's own queue was the thing that stood in the
way:

```console
# su weston -c 'timeout --signal=TERM 420 /usr/bin/opennow-lite --launch-game-name="dark and darker" 2>/tmp/dark-r217.txt; echo rc=$?'
opennowlite: a failed allocation left its dead session at /home/weston/.config/OpenNOW/unresolved-allocation.json: it is moved into /home/weston/.config/OpenNOW/backup/<a unix time>-unresolved-allocation.json so this launch can allocate
opennowlite: poll attempt=8  reply=1846 session=1 status=1 phase=preparing rtsps=2 waited=17s queue=8 etaMs=-1
opennowlite: 8 queues left in the vendor's queue, no eta given, after 17s of wait on attempt 8
opennowlite: poll attempt=12 reply=1846 session=1 status=1 phase=preparing rtsps=2 waited=25s queue=8 etaMs=-1
```

The move happened before the client asked for a session at all, so the launch that would
otherwise have answered `session_allocation_recovery_required` went on and got a real
session (`session=1`, `status=1`, `phase=preparing`). What stopped it was the free tier's own
queue, which sat at 8 deep for the whole test; the 420 s the test allowed ended with the
client's own TERM, and that leaves a fresh dead allocation (`Nov 24 00:32`) which the next
launch moves the same way. `backup/` now holds both of these rounds' dead allocations
(`<a unix time>-` and `<a unix time>-`) beside the six hand-moves the audit items made, and the
client never removes one.

4. **the client was rebuilt at the released `v1.0.6` pin, and the whole of the upstream delta that touches the streamer is two Rust files with the FFI ABI still 18** - `opennowlite 1.0.6+release-r2.18_arm64.deb` 3.6 MB built host-side on Dec 5 03:15 from `pin = "the pinned commit"` = tag `v1.0.6` on `refs/heads/main` (`2026-11-28 14:53:52 -0700`, "Merge pull request #1479 from OpenCloudGaming/dev"), by the same `bitbake opennow opennowlite` whose task summary is quoted in the `opennow` file's item 82; this recipe's `0001-hand-encoded-media-to-the-host.patch` applied on top of that tree with no fuzz and no reject, named in the build's own `do_patch` log together with the layer path it was read from, `/home/ubuntu/scratch/gog-scarthgap/recipes-games/opennowlite/files/…`. The pin's streamer delta is exactly `native/opennow-streamer/crates/opennow-streamer-core/src/nvst_rtsp.rs` and `nvst_rtsp_negotiation.rs`, and the FFI contract did not move: `git grep` at the pinned commit in bitbake's own mirror answers `#define OPENNOW_STREAMER_FFI_ABI_VERSION 18u` in `opennow_streamer_ffi.h`, so the header this patch extends still says 18. What installs: `/usr/bin/opennow-lite` 130 kB - 32 B more than `r2.14`'s 130 kB, and no version string is inside it at all, so that delta is recorded as a delta - `/usr/bin/opennowlite` 830 B, unchanged bytes for the launcher, and `libopennowlite_streamer_ffi.so` 11 MB. Nothing was installed on the seat and no session was started: the seat keeps the older pin, its root is at 97 % with 150 MB free, and a launch round belongs to the owner's hand at the seat.

### rev 8 — the frame rate the seat can decode, and the free tier's own hour (r2.22)

Two measurements decide this rev, and both are the client's own lines.

The first is what the vendor hands over when the core is left alone. Its
`settings.json` carries `fps = 60`, and a launched session then decodes
`video decoded=300 in 5000ms (60.0 fps) units=16524 at +282s`: a correct 1080p60
picture. On this class of board that picture is the problem, not the client. Over
the eight and a half minutes of one such round the two thermal zones went from
49.1 C to 60.3 C (`z0=59400 z1=60328` in the round log's last sample), with
`busy=0.85`, `load=1.80` and `MemAvailable` steady at 1.18 GB, and the seat was
unreachable right after that sample. The same 1080p hand-over at 24 fps held
77 minutes with the zones peaking at 55.7 C, which is what isolates the frame
count rather than the resolution, the bitrate, the session or the client.

So the client says what the seat can hold: `--stream-fps=N` rewrites the `fps`
number in the core's own settings file before the core starts - the number the
core puts into the CloudMatch request - and logs only the key and its two
numbers, because that file also carries the account's own values:

```console
opennowlite: the core's setting fps 30 -> 30
opennowlite: video decoded=151 in 5036ms (30.0 fps) units=21399 at +729s
```

The vendor answers the number it was asked for: 150 units per 5 s at 30.0 fps
instead of 300 at 60.

The second measurement is the hour itself, on the client the seat runs
(`opennowlite 1.0.7+release+git0+d35b8af15f-r2.22_arm64.deb`, installed over
`r2.21` before the round). The round ran from 2026-12-22 19:38 to 20:44 seat
time, launched as the desktop uid with `--auto-pilot --pilot-gap=5
--pilot-times=720 --poll-attempts=1200 --stream-fps=30 --media-dead=120`:

```console
opennowlite: the core's setting fps 30 -> 30
opennowlite: polling the allocation up to 1200 times
opennowlite: queue wait=182s attempts=84 queues left at the last poll=4 lowest seen=4
opennowlite: stream reply lite-start ok
opennowlite: pilot armed with 722 presses, first at +63s
opennowlite: video decoded=151 in 5028ms (30.0 fps) units=41236 at +1391s
opennowlite: video decoded=143 in 5001ms (28.6 fps) units=64240 at +2163s
opennowlite: video decoded=0 in 5013ms (0.0 fps) units=107372 at +3727s
opennowlite: media stopped at units=107372 for 120s at +3728s -- ending the session
opennowlite: stopping keys=2166 motions=102 submits=60166 refused=0 skipped=0 pilot=2 jiggle=703 move=0 reconnects=0
opennowlite: stream reply lite-stop ok
opennowlite: engine stopped
```

- **the hour is delivered**: 107,372 encoded video units at the 30.0 fps the
  client asked for is 3 579 s of stream, 59 min 39 s; the session clock was
  `+3728s` when the client closed it, so every second of the free tier's hour
  was spent on a live picture, and nothing was waited through except the
  vendor's own 182 s queue, which `--poll-attempts=1200` was there for.
- **the client notices the hour ending by itself.** The vendor keeps the
  connection open and stops sending frames: `units=` stops advancing and the
  decoder reports `decoded=0 in 5013ms`. `--media-dead=120` reads exactly that
  and ends the session, so a finished hour is a closed seat and a line in the
  log rather than a frozen frame held open. `stream reply lite-stop ok`
  afterwards is the vendor's own answer to that close.
- **the anti-AFK clock never needed a hand**: `jiggle=703` pointer moves, one
  every 5 s of the 62 min, `refused=0 skipped=0`, `pilot=2`, and
  `reconnects=0` - this round never needed r2.21's re-send path.
- the cost is not in the client. Its resident memory is flat at **71,320 kB**
  from the 400th sample to the last, the core at **56,796 kB** and 0 % CPU
  (it clears its own argv, which is why the process list shows it with an
  empty command line), and inside one sample of that round the client's
  decoder holds a full core at most (`opennow-lite#…#102.3` in the round
  log's own process list, 31-35 % in the steady samples). Board-wide, 2 946
  samples of the round give `busy` peak **1.60 cores**, hottest zone **59.3
  C**, total resident memory 385 MB to **515,748 kB**, `MemAvailable` floor
  **1,176,060 kB**; the round log's witnesses contain no kernel fault, no
  out-of-tree driver refusal, and the seat was reachable through the whole
  round, uptime continuous across it.

`settings.json` is left carrying `fps = 30` after such a round, so the next
launch of the same seat prints `the core's setting fps 30 -> 30` and the ask
is idempotent; a launch that wants the vendor's own default passes no
`--stream-fps` and touches nothing.
