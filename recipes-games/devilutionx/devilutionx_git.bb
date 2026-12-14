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

# The engine vendors nine dependencies through CMake's FetchContent, which
# wants the network at do_configure and gets none there. Each entry below is
# the exact source its own 3rdParty/<name>/CMakeLists.txt declares: same
# repository, same commit the file's URL names, and the SHA-256 of the
# downloaded bytes checked here. The MD5s in those CMakeLists files were
# compared against the same downloads and match for all nine.
#
# They are archives and not git:// entries because one of them cannot be
# fetched by the git protocol at all: diasurgical/sol2's commit 832ac772 is
# not reachable from any branch or tag (the fork's only branch is develop,
# and the engine's own comment calls the pinned commit "branch: devilutionx"),
# so `git fetch <url> refs/*:refs/*` never brings it in, while GitHub's
# archive endpoint serves it and `git fetch <url> 832ac772` does too. With
# every archive pinned by SHA-256 the stability the git rule is after is
# already there, so recipe QA's src-uri-bad is skipped for this recipe with
# that reason written next to it.
SRC_URI = " \
    git://github.com/diasurgical/devilutionX.git;protocol=https;branch=master \
    https://github.com/diasurgical/sol2/archive/832ac772c2cd3d9620d447e9e77897f7b5e806e3.tar.gz;name=sol2;downloadfilename=devilutionx-sol2.tar.gz \
    https://github.com/realnc/SDL_audiolib/archive/cc1bb6af8d4cf5e200259072bde1edd1c8c5137e.tar.gz;name=sdl-audiolib;downloadfilename=devilutionx-sdl-audiolib.tar.gz \
    https://github.com/walterschell/Lua/archive/3ed55a56eaa05c9221f40b3c07d0e908eb1067b0.tar.gz;name=lua;downloadfilename=devilutionx-lua.tar.gz \
    https://github.com/Tehreer/SheenBidi/archive/refs/tags/v2.9.0.tar.gz;name=sheenbidi;downloadfilename=devilutionx-sheenbidi.tar.gz \
    https://github.com/Neargye/magic_enum/archive/refs/tags/v0.9.7.tar.gz;name=magic-enum;downloadfilename=devilutionx-magic-enum.tar.gz \
    https://github.com/martinus/unordered_dense/archive/refs/tags/v4.4.0.tar.gz;name=unordered-dense;downloadfilename=devilutionx-unordered-dense.tar.gz \
    https://github.com/diasurgical/asio/archive/112f011842f4ae713b158a0fc57009f95c761a21.tar.gz;name=asio;downloadfilename=devilutionx-asio.tar.gz \
    https://github.com/diasurgical/libsmackerdec/archive/0aaaf8c94a097b009d844db0d44dd7cd0ff81922.tar.gz;name=libsmackerdec;downloadfilename=devilutionx-libsmackerdec.tar.gz \
    https://github.com/diasurgical/mpqfs/archive/1dc2407a9cd97eb7aaf8a0c184c70436871b7e5a.tar.gz;name=mpqfs;downloadfilename=devilutionx-mpqfs.tar.gz \
"
SRC_URI[sol2.sha256sum] = "c91d48ad1259b57d4ff1a70eee90c113eafb749384f07d95f5bc10b5e8916699"
SRC_URI[sdl-audiolib.sha256sum] = "5adc71bee3506b16c505c1662da73fcfdfd878914645784f80fc70db979533a5"
SRC_URI[lua.sha256sum] = "e9d1e1803d8f8a9b9343a7591abccdfc1c34be9cfbe00593f16993f49e71a8dc"
SRC_URI[sheenbidi.sha256sum] = "e90ae142c6fc8b94366f3526f84b349a2c10137f87093db402fe51f6eace6d13"
SRC_URI[magic-enum.sha256sum] = "b403d3dad4ef542fdc3024fa37d3a6cedb4ad33c72e31b6d9bab89dcaf69edf7"
SRC_URI[unordered-dense.sha256sum] = "3976399793e8cb4db1409ce15610fbd9e5e406ced4745f262d393a9311efbd88"
SRC_URI[asio.sha256sum] = "2f56a72c0ba18205b0b876f0918af5c918e69e0dd803b8c325bb2a5463bf66c6"
SRC_URI[libsmackerdec.sha256sum] = "c3a7fbc91531eee8989b1d281415adc0209d84ffc0437c6b0b4f677ae7fd3b41"
SRC_URI[mpqfs.sha256sum] = "bdeb4631c3cc3f936701b2368ee45d47b2e46ac67066eeea6a32637749be824d"
SRCREV = "080011e4c8ae82d07c943fa92561e26d920cae28"

INSANE_SKIP += "src-uri-bad"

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

