/*
 * Provenance: ZalithLauncher2-Original （上游原样）
 * Source: ZalithLauncher2 upstream, unmodified except this provenance header.
 * Copyright: upstream authors (see original header below, if any).
 * License: GPL-3.0. ZyNova Additional Terms do not apply to this file.
 */
package org.lwjgl.glfw;

import org.lwjgl.system.NativeType;

public class GLFWNativeWGL {
    @NativeType("HGLRC")
    public static long glfwGetWGLContext(@NativeType("GLFWwindow *") long window) {
        throw new UnsupportedOperationException("Not implemented");
    }
}
