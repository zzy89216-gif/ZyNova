/*
 * Provenance: ZalithLauncher2-Original （上游原样）
 * Source: LWJGL upstream (bundled via ZalithLauncher2), unmodified except this provenance header where in the Original tree; ZyNova changes, if any, are in git history.
 * Copyright: upstream authors (see original header below, if any).
 * License: BSD-3-Clause (see original LWJGL header below). ZyNova Additional Terms do not apply to LWJGL portions.
 */
package org.lwjgl.opengl;

import org.lwjgl.system.FunctionProvider;
import org.lwjgl.system.SharedLibrary;

import org.jspecify.annotations.Nullable;

/**
 * Class for initializing renderer-specific callbacks. Allows to reliably initialize
 * any callbacks needed for renderers by using the same FunctionProvider as used for loading
 * GL symbols.
 * */
public class PojavRendererInit {

    public static void onCreateCapabilities(FunctionProvider functionProvider) {
        String rendererName = null;
        if(functionProvider instanceof SharedLibrary) {
            SharedLibrary rendererLibrary = (SharedLibrary) functionProvider;
            rendererName = rendererLibrary.getName();
        }
        if(!isValidString(rendererName)) {
            rendererName = System.getProperty("org.lwjgl.opengl.libname");
        }
        if(!isValidString(rendererName)) {
            System.out.println("PojavRendererInit: Failed to find Pojav renderer name! " +
                    "Renderer-specific initialization may not work properly");
        }
        // NOTE: hardcoded gl4es libname
        if (rendererName.endsWith("libgl4es_114.so") || rendererName.endsWith("libng_gl4es.so")) {
            nativeInitGl4esInternals(functionProvider);
        }
    }

    private static boolean isValidString(@Nullable  String s) {
        return s != null && !s.isEmpty();
    }

    public static native void nativeInitGl4esInternals(FunctionProvider functionProvider);
}