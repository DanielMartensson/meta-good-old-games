SUMMARY = "Jazz² Resurrection - the Jazz Jackrabbit 2 engine, built without any game data"
DESCRIPTION = "Jazz Jackrabbit 2 is a 1998 Apogee Games platformer whose Windows binary \
(x86 JAZZ2.EXE) cannot run on the seat at all, and whose engine the seat has no other way \
back from: OpenJazz carries a Jazz Jackrabbit 2 branch behind -DENABLE_JJ2=ON, and that branch \
does not compile at the pin this layer uses - repairing the bare drawRect() calls (jj2eventframe.cpp:650, \
jj2levelframe.cpp:142-144, jj2levelplayerframe.cpp:904) only uncovers the next layer of breakage in \
jj2levelload.cpp, which calls createSurface() and enableColorKey() that fork deleted, assigns a Point \
where an int belongs (line 587) and subtracts a difficultyType enum from an int (line 894). Jazz² \
Resurrection is a different project: a from-scratch reimplementation of the same engine in C++, GPL-3.0, \
which reads the original game's data files (Anims.j2a / AnimsSw.j2a, the levels, tilesets, episodes and \
music, in their original .j2a .j2l .j2t .j2e .j2m .j2b .j2v .j2s forms) rather than a converted format, and \
carries its own nCine-based renderer, its own asset converter that turns the original data into its own \
package on first start, and its own level scripting. This recipe builds that engine only: the game data is \
the owner's own copy of Apogee's shareware episode, installed by hand, and this recipe carries none - the \
README in this directory says where it goes and what command opens it. That is a licensing decision, not a \
missing download: the episode is freely downloadable, but every carrier of it is a Windows self-extractor rather \
than an archive - measured on the two shareware carriers, J2swc123.exe (20,069,847 B) and jazz2swf.exe \
(11,019,236 B) are both PE32 GUI executables with no PK header, whose payload starts after the last PE section \
at a \"DiDi\" + 0xDEADBABE marker, and 7-Zip answers \"Cannot open the file as archive\" for both, so no \
recipe here could unpack one and none is asked to. Nothing here carries any content. The engine needs a window, \
a renderer, sound and its own content tree: NCINE_PREFERRED_BACKEND=SDL2 gives the window and the input, and \
the seat already carries SDL2 for every other engine here. NCINE_PREFERRED_RHI=OpenGL with NCINE_RHI_GL_PROFILE=ES2 \
is the renderer this seat can use: the board has no desktop GL at all and draws through Vivante's gcnano \
stack - the seat carries libegl-gcnano, libgles1-gcnano and libgles2-gcnano, and /usr/lib/libEGL.so.1 and \
/usr/lib/libGLESv2.so.2 come from them - and the same stack is what the FTEQW row of this layer builds against, \
which also finds only EGL_CLIENT_APIS = OpenGL_ES there. ES2 is chosen over upstream's own ES3 default for ARM \
Linux because gcnano is an OpenGL|ES 2.0 stack; ES2 is a supported desktop profile (Docs/Building.dox: every \
profile builds on every platform that can provide the matching client library, and PS Vita pins the profile to \
ES2), and the tree carries Sources/nCine/Graphics/RHI/GL/GLEs2HeaderShims.h exactly to keep that profile \
compilable. The headers and link libraries come from DEPENDS on gcnano-userland-multi-binary-stm32mp, which \
stages usr/include/EGL/egl.h, usr/include/GLES2/gl2.h and usr/lib/libEGL.so and libGLESv2.so into the sysroot. \
NCINE_WITH_AUDIO=ON brings OpenAL for the output device, with libvorbis for .ogg, libmpg123 for .mp3 and libopenmpt \
for the module music the levels play. NCINE_LINUX_PACKAGE=jazz2 without NCINE_PACKAGED_CONTENT_PATH is the \
installed-package layout, and it is what the code resolves: Sources/Jazz2/ContentResolver.cpp:592 then compiles \
Content/ to NCINE_INSTALL_PREFIX \"/share/jazz2/Content/\", and with no Content/ next to /usr/bin/Jazz2 it takes \
Source/ and Cache/ from $XDG_DATA_HOME/jazz2/ (so ~/.local/share/jazz2/Source/ for weston, uid 1000), falling \
back to /usr/share/jazz2/Source/ only when the per-user tree has no Anims.j2a or AnimsSw.j2a. So the owner's own \
data tree is one directory and no launcher is needed, which is also why this recipe writes no wrapper script. \
This build is for my own use and is not redistributed."
HOMEPAGE = "https://github.com/deathkiller/jazz2-native"
BUGTRACKER = "https://github.com/deathkiller/jazz2-native/issues"

# LICENSE is the GNU GPL v3 text, so v3-or-later, and Docs/ThirdParty.dox opens by
# repeating it for the whole tree, then lists the parts linked in: nCine, jsoncpp,
# Corrade and Quill under MIT, AngelScript and zlib and SDL2 under zlib licenses,
# OpenAL under LGPL, libvorbis and libopenmpt BSD-3, ENet and IXWebSocket under MIT,
# so nothing there is incompatible with a GPL-3 binary. AngelScript, ENet, IXWebSocket,
# jsoncpp, stb, pdqsort, parallel-hashmap, ulc, libxm and vadpcm are all vendored under
# Sources/Dependencies, which is why this build fetches nothing at do_compile.
LICENSE = "GPL-3.0-or-later"
LIC_FILES_CHKSUM = "file://LICENSE;md5=1f8c1ae8257d27b3fd8abb2585c76f1c"

