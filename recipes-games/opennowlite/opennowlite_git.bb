SUMMARY = "OpenNOWLite - a separate Wayland streaming window for GeForce NOW"
DESCRIPTION = "OpenNOWLite is the plan-B client for this board: it opens its \
own Wayland window for the stream instead of hosting the picture in \
opennow-qt, draws it with GStreamer (waylandsink plus the SoC's stateless V4L2 \
H.264 decoder, fed with the vendor's H.264 and Opus bytes through appsrc) and \
keeps the seat's keyboard and pointer as a separate input pipeline. The native \
streamer of the released upstream OpenNOW v1.0.8 is used only to carry the \
input and the already-encoded media to Nvidia: it never decodes here, because \
the encoded packets are tapped out of it and handed to this program's own \
pipeline. Only the shipped opennow-core binary is asked for sign-in, the \
catalog and the CloudMatch consent, and only over its JSON-lines RPC."
HOMEPAGE = "https://github.com/OpenCloudGaming/OpenNOW"
BUGTRACKER = "https://github.com/OpenCloudGaming/OpenNOW/issues"

LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/MIT;md5=0835ade698e0bcf8506ecda2f7b4f302"

# Everything this recipe downloads is free to use. The fetched tree is MIT, the
# client and the one patch applied to that tree are this layer's own work, and
# the lite build names no streamer backend feature, so it never compiles the
# bundled FFmpeg: the H.264 side comes from the vendored OpenH264 decoder, which
# is BSD. The crates the workspace resolves were checked against the lockfile
# this pin carries: MIT, Apache, BSD, ISC, 0BSD, zlib and choices among those.
# Nothing non-free is downloaded here, and no game data is downloaded here either
# - the picture arrives from the vendor's servers at run time.

# This recipe builds from OpenNOW's own repository, not from a copied source
# tree. It uses the same stable v1.0.8 pin as the opennow recipe next door. BitBake
# applies this recipe's one patch over the fetched tree before the Rust library is
# built, so the tree is upstream's v1.0.8 tree plus this layer's encoded-media
# carrier patch. The recipe builds the streamer library from
# `native/opennow-streamer`, then compiles the small C client against the patched
# header from the same tree. The file is still named `opennowlite_git.bb` because
# that name is what gives the package its name, `opennowlite`.
SRC_URI = "git://github.com/OpenCloudGaming/OpenNOW.git;protocol=https;branch=main \
           file://0001-hand-encoded-media-to-the-host.patch \
           file://opennow-lite.c \
           file://opennowlite-launch.sh"
SRCREV = "6099270dca3e9b0f59b9f889c0666d3f0e9adca8"

# The version has to sort above the packages the boards already carry. The
# +release+ segment keeps this stable pin ahead of older nightly-style strings
# in the version comparison, and it also says plainly that the pin is the
# released v1.0.8 tag.
PV = "1.0.8+release+git${SRCPV}"

# Under scarthgap the git fetch unpacked the repository under its own git/ directory
# and this recipe followed it with S = "${UNPACKDIR}/git". wrynose's oe-core pins the
# destination itself (meta/conf/bitbake.conf:418 BB_GIT_DEFAULT_DESTSUFFIX = "${BP}"
# and :421 S = "${UNPACKDIR}/${BP}"), and insane.bbclass:1446 stops the build when a
# recipe re-states that assignment, so the source root here is plain ${S} and the
# crate tree is reached as
# ${S}/native/opennow-streamer: the same path, and the same cargo workspace, that
# the opennow recipe next door drives inside its own upstream checkout. The patch
# is applied at ${S}, which is why its hunks carry paths under native/. The two
# file:// entries land in ${UNPACKDIR} itself, which is where the app's compile line
# reads them from, and the generated protocol headers sit there too.

# The one patch this recipe carries, and it IS applied: it is in SRC_URI after the
# git fetch, so bitbake's patch task runs it with patch -p1 over the fetched tree
# at ${S} before anything compiles - which is why its hunks carry paths under
# native/ and why the tree this recipe builds is upstream's tree plus this delta,
# the same shape the vendored tree used to be by hand. Upstream's streamer decodes
# the media itself and only publishes decoded frames, which is what opennow-qt needs
# and what this client does not want: paying for a decode here and re-encoding for
# GStreamer would spend the board's VPU twice for one picture. The patch adds an
# encoded-media tap to that same streamer, so the H.264 and Opus packets the vendor
# sends are forwarded to this program without being touched, while the Rust side
# keeps owning the NVST connection, the input protocol and the session's lifecycle.
# What it adds, and what the tree therefore contains once the task has run, is the
# EncodedMediaKind/EncodedMediaPacket/EncodedMediaTap pair, MediaSink::with_tap(),
# spawn_passthrough_linux(), a validate_backend() bypass for a device-less engine,
# and the encoded_media_callback plus media_passthrough fields of OpenNowStreamerConfig.
#
# The header the app includes is the one that lands in the fetched tree under
# native/opennow-streamer/crates/opennow-streamer-ffi/include, so the layout the app
# fills and the layout the Rust side validates are one file and cannot drift apart;
# that include directory carries exactly one header, opennow_streamer_ffi.h, which
# is what the patch's first hunk extends.

