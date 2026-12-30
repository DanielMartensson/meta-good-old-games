OpenNOWLite
===========

OpenNOWLite is the player. It asks the shipped OpenNOW core for a signed-in
session, then draws the stream with its own Wayland window and GStreamer pipeline.
The core keeps ownership of the account, catalog, consent, and allocation. The
client owns the picture, audio, keyboard, and pointer path.

## What it installs

```text
/usr/bin/opennow-lite                                 the client
/usr/bin/opennowlite                                  the launcher
/usr/lib/opennowlite/libopennowlite_streamer_ffi.so   the streamer carrier
```

OpenNOW's own streamer library is not replaced. OpenNOWLite loads its own library
by absolute path.

## Build and install

Build on the build host:

```bash
bitbake opennowlite
```

Find the deb under the machine's deploy directory:

```bash
find "$BUILDDIR"/tmp-*/deploy/deb -name 'opennowlite*_arm64.deb'
```

Relay the deb to the seat, install it there, and remove the copy from `/tmp`:

```bash
dpkg -i opennowlite.deb
```

Do not compile OpenNOWLite on the seat.

## Run

Launch a game by id:

```bash
opennowlite --launch-game-id=<game-id>
```

Launch a game by name:

```bash
opennowlite --launch-game-name="dark and darker"
```

Show help:

```bash
opennowlite --help
```

The launcher keeps the desktop's Wayland session. If you start the client from a
script, preserve:

```bash
XDG_RUNTIME_DIR=/home/weston
WAYLAND_DISPLAY=wayland-1
```

and hold stdin open if the client is detached:

```bash
tail -f /dev/null | opennowlite --launch-game-id=<game-id>
```

## Useful options

```text
--width=<width>        Window width.
--height=<height>      Window height.
--fullscreen           Open the stream full screen.
--launch-game-id=<id>  Launch a CloudMatch app id.
--launch-game-name=<name> Find one title in the account catalog and launch it.
--data-dir=<path>      Ask the core to use another account data directory.
--record=<file>        Record a raw H.264 witness of the stream.
--record-seconds=<s>   How much picture to record.
--auto-pilot           Send periodic input so a hands-off round stays alive.
--pilot-at=<list>      Pick which notices the pilot answers.
--media-wait=<s>       Stop when the picture never arrives.
--media-dead=<s>       Stop when the picture stops advancing.
--stream-retry=<s>     Re-send the start line after this delay.
--stream-retries=<n>   How many times to re-send the start line.
```

Do not give both a game id and a game name. If a name matches more than one title,
the client refuses and prints the matching titles; then use `--launch-game-id`.

## Session rules

Only one client can use the core at a time. The core's data directory is locked
while a session is active. If the launcher says the data directory is already in
use, stop the live client or leftover core.

To quit normally, hold the quit shortcut for a short moment:

```text
Ctrl+Alt+Shift+O
```

If that does not work, send `TERM` to the `opennow-lite` process and to the
`opennow-core` it started. Never kill the desktop's own Wayland processes.

## Account rules

OpenNOWLite does not handle a password, cookie, or token. It relies on OpenNOW's
core store. Sign in with OpenNOW first. The normal store is:

```text
~/.config/OpenNOW/
```

A root console can write a store the desktop user cannot read. The launcher
re-executes as the desktop user. Repair an existing root-owned store once:

```bash
chown -R weston:weston /home/weston/.config/OpenNOW
```

## Limits

This is for the `aarch64` seat. It needs:

- a Wayland desktop session;
- the V4L2 stateless H.264 decoder path;
- GStreamer base and bad plugins, including `waylandsink`;
- an OpenNOW core that is already signed in;
- the audio path supported by the kernel.
