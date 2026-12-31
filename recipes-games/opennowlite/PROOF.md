# OpenNOWLite - pins, patch notes, and limits

This branch builds OpenNOWLite from the stable upstream OpenNOW `v1.0.8` tag. The
upstream source is fetched from OpenNOW's `main` branch because that tag is on
`main`.

## The patch

The recipe applies one patch:

```text
0001-hand-encoded-media-to-the-host.patch
```

It turns OpenNOW's streamer into a carrier for the already-encoded picture and
audio. OpenNOWLite then feeds those packets into its own GStreamer chain instead
of letting the core decode and present them. The patch applies to the `v1.0.8`
tree before compilation and adds the encoded-media tap used by the client.

## The client source

The C client is built beside the patched streamer library. It includes the streamer
header from the patched tree, so the client and the library use the same carrier
contract.

## Versioning

The recipe uses:

```text
PV = "1.0.8+release+git${SRCPV}"
```

The `+release+` segment keeps the package above older nightly-style package names
already carried by seats. The counter moves forward with the pin bump so the new
package installs over the older installed package.

## Licence

The source this recipe fetches is the same MIT release, and the recipe's own
license check is the plain MIT text. The lite build selects no streamer backend
feature, so:

- it does not compile the bundled FFmpeg at all; the H.264 side of this client
  comes from the vendored OpenH264 decoder, which is BSD licensed;
- the client itself is this layer's own C source, and the patch it applies to
  the fetched tree is ours too;
- the Rust dependencies of the workspace were checked against the lockfile this
  pin uses, and every one of them is permissive: MIT, Apache, BSD, ISC, 0BSD,
  zlib, the Unicode license, or a choice of those. None of them is copyleft,
  and none of them is restricted to personal use.

Nothing in this recipe downloads game data: the picture comes off the vendor's
servers at run time, which is the seat's own business with the vendor, not a
file this layer ships.

## A round run at this pin

One Dark and Darker round was run with the 1.0.8 client installed on the seat.
The name resolved to one title in the account catalog, the session was let in
after the vendor's own queue, the encoded picture units and the audio frames
arrived and were consumed by the client's own pipeline, the auto-pilot's pointer
jiggles were sent, and a `TERM` ended the round with the stream stop answered
`ok`, the record closed, and no leftover client or core.

The dead allocation the previous attempt had left was moved into the core's
backup directory by the client itself, exactly as the switch notes say.

One caveat about `--record`. The file it writes is the vendor's own fragment
stream, and a stock probe answers `h264` with no dimensions and decodes no frame
from it, so keep that file for byte-level comparison and read the log's own
counters as the picture witness.

## Live use

A live game launch needs the seat's signed-in OpenNOW account and the one-client
rule described in the README. See that file before running a session.
