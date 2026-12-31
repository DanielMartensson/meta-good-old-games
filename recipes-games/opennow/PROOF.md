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

## Licence

The fetched source is MIT, and `LIC_FILES_CHKSUM` checks the upstream license
file. The rest of what this recipe builds is free to use as well:

- Upstream's own third-party notice states that the bundled Linux builds do not
  enable FFmpeg's GPL, `version3` or `nonfree` component sets. The build script
  behind that only turns those switches on when the build asks for them by name,
  and this recipe never asks. The bundled encoder set is therefore the LGPL core
  plus the permissive libraries, and no GPL codec is downloaded or compiled.
- FFmpeg itself is LGPL, statically linked here, and this recipe supplies its
  source through `SRC_URI`, which is what the LGPL terms ask a distributor to be
  able to do.
- Qt is linked dynamically, as LGPL. SDL is zlib licensed, Opus and OpenH264 are
  BSD, and the icons and fonts carried by the UI are ISC, MIT, CC0 or OFL.
- The Rust dependencies of both workspaces were checked against the lockfiles
  this pin uses. Every one of them came back permissive: MIT, Apache, BSD,
  ISC, 0BSD, zlib, the Unicode license, or a choice of those. None of them is
  copyleft, and none of them is restricted to personal use.
- Upstream's frame-interpolation note keeps a reference to a third-party model's
  non-commercial terms, and says plainly that no such weights are in this tree.
  This recipe builds from the source tree, so nothing of that kind is ever
  downloaded here.

The deb installs the upstream license file and the third-party notices upstream
generates for its dependencies, under `/usr/share/doc/opennow`.

## What this file does not claim

The checks above are build and source checks. A live game launch needs a signed-in
account and the seat-side session rules from the OpenNOWLite notes.
