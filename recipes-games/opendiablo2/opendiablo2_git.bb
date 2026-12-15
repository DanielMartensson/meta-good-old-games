SUMMARY = "Open Diablo II - the Diablo II engine, built without any game data"
DESCRIPTION = "Diablo II is a 2000 Blizzard ARPG whose executable cannot run on the seat at all, and the \
engine here is its only free-code route back: OpenDiablo2 reimplements the same game in Go on top of \
ebiten, which draws through GLFW. The project stopped in 2021 and the README points at its successor \
(Abyss Engine), so this row is the last build of the original engine; the Abyss row of this layer follows \
it for the same game. This recipe builds the engine and nothing else: what the engine asks for is the \
retail MPQ set, named in its own defaults (patch_d2.mpq and d2exp.mpq for the game and Lord of the \
Restoration, then d2xmusic, d2xtalk, d2xvideo, d2data, d2char, d2music, d2sfx, d2video, d2speech), so \
there is no free payload to fetch and none is asked for; the README in this directory says where those \
files go and how the game is started from there. The window question decided the build flags: GLFW picks \
one window backend per build and this seat has X11 not at all, so the build tags are wayland and gles2 \
and the sources compiled are the wl_ ones, linked against the Wayland-side set the seat already carries \
for weston - dpkg -S on the seat answers wayland for the wayland libraries and libxkbcommon0 for \
libxkbcommon.so.0 - and against libGLESv2, which on this board belongs to libgles2-gcnano exactly as \
in the jazz2 and fteqw rows; there is no desktop libGL on the card, and which of those libraries the \
finished binary really keeps is measured further down. The EGL link library comes from ebiten rather \
than GLFW, and EGL and GLES2 headers come from DEPENDS on gcnano-userland-multi-binary-stm32mp, which \
stages usr/include/EGL, usr/include/GLES2 and usr/include/GLES3 plus the two link stubs. One build step \
the Wayland backend of this vendored GLFW includes six generated Wayland protocol headers, and go build \
has no code generation step, so do_configure generates them with wayland-scanner from the wayland-protocols \
XML files and puts that directory on the CGO include path. Nothing else in this build downloads anything: \
this is the layer's first Go recipe, so all 44 modules the dependency closure resolves are pinned as \
gomod:// entries with their archive checksums, and the 39 further go.mod files the 1.16 module graph wants \
are pinned as mod=1 entries. ebiten, GLFW, akara, otto and the rest are vendored or pinned, and ebiten's \
OGG decoding is pure Go, so no C library beyond the GL and Wayland set above is compiled in. The game's \
code is GPL-3.0, which is what LICENSE carries, and the linked parts (ebiten Apache-2.0, GLFW zlib-licensed, \
Go BSD, restruct MPL-2.0) are all compatible with shipping a GPL-3 binary. This build is for my own use \
and is not redistributed."
HOMEPAGE = "https://github.com/opendiablo2/opendiablo2"
BUGTRACKER = "https://github.com/opendiablo2/opendiablo2/issues"

# LICENSE is the GNU GPL v3 text at the repository root.
LICENSE = "GPL-3.0-or-later"
LIC_FILES_CHKSUM = "file://src/${GO_IMPORT}/LICENSE;md5=1ebbd3e34237af26da5dc08a4e440464"

# Pin: master's tip, 7f92c571 (21 Oct 2021), the last commit of the project as it stands; the only
# tag in the repository (v0.1-pre-alpha) is an early snapshot whose tree cannot be built with the
# module list below, so the pin is the tip and the version says so.
GO_IMPORT = "github.com/OpenDiablo2/OpenDiablo2"
SRC_URI = "git://github.com/opendiablo2/opendiablo2.git;protocol=https;branch=master;destsuffix=src/${GO_IMPORT}"
SRCREV = "7f92c571bf04057a7fbdfb5d25a486f7d775e3c3"

PV = "0.1+git${SRCPV}"
PR = "r0.01"

inherit go-mod pkgconfig

