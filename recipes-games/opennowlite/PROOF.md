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

## Live use

A live game launch needs the seat's signed-in OpenNOW account and the one-client
rule described in the README. See that file before running a session.