# The PR-server counter resets whenever the recipe changes, so it stays pinned
# and moves forward whenever the client source moves, which lets the new deb
# install over the older package already on the seat instead of being refused as
# the same version.
PKGR = "r2.24"

DEPENDS = " \
    gstreamer1.0 \
    gstreamer1.0-plugins-base \
    gstreamer1.0-plugins-bad \
    wayland \
    wayland-protocols \
    wayland-native \
"

# Build-only, and each one comes from a place that demands it unconditionally,
# exactly as the opennow recipe documents for its CMake-driven cargo build:
#   - libdrm and udev: opennow-streamer-platform-linux's v4l2 module is
#     compiled with no #[cfg] at all on Linux, so the FFI build needs them
#     whatever cargo features are selected.
#   - vulkan-loader and vulkan-headers: the same crate's default feature is
#     vulkan, so its bindings compile with no cargo feature selected.
#   - libsdl3: opennow-streamer-platform depends on sdl2 unconditionally.
#   - cmake-native: sdl2-sys's build script cross-builds vendored SDL2 with
#     cmake, which has to come from the build host.
#   - rust-1.89.0-host: cargo, rustc and the aarch64 rust-std this workspace
#     (edition 2024) is built with.
DEPENDS += " libdrm udev vulkan-loader vulkan-headers libsdl3 cmake-native rust-1.89.0-host"

inherit pkgconfig

# The streamer's C-compiling dependencies (sdl2-sys, opus bindings, the cc
# crates) resolve their compilers and tools the way the opennow recipe had to
# teach it, so this is the same environment that recipe installs:
#   - ONE PATH export, with the rust host toolchain first, the task's own
#     native sysroot (which carries cmake-native and the wrapped cross
#     drivers) in the middle and /usr/bin last, where the host's plain cc,
#     gcc, g++, ld, ar and as live. A second, later "export PATH=${PATH}:/usr/bin"
#     would clobber the rust prefix and cargo would fail with rustc not found.
#   - CARGO_HOME: the shared crate cache on the build host, primed by hand
#     once per Cargo workspace (the opennow recipe documents why there is no
#     SRC_URI for crates and names the two workspaces to prime), and --offline
#     --locked here, so this build never reaches for the LAN. That is why a
#     missing entry shows up as "failed to select a version for the requirement
#     rustls = ^0.23 (locked to 0.23.48): candidate versions found which didn't
#     match: 0.23.43" - a priming gap on that machine, not a pin error.
#   - HOST_CC=gcc: cc-rs runs host-side build scripts (the ones compiling
#     C for the build machine) and CC here is the aarch64 target driver,
#     which rejects x86-only flags, so host compiles are steered at gcc.
#   - CMAKE: sdl2-sys's build script cross-builds vendored SDL2 with cmake
#     and takes the program from here rather than from PATH.
do_compile:prepend() {
    export PATH="${TMPDIR}/rust-1.89.0-host/bin:${PATH}:/usr/bin"
    export CARGO_HOME="${HOME}/.cargo"
    export HOST_CC="gcc"
    export CMAKE="${WORKDIR}/recipe-sysroot-native/usr/bin/cmake"

    # The aarch64 cross drivers staged for this recipe have a dead default
    # sysroot (/not/exist), so any bare aarch64-ostl-linux-gcc invocation
    # cannot find the target libc, crt1.o, crti.o or crbegin.o. Replace the
    # unversioned drivers in place with a wrapper that re-executes the real
    # driver with the machine flags and an absolute --sysroot, the same
    # idiom the opennow recipe uses: in place rather than as a PATH shadow,
    # so a bare name through PATH and a cached full path both reach the
    # wrapper, and idempotent, because a wrapper's first bytes are the sh
    # shebang and a restored ELF driver's are not.
    tcdir="${WORKDIR}/recipe-sysroot-native/usr/bin/aarch64-ostl-linux"
    for n in gcc g++ c++; do
        pw="${tcdir}/aarch64-ostl-linux-${n}"
        [ -f "${pw}" ] || continue
        [ "$(head -c 9 "${pw}" 2>/dev/null)" = "#!/bin/sh" ] && continue
        mv "${pw}" "${pw}.real"
        printf '#!/bin/sh\n# opennowlite-sysroot-wrap\nexec %s/aarch64-ostl-linux-%s.real -mcpu=cortex-a35+crc -mbranch-protection=standard --sysroot="%s/recipe-sysroot" "$@"\n' \
            "${tcdir}" "${n}" "${WORKDIR}" > "${pw}"
        chmod +x "${pw}"
    done

    # cargo's cross build needs the target's own link driver, and it has to be
    # the wrapped one above: the aarch64 drivers have a dead default sysroot, so
    # a bare name would fail with ld: cannot find crt1.o/crti.o/crtbegin.o. The
    # opennow recipe's conditional block exported the plain "gcc" and let PATH
    # resolve it to this toolchain directory; naming the wrapped driver itself
    # here keeps the request independent of PATH ordering.
    export CARGO_TARGET_AARCH64_UNKNOWN_LINUX_GNU_LINKER="${WORKDIR}/recipe-sysroot-native/usr/bin/aarch64-ostl-linux/aarch64-ostl-linux-gcc"
}