# The dependency closure, pinned as far as go asks. go mod download resolves 44 modules for
# this go.mod (ebiten 2.0.2 and its vendored GLFW, akara for the logging, otto for the game
# scripting, blast for the RLE art, restruct, uuid, the x/image and x/exp parts, profile,
# testify and the rest), and the 1.16 module graph additionally reads 39 go.mod files of modules
# that resolution prunes away; the mod=1 lines are those, and without them the offline
# do_compile stops asking for a module it has no checksum for.
SRC_URI += " \
    gomod://dmitri.shuralyov.com/gpu/mtl;version=v0.0.0-20190408044501-666a987793e9;sha256sum=ca5330901fcda83d09553ac362576d196c531157bc9c502e76b237cca262b400 \
    gomod://github.com/BurntSushi/xgb;version=v0.0.0-20160522181843-27f122750802;sha256sum=f52962c7fbeca81ea8a777d1f8b1f1d25803dc437fbb490f253344232884328e \
    gomod://github.com/JoshVarga/blast;version=v0.0.0-20180421040937-681c804fb9f0;sha256sum=5616bab3ba74bb9f366a203908b5e45cb52836c6012c6f82c3fa7a37a0803d63 \
    gomod://github.com/creack/pty;version=v1.1.9;sha256sum=20edfcc27afd7991780bc91ca523d26999ea025e41f60bc5ed71bbac00e175e2 \
    gomod://github.com/davecgh/go-spew;version=v1.1.1;sha256sum=6b44a843951f371b7010c754ecc3cabefe815d5ced1c5b9409fb2d697e8a890d \
    gomod://github.com/go-gl/glfw/v3.3/glfw;version=v0.0.0-20200707082815-5321531c36a2;sha256sum=2fbdc5f1454a8d1f8057a9a98b1c92110502eedde27ca1fc62647a8265784507 \
    gomod://github.com/go-restruct/restruct;version=v1.2.0-alpha;sha256sum=54bb2e4a7ca297c8580e54d9c879d2ecffddd97992c6c763cbe527daf6b04ad2 \
    gomod://github.com/gofrs/flock;version=v0.8.0;sha256sum=816d8ac38372193f0de91a66666544df0a7363d6c003a36e7be632330081cba4 \
    gomod://github.com/google/uuid;version=v1.1.2;sha256sum=5d52fee1f44cf85dbba03f1bd6098a15a131e32c0e45839b352d69aceb7babfc \
    gomod://github.com/gravestench/akara;version=v0.0.0-20201014060234-a64208a7fd3c;sha256sum=2bcafc73012be32490525664880ece03417bb2eb32d55791a843f30f4528cca8 \
    gomod://github.com/hajimehoshi/bitmapfont/v2;version=v2.1.0;sha256sum=51d9e96186f6484169ffc0e218538f21911327289169c8ccf36f85472503f505 \
    gomod://github.com/hajimehoshi/ebiten/v2;version=v2.0.2;sha256sum=b414bdab1a41d87a0d04ba1c7264d637f89db5158950d720fb4b1e5f6d13833b \
    gomod://github.com/hajimehoshi/file2byteslice;version=v0.0.0-20200812174855-0e5e8a80490e;sha256sum=e954e8941de2ed458b4b4346ecddce02440b3bb4ba837410ac64277ab17a127c \
    gomod://github.com/hajimehoshi/go-mp3;version=v0.3.1;sha256sum=98986063d5e47124bf063d14daca00f0988ba877e31db553d7e0c712de3f16a3 \
    gomod://github.com/hajimehoshi/oto;version=v0.6.8;sha256sum=33c9f76d08f86a435b7ba10282a66110cf08c04765cb0d9a6c286955ff04b2d3 \
    gomod://github.com/jakecoffman/cp;version=v1.0.0;sha256sum=ec84e46b3166644115e72feb053b394872db80dc54bbb77c7cf8925f655ab625 \
    gomod://github.com/jfreymuth/oggvorbis;version=v1.0.1;sha256sum=4a12e0930135a2eeae2f9782879cb62520961232c3c9ef9384db28863d15144c \
    gomod://github.com/jfreymuth/vorbis;version=v1.0.0;sha256sum=b5e50b3bb093e9804b6688f15f6c440b82c4b5ef0fcebeffe3b0cf0948f06c59 \
    gomod://github.com/kr/pty;version=v1.1.1;sha256sum=10474d7a875cbd2b9d74c9bb8fb99264b7863f204c7610607797ff18d580bf00 \
    gomod://github.com/kr/text;version=v0.2.0;sha256sum=368eb318f91a5b67be905c47032ab5c31a1d49a97848b1011a0d0a2122b30ba4 \
    gomod://github.com/niemeyer/pretty;version=v0.0.0-20200227124842-a10e7caefd8e;sha256sum=2dcb7053faf11c28cad7d84fcfa3dd7f93e3d236b39d83cff0934f691f860d7a \
    gomod://github.com/pkg/browser;version=v0.0.0-20180916011732-0a3d74bf9ce4;sha256sum=b845f84fbf08bba75401a4eff94c01c9e2c668fa1b43016e835bd60c6a8b4e87 \
    gomod://github.com/pkg/errors;version=v0.9.1;sha256sum=d4c36b8bcd0616290a3913215e0f53b931bd6e00670596f2960df1b44af2bd07 \
    gomod://github.com/pkg/profile;version=v1.5.0;sha256sum=9a86a46cd275b0d22a34bc45c43f50a3e1eec1c8f236d6d6ca9bb273b1407ba7 \
    gomod://github.com/pmezard/go-difflib;version=v1.0.0;sha256sum=de04cecc1a4b8d53e4357051026794bcbc54f2e6a260cfac508ce69d5d6457a0 \
    gomod://github.com/robertkrimen/otto;version=v0.0.0-20200922221731-ef014fd054ac;sha256sum=7bee8eadd533dd1109d98896c05790761539a72ff3ff54fa73f5ed6eb37c30f4 \
    gomod://github.com/stretchr/objx;version=v0.1.0;sha256sum=1fa10dab404ed7fc8ed2a033f8784187d5df3513ced3841ce39e46d37850eb1d \
    gomod://github.com/stretchr/testify;version=v1.7.0;sha256sum=5a46ccebeff510df3e2f6d3842ee79d3f68d0e7b1554cd6ee93390d68b6c6b34 \
    gomod://github.com/yuin/goldmark;version=v1.2.1;sha256sum=e07c8cb16aa0b42dc9eaf0f922e25e330af3a39d8e8404c8c6e04bba406aa7b2 \
    gomod://golang.org/x/crypto;version=v0.0.0-20200622213623-75b288015ac9;sha256sum=aeaac2684d693207a90f491b0303e881e58c014e96d27b0ebb7fe6937dfc1e76 \
    gomod://golang.org/x/exp;version=v0.0.0-20201008143054-e3b2a7f2fdc7;sha256sum=b9a51d772627f8a9e0fd28707090a63fdd6cb4c1d130a0f1658b696c6f38d19b \
    gomod://golang.org/x/image;version=v0.0.0-20200927104501-e162460cd6b5;sha256sum=36053b2ca95eaca1bccbfbbd27fcb586360b863548209be95de15d5229834648 \
    gomod://golang.org/x/mobile;version=v0.0.0-20200801112145-973feb4309de;sha256sum=dfee3a0d49191cb0ff2dcb5b8b4795f030a37e4b0011694c4b09e1fff2fba734 \
    gomod://golang.org/x/mod;version=v0.3.1-0.20200828183125-ce943fd02449;sha256sum=df0f2ce5be78cc218171a8907f4783dde57ad89db933369149459a279de9ac52 \
    gomod://golang.org/x/net;version=v0.0.0-20200822124328-c89045814202;sha256sum=22ea306ad6c9100c636c165dc05a64265d0f985452a9f1edf32b561b620ae762 \
    gomod://golang.org/x/sync;version=v0.0.0-20200625203802-6e8e738ad208;sha256sum=4f85cd72215659329468d957ac6ae397b37ad62ca32caaee2705a2395aef13e1 \
    gomod://golang.org/x/sys;version=v0.0.0-20210119212857-b64e53b001e4;sha256sum=f250c2512dc7a43d4c8f473fe911308b9041630b00b51b1abf30a29c4d510140 \
    gomod://golang.org/x/text;version=v0.3.0;sha256sum=ea3068395503d3c7ef8ce16a286f75c8c93882c25a66c2aa6c8e2ad4da7a9ae0 \
    gomod://golang.org/x/tools;version=v0.0.0-20201009162240-fcf82128ed91;sha256sum=687bc4ecf88584ad864afb34d78e3c6daa7ae3132f5b8243c40dfb133c97a0fc \
    gomod://golang.org/x/xerrors;version=v0.0.0-20200804184101-5ec99f83aff1;sha256sum=380aaa3368ae165628bb487cf4e695a55c1420072b8b7a6f59c122f6a23bb255 \
    gomod://gopkg.in/check.v1;version=v1.0.0-20200902074654-038fdea0a05b;sha256sum=33ed79d88da4b7a2f5ec67e69428207b08e5deac68f07d99803b179b492bf1c3 \
    gomod://gopkg.in/sourcemap.v1;version=v1.0.5;sha256sum=05b5f382bfa60212f444c7207168e9eb0c722e26b57a688123cb8bbf234de692 \
    gomod://gopkg.in/yaml.v2;version=v2.2.2;sha256sum=9e0e5492ee218d0b415a33648cdb32c2f544485ac4ebfa0589ebb53d1a841096 \
    gomod://gopkg.in/yaml.v3;version=v3.0.0-20200313102051-9f266ea9e77c;sha256sum=acf19ccb4fca983b234a39ef032faf9ab70e759680673bb3dff077e77fee20fe \
"

