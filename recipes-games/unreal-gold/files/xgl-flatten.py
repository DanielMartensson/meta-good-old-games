"""Flatten the XOpenGL driver's GLSL interface blocks so Vivante's GLSL ES 3.10
compiler accepts them, without moving a single byte offset in the shipped .so.

OldUnreal's 469f arm64 XOpenGLDrv.so generates its DrawTile and DrawGouraud
shaders with GLSL interface blocks:

    out VertexData {
      vec3 Coords;
      ...
    } Out;

The Vivante compiler on STM32MP257 has no interface blocks at all - it answers
"(40:0) : error : Unrecognizable interface block qualifier" for the OES spelling
and "Extension : GL_EXT_shader_io_blocks is not provided by this compiler" for
the EXT one - so every shader the driver writes fails to compile and the driver
draws nothing.  The driver's GLSL lives in plain C string literals in .rodata,
one per chunk of a program, and the chunks are glued together at runtime, so
the fix is to rewrite those literals in place, at identical length:

  * the block openers become "#define V out" / "#define V in",
  * the member declarations become "V vec4 _exCoords;" style globals,
  * the "Out." / "In." uses become "_" + the member's tail (matching the new
    global names), padded with spaces,
  * and the block closers are blanked.

Only the two bodies below get flattened - they are the driver's own literals,
quoted here so the patch is auditable, and each has the same text whether the
program reads it as "out VertexData" (the vertex stage) or "in VertexData"
(the fragment stage).  The other "  vec4 TotalColor;" style matches elsewhere
in .rodata are locals inside shader function bodies and keep their names.
DrawComplex_GLSL already uses flat "v"-prefixed varyings and DrawSimple has
none, so only these two programs need it.  The geometry-shader variants of the
blocks (core-GL only, never used on GLES) lose their block membership; that
path cannot run on this card anyway.

Nothing here is a guess: the counts below are what the shipped binary holds,
and the input and output hashes are asserted, so a different engine tarball
stops the build instead of quietly writing a corrupt driver.
"""

import hashlib
import re
import sys

STOCK_MD5 = "82053216a7a6d7d0bf67cd4a4e1be7d7"
FLAT_MD5 = "36af63a1e13ead0ac2ab2fb10ce9e4f8"

# Members the driver reads back through Out./In.; renaming a use keeps the
# member's tail so it matches the new global name ("Out.EyeSpacePos" ->
# "_eyeSpacePos").
MEMBERS = [
    "TexCoords1", "TexCoords2", "DetailTexCoords", "MacroTexCoords",
    "TangentViewPos", "TangentFragPos", "EyeSpacePos", "LightColor",
    "FogColor", "Normals", "TBNMat", "TexCoords", "Coords",
]

BODY_TILE = (
    b"  vec3 Coords;\n"
    b"  vec4 TexCoords;\n"
    b"  vec4 EyeSpacePos;\n"
    b"\n"
    b"  // Core only\n"
    b"  vec4 TexCoords1;\n"
    b"  vec4 TexCoords2;"
)

BODY_GOURAUD = (
    b"  vec2 TexCoords;\n"
    b"  vec3 Coords;\n"
    b"  vec4 LightColor;\n"
    b"  vec4 FogColor;\n"
    b"  vec4 Normals;  \n"
    b"\n"
    b"#if OPT_DetailTextures\n"
    b"  vec2 DetailTexCoords;\n"
    b"#endif\n"
    b"\n"
    b"#if OPT_MacroTextures\n"
    b"  vec2 MacroTexCoords;\n"
    b"#endif\n"
    b"\n"
    b"#if OPT_BumpMaps\n"
    b"  mat3 TBNMat;\n"
    b"  vec3 TangentViewPos;\n"
    b"  vec3 TangentFragPos;\n"
    b"#endif\n"
    b"  \n"
    b"#if OPT_DistanceFog || OPT_ClipDistance  \n"
    b"  vec4 EyeSpacePos;"
)


