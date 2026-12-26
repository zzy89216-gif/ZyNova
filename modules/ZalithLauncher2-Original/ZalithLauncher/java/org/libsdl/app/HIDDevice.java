/*
 * Provenance: ZalithLauncher2-Original （上游原样）
 * Source: SDL upstream (bundled via ZalithLauncher2); ZyNova changes, if any, are in git history.
 * Copyright: upstream authors (see original header below, if any).
 * License: zlib license (see original SDL header below). ZyNova Additional Terms do not apply to SDL portions.
 */
/*
 * This file is part of SDL3 android-project java code.
 * Licensed under the zlib license: https://www.libsdl.org/license.php
 */

package org.libsdl.app;

import android.hardware.usb.UsbDevice;

interface HIDDevice
{
    public int getId();
    public int getVendorId();
    public int getProductId();
    public String getSerialNumber();
    public int getVersion();
    public String getManufacturerName();
    public String getProductName();
    public UsbDevice getDevice();
    public boolean open();
    public int writeReport(byte[] report, boolean feature);
    public boolean readReport(byte[] report, boolean feature);
    public void setFrozen(boolean frozen);
    public void close();
    public void shutdown();
}