# The go.mod files the module graph reads and then prunes.
SRC_URI += " \
    gomod://github.com/davecgh/go-spew;version=v1.1.0;mod=1;sha256sum=bcb29393251237b79a17b6c19bf29134f43e8f438c3198988fcd461a1cdf05cc \
    gomod://github.com/go-gl/glfw/v3.3/glfw;version=v0.0.0-20200222043503-6f7a984d4dc4;mod=1;sha256sum=d5636e44afa30d498cbad7330102f0cec8de5db5c6a70376e69c6cfe3e1435ca \
    gomod://github.com/hajimehoshi/oto;version=v0.6.1;mod=1;sha256sum=424d90831b14f04b7652fb0fa46c5bc88b30e05488f85709d0f429b54c17634c \
    gomod://github.com/kr/text;version=v0.1.0;mod=1;sha256sum=2fba9529e5c13dde62f371ef7383baf04d7132501dac6aa08e910f9ec0bf85c5 \
    gomod://github.com/pkg/errors;version=v0.8.1;mod=1;sha256sum=df28c6a823f181d76179697177c0c5943c6ffb38f3c10b2dc53be360ee7d4589 \
    gomod://github.com/stretchr/testify;version=v1.4.0;mod=1;sha256sum=6b0c7b71030d4fc55d4e6e6e24c0bfc025621341f76141e3aec0044c4ce89950 \
    gomod://golang.org/x/crypto;version=v0.0.0-20190308221718-c2843e01d9a2;mod=1;sha256sum=33ed070a5a66e0960685ac5386440e1b59899e74d8a38a1180685e72a2195ded \
    gomod://golang.org/x/crypto;version=v0.0.0-20190510104115-cbcb75029529;mod=1;sha256sum=3ab9f01f4610fe7b39bd85d68e8d97825351e7e282c39cda41457c2a276f3be3 \
    gomod://golang.org/x/crypto;version=v0.0.0-20191011191535-87dc89f01550;mod=1;sha256sum=3ab9f01f4610fe7b39bd85d68e8d97825351e7e282c39cda41457c2a276f3be3 \
    gomod://golang.org/x/exp;version=v0.0.0-20190306152737-a1d7652674e8;mod=1;sha256sum=9ff1d07ca8c09458450eb5f4076aa0390ef5c7db0c7a942150e88258a78b5383 \
    gomod://golang.org/x/exp;version=v0.0.0-20190731235908-ec7cb31e5a56;mod=1;sha256sum=3eb484bb3b465b41b4308853c9b9c078a182bbe327b3c1bab465a537380e89a1 \
    gomod://golang.org/x/image;version=v0.0.0-20190227222117-0694c2d4d067;mod=1;sha256sum=9b905a7a8c84ce9e164760c09071b95301e8d3d402ed962173f12f92b8ad62fc \
    gomod://golang.org/x/image;version=v0.0.0-20190703141733-d6a02ce849c9;mod=1;sha256sum=4fa94ad41d9c4b097044b0b7fc21ca03d78e070e9ec10a6c9c311f05d0d51d00 \
    gomod://golang.org/x/image;version=v0.0.0-20190802002840-cff245a6509b;mod=1;sha256sum=4fa94ad41d9c4b097044b0b7fc21ca03d78e070e9ec10a6c9c311f05d0d51d00 \
    gomod://golang.org/x/mobile;version=v0.0.0-20190312151609-d3739f865fa6;mod=1;sha256sum=b29b62b9fccb08272a7a27ba8cb6c4c8eba7e6d060ee7ab33722677902f22c18 \
    gomod://golang.org/x/mobile;version=v0.0.0-20190415191353-3e0bab5405d6;mod=1;sha256sum=6bb86972375503a74822f0750f14d8e60e82ed73bf079522b8f564ad2077eaed \
    gomod://golang.org/x/mobile;version=v0.0.0-20190719004257-d2bd2a29d028;mod=1;sha256sum=6bb86972375503a74822f0750f14d8e60e82ed73bf079522b8f564ad2077eaed \
    gomod://golang.org/x/mod;version=v0.1.0;mod=1;sha256sum=14244b61ad6d46ffffc42b90a2b570c49d99aa3db1753062284d7dcf7d4d3e4a \
    gomod://golang.org/x/mod;version=v0.1.1-0.20191105210325-c90efee705ee;mod=1;sha256sum=d76bbdea81d196d09858967a67ac805dacecdd1fb30c5001a187d24c129b1597 \
    gomod://golang.org/x/mod;version=v0.1.1-0.20191209134235-331c550502dd;mod=1;sha256sum=b288f088fd851885a6d348339e2f588e58a94e6c76e5e634ae1d67c2749eb413 \
    gomod://golang.org/x/mod;version=v0.3.0;mod=1;sha256sum=b288f088fd851885a6d348339e2f588e58a94e6c76e5e634ae1d67c2749eb413 \
    gomod://golang.org/x/net;version=v0.0.0-20190311183353-d8887717615a;mod=1;sha256sum=f7046769daac02beb57cbcc481280df59fb403c96fe8262282aba858c7f7fa4d \
    gomod://golang.org/x/net;version=v0.0.0-20190404232315-eb5bcb51f2a3;mod=1;sha256sum=f7046769daac02beb57cbcc481280df59fb403c96fe8262282aba858c7f7fa4d \
    gomod://golang.org/x/net;version=v0.0.0-20190620200207-3b0461eec859;mod=1;sha256sum=e6efdaf78a29503f080cf6d2615e289cfb1d9e3ab7d570f53668eca2b4ab41da \
    gomod://golang.org/x/sync;version=v0.0.0-20190423024810-112230192c58;mod=1;sha256sum=421f6139686d5891f3dc5a563d0995780d3279f65cad4d225cea52686794161c \
    gomod://golang.org/x/sys;version=v0.0.0-20190215142949-d0b11bdaac8a;mod=1;sha256sum=8969115e4a39108848324e79a1bd8a8445230e6e3aaccbe9f8057fb50fffc8c1 \
    gomod://golang.org/x/sys;version=v0.0.0-20190312061237-fead79001313;mod=1;sha256sum=181979e8bd57d2d9e064182da86c9a6111aa69755e888f08431ece4742aec343 \
    gomod://golang.org/x/sys;version=v0.0.0-20190412213103-97732733099d;mod=1;sha256sum=181979e8bd57d2d9e064182da86c9a6111aa69755e888f08431ece4742aec343 \
    gomod://golang.org/x/sys;version=v0.0.0-20190429190828-d89cdac9e872;mod=1;sha256sum=181979e8bd57d2d9e064182da86c9a6111aa69755e888f08431ece4742aec343 \
    gomod://golang.org/x/sys;version=v0.0.0-20191001151750-bb3f8db39f24;mod=1;sha256sum=181979e8bd57d2d9e064182da86c9a6111aa69755e888f08431ece4742aec343 \
    gomod://golang.org/x/sys;version=v0.0.0-20200323222414-85ca7c5b95cd;mod=1;sha256sum=181979e8bd57d2d9e064182da86c9a6111aa69755e888f08431ece4742aec343 \
    gomod://golang.org/x/sys;version=v0.0.0-20201009025420-dfb3f7c4e634;mod=1;sha256sum=181979e8bd57d2d9e064182da86c9a6111aa69755e888f08431ece4742aec343 \
    gomod://golang.org/x/tools;version=v0.0.0-20190312151545-0bb0c0a6e846;mod=1;sha256sum=029638674bdf4fce7437ebc25cda0c8172674ec534b1d2edeb0b474c7d618f00 \
    gomod://golang.org/x/tools;version=v0.0.0-20191119224855-298f0cb1881e;mod=1;sha256sum=88d479265f886f5e598d76c003d0f257b42dbf1b895d820a12b5ab0b3501aca1 \
    gomod://golang.org/x/tools;version=v0.0.0-20200117012304-6edc0a871e69;mod=1;sha256sum=5ea469c803b6ef8d41d1561b9e301a003fdd93976468bda5574b26b056ea7f49 \
    gomod://golang.org/x/tools;version=v0.0.0-20200207183749-b753a1ba74fa;mod=1;sha256sum=5ea469c803b6ef8d41d1561b9e301a003fdd93976468bda5574b26b056ea7f49 \
    gomod://golang.org/x/xerrors;version=v0.0.0-20190717185122-a985d3407aa7;mod=1;sha256sum=aa5e3ec9bb7b9f681609efac019d9de1a7ba7719248ff1eaa27e78882db3d7f5 \
    gomod://golang.org/x/xerrors;version=v0.0.0-20191011141410-1b5146add898;mod=1;sha256sum=aa5e3ec9bb7b9f681609efac019d9de1a7ba7719248ff1eaa27e78882db3d7f5 \
    gomod://gopkg.in/check.v1;version=v0.0.0-20161208181325-20d25e280405;mod=1;sha256sum=5c306e0d633cd66a11b40e2e5fbbc6da42110db7d72ea3c1524ceb45ee40c33f \
"

