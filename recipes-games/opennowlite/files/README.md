OpenNOWLite
===========

OpenNOWLite is the player. It asks the shipped OpenNOW core for a signed-in
session, then draws the stream with its own Wayland window and GStreamer pipeline.
The core keeps ownership of the account, catalog, consent, and allocation. The
client owns the picture, audio, keyboard, and pointer path.

What follows is what the installed binary's own `--help` answers, kept short.

## What it installs

```text
/usr/bin/opennow-lite                                 the client
/usr/bin/opennowlite                                  the launcher
/usr/lib/opennowlite/libopennowlite_streamer_ffi.so   the streamer carrier
```

OpenNOW's own streamer library is not replaced. OpenNOWLite loads its own copy
by absolute path, so the two clients never share a library.

## Build and install

Build on the build host:

```bash
bitbake opennow opennowlite
```

Find the debs under the machine's deploy directory:

```bash
find "$BUILDDIR"/tmp-*/deploy/deb -name 'opennow*_arm64.deb'
```

Relay the debs to the seat, install them there, and remove the copies from
`/tmp`. Install `opennow` too: it carries the core the launcher talks to.

```bash
dpkg -i opennow.deb opennowlite.deb
```

Do not compile OpenNOWLite on the seat.

## Run

Launch a game by title, which is the usual way:

```bash
opennowlite --launch-game-name="dark and darker"
```

Launch by the CloudMatch app id:

```bash
opennowlite --launch-game-id=<game-id>
```

Show the switch list:

```bash
opennowlite --help
```

A detached round keeps its own log:

```bash
setsid nohup opennowlite --launch-game-name="dark and darker" \
  >/home/weston/lite.log 2>&1 </dev/null &
```

The launcher pins the compositor's own user and Wayland session, so a root
console or a cron shell still lands on the desktop's window. When you start
`opennow-lite` directly instead, hold the session yourself:

```bash
XDG_RUNTIME_DIR=/home/weston WAYLAND_DISPLAY=wayland-1 \
  tail -f /dev/null | opennow-lite --launch-game-id=<game-id>
```

Log lines start with `opennowlite:`, and the input witness with
`opennowlite-input:`.

## Launch switches

```text
--launch-game-name=<name>   Find one title in the account catalog and launch it.
--launch-game-id=<id>       Launch that CloudMatch app id.
--data-dir=<path>           Point the shipped core at another account directory.
```

A name is matched case-insensitively against every title in the catalog list the
core answers, and the id comes from that item's own `launchAppId`. Exactly one
title carrying the name is what starts a launch: no match is refused with the
number of items the list answered, and more than one is refused with every
title and id printed so a human picks one and relaunches with that
`--launch-game-id`. A name and an id together is refused too, since that is one
launch asked for two ways. A launch is never started against a guessed title.

## Window and pointer switches

```text
--fullscreen                Open the stream full screen.
--width=<n> --height=<n>    Window size. Default 1920x1080.
--pipeline=<desc>           Draw the decoder chain in the window instead of the stream.
--test-pattern              Draw a test pattern, with no session at all.
--show-cursor               Keep the desktop arrow over the window.
--mouse-absolute            Put the pointer's place on the wire instead of a distance.
--mouse-look=<percent>      How much of a turn one swept pixel is worth, 25..400, 100 by default.
--no-pointer-lock           Keep the distance path without locking the seat's pointer.
```