# The window is this program's: an xdg-shell toplevel created here, with the
# Wayland display handed to waylandsink through GstWlDisplayHandleContextType
# and the surface through the GstVideoOverlay window handle, so no Qt and no
# compositor module is involved and the picture fills the window this program
# owns. xdg-shell is generated from the sysroot's wayland-protocols.
#
# The FFI library is built for this machine out of the fetched tree with this
# recipe's patch already applied to it, with no backend feature selected: the
# media path here is a passthrough, so the opennow-streamer backends (VA-API,
# bundled FFmpeg and its nv-codec-headers) are not needed and are not pulled in.
# The result is installed under this
# recipe's own directory and dlopened by absolute path, so OpenNOW's own
# /usr/lib/libopennow_streamer_ffi.so is never written over, never linked
# against and never loaded by this process' link step.
do_compile() {
    wayland-scanner client-header \
        ${STAGING_DATADIR}/wayland-protocols/stable/xdg-shell/xdg-shell.xml \
        ${WORKDIR}/xdg-shell-client-protocol.h
    wayland-scanner private-code \
        ${STAGING_DATADIR}/wayland-protocols/stable/xdg-shell/xdg-shell.xml \
        ${WORKDIR}/xdg-shell-protocol.c

    # The relative-pointer protocol carries the hand's own unclamped delta,
    # which is what lets the camera turn past the window edge; the pointer-
    # constraints protocol keeps the seat's pointer on this surface so those
    # deltas keep arriving. Both are unstable v1 and both are staged by the
    # wayland-protocols dependency above.
    wayland-scanner client-header \
        ${STAGING_DATADIR}/wayland-protocols/unstable/relative-pointer/relative-pointer-unstable-v1.xml \
        ${WORKDIR}/relative-pointer-unstable-v1-client-protocol.h
    wayland-scanner private-code \
        ${STAGING_DATADIR}/wayland-protocols/unstable/relative-pointer/relative-pointer-unstable-v1.xml \
        ${WORKDIR}/relative-pointer-unstable-v1-protocol.c
    wayland-scanner client-header \
        ${STAGING_DATADIR}/wayland-protocols/unstable/pointer-constraints/pointer-constraints-unstable-v1.xml \
        ${WORKDIR}/pointer-constraints-unstable-v1-client-protocol.h
    wayland-scanner private-code \
        ${STAGING_DATADIR}/wayland-protocols/unstable/pointer-constraints/pointer-constraints-unstable-v1.xml \
        ${WORKDIR}/pointer-constraints-unstable-v1-protocol.c

    # The app first, so a broken app fails this task in seconds instead of
    # after the Rust library below has been built. -ldl: the streamer's
    # symbols come from dlopen, and this recipe must not carry OpenNOW's
    # library at link time. -I${WORKDIR} is where the generated protocol
    # headers are, and the second -I is the vendored tree's own copy of the
    # streamer's C header, so opennow-lite.c is compiled against the very
    # header the library below is built from.
    #
    # gstreamer-app-1.0 is the appsrc library (libgstapp-1.0.so.0): it is a
    # separate shared object from libgstreamer-1.0, so GstAppSrc's symbols are
    # undefined at link time without it, and it has its own pkg-config file
    # rather than being part of gstreamer-1.0's Libs.
    ${CC} ${CFLAGS} ${CPPFLAGS} -I${WORKDIR} -I${UNPACKDIR} \
        -I${S}/native/opennow-streamer/crates/opennow-streamer-ffi/include \
        -o opennow-lite \
        ${UNPACKDIR}/opennow-lite.c ${WORKDIR}/xdg-shell-protocol.c \
        ${WORKDIR}/relative-pointer-unstable-v1-protocol.c \
        ${WORKDIR}/pointer-constraints-unstable-v1-protocol.c \
        ${LDFLAGS} -ldl $(pkg-config --cflags --libs gstreamer-1.0 gstreamer-app-1.0 gstreamer-video-1.0 gstreamer-wayland-1.0 wayland-client)

    # The streamer library, from the vendored tree, for this machine.
    # No --target would be the opennow idiom, but it is not what this graph
    # needs: the lite build selects no backend feature, so the vendored OpenH264
    # C++ is compiled from source by openh264-sys2 with cc-rs, and cc-rs takes
    # the architecture to compile for from cargo's TARGET build-script variable.
    # Without --target that is the *host* triple, because rust-1.89.0-host's
    # rustc prints no "Target:" line in --version --verbose (confirmed here), so
    # cc-rs believes it is on x86_64 and appends the host bitsize switch to
    # every aarch64 compile:
    #     aarch64-ostl-linux-g++.real: error: unrecognized command-line option
    #     '-m64'
    # which fails the openh264-sys2 build command. The opennow recipe never hit
    # this because linux-ffmpeg-bundled gets the H.264 codec from the bundled
    # FFmpeg instead, so no cc-rs C++ is compiled there. rustc already produced
    # aarch64 code through its built-in default target, so naming the triple
    # only makes cargo state it, which gives cc-rs the right architecture and
    # puts the artifacts one directory deeper.
    cd ${S}/native/opennow-streamer
    cargo build --offline --locked --lib --release \
        --package opennow-streamer-ffi --target aarch64-unknown-linux-gnu \
        --target-dir ${WORKDIR}/rust-target
}