S = "${UNPACKDIR}"

DEPENDS = "wayland wayland-protocols wayland-native libxkbcommon alsa-lib gcnano-userland-multi-binary-stm32mp"

# GLFW's Wayland backend includes these six protocol headers, which upstream generates with
# wayland-scanner in its Makefile. go build compiles the C as it is, so the same six are generated
# here from the wayland-protocols XML files and handed to the CGO compiler on its include path.
# The XML names are as wayland-protocols 1.47 spells them, which is not always the header's name:
# that package calls this one viewporter.xml, while GLFW includes wayland-viewporter-client-protocol.h,
# and the other five do carry their version suffix.
GO_GLFW_PROTOCOLS = " \
    xdg-shell.xml:wayland-xdg-shell-client-protocol.h \
    xdg-decoration-unstable-v1.xml:wayland-xdg-decoration-client-protocol.h \
    viewporter.xml:wayland-viewporter-client-protocol.h \
    relative-pointer-unstable-v1.xml:wayland-relative-pointer-unstable-v1-client-protocol.h \
    pointer-constraints-unstable-v1.xml:wayland-pointer-constraints-unstable-v1-client-protocol.h \
    idle-inhibit-unstable-v1.xml:wayland-idle-inhibit-unstable-v1-client-protocol.h \
"
GO_GLFW_HEADER_DIR = "${WORKDIR}/wayland-headers"
CGO_CPPFLAGS:append = " -I${GO_GLFW_HEADER_DIR}"

