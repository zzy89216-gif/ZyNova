/*
 * Provenance: ZalithLauncher2-Original （上游原样）
 * Source: LWJGL upstream (bundled via ZalithLauncher2), unmodified except this provenance header where in the Original tree; ZyNova changes, if any, are in git history.
 * Copyright: upstream authors (see original header below, if any).
 * License: BSD-3-Clause (see original LWJGL header below). ZyNova Additional Terms do not apply to LWJGL portions.
 */
package org.lwjgl.glfw;

import org.lwjgl.system.NativeType;

import java.nio.ByteBuffer;

import org.jspecify.annotations.*;

public class GLFWNativeX11 {
    @NativeType("Display *")
    public static long glfwGetX11Display() {
        throw new UnsupportedOperationException("Not implemented");
    }

    @NativeType("RRCrtc")
    public static long glfwGetX11Adapter(@NativeType("GLFWmonitor *") long monitor) {
        throw new UnsupportedOperationException("Not implemented");
    }

    @NativeType("RROutput")
    public static long glfwGetX11Monitor(@NativeType("GLFWmonitor *") long monitor) {
        throw new UnsupportedOperationException("Not implemented");
    }

    @NativeType("Window")
    public static long glfwGetX11Window(@NativeType("GLFWwindow *") long window) {
        throw new UnsupportedOperationException("Not implemented");
    }

    public static void glfwSetX11SelectionString(@NativeType("char const *") ByteBuffer string) {
        throw new UnsupportedOperationException("Not implemented");
    }

    public static void glfwSetX11SelectionString(@NativeType("char const *") CharSequence string) {
        throw new UnsupportedOperationException("Not implemented");
    }
    @Nullable
    @NativeType("char const *")
    public static String glfwGetX11SelectionString() {
        throw new UnsupportedOperationException("Not implemented");
    }
}