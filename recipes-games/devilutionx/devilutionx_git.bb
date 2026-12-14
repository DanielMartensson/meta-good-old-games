SUMMARY = "DevilutionX - the open-source engine for the original Diablo (1996)"
DESCRIPTION = "DevilutionX is the reimplementation of Blizzard's Diablo, and \
like every other row of this layer it is an engine only: the game data is put \
on the seat by hand. Its own README states the free part of that data is \
enough to play the shareware demo: `spawn.mpq` from the devilutionx-assets \
release is used in place of `DIABDAT.MPQ`, and the README of this recipe \
directory carries the exact commands. Nothing under this recipe downloads or \
installs any game data, and the seat's data directory is the operator's own. \
The engine reaches the panel the way every SDL game in this layer does, over \
the wayland socket of the weston session user."
HOMEPAGE = "https://github.com/diasurgical/devilutionX"

# LICENSE.md at the repository root is the Sustainable Use License, not a GPL
# text, and it is the file that decides what may be done with this build:
#
#   You may use or modify the software only for your own internal business
#   purposes or for non-commercial or personal use.
#   You may distribute the software or provide it to others only if you do so
#   free of charge for non-commercial purposes.
#
# This layer is an unpriced personal build for one seat and the raw image is
# handed over free, which sits inside those two clauses; the license text
# itself travels with the package through do_populate_lic.
LICENSE = "LicenseRef-Sustainable-Use"
NO_GENERIC_LICENSE[LicenseRef-Sustainable-Use] = "LICENSE.md"
LIC_FILES_CHKSUM = "file://LICENSE.md;md5=47c8990046a6b617fc6348ca69440715"

SRC_URI = "git://github.com/diasurgical/devilutionX.git;protocol=https;branch=master"
SRCREV = "080011e4c8ae82d07c943fa92561e26d920cae28"

# The project's own version comes from its CMake project() line; the git
# suffix is the recipe's own, as in the ioquake3 and openjazz recipes here.
PV = "0.0+git${SRCPV}"

# PKGR pinned like the rest of this layer, so the deb version stays comparable
# across rebuilds.
PKGR = "r0.01"

inherit cmake pkgconfig

# Its CMake looks for the system package first and only vendors a dependency
# when the system one is missing, so this is the Debian list of its own
# docs/building.md (cmake g++ libsdl2-dev libsodium-dev libpng-dev libbz2-dev
# libsdl2-image-dev) plus the audio decoders the sound code links, and
# gettext-native because the HUD strings are compiled with msgfmt. SDL2
# rather than SDL1/SDL3: CMakeLists.txt:33-34 answer OFF for both, and SDL2
# is the library every other engine in this layer already carries.
DEPENDS = "libsdl2 libsdl2-image libsdl2-mixer libpng bzip2 zlib libogg libvorbis libsodium gettext-native"

# BUILD_TESTING=OFF keeps the googletest and google-benchmark targets out of
# the build; the seat has no use for them and OE has no reason to build them.
EXTRA_OECMAKE = "-DBUILD_TESTING=OFF -DENABLE_CODECOVERAGE=OFF"

# The libraries the engine links at run time, since the recipe installs only
# the binary, its desktop entry and its icon.
RDEPENDS:${PN} = "libsdl2 libsdl2-image libsdl2-mixer libogg libvorbis"

# CMakeLists.txt installs the engine's own desktop entry, icon and data
# directory, and OE's default FILES covers ${datadir}/applications but not
# the rest, which is what makes do_package stop with
#   Files/directories were installed but not shipped
FILES:${PN} += "${datadir}/devilutionx ${datadir}/icons ${datadir}/pixmaps"