# ZeroTier is the one dependency of the engine that is a whole network stack
# of its own (libzt: lwip, mbedtls, miniupnpc and the rest), and it exists for
# the ZeroTier join-code multiplayer only. DISABLE_ZERO_TIER=ON keeps the
# ordinary TCP/LAN multiplayer that asio carries and leaves libzt out of the
# build, which is what this single-player seat needs.
#
# The archives above unpack under ${UNPACKDIR}/<top directory>; every source
# is pinned, so FETCHCONTENT_FULLY_DISCONNECTED=ON makes a stray network read
# in do_configure a hard configure error instead of a silent fetch.
DEP_SRC_DIRS = " \
    -DFETCHCONTENT_SOURCE_DIR_SOL2=${UNPACKDIR}/sol2-832ac772c2cd3d9620d447e9e77897f7b5e806e3 \
    -DFETCHCONTENT_SOURCE_DIR_SDL_AUDIOLIB=${UNPACKDIR}/SDL_audiolib-cc1bb6af8d4cf5e200259072bde1edd1c8c5137e \
    -DFETCHCONTENT_SOURCE_DIR_LUA=${UNPACKDIR}/Lua-3ed55a56eaa05c9221f40b3c07d0e908eb1067b0 \
    -DFETCHCONTENT_SOURCE_DIR_SHEENBIDI=${UNPACKDIR}/SheenBidi-2.9.0 \
    -DFETCHCONTENT_SOURCE_DIR_MAGIC_ENUM=${UNPACKDIR}/magic_enum-0.9.7 \
    -DFETCHCONTENT_SOURCE_DIR_UNORDERED_DENSE=${UNPACKDIR}/unordered_dense-4.4.0 \
    -DFETCHCONTENT_SOURCE_DIR_ASIO=${UNPACKDIR}/asio-112f011842f4ae713b158a0fc57009f95c761a21 \
    -DFETCHCONTENT_SOURCE_DIR_LIBSMACKERDEC=${UNPACKDIR}/libsmackerdec-0aaaf8c94a097b009d844db0d44dd7cd0ff81922 \
    -DFETCHCONTENT_SOURCE_DIR_MPQFS=${UNPACKDIR}/mpqfs-1dc2407a9cd97eb7aaf8a0c184c70436871b7e5a \
"

# BUILD_TESTING=OFF keeps the googletest and google-benchmark targets out of
# the build; the seat has no use for them and OE has no reason to build them.
#
# The CMAKE_DISABLE_FIND_PACKAGE_* lines are not belt-and-braces: on this
# build host a Lua 5.5 tree exists in recipe-sysroot-native (it arrives with a
# native dependency), FindLua answers it for the 5.4 request, and its include
# directory then lands on the cross compile line ahead of Source/ -- where its
# ncurses menu.h shadowed the engine's Source/menu.h. Disabling the system
# lookup for all five dependencies the recipe pins makes the vendored trees
# the only answer, which is both what the pins are for and a cross build that
# cannot pick up a native library by accident.
EXTRA_OECMAKE = " \
    -DBUILD_TESTING=OFF \
    -DENABLE_CODECOVERAGE=OFF \
    -DDISABLE_ZERO_TIER=ON \
    -DFETCHCONTENT_FULLY_DISCONNECTED=ON \
    -DCMAKE_DISABLE_FIND_PACKAGE_Lua=ON \
    -DCMAKE_DISABLE_FIND_PACKAGE_SDL_audiolib=ON \
    -DCMAKE_DISABLE_FIND_PACKAGE_SheenBidi=ON \
    -DCMAKE_DISABLE_FIND_PACKAGE_unordered_dense=ON \
    -DCMAKE_DISABLE_FIND_PACKAGE_magic_enum=ON \
    ${DEP_SRC_DIRS} \
"

# OE's default DEBUG_PREFIX_MAP rewrites ${S} and ${B} but not the directory
# the FetchContent dependencies unpack into, so __FILE__ strings and DWARF in
# the engine still named ${UNPACKDIR}; map that prefix too instead of skipping
# the buildpaths QA check.
DEBUG_PREFIX_MAP_EXTRA:append = " -ffile-prefix-map=${UNPACKDIR}=${TARGET_DBGSRC_DIR}"

# Source/menu.h has the same basename as ncurses' menu.h. When a native
# package contributes its include directory ahead of the engine's own, as the
# native Lua tree did, selgame.cpp's `#include "menu.h"` picks the wrong header
# and loses gSaveNumber. The system find is disabled above; put the engine's
# Source directory first as well, so no other native header can shadow it.
CXXFLAGS:prepend = "-I${S}/Source "

# 3rdParty/SDL_audiolib/CMakeLists.txt ships a replacement for the
# dependency's own src/aulib_log.h (a std::format version, so SDL_audiolib
# does not need fmt) and installs it through FetchContent's PATCH_COMMAND.
# A source tree supplied through FETCHCONTENT_SOURCE_DIR_* is not patched, so
# the same file is copied here before configure runs; copy_if_different with
# the same content would be a no-op, and this copy is exactly that.
do_configure:prepend() {
    install -m 0644 ${S}/3rdParty/SDL_audiolib/aulib_log.h \
        ${UNPACKDIR}/SDL_audiolib-cc1bb6af8d4cf5e200259072bde1edd1c8c5137e/src/aulib_log.h
}

# The engine's own install() rules are gated on CPACK and on BUILD_ASSETS_MPQ,
# and the latter wants `smpq` (a Qt tool built from Launchpad tarballs) on the
# build host; without them `cmake --install` prints "Install configuration: \"\""
# and copies nothing. The recipe installs what it built itself: the binary,
# and the loose assets/ tree CMake generates from the pinned engine sources
# when smpq is absent (CMake/Assets.cmake). Source/utils/paths.cpp puts the
# asset directory at <exedir>/assets on Linux, so the binary finds it at
# /usr/bin/assets without any MPQ; the game data MPQ stays on the card.
do_install:append() {
    install -Dm 0755 ${B}/devilutionx ${D}${bindir}/devilutionx
    install -d ${D}${bindir}/assets
    cp -R ${B}/assets/. ${D}${bindir}/assets/
}

# The libraries the engine links at run time, since the recipe installs only
# the binary and its assets.
RDEPENDS:${PN} = "libsdl2 libsdl2-image libsdl2-mixer libogg libvorbis"

# OE's default FILES covers files directly in /usr/bin but not the assets
# directory next to the binary.
FILES:${PN} += "${bindir}/assets"
