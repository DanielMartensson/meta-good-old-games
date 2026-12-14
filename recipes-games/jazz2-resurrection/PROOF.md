# Jazz² Resurrection - engine build, package and the seat round

The record behind [README.md](README.md): what is pinned, why the renderer is the one
it is, what the package holds, and what the seat measured. The engine is
`deathkiller/jazz2-native` (Jazz² Resurrection) at tag `3.9.0`; no game data is
installed by this layer, and the row keeps that as a hand install.

## Pin and offline build

| what | value |
| --- | --- |
| upstream | `github.com/deathkiller/jazz2-native` |
| pin | tag `3.9.0` |
| licence | `LICENSE` at the repository root: GNU GPL v3, so `GPL-3.0-or-later` |

`NCINE_DOWNLOAD_DEPENDENCIES=OFF` is the offline switch. It matters twice: the
imported-targets file only downloads its prebuilt dependency archive when it is *not*
cross-compiling (the comment there says those archives are host-architecture binaries),
and its find modules - `Findlibopenmpt`, `FindLz4`, `FindZstd` - would otherwise fetch
and compile sources as a fallback. Everything the configure step looks for now comes
from the sysroot.

AngelScript, ENet, IXWebSocket, jsoncpp, stb, pdqsort, parallel-hashmap, ulc, libxm
and vadpcm are vendored under `Sources/Dependencies/`, so this build has no third-party
download at all, and `Docs/ThirdParty.dox` lists the licences of the parts linked in:
nCine, jsoncpp, Corrade and Quill under MIT, AngelScript and SDL2 under zlib licences,
OpenAL under LGPL, libvorbis and libopenmpt BSD-3. Nothing there conflicts with a GPL-3
binary.

## The renderer: ES2 on this seat's own GL stack

This is the first engine in the layer that renders through the seat's GL rather than
drawing into an SDL2 surface, so the choice was measured rather than assumed:

| measured on the seat | result |
| --- | --- |
| `dpkg -S /usr/lib/libGLESv2.so.2` | `libgles2-gcnano` |
| `dpkg -S /usr/lib/libEGL.so.1` | `libegl-gcnano` |
| desktop GL | none: there is no `libGL.so` on the card |
| headers and link libraries | staged by `gcnano-userland-multi-binary-stm32mp`: `usr/include/GLES2/gl2.h`, `GLES3/gl3.h`, `EGL/egl.h`, `usr/lib/libEGL.so`, `libGLESv2.so` |

That is Vivante's gcnano stack, the same one the FTEQW row of this layer builds
against, and it is an OpenGL|ES stack only. So the recipe passes
`NCINE_PREFERRED_RHI=OpenGL` with `NCINE_RHI_GL_PROFILE=ES2` and depends on that
recipe for the headers: upstream's own default on ARM Linux is `ES3`, and `ES2` is
deliberate - the tree documents every profile as building wherever the matching client
library exists, pins `ES2` for the PS Vita for exactly this reason, and carries
`Sources/nCine/Graphics/RHI/GL/GLEs2HeaderShims.h` to keep the strict-ES2 header path
compilable. `Core` and `LegacyGL` need desktop GL, `Vulkan` has no driver the seat's
users reach, and `Software` would leave the working gcnano path unused.

The options switched off are the desktop and multiplayer paths: `WITH_EDITOR`,
`WITH_MULTIPLAYER`, `WITH_ONLINE_MULTIPLAYER`, `WITH_WEBSOCKET` (which keeps ENet,
IXWebSocket and the script API tools out of the binary), `NCINE_WITH_BACKWARD` (elfutils
and libdw out of the runtime dependencies), `NCINE_WITH_IMGUI`, `NCINE_WITH_TRACY`,
`NCINE_WITH_WEBP`, and `NCINE_WITH_XMP=OFF`, which picks libopenmpt over libxmp for
the module music - upstream's own choice on Linux. `NCINE_LINUX_PACKAGE=jazz2`
without `NCINE_PACKAGED_CONTENT_PATH` is the packaged-install layout: `ContentResolver.cpp`
then compiles `Content/` into `<prefix>/share/jazz2/Content/` and takes `Source/` and
`Cache/` from `$XDG_DATA_HOME/jazz2/`, with `<prefix>/share/jazz2/Source/` as the
fallback. `NCINE_VERSION_FROM_GIT=OFF` because the git data is not in the tree bitbake
unpacks.