The default pointer path sends a **distance** (the streamer's `MouseMove`), not
a place, because a measured place could not turn the camera past one half-turn.
Weston's relative pointer supplies deltas that are not clamped to the window, so
a hand that keeps moving keeps turning the camera. While that path is on, the
client locks the seat's pointer to its own surface with a oneshot
pointer-constraint, released the moment the pointer leaves, so it cannot trap the
pointer. `--mouse-absolute` is for a screen that is hit-tested at a stated point.
The seat's desktop arrow is not drawn over the window by default, because the
picture already carries the game's own pointer; `--test-pattern` and
`--pipeline` are how the window and the input path are proved without a session.

## Pointer sensitivity from the environment

The streamer reads these from the process environment once, and a client that
was execed bare cannot set them, so `--mouse-look` is the same scaling where it
can:

```text
OPENNOW_MOUSE_SENSITIVITY   0.1..3.0
OPENNOW_MOUSE_ACCELERATION  1.0..150.0
```

## Session-wait switches

```text
--poll-attempts=<n>      How many polls, 2 s apart, while the vendor still prepares the session. Default 1200.
--media-wait=<s>         How long to wait in silence for the first byte of picture. Default 600 s.
--stream-retry=<s>       Re-send the start line after this delay. Default 20 s.
--stream-retries=<n>     How many re-sends, with no new allocation and no new place in the queue. Default 5.
```

A session that was let in and then never connected to a picture is closed rather
than held, since it already paid the queue the account had to pay. While the
vendor is still holding the launch, `session.poll` answers the seat's own place
in the queue: that number is drawn on the window as `<n> QUEUES LEFT` with the
vendor's eta beside it, and put on the log every time it changes, so a long wait
reads as the turns ahead of this seat rather than as a clock over a dark slate.

## Input witness switches

```text
--debug-input                 Stamp every input submit with its offset in the session and the time the call took.
--debug-audio=<file>          Write the stream's Opus frames into a file.
--debug-audio-seconds=<s>     How much audio to keep. Default 60 s.
--record=<file>               Write a raw H.264 witness of the picture.
--record-seconds=<s>          How much picture to keep.
--record-from=<s>             Start that window this many seconds into the session.
```

Sound nobody is listening to and a picture nobody is looking at can still be
measured afterwards. The recorded window is a raw stream that may start mid-GOP,
so frames up to its next keyframe are not decodable. Write the record into a
directory the desktop user can write to; `/gamedata/run` is root-owned.

A `--record` file is the vendor's own fragment stream: a stock probe answers
`h264` with no dimensions and decodes no frame from it, so keep it for byte
comparison and read the log's counters as the picture witness. Do not expect to
open it as a clip.

## Auto-pilot

```text
--auto-pilot               Let the client drive the cloud game's own notices.
--pilot-at=<list>          Press once per notice at these seconds, each entry optionally suffixed.
--pilot-gap=<s>            How far apart the pointer jiggles that follow the list. Default 5 s.
--pilot-times=<n>          How many jiggles. Default 720, which is a free-tier hour.
--pilot-click              Click once at --pilot-point, 3 s after the last event.
--pilot-point=<W>x<H>      Where that click lands. The middle by default.
```

A `--pilot-at` entry is a second after the stream starts plus what to send:
`r` Return, `e` Escape, `s` Space, `c` a left click, `m` one pointer move written
`<dx>x<dy>`, `:k<scancode>` a physical seat key (`:k16` is the seat's q, `:k57`
its Space, `:k103` its Up arrow), `:m` one pointer move. An entry with no suffix
is a pointer move. The default list is `63:r,212:r`.

Everything after the list is a pointer jiggle, not a key: keys after the list are
measured to fail, because an Escape armed for a sign-up notice answered the game's
own "quit your current session and exit to desktop". The jiggle keeps the host's
idle timer down without swinging the camera the user is looking through. A clock
that presses twice per notice closes the host's own windows.

## Session rules

Only one client can use the core at a time: its data directory is locked while a
session is active. If the launcher says the data directory is already in use,
stop the live client or leftover core instead of starting over it.

Quit a running client with its own shortcut: press `o` on the seat's keyboard
while `Ctrl+Alt+Shift` are held.

```text
Ctrl+Alt+Shift+O
```

That key event stops the client: the engine stops, the stream stop goes to the
core, an open record is closed, the window goes away, and the core's data
directory lock is released for the next round. The client states the same
instruction in its own `--help` output.

If the seat's keyboard cannot be reached, send `TERM` to `opennow-lite` and to
the `opennow-core` it started. Never kill `weston`, `weston-keyboard`,
`weston-desktop-shell`, or `seatd`.

A launch that finds the core's `unresolved-allocation.json` - the dead session a
failed allocation left, which answers every new `session.create` with
`session_allocation_recovery_required` - moves that file into
`backup/<epoch>-unresolved-allocation.json` before it asks for a session, so a
new game no longer needs a hand to clear it first.

## Account rules

OpenNOWLite handles no password, cookie, or token. It relies on OpenNOW's core
store, so sign in with OpenNOW first. The normal store is:

```text
~/.config/OpenNOW/
```

A root console can write a store the desktop user cannot read. The launcher
re-executes as the desktop user; repair an existing root-owned store once:

```bash
chown -R weston:weston /home/weston/.config/OpenNOW
```

## Limits

This is for the `arm64` seat. It needs a Wayland desktop session, the V4L2
stateless H.264 decoder path, GStreamer base and bad plugins including
`waylandsink`, an OpenNOW core that is already signed in, and the audio path the
kernel supports. The seat's own game data is never downloaded here: the picture
arrives from the vendor's servers at run time.
