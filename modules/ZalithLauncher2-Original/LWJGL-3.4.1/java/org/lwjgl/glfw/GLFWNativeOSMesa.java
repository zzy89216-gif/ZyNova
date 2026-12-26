/*
 * Provenance: ZalithLauncher2-Original （上游原样）
 * Source: LWJGL upstream (bundled via ZalithLauncher2), unmodified except this provenance header where in the Original tree; ZyNova changes, if any, are in git history.
 * Copyright: upstream authors (see original header below, if any).
 * License: BSD-3-Clause (see original LWJGL header below). ZyNova Additional Terms do not apply to LWJGL portions.
 */
package org.lwjgl.glfw;

import org.jspecify.annotations.*;

import org.lwjgl.PointerBuffer;
import org.lwjgl.system.NativeType;

import java.nio.IntBuffer;


public class GLFWNativeOSMesa {
    @NativeType("int")
    public static boolean glfwGetOSMesaColorBuffer(@NativeType("GLFWwindow *") long window, @Nullable @NativeType("int *") IntBuffer width, @Nullable @NativeType("int *") IntBuffer height, @Nullable @NativeType("int *") IntBuffer format, @Nullable @NativeType("void **") PointerBuffer buffer) {
        throw new UnsupportedOperationException("Not implemented yet!");
    }

    public static int glfwGetOSMesaDepthBuffer(@NativeType("GLFWwindow *") long window, @Nullable @NativeType("int *") IntBuffer width, @Nullable @NativeType("int *") IntBuffer height, @Nullable @NativeType("int *") IntBuffer bytesPerValue, @Nullable @NativeType("void **") PointerBuffer buffer) {
        throw new UnsupportedOperationException("Not implemented yet!");
    }

    @NativeType("OSMesaContext")
    public static long glfwGetOSMesaContext(@NativeType("GLFWwindow *") long window) {
        throw new UnsupportedOperationException("Not implemented yet!");
    }

    @NativeType("int")
    public static boolean glfwGetOSMesaColorBuffer(@NativeType("GLFWwindow *") long window, @Nullable @NativeType("int *") int[] width, @Nullable @NativeType("int *") int[] height, @Nullable @NativeType("int *") int[] format, @Nullable @NativeType("void **") PointerBuffer buffer) {
        throw new UnsupportedOperationException("Not implemented yet!");
    }

    public static int glfwGetOSMesaDepthBuffer(@NativeType("GLFWwindow *") long window, @Nullable @NativeType("int *") int[] width, @Nullable @NativeType("int *") int[] height, @Nullable @NativeType("int *") int[] bytesPerValue, @Nullable @NativeType("void **") PointerBuffer buffer) {
        throw new UnsupportedOperationException("Not implemented yet!");
    }
}