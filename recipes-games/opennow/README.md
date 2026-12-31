# OpenNOW - the sign-in client and the OpenNOW window

This recipe builds the normal OpenNOW client. It is the part that owns sign-in,
the catalog, the CloudMatch consent, and the account store. OpenNOWLite uses the
same core for the session and draws the picture itself.

## Load it

```bash
bitbake opennow
```

Copy the `arm64` deb to the seat and install it with:

```bash
dpkg -i opennow.deb
```

The package installs:

```text
/usr/bin/opennow
/usr/bin/opennow-qt
/usr/bin/opennow-core
/usr/bin/nanobrowser
/usr/lib/libopennow_streamer_ffi.so
```

## Run it

Start it with the desktop's Wayland session:

```bash
XDG_RUNTIME_DIR=/home/weston WAYLAND_DISPLAY=wayland-1 opennow
```

In the app, choose the backend the machine offers and choose **H.264** for the
stream. This build uses the bundled FFmpeg path that carries the V4L2-request
patches, which is the path this board's VPU needs.

To keep the interface on the simpler renderer and get useful terminal counters:

```bash
export OPENNOW_RENDERER=opengl
export OPENNOW_LOG_PRESENT=1 OPENNOW_LOG_FRAME_RATES=1
opennow 2>&1 | tee -a /home/weston/.runs/opennow.log
```

## Sign-in and the account store

OpenNOW keeps its account under:

```text
~/.config/OpenNOW/
```

If the client is started from a root console, it writes a root-owned store that a
later desktop run cannot read. The launcher re-executes as the desktop user, so
the normal desktop account is used. If a root-owned store was already made, repair
it once:

```bash
chown -R weston:weston /home/weston/.config/OpenNOW
```

A scripted launch must hold stdin open because the core reads its RPC from stdin:

```bash
tail -f /dev/null | opennow
```

## One client at a time

The core keeps an exclusive lock over its data directory. Do not start OpenNOW and
OpenNOWLite at the same time. If the launch says the data directory is already in
use, find the live client or leftover core and stop that process. Do not kill
`weston`, `weston-keyboard`, `weston-desktop-shell`, or `seatd`.

## Patches

OpenNOW keeps one patch in this layer: it keeps the sign-in card out of the QML
layer pass. The other old streaming patches are not here.

## Licence

The source this recipe fetches is MIT, and the check sums the upstream license
file. What the deb links is also free:

- the FFmpeg built into the streamer library is the LGPL FFmpeg release, and this
  build does not turn on the GPL, `version3` or `nonfree` component sets, so no
  GPL encoder or decoder is compiled in and nothing extra is downloaded for it;
- Qt is linked dynamically, as LGPL;
- the media and input libraries the clients use (Opus, OpenH264, SDL) are BSD or
  zlib licensed.

The deb installs the upstream license file and its generated third-party notices
under `/usr/share/doc/opennow`, so the seat carries the license texts of the
binaries it runs.

## Details

The pin, patch checks, licence checks, and known limits are kept in [PROOF.md](PROOF.md).