do_install() {
    install -d ${D}${bindir}
    install -m 0755 opennow-lite ${D}${bindir}/opennow-lite
    install -m 0755 ${UNPACKDIR}/opennowlite-launch.sh ${D}${bindir}/opennowlite

    # The streamer library this recipe built, in its own directory: the file
    # name is this package's, so nothing here can be confused with the
    # library OpenNOW ships, which stays byte-identical on the board. With
    # --target the artifact sits under the triple's own directory.
    install -d ${D}/usr/lib/opennowlite
    install -m 0644 ${WORKDIR}/rust-target/aarch64-unknown-linux-gnu/release/libopennow_streamer_ffi.so \
        ${D}/usr/lib/opennowlite/libopennowlite_streamer_ffi.so
}

FILES:${PN} += "${bindir}/opennow-lite ${bindir}/opennowlite /usr/lib/opennowlite/libopennowlite_streamer_ffi.so"

# Runtime pieces: waylandsink is the bad feature package that also carries
# libgstwayland-1.0.so.0, appsrc lives in gstreamer1.0 (libgstapp-1.0.so.0,
# which the link line takes from gstreamer-app-1.0.pc), the SoC's
# stateless H.264 decoder v4l2slh264dec is already in this image, and the
# Opus element the audio path needs is gstreamer1.0-plugins-base's own
# split package for its opus feature, which layers/meta-watermelon-wine's
# bbappend turns that feature on for. libopus is the runtime library that
# element and the streamer library link against.
RDEPENDS:${PN} += " \
    gstreamer1.0 \
    gstreamer1.0-plugins-base \
    gstreamer1.0-plugins-good \
    gstreamer1.0-plugins-bad-waylandsink \
    gstreamer1.0-plugins-base-opus \
    libopus \
"

# The Rust library is linked by rustc's own driver and arrives pre-stripped,
# without the GNU hash table the ldflags test looks for and with the build
# directory inside its debug info. All three are the same expected facts the
# opennow recipe records for its Rust artifacts. The C app is not pre-stripped,
# so it gets a -dbg package, and that .debug file still names the workdir the
# xdg-shell protocol C file was compiled in, which is the same buildpaths
# finding the opennow recipe records for its own artifacts.
INSANE_SKIP:${PN} += "already-stripped ldflags buildpaths"
INSANE_SKIP:${PN}-dbg += "buildpaths"

# The launcher and the client are runtime data of the base package.
KEYWORDS = "GeForce;cloud;gaming;lite;window;"
