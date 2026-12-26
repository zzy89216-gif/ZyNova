/*
 * Provenance: ZalithLauncher2-Original （上游原样）
 * Source: LWJGL upstream (bundled via ZalithLauncher2), unmodified except this provenance header where in the Original tree; ZyNova changes, if any, are in git history.
 * Copyright: upstream authors (see original header below, if any).
 * License: BSD-3-Clause (see original LWJGL header below). ZyNova Additional Terms do not apply to LWJGL portions.
 */
package org.lwjgl.glfw;

import org.lwjgl.system.NativeType;

public class GLFWNativeWGL {
    @NativeType("HGLRC")
    public static long glfwGetWGLContext(@NativeType("GLFWwindow *") long window) {
        throw new UnsupportedOperationException("Not implemented");
    }
}