# The header is only half of what a Wayland client needs here, and this is the one place in this
# layer where that shows up: the header declares the protocol objects and the entry points, and the
# code file defines them. This stack's wayland (wayland_1.24.0.bb) ships the marshalling code of the
# 1.0 core protocols inside libwayland-client and nothing else - measured: nm -D on the staged
# library names 24 *_interface objects, all of them wl_*, and xdg_*, zwp_*, zxdg_* and wp_* appear
# in neither libwayland-client nor libwayland-server. So the six protocols GLFW's Wayland backend
# uses have to be compiled into this program, which is what the scanner's code mode is for: this
# version of the scanner (1.24.0) spells the mode private-code and recommends it, reserving public-code
# for the case where the library being built exports that code to others.
#
# Both halves are generated from the same XML into the same directory under the same name, .h and
# .c, and the .c files are then included by c_glfw_lin.go, in the _GLFW_WAYLAND branch where the
# backend's own three .c files are included - go compiles that whole block as one translation unit,
# which is the way GLFW arranges its own C. Measured with this toolchain, one generated code file
# at a time: gcc -c against this sysroot compiles, and linking it with -lwayland-client under -Wl,
# --no-undefined reports nothing missing, so that code asks nothing of libwayland the core library
# does not already provide.

do_configure:prepend() {
    hdrs="${GO_GLFW_HEADER_DIR}"
    rm -rf "$hdrs"
    install -d "$hdrs"
    wp="${STAGING_DIR_TARGET}${datadir}/wayland-protocols"
    for pair in ${GO_GLFW_PROTOCOLS}; do
        xml=$(find "$wp" -name "${pair%%:*}" | head -1)
        [ -n "$xml" ] || bbfatal "no wayland-protocols XML for ${pair}"
        hdr="${pair##*:}"
        wayland-scanner client-header < "$xml" > "$hdrs/$hdr"
        wayland-scanner private-code < "$xml" > "$hdrs/${hdr%.h}.c"
    done

    # the include lines to add to the GLFW module, in the tab style that module's own wayland
    # block uses; do_configure:append reads them in with one sed
    inc="${WORKDIR}/glfw-protocol-includes"
    : > "$inc"
    for pair in ${GO_GLFW_PROTOCOLS}; do
        hdr="${pair##*:}"
        printf '\t#include "%s"\n' "${hdr%.h}.c" >> "$inc"
    done
}