## The package

```
$ bitbake jazz2-resurrection
NOTE: Tasks Summary: Attempted 5366 tasks of which 5305 didn't need to be rerun and all succeeded.

tmp/deploy/deb/cortexa35/jazz2-resurrection_3.9.0+git0+81f315f1f6-r0.01_arm64.deb
```

| item | value |
| --- | --- |
| deb | 1.8 MB, sha256 `b2c6176503a887a188e36e7d6e0af804746cd9ab1796497c7f076cd57863c676` |
| entries | 419 |
| `/usr/bin/jazz2` | 4,003,952 B |
| `/usr/share/jazz2/Content/` | 368 files: the engine's own menu art, no game data |

`readelf -d` on the binary is the renderer measurement repeated:

```
NEEDED  libEGL.so.1   libGLESv2.so.2   libSDL2-2.0.so.0   libopenal.so.1
NEEDED  libvorbisfile.so.3  libopenmpt.so.0  libcurl.so.4  libz.so.1  libstdc++.so.6
```

The two GL entries are the gcnano SONAMEs the card carries, and there is no desktop
`libGL` in the list. `FILES:${PN}` has to be extended for `share/jazz2`, `share/icons`
and `share/applications`: upstream's install rules put the engine's own content tree,
icon and desktop entry there, and the default file list leaves `do_package` stopping at
"installed but not shipped".

## Installing on the seat

Three of the runtime dependencies are not in the image, and one of them is a dependency
of a dependency:

```
dpkg: dependency problems prevent configuration of jazz2-resurrection:
  jazz2-resurrection depends on libopenmpt; ...
```

`libopenmpt` names `glibc-gconv-iso8859-15`, which the image does not carry either. With
those four debs in one `dpkg -i` run everything configures:

```
ii glibc-gconv-iso8859-15  2.43+git-r0.0
ii jazz2-resurrection      3.9.0+git0+81f315f1f6-r0.01
ii libopenmpt              0.8.6-r0.0
ii openal-soft             1.24.3-r0.0
```

`libegl-gcnano`, `libgles2-gcnano`, `libsdl2-2.0-0`, `libvorbis`, `libogg0`, `mpg123`
and `libz1` were already on the card, so the engine adds nothing to the image beyond
itself, OpenAL, libopenmpt and that gconv split package.

## The seat round, 14 Dec 2026

Nothing else was running: `games=0 weston=1` before the first command.

`--version` was checked first, because it is the one path that must not open a window
(`Sources/Main.cpp:2933` returns `PrintVersion` before the application exists):

```
Jazz² Resurrection 3.9.0
```

Then one instance, fullscreen, as the weston session user:

```bash
export HOME=/home/weston XDG_RUNTIME_DIR=/home/weston WAYLAND_DISPLAY=wayland-1
export SDL_VIDEODRIVER=wayland SDL_AUDIODRIVER=alsa
/usr/bin/jazz2 /fullscreen /log:file:jazz2-session1.log
```

| when | state |
| --- | --- |
| 12 s | pid 9379 alive, argv `/usr/bin/jazz2 /fullscreen /log:file:jazz2-session1.log` |
| 24 s | same pid, `weston=1` |
| after TERM (KILL fallback not needed) | `games=0 weston=1`, no process left |

The log is the proof, in this order:

