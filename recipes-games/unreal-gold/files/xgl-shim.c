/*
 * xgl-shim.c - preloaded for the 469f XOpenGL driver on the STM32MP257 seat.
 *
 * The driver resolves every GL entry point through SDL_GL_GetProcAddress (it
 * is a glad build: load() calls SDL_GL_GetProcAddress by name), so interposing
 * that one symbol reaches its whole GL surface.  Preloading gl* symbols alone
 * would do nothing, because the driver never calls them by name.
 *
 * What this does that matters:
 *
 *   GL_MAX_UNIFORM_BLOCK_SIZE is reported as a smaller number.  XOpenGL sizes
 *   its per-program draw-call parameter block with its own clamp
 *
 *       ParametersBufferSize = min(DRAWxxx_SIZE,
 *                                  MaxUniformBlockSize / sizeof(params))
 *
 *   and the card really answers 65536, so the DrawTile block is 1024 structs
 *   deep = 114,688 bytes for a program.  Vivante's program linker (libVSC.so)
 *   costs far more than linearly in that size: the first link of DrawTile took
 *   33.7 s and the whole set 72.6 s of startup, which reads as a hang.  Clamping
 *   the maximum the driver is told about puts the driver itself back on its own
 *   clamp path, so the C++ side and the GLSL side stay consistent: 4096 makes
 *   the block 36 structs deep and every link costs 0.1-0.2 s.
 *
 * Everything else is optional instrumentation, off unless XGL_SHIM_LOG names a
 * file to write to: shader sources (XGL_SHIM_SRC=1), per-link timings, and one
 * FRAME line per presented frame, which is how the frame rate of either render
 * device was measured (XOpenGL presents with SDL_GL_SwapWindow, SoftDrv with
 * SDL_UpdateWindowSurface).
 *
 * Environment:
 *   XGL_MAX_UNIFORM_BLOCK_SIZE  clamp to report, e.g. 4096 (unset = no clamp)
 *   XGL_SHIM_LOG                log file path; unset = no tracing
 *   XGL_SHIM_SRC                also dump the shader sources
 */

#define _GNU_SOURCE
#include <dlfcn.h>
#include <stdarg.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <time.h>
#include <unistd.h>

typedef unsigned int GLuint;
typedef unsigned int GLenum;
typedef int GLint;
typedef int GLsizei;
typedef char GLchar;

/* glad's header in the driver names this enumerant 0x8A30.  An earlier guess
 * of 0x8A44 (GL_MAX_UNIFORM_BLOCKS) silently changed nothing, so the value
 * below is the one read out of the driver's own Inc/glad.h. */
#define GL_MAX_UNIFORM_BLOCK_SIZE 0x8A30

typedef void *(*PFNGETPROC)(const char *);
typedef void (*PFNGETINTEGERV)(GLenum, GLint *);
typedef void (*PFNGETSHADERSOURCE)(GLuint, GLsizei, const GLchar *const *, const GLint *);
typedef void (*PFNCOMPILESHADER)(GLuint);
typedef void (*PFNLINKPROGRAM)(GLuint);
typedef void (*PFNATTACHSHADER)(GLuint, GLuint);
typedef int (*PFNSWAPWINDOW)(void *);
typedef int (*PFNUPDATEWINSURF)(void *);

static PFNGETPROC real_get_proc;
static PFNGETINTEGERV real_get_integerv;
static PFNGETSHADERSOURCE real_get_shader_source;
static PFNCOMPILESHADER real_compile_shader;
static PFNLINKPROGRAM real_link_program;
static PFNATTACHSHADER real_attach_shader;
static PFNSWAPWINDOW real_swap_window;
static PFNUPDATEWINSURF real_update_window_surface;

static FILE *logf;
static double t0;
static int clamp_block_size;
static int want_src;
static unsigned long swap_count, update_count;

static double now_s(void)
{
    struct timespec ts;
    clock_gettime(CLOCK_MONOTONIC, &ts);
    return ts.tv_sec + ts.tv_nsec / 1e9 - t0;
}

static FILE *logf_get(void)
{
    if (!logf) {
        const char *path = getenv("XGL_SHIM_LOG");
        if (!path) return NULL;
        logf = fopen(path, "a");
        if (!logf) return NULL;
    }
    return logf;
}

static void log(const char *fmt, ...)
{
    FILE *f = logf_get();
    va_list ap;
    if (!f) return;
    fprintf(f, "[%9.3f] ", now_s());
    va_start(ap, fmt);
    vfprintf(f, fmt, ap);
    va_end(ap);
    fprintf(f, "\n");
    fflush(f);
}

