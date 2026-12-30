# OpenNOW - pins, checks, and known limits

This branch builds OpenNOW from the stable upstream `v1.0.8` tag. The fetch uses
OpenNOW's `main` branch because that tag is on `main`.

The recipe carries one patch:

```text
0001-keep-the-sign-in-card-out-of-the-layer-path.patch
```

It keeps the sign-in card and its main button out of the QML layer path. The patch
was checked against the `v1.0.8` tree before this branch used the pin, and it
applies there without reject.

## FFmpeg

OpenNOW's bundled streamer build needs FFmpeg source. The recipe supplies the FFmpeg
source tarball directly so the build does not clone during compile. The vendored
FFmpeg crate carries one common patch and the V4L2-request patch set. In the order
used by the build script, the patches land on a clean FFmpeg tree for this release.

## Versioning

The package version uses:

```text
PV = "1.0.8+release+git${SRCPV}"
```

The `+release+` segment keeps the package above older nightly-style package versions
already carried by seats. The pinned counter moves forward with the bump so the
new package replaces the older one instead of being refused as the same version.

## What this file does not claim

The checks above are build and source checks. A live game launch needs a signed-in
account and the seat-side session rules from the OpenNOWLite notes.