```
nCine::RHI::GL::GLRhiCapabilities::GLRhiCapabilities() ‡ GL_KHR_debug: true
nCine::RHI::GL::GLRhiCapabilities::GLRhiCapabilities() ‡ GL_ARB_texture_storage: false
nCine::RHI::GL::GLRhiCapabilities::GLRhiCapabilities() ‡ GL_OES_compressed_ETC1_RGB8_texture: true
nCine::ALAudioDevice::Init() ‡ Sources: 255 (M) / 1 (S)
nCine::RHI::GL::GLShaderProgram::ImportReflection() ‡ Shader program 3 - sampler uniform 0 : "uTexture" (reflected)
GameEventHandler::OnInitialize() ‡ Rendering resolution: 1920x1080 (720x405)
```

No `GL_ARB_*` answers true while the `GL_OES_*` ones do: that is an OpenGL|ES 2.0 context
on the gcnano driver, and the shaders compile there - programs one, two and three reflect
their uniforms, samplers and attributes. `Rendering resolution: 1920x1080 (720x405)` is
`/fullscreen` measured: the panel at its own size, with the game's internal picture
scaled over it. The operator at the panel confirmed the picture, twice.

With no game data installed the engine names the directory it wants, which is the
instruction the README repeats:

```
GameEventHandler::RefreshCache() ‡ Cache not found, recreating it
GameEventHandler::RefreshCache() ‡ Cannot open "…/Source/Anims.j2a" file! Make sure Jazz Jackrabbit 2 files are present in "/home/weston/.local/share/jazz2/Source" directory.
Jazz2::UI::Cinematics::LoadCinematicsFromFile() ‡ Cannot load "intro.j2v" - Cinematics skipped
```

It still draws its own menu from the installed `Content/`, and it made its own trees
under `/home/weston/.local/share/jazz2/` including `Source/`.

## One thing this round had to be cleared first

The first start logged:

```
Death::IO::FileSystem::CreateDirectories() ‡ Cannot create directory "/home/weston/.local/share/jazz2" with error 13 (Permission denied)
```

`/home/weston/.local/share` belonged to root: earlier rounds of this layer had started
games as root rather than as the session user, and left `chocolate-doom`, `ioquake3`,
`NanoBrowser` and `diasurgical` directories there. After `chown -R 1000:1000
/home/weston/.local` the same command line created its own `Source/` and `Cache/`
without complaint. Two rules follow for every row here, not only this one: the XDG
trees in that home must belong to uid 1000, and a game is started as the session
user.

No screenshot is kept in `shots/` for this row: `weston-screenshooter` names its file
with the seat's own clock, which ran an hour behind, so the frames on the card could
not be told apart from the previous round's, and the fullscreen measurement above
instead comes from the engine's own resolution line plus the operator's confirmation.

## Why no data is fetched, measured

| carrier | what it is | why nothing uses it |
| --- | --- | --- |
| `J2swc123.exe`, `jazz2swf.exe` | PE32 GUI executables, no `PK\x03\x04` anywhere; payload begins after the last PE section at a `DiDi` + `0xDEADBABE` marker, "Digital Dimensions Install" | 7-Zip calls them "not an archive"; the payload is that installer's own container, so it is a Windows-side job |
| `Jazz2Demo.bin` (macOS) | a MacBinary with a `Jazz2Demo.sit` data fork; it unpacks completely | its `Animssw.j2a` header carries one extra 32-bit field, so the engine's gate at `Sources/Jazz2/Compatibility/JJ2Anims.cpp:310` (`magicUnknown == 0x18080200`) refuses the file |

The shareware episode is free to download, and Apogee's own shareware agreement permits
distributing it; what is missing is a carrier this build could unpack and this engine
would accept. So the row is an engine plus instructions, and nothing here is
redistributed.

## Files

| File | What it is |
| --- | --- |
| `jazz2-resurrection_git.bb` | the engine: pin, the option list above, sysroot dependencies, package file list |
| `README.md` | build, install on the seat, where the episode goes, how to play |
| `PROOF.md` | this file |
