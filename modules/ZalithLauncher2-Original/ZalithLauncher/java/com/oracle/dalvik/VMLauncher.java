/*
 * Provenance: ZalithLauncher2-Original （上游原样）
 * Source: ZalithLauncher2 upstream, unmodified except this provenance header.
 * Copyright: upstream authors (see original header below, if any).
 * License: GPL-3.0. ZyNova Additional Terms do not apply to this file.
 */
package com.oracle.dalvik;

import androidx.annotation.Keep;

@Keep
public final class VMLauncher {
	private VMLauncher() {
	}
    @Keep public static native int launchJVM(String[] args);
}