/* The real entry point, from SDL, for every name this shim does not answer. */
static void *real_proc(const char *name)
{
    if (!real_get_proc)
        real_get_proc = (PFNGETPROC)dlsym(RTLD_NEXT, "SDL_GL_GetProcAddress");
    if (!real_get_proc) return NULL;
    return real_get_proc(name);
}

void glGetIntegerv(GLenum query, GLint *out)
{
    if (!real_get_integerv) real_get_integerv = (PFNGETINTEGERV)real_proc("glGetIntegerv");
    if (!real_get_integerv) return;
    real_get_integerv(query, out);
    if (query == GL_MAX_UNIFORM_BLOCK_SIZE && clamp_block_size > 0 &&
        *out > clamp_block_size)
        *out = clamp_block_size;
}

void glShaderSource(GLuint shader, GLsizei count, const GLchar *const *src,
                    const GLint *len)
{
    FILE *f = logf_get();
    if (f && want_src && src && len) {
        for (int i = 0; i < count; i++)
            fprintf(f, "----- shader=%u len=%d -----\n%.*s\n\n", shader, len[i],
                    len[i], src[i]);
        fflush(f);
    }
    if (!real_get_shader_source)
        real_get_shader_source = (PFNGETSHADERSOURCE)real_proc("glShaderSource");
    if (real_get_shader_source) real_get_shader_source(shader, count, src, len);
}

void glCompileShader(GLuint shader)
{
    if (!real_compile_shader)
        real_compile_shader = (PFNCOMPILESHADER)real_proc("glCompileShader");
    if (!real_compile_shader) return;
    real_compile_shader(shader);
}

void glLinkProgram(GLuint program)
{
    FILE *f = logf_get();
    if (f) log("LINK program=%u begin", program);
    if (!real_link_program)
        real_link_program = (PFNLINKPROGRAM)real_proc("glLinkProgram");
    if (real_link_program) real_link_program(program);
    if (f) log("LINK program=%u end", program);
}

void glAttachShader(GLuint program, GLuint shader)
{
    if (!real_attach_shader)
        real_attach_shader = (PFNATTACHSHADER)real_proc("glAttachShader");
    if (real_attach_shader) real_attach_shader(program, shader);
}

int SDL_GL_SwapWindow(void *window)
{
    if (!real_swap_window)
        real_swap_window = (PFNSWAPWINDOW)dlsym(RTLD_NEXT, "SDL_GL_SwapWindow");
    int r = real_swap_window ? real_swap_window(window) : -1;
    if (logf_get()) log("FRAME kind=swap n=%lu", ++swap_count);
    return r;
}

int SDL_UpdateWindowSurface(void *window)
{
    if (!real_update_window_surface)
        real_update_window_surface = (PFNUPDATEWINSURF)dlsym(RTLD_NEXT, "SDL_UpdateWindowSurface");
    int r = real_update_window_surface ? real_update_window_surface(window) : -1;
    if (logf_get()) log("FRAME kind=blit_surface n=%lu", ++update_count);
    return r;
}

/*
 * The whole point: hand the driver the entry points it asks for, and answer
 * the ones whose behaviour is adjusted here.  Any other name goes straight to
 * SDL's own pointer, so the rest of the driver talks to the card unfiltered.
 */
void *SDL_GL_GetProcAddress(const char *name)
{
    if (!strcmp(name, "glGetIntegerv")) return (void *)glGetIntegerv;
    if (!strcmp(name, "glShaderSource")) return (void *)glShaderSource;
    if (!strcmp(name, "glCompileShader")) return (void *)glCompileShader;
    if (!strcmp(name, "glLinkProgram")) return (void *)glLinkProgram;
    if (!strcmp(name, "glAttachShader")) return (void *)glAttachShader;
    return real_proc(name);
}

__attribute__((constructor)) static void shim_init(void)
{
    struct timespec ts;
    const char *v = getenv("XGL_MAX_UNIFORM_BLOCK_SIZE");

    clock_gettime(CLOCK_MONOTONIC, &ts);
    t0 = ts.tv_sec + ts.tv_nsec / 1e9;
    if (v) {
        int n = atoi(v);
        if (n > 1024) clamp_block_size = n;
    }
    want_src = getenv("XGL_SHIM_SRC") != NULL;
    FILE *f = logf_get();
    if (f) {
        log("shim pid=%d clamp=%d", (int)getpid(), clamp_block_size);
        fflush(f);
    }
}