# wayland selects GLFW's wl_ sources instead of the X11 ones and links the four Wayland-side
# libraries; gles2 replaces the -lGL the unbaked GLFW build asks for with -lGLESv2, which is
# what this board provides. Both tags are declared by go-gl/glfw's own build.go (#cgo linux,wayland
# and #cgo linux,gles2), so nothing there is invented.
#
# egl is a third tag, and it belongs to ebiten rather than to GLFW: that package resolves every
# GL entry point through GlowGetProcAddress, and procaddr_notwindows.go documents the platform
# default (linux freebsd: GLX) as switchable to EGL via the "egl" build tag, which then compiles
# the eglGetProcAddress path and asks pkg-config for egl instead of gl. GLX needs desktop GL,
# which this card has none of, so the egl tag is the only one of the two that can be true here.
GO_TAGS = "wayland gles2 egl"

# ebiten's GL loader and its audio side both ask pkg-config for modules, and cgo only runs that
# tool if the build provides it, hence inherit pkgconfig above: it supplies pkgconf-native, whose
# bin dir holds a pkg-config wrapper, and points PKG_CONFIG_LIBDIR at the recipe sysroot. In that
# sysroot the files this build reads already exist: egl.pc, glesv2.pc and glesv1_cm.pc come from
# gcnano-userland-multi-binary-stm32mp (its egl.pc calls itself "Vivante EGL library"), and alsa.pc
# comes from alsa-lib, which oto's driver_linux.go asks for by name (line 22).
#
# One module it asks for does not exist on this board and cannot: package_notwindows.go:7 carries
# "#cgo linux freebsd pkg-config: gl", while there is no desktop GL here. That request only
# contributes compile and link flags, and with the egl tag above the entry points come from
# eglGetProcAddress instead, so the honest answer is an empty gl.pc: it satisfies the lookup and
# adds nothing. do_configure writes it into GO_PC_DIR, which goes on the front of PKG_CONFIG_PATH.
GO_PC_DIR = "${WORKDIR}/pkgconfig"
PKG_CONFIG_PATH:prepend = "${GO_PC_DIR}:"