# Pin: tag 3.9.0 (81f315f1), the newest release tag when this recipe was written. Pinned to a
# tag rather than to master's tip on purpose: this build passes a long list of NCINE_* option
# names, and this tree's option set moves (the ES2/ES3/Core profile split and the software renderer
# are recent), so a release tag is a tree whose own Docs/Building.dox describes the options below.
SRC_URI = "git://github.com/deathkiller/jazz2-native.git;protocol=https;branch=master"
SRCREV = "81f315f1f62d1716c489df349e5ebfdc017603da"

PV = "3.9.0+git${SRCPV}"
PKGR = "r0.01"

inherit cmake pkgconfig

# The libraries cmake/ncine_imported_targets.cmake looks for with find_package: find_package(SDL2)
# (this repo's cmake/FindSDL2.cmake, which finds /usr/include/SDL2/SDL.h and libSDL2 in the sysroot),
# find_package(OpenGLES2) for the renderer (cmake/FindOpenGLES2.cmake looks for GLES2/gl2.h, GLESv2,
# EGL/egl.h and EGL, i.e. exactly what gcnano-userland-multi-binary-stm32mp stages), find_package(OpenAL),
# find_package(Vorbis), cmake/FindMpg123.cmake and find_package(libopenmpt) for the audio file formats,
# find_package(CURL) for the update check and the online server list, and find_package(ZLIB).
# libpng is left out on purpose: the find_package(PNG) call in cmake/ncine_imported_targets.cmake is
# commented out there, and the tree decodes its PNGs through its vendored stb reader.
DEPENDS = "libsdl2 gcnano-userland-multi-binary-stm32mp openal-soft libvorbis libogg mpg123 libopenmpt curl zlib"

# NCINE_DOWNLOAD_DEPENDENCIES=OFF is the offline switch. cmake/ncine_imported_targets.cmake only
# downloads its prebuilt dependency archive when NOT CMAKE_CROSSCOMPILING (the comment there says those
# archives are host-architecture binaries), but its find modules still fetch and compile sources as a
# fallback, so the option is turned off explicitly and every library above comes from the sysroot instead.
# SDL2 rather than GLFW: the seat's image already carries libsdl2-2.0-0 for every other engine here.
# OpenGL + ES2 is the seat's own GL stack, measured (see DESCRIPTION). LegacyGL, Software, Vulkan,
# D3D11 and Metal are left out: the first wants desktop GL, Software is a CPU rasterizer this seat does
# not need since gcnano already draws in software, Vulkan has no driver the seat's users can reach, and
# the last two are Windows and Apple only.
# The editor (WITH_EDITOR), the multiplayer transport and the AngelScript editor tools are off: the editor
# is a desktop tool, one seat with one gamedata mount has nothing to play multiplayer against, and that
# keeps ENet, IXWebSocket and the script API tools out of the binary. NCINE_WITH_BACKWARD=OFF keeps elfutils
# and libdw out of the runtime dependencies. NCINE_WITH_XMP=OFF picks libopenmpt over libxmp for the module
# music, which is this tree's own default on Linux. NCINE_VERSION_FROM_GIT=OFF because the git data is
# not in the unpacked tree bitbake hands cmake. NCINE_CREATE_CONTENT_SYMLINK=OFF so the build does not
# link a Content/ directory into the work tree, and NCINE_LINKTIME_OPTIMIZATION=OFF because LTO across
# this many static libraries only costs the do_compile wall.
EXTRA_OECMAKE = " \
    -DNCINE_DOWNLOAD_DEPENDENCIES=OFF \
    -DNCINE_PREFERRED_BACKEND=SDL2 \
    -DNCINE_PREFERRED_RHI=OpenGL \
    -DNCINE_RHI_GL_PROFILE=ES2 \
    -DNCINE_WITH_AUDIO=ON \
    -DNCINE_WITH_VORBIS=ON \
    -DNCINE_WITH_MPG123=ON \
    -DNCINE_WITH_OPENMPT=ON \
    -DNCINE_WITH_XMP=OFF \
    -DNCINE_WITH_WEBP=OFF \
    -DNCINE_WITH_IMGUI=OFF \
    -DNCINE_WITH_TRACY=OFF \
    -DNCINE_WITH_BACKWARD=OFF \
    -DNCINE_WITH_ANGELSCRIPT_TOOLS=OFF \
    -DWITH_EDITOR=OFF \
    -DWITH_MULTIPLAYER=OFF \
    -DWITH_ONLINE_MULTIPLAYER=OFF \
    -DWITH_WEBSOCKET=OFF \
    -DNCINE_CREATE_CONTENT_SYMLINK=OFF \
    -DNCINE_LINKTIME_OPTIMIZATION=OFF \
    -DNCINE_VERSION_FROM_GIT=OFF \
    -DNCINE_LINUX_PACKAGE=jazz2 \
"

# The libraries the built binary links against, so the deb's Depends names them and the seat gets
# them beside it. libegl-gcnano and libgles2-gcnano are named rather than the gcnano recipe's own
# packages because those are the package names the runtime libraries on the seat belong to (/usr/lib/libEGL.so.1
# and /usr/lib/libGLESv2.so.2 answer to `dpkg -S` as libegl-gcnano and libgles2-gcnano); the seat already
# carries both, so this adds nothing to the image.
RDEPENDS:${PN} = "libsdl2 openal-soft libvorbis libogg mpg123 libopenmpt zlib libegl-gcnano libgles2-gcnano"

# cmake/ncine_installation.cmake installs the game's own Content tree (its sprites, shaders, fonts and
# translations - the ones its own UI needs, not any game data) under share/jazz2/Content, and the icon and
# desktop entry under share/icons and share/applications. FILES:${PN} does not cover those, which is what
# makes do_package stop with "Files/directories were installed but not shipped".
FILES:${PN} += "${datadir}/jazz2 ${datadir}/icons ${datadir}/applications"
