/*
 * Provenance: ZalithLauncher2-Modified （上游修改）
 * Source: LWJGL upstream (bundled via ZalithLauncher2), unmodified except this provenance header where in the Original tree; ZyNova changes, if any, are in git history.
 * Copyright: upstream authors for upstream portions; ZyNova
 * contributors for ZyNova modifications.
 * License: BSD-3-Clause (see original LWJGL header below). ZyNova Additional Terms do not apply to LWJGL portions.
 */
package org.lwjgl.glfw;

import java.util.*;

public class GLFWWindowProperties {
    public int width = GLFW.mGLFWWindowWidth;
    public int height = GLFW.mGLFWWindowHeight;
    public int x, y;
    public CharSequence title;
    public boolean shouldClose, isInitialSizeCalled, isCursorEntered;
    public Map<Integer, Integer> inputModes = new HashMap<>();
    public Map<Integer, Integer> windowAttribs = new HashMap<>();
}