# Two things in the Go sources have to be edited before they compile for this board, and both
# edits go where go reads them, in the module cache rather than in S: go expands a pinned zip into
# ${GOMODCACHE} while it works and keeps a module directory it has already unpacked (measured: a
# hand-edited module in the cache is what the next build compiles). So do_configure first gets
# go to unpack these two modules by building from them - offline, because every gomod:// entry is
# already fetched - and then edits the unpacked copy, which carries into do_compile.
#
# GLFW: c_glfw_lin.go includes the Wayland backend's three .c files and then glfw/src/wl_platform.h
# a second time, while wl_init.c:29 -> internal.h:190 already brings that header in and the header
# has no include guard of its own. go compiles the whole package as one translation unit, so the
# Wayland structs get defined twice and gcc stops: "redefinition of struct or union 'struct
# _GLFWwindowWayland'" at wl_platform.h 174 and 220, same pair for _GLFWlibraryWayland at 224 and
# 329. The X11 branch of that same file includes no platform header, and GLFW's own Makefile
# compiles each .c separately, so upstream never notices; the fix is to drop the redundant line.
#
# ebiten: gl/package_x.go is in this build (its tag is "+build freebsd linux") and its first C
# line is "#include <GL/glx.h>", which nothing here can provide. Everything under it sits behind
# #ifdef GLX_MESA_query_renderer with an else branch returning an empty string, and the only
# caller is context_x.go:35, which splits that string and acts on one device name, "V3D" - ebiten's
# own workaround for a Raspberry Pi 4 pixel-buffer-object bug (its issue 1208). So the include gets
# wrapped in the tag the rest of that package already uses, -DTAG_EGL from package_notwindows.go
# and procaddr_notwindows.go: ebiten takes its documented fallback, pboAvailable stays true, and
# no GLX symbol is referenced or linked, which readelf -d on the result confirms.
GO_GLFW_MODULE = "github.com/go-gl/glfw/v3.3/glfw"
GO_GLFW_EXTRACTED = "${GOMODCACHE}/github.com/go-gl/glfw/v3.3/glfw@v0.0.0-20200707082815-5321531c36a2"
GO_EBITEN_MODULE = "github.com/hajimehoshi/ebiten/v2"
GO_EBITEN_EXTRACTED = "${GOMODCACHE}/github.com/hajimehoshi/ebiten/v2@v2.0.2"

