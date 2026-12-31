# OpenNOWLite - its own Wayland streaming window

OpenNOWLite uses the OpenNOW core for sign-in and the session, but it draws the
picture itself. The picture arrives as encoded media and goes through the client's
own GStreamer pipeline into a Wayland window. This keeps the stream away from
OpenNOW's Qt presentation path.

## Load it

```bash
bitbake opennowlite
```

Copy the `arm64` deb to the seat and install it with:

```bash
dpkg -i opennowlite.deb
```

The package installs:

```text
/usr/bin/opennow-lite
/usr/bin/opennowlite
/usr/lib/opennowlite/libopennowlite_streamer_ffi.so
```

## Run it

Launch by game id:

```bash
opennowlite --launch-game-id=<game-id>
```

Launch by title:

```bash
opennowlite --launch-game-name="dark and darker"
```

Use exactly one launch method. A name is resolved through the signed-in core's
catalog, and the launch starts only when the title is found cleanly.

To keep a detached log:

```bash
XDG_RUNTIME_DIR=/home/weston WAYLAND_DISPLAY=wayland-1 \
  setsid nohup opennowlite --launch-game-name="dark and darker" \
  >/gamedata/run/lite.log 2>&1 </dev/null &
```

The log prefix is `opennowlite:`.

## One client at a time

OpenNOW and OpenNOWLite cannot stream at the same time. The core keeps a lock over
the account directory. Check for a live client before launching, and stop the orphan
instead of starting over it.

Quit a running client with its own shortcut: press `o` on the seat's keyboard
while `Ctrl+Alt+Shift` are held.

```text
Ctrl+Alt+Shift+O
```

That stops the client cleanly: engine stopped, stream stop sent to the core,
record closed, window gone, and the core's data directory lock released. The
client states the same instruction in its own `--help` output.

If the seat's keyboard cannot be reached, send `TERM` to the client and the
`opennow-core` it started.
Do not kill `weston`, `weston-keyboard`, `weston-desktop-shell`, or `seatd`.

## Account store

The client does not store its own credential. It asks the OpenNOW core to use the
existing signed-in account under:

```text
~/.config/OpenNOW/
```

If a launch says authentication is required, sign in with OpenNOW first. If an
old failed allocation blocks a new launch, the client moves the dead allocation into
the core's backup directory before starting the new session.

## Files

The switch details are in `files/README.md`. The pin, patch notes, licence checks, and
limits are in [PROOF.md](PROOF.md).