def md5(path):
    h = hashlib.md5()
    with open(path, "rb") as f:
        for chunk in iter(lambda: f.read(1 << 20), b""):
            h.update(chunk)
    return h.hexdigest()


def flatten_body(body):
    """The same literal with the members turned into V-declared globals."""
    decl = re.compile(r"^  (vec2|vec3|vec4|mat3) ([A-Za-z_]\w*);([ \t]*)(\r?\n?)$")
    out = []
    for line in body.split(b"\n"):
        text = line.decode()
        m = decl.match(text)
        if not m:
            out.append(line)
            continue
        assert m.group(2) in MEMBERS, text
        repl = "V %s _%s;" % (m.group(1), m.group(2)[1:]) + m.group(3)
        assert len(repl.encode()) == len(line), (text, repl)
        out.append(repl.encode())
    return b"\n".join(out)


def patch(path):
    src = open(path, "rb").read()
    assert md5(path) == STOCK_MD5, "input is not the stock 469f driver: %s" % md5(path)
    data = bytearray(src)
    buf = bytes(data)

    def sub_all(pat, repl, tag):
        hits = [m.start() for m in re.finditer(re.escape(pat), buf)]
        assert len(repl) == len(pat), (tag, len(pat), len(repl))
        for j in hits:
            data[j:j + len(pat)] = repl
        return len(hits)

    # Block member declarations: the two bodies, flattened at identical length.
    decls = 0
    for body in (BODY_TILE, BODY_GOURAUD):
        flat = flatten_body(body)
        assert len(flat) == len(body)
        decls += len(re.findall(rb"^V ", flat, re.M)) * sub_all(body, flat, "block body")
    assert decls == 16, decls

    # Block openers, closers and the extension line. Two programs open the
    # blocks: the GLES one ("out VertexData" once, "in VertexData" twice, once
    # after an #endif) and the core-GL geometry one, whose blocks go unused.
    out_open = sub_all(b"out VertexData\n{\n", b"#define V out\n  \n", "out block")
    in_open = sub_all(b"in VertexData\n{\n", b"#define V in\n  \n", "in block")
    in_ifdef = sub_all(b"in VertexData\n#endif\n{\n", b"#define V in\n#endif\n  \n",
                       "in block after #endif")
    out_close = sub_all(b"} Out;", b"      ", "out closer")
    in_close = sub_all(b"} In;", b"     ", "in closer")
    enable = sub_all(b"GL_OES_shader_io_blocks : require",
                     b"GL_OES_shader_io_blocks : enable ", "io blocks enable")

    # Uses: Out.EyeSpacePos -> _eyeSpacePos, padded to the same width.
    names = [n.encode() for n in MEMBERS]
    uses = re.compile(rb"(Out|In)\.(" + b"|".join(names) + rb")\b")
    n_uses = 0
    while True:
        m = uses.search(bytes(data))
        if not m:
            break
        repl = b"_" + m.group(2)[1:]
        repl = repl + b" " * (len(m.group(0)) - len(repl))
        assert len(repl) == len(m.group(0))
        data[m.start():m.end()] = repl
        n_uses += 1

    assert (out_open, in_open, in_ifdef) == (2, 3, 1), (out_open, in_open, in_ifdef)
    assert (out_close, in_close) == (5, 3), (out_close, in_close)
    assert enable == 1, enable
    assert n_uses == 74, n_uses
    assert len(data) == len(src), "length moved"

    # A flattened program must not open a block any more.
    assert b"VertexData" not in bytes(data)

    open(path, "wb").write(bytes(data))
    got = md5(path)
    assert got == FLAT_MD5, "patched driver is %s, expected %s" % (got, FLAT_MD5)
    return dict(declarations=decls, out_blocks=out_open, in_blocks=in_open,
                in_after_endif=in_ifdef, out_closers=out_close, in_closers=in_close,
                extension_lines=enable, uses=n_uses)


if __name__ == "__main__":
    for p in sys.argv[1:]:
        print(p, patch(p))