do_configure:append() {
    install -d "${GO_PC_DIR}"
    cat > "${GO_PC_DIR}/gl.pc" <<EOF
prefix=/usr
exec_prefix=/usr
libdir=/usr/lib
includedir=/usr/include

Name: gl
Description: no desktop GL exists on this board; this build takes ebiten's egl path, and this placeholder only answers the pkg-config lookup of package_notwindows.go:7
Version: 0
Libs:
Cflags:
EOF

    cd ${B}/src/${GO_IMPORT}
    # both builds stop at the C compiler with the errors described above, which is how the two
    # modules end up unpacked; their exit status is expected and ignored
    for mod in ${GO_GLFW_MODULE} ${GO_EBITEN_MODULE}; do
        ${GO} build ${GOBUILDFLAGS} -tags "${GO_TAGS}" ${mod} || true
    done

    chmod -R u+w "${GO_GLFW_EXTRACTED}" "${GO_EBITEN_EXTRACTED}"
    glfw="${GO_GLFW_EXTRACTED}/c_glfw_lin.go"
    [ -f "$glfw" ] || bbfatal "do_configure: ${GO_GLFW_MODULE} was not unpacked where expected"
    sed -i '/glfw\/src\/wl_platform.h/d' "$glfw"
    if grep -q 'wl_platform' "$glfw"; then
        bbfatal "do_configure: the second wl_platform.h include is still there"
    fi

    # the six protocol code files go into the same translation unit, inside the _GLFW_WAYLAND
    # branch, after the backend's own sources: the headers the backend includes declare these
    # entry points and structs, and nothing else in this build defines them. The lines come from
    # the file do_configure:prepend wrote above, inserted by one sed with "r", and any insertion
    # from an earlier run of this task is dropped first - go keeps a module directory it unpacked,
    # so this can meet a copy it already edited.
    sed -i '/client-protocol\.c/d' "$glfw"
    sed -i "/glfw\/src\/wl_window.c/r ${WORKDIR}/glfw-protocol-includes" "$glfw"
    if [ "$(grep -c 'client-protocol\.c' "$glfw")" != "6" ]; then
        bbfatal "do_configure: the six wayland protocol code includes were not all added"
    fi

    ebiten="${GO_EBITEN_EXTRACTED}/internal/graphicsdriver/opengl/gl/package_x.go"
    [ -f "$ebiten" ] || bbfatal "do_configure: ${GO_EBITEN_MODULE} was not unpacked where expected"
    if ! grep -q 'ifndef TAG_EGL' "$ebiten"; then
        sed -i '/^\/\/ #include <GL\/glx.h>$/i // #ifndef TAG_EGL' "$ebiten"
        sed -i '/^\/\/ #include <GL\/glx.h>$/a // #endif' "$ebiten"
    fi
    if ! grep -q 'ifndef TAG_EGL' "$ebiten"; then
        bbfatal "do_configure: the unconditional GL/glx.h include is still there"
    fi
}

do_compile() {
    cd ${B}/src/${GO_IMPORT}
    export TMPDIR="${GOTMPDIR}"
    ${GO} build ${GOBUILDFLAGS} -tags "${GO_TAGS}" -o ${B}/bin/OpenDiablo2 .
}

do_install() {
    install -d ${D}${bindir}
    install -m 0755 ${B}/bin/OpenDiablo2 ${D}${bindir}/opendiablo2
}

# The runtime libraries this binary needs are measured, not assumed: readelf -d on the installed
# file lists libwayland-client.so.0 (the wayland package), libEGL.so.1 (libegl-gcnano on this card)
# and libasound.so.2, plus libc, libm and the loader. Nothing else is needed: -lGLESv2, -lwayland-cursor
# and -lwayland-egl are on the GLFW link line but --as-needed dropped all three again - with the egl
# tag every GL entry point is fetched with eglGetProcAddress instead - and libxkbcommon is not
# linked at all: glfw dlopens it ("libxkbcommon.so.0", wl_init.c:1085), the package owning that
# library here is one this tree generates at do_package time so a name could not have resolved,
# and it arrives with weston, which needs the same library for its own keyboard handling.
# libasound2 is not named either: it arrives as an automatic dependency, measured with dpkg-deb -f
# on the built package, whose Depends reads "libasound2 (>= 1.2.15.3), libc6, libegl-gcnano,
# libgles2-gcnano, wayland" - and libgles2-gcnano stays named here because GLES|ES is what this
# engine draws with at run time, even though the linker kept no libGLESv2 reference.
RDEPENDS:${PN} = "wayland libegl-gcnano libgles2-gcnano"

FILES:${PN}-dev = ""
INSANE_SKIP:${PN} += "empty-dirs"
