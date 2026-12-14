# LibreQuake - the free Quake data, and how the fteqw launcher mounts it

## Load it

```bash
bitbake librequake
```

The `arm64` deb goes to the seat with `dpkg -i`. It installs the data only - the
whole release's own tree, under the protocol's own game-directory name:

```
/usr/share/librequake/id1    pak0.pak + pak1.pak, the maps, the music, progs.dat, docs
```

## Play it

The fteqw launcher's defaults are already this tree (`-basedir /usr/share/librequake
-game id1 -quake`), so a complete game command is:

```bash
export HOME=/home/weston XDG_RUNTIME_DIR=/run/user/1000 WAYLAND_DISPLAY=wayland-0
/usr/bin/fteqw +wait 3 +map lqdm3
```

This release is **deathmatch only**: the map list is `lqdm1` .. `lqdm13` and
`+listmaps` on the seat prints exactly those thirteen, with no campaign and no
demos - the single-player side of the data is simply absent, so a Quake round on
this payload means picking a DM map.

Override with `FTEQW_BASEDIR` / `FTEQW_GAME` / `FTEQW_ARGS`, or pass your own
`-basedir`, `-game` and `-set` arguments at the end of the line, which win:

```bash
# any other free Quake tree you own, under its own name
export FTEQW_BASEDIR=/gamedata/games/myquake FTEQW_GAME=mymod
/usr/bin/fteqw +wait 3 +map e1m1
```

`id1` is the Quake protocol's own name for the game directory, and `-quake` is
what states which protocol the tree speaks; FTEQW's table of named games has a
Quake entry, so the pair is matched, not guessed.

## What the payload holds

Inside `id1`: the two rebuilt paks, the thirteen DM maps as loose `.bsp`/`.lit`
pairs, the music as `track02..11.ogg`, the `progs.dat` the Quake-C multiplayer
code runs (which is why the launcher carries `pr_ssqc_memsize`), and the docs/
config set - `docs/` carries the two licence texts the split below spells out.
The tree arrives as the release's own `full.zip` and is installed unchanged, so
a tree that renamed anything is a different game to this engine.

## What may be downloaded, and where from

LibreQuake is the reason this layer can carry a **whole free game**: the project
rebuilt the Quake assets from scratch under their own licences, and one free
download gets the whole game with no proprietary pak anywhere in the payload -
which is exactly what the id Quake data does not have. The licence is the repo's
own two-text split (BSD-3 on the assets, GPL-2 on the quakec progs); the quotes
and the pins are in PROOF.md.

## Measured

Pins, sizes, the licence texts, the seat round and its fps ladder are in
[PROOF.md](PROOF.md).

## Files

```
librequake.bb   the payload: the release's own full.zip, installed as id1
README.md       this file
PROOF.md        pins, sizes, measured rounds, failure modes
```


## The seat round on wrynose, and how the package gets there

The launcher this layer writes opens this tree by default, so the row is one
command and it was run on 14 Dec 2026 with nothing else on the panel:

```
/usr/bin/fteqw
  -> /usr/bin/fteqw-gles -basedir /usr/share/librequake -game id1 -quake -updatesrc \
     -set vid_gl_context_es 1 -set vid_fullscreen 1 -set vid_width 1024 -set vid_height 576 \
     -set pr_ssqc_memsize 134217728 ...
GL_RENDERER: Vivante GCNANOULTRA31_VIP2
OpenGLES2+ renderer initialized
------- LibreQuake Initialized -------
LibreQuake Version V0.09-beta
```

alive at 37.4 % of a core and 82 MB resident, then closed; the process, its
`cmdline` and those four log lines are the proof, since the panel itself is
not readable from here.

How the package reached the seat for that round, and why: `dpkg -i` cannot
install it on this image, measured, and the two facts are independent of each
other. The board has no `ar`, so the deb cannot even be opened by hand

```
sh: ar: not found
```

and dpkg's own extractor gives up on the data member, which is 241 MiB once
uncompressed,

```
dpkg-deb (subprocess): decompressing archive '.../librequake_0.09-beta-r0.01_arm64.deb'
member 'data.tar': lzma error: compressed data is corrupt
dpkg: error processing archive ...: cannot copy extracted data for
'./usr/share/librequake/id1/maps/lqdm8.bsp': unexpected end of file or stream
```

although the very same bytes are sha256
`85331d33b9523a8c1c310f0bf37735867b2af3354582b2bde368164ae4fe4459` on both sides
of the link and unpack with `tar` on the build host into a 252,620,800-byte
`data.tar`. So the package is intact and the seat's `dpkg-deb`/`xz` path is what
cannot take it. Two ways the payload can still arrive, and the image is now the
first one: the OS layer's `st-image-weston.bbappend` puts `librequake` in
`CORE_IMAGE_EXTRA_INSTALL`, where the same deb is read by the build host's tools
at `do_rootfs`; and for a seat that has not been reflashed, the member can be
copied over as a tar and unpacked by the board's own tar, which is what that
round did:

```
# build host:   ar x <the deb> && xz -d -k -T4 data.tar.xz      -> data.tar
# local hop:    scp data.tar to /gamedata/installs/lq-data.tar on the seat
# seat:         tar -xf /gamedata/installs/lq-data.tar -C /     -> /usr/share/librequake
```

`/usr/share/librequake` then holds 242 MB, the root filesystem has 2.2 GB free
with 4.2 GB in it, and the payload is not on `/gamedata`: this is the one
payload of the layer that belongs to the root filesystem, because the launcher
addresses it by an absolute path in `/usr/share`.
