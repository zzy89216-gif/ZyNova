/*
 * Provenance: ZalithLauncher2-Modified （上游修改）
 * Source: based on the corresponding ZalithLauncher2 upstream file,
 * modified by ZyNova. Changes: see diff against the upstream
 * counterpart and this repository's git history (per-file summary
 * not stated where not determinable).
 * Copyright: upstream authors for upstream portions; ZyNova
 * contributors for ZyNova modifications.
 * License: upstream portions GPL-3.0; ZyNova modifications GPL-3.0
 * with Additional Terms 1-6 under GPLv3 Section 7 (see LICENSE/NOTICE).
 */
/*
 * Zalith Launcher 2
 * Copyright (C) 2025 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 *
 * As distributed in ZyNova, ZyNova's contributions to this file are
 * licensed under GPL-3.0 with Additional Terms under Section 7 (see LICENSE) — see the LICENSE
 * file and NOTICE for the Additional Terms (Terms 1-6 under
 * GPLv3 Section 7; trademark reserved). Upstream portions remain
 * available under
 * GPL-3.0 from their original sources.
 */

package org.libsdl.app;

import static android.text.InputType.TYPE_CLASS_TEXT;
import static android.text.InputType.TYPE_TEXT_VARIATION_NORMAL;

import android.app.Activity;
import android.content.Context;
import android.graphics.Rect;
import android.os.Build;
import android.os.Looper;
import android.text.InputType;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.WindowInsets;
import android.view.inputmethod.InputMethodManager;
import android.widget.FrameLayout;

import com.movtery.zalithlauncher.game.sdl.SdlBridge;
import com.movtery.zalithlauncher.ui.control.input.TouchCharInput;

/**
 * SDL 侧软键盘的显式控制器
 */
final class SdlImeController {
    enum Source { GAME, LAUNCHER, BACK }

    private static final String TAG = "SDLImeController";
    private static final int HEIGHT_PADDING = 15;
    private static final int SHOW_RETRY_INTERVAL_MS = 50;
    private static final int MAX_SHOW_RETRY = 80;
    private static final int MAX_RESTORE_RETRY = 3;

    private static SDLDummyEdit mEdit;
    /** 游戏侧（SDL_StartTextInput）请求的文本输入是否激活 */
    private static boolean mGameTextInputActive;
    /** 用户点击「切换输入法」强制打开的系统输入法（游戏未激活文本输入时也必须弹出） */
    private static boolean mLauncherImeForced;
    private static boolean mKeyboardShown;
    private static int mRestoreRetryCount;

    private SdlImeController() {
    }

    static boolean isTextInputActive() {
        return mGameTextInputActive || mLauncherImeForced;
    }

    static boolean isEditAvailable() {
        return mEdit != null;
    }

    static boolean isKeyboardShown() {
        return mKeyboardShown;
    }

    static void reset() {
        if (mEdit != null) {
            ViewParent parent = mEdit.getParent();
            if (parent instanceof ViewGroup) {
                ((ViewGroup) parent).removeView(mEdit);
            }
            mEdit = null;
        }
        mGameTextInputActive = false;
        mLauncherImeForced = false;
        mKeyboardShown = false;
        mRestoreRetryCount = 0;
    }

    static void requestShow(Source source) {
        requestShow(source, TYPE_CLASS_TEXT | TYPE_TEXT_VARIATION_NORMAL, -1, -1, -1, -1);
    }

    static boolean requestShow(Source source, int inputType, int x, int y, int w, int h) {
        Log.i(TAG, "IME: show requested by " + source);
        if (source == Source.GAME) {
            mGameTextInputActive = true;
        } else if (source == Source.LAUNCHER) {
            // 用户明确点了切换输入法：即使游戏当前没有激活文本输入，也必须强制弹出系统输入法
            mLauncherImeForced = true;
        }
        mRestoreRetryCount = 0;
        return post(() -> doShow(source, inputType, x, y, w, h));
    }

    static void requestHide(Source source) {
        Log.i(TAG, "IME: hide requested by " + source);
        if (source == Source.GAME) {
            // 游戏停掉文本输入（输入框失焦/界面关闭）时，模拟器侧强制打开的输入法一起收起
            mGameTextInputActive = false;
            mLauncherImeForced = false;
        } else if (source == Source.LAUNCHER || source == Source.BACK) {
            mLauncherImeForced = false;
        }
        mRestoreRetryCount = 0;
        post(SdlImeController::doHide);
    }

    /**
     * 系统 insets 汇报的 IME 可见性
     * @param visible IME 可见性
     */
    static void notifyVisibilityChanged(boolean visible) {
        if (!SdlBridge.getSdlEnabled()) return;
        if (visible && isUnwantedImeVisible()) {
            // IME 在通道关闭后自行弹出时强制按回
            Log.w(TAG, "IME: unwanted visibility while text input channel is closed, forcing hide");
            forceHideIme();
            return;
        }
        if (mKeyboardShown == visible) {
            return;
        }
        boolean wasShown = mKeyboardShown;
        mKeyboardShown = visible;
        Log.i(TAG, "IME: visibility changed to " + (visible ? "shown" : "hidden"));
        if (visible) {
            SDLActivity.onNativeScreenKeyboardShown();
        } else {
            SDLActivity.onNativeScreenKeyboardHidden();
            // 输入框仍是激活状态却突然被收起来，通常是触控层/Compose 把焦点抢走导致。
            // 这里重新拿回焦点并再弹一次，避免游戏只发一次 StartTextInput 后键盘再也出不来。
            if (wasShown && isTextInputActive() && mEdit != null
                    && !mEdit.hasFocus()
                    && mEdit.isAttachedToWindow() && mEdit.hasWindowFocus()
                    && mRestoreRetryCount < MAX_RESTORE_RETRY) {
                mRestoreRetryCount++;
                Log.i(TAG, "IME: hidden unexpectedly while text input active, restoring focus");
                mEdit.requestFocus();
                scheduleShow(mEdit, activeSource(), 0);
            }
        }
    }

    private static Source activeSource() {
        return mLauncherImeForced ? Source.LAUNCHER : Source.GAME;
    }

    private static boolean post(Runnable task) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            task.run();
            return true;
        }
        return SDLActivity.commandHandler.post(task);
    }

    /**
     * 输入法编辑器的宿主。优先挂到 Activity 的内容 FrameLayout（与官方 SDL 一致，
     * 能正常参与布局并排在最上层）；Compose 的 AndroidView 宿主只布局它的游戏视图，
     * 直接往里加编辑视图可能拿不到焦点/尺寸，导致 showSoftInput 永远弹不出。
     */
    private static ViewGroup resolveImeParent() {
        Activity activity = SDLActivity.getContext();
        if (activity != null) {
            View content = activity.findViewById(android.R.id.content);
            if (content instanceof ViewGroup) {
                return (ViewGroup) content;
            }
            if (activity.getWindow() != null
                    && activity.getWindow().getDecorView() instanceof ViewGroup) {
                return (ViewGroup) activity.getWindow().getDecorView();
            }
        }
        return SDLActivity.mLayout;
    }

    private static void doShow(Source source, int inputType, int x, int y, int w, int h) {
        ViewGroup parent = resolveImeParent();
        if (parent == null) {
            Log.w(TAG, "IME: no layout available, show by " + source + " ignored");
            return;
        }

        if (!isTextInputActive()) {
            Log.w(TAG, "IME: show by " + source + " rejected, SDL text input channel is closed");
            forceHideIme();
            return;
        }
        if (source == Source.GAME) {
            TouchCharInput.disableActiveInput();
        }

        // 自动弹出被关闭时延迟落编辑视图，但焦点落在隐藏编辑器上会让后续实体键盘输入触发软键盘
        boolean autoShow = source != Source.GAME || SdlBridge.getSdlImeAutoShowEnabled();
        if (!autoShow && mEdit == null) {
            Log.i(TAG, "IME: auto show suppressed by launcher setting, editor deferred");
            return;
        }

        if (mEdit == null) {
            mEdit = new SDLDummyEdit(SDLActivity.getContext());
            parent.addView(mEdit, makeParams(parent, x, y, w, h));
        } else {
            if (mEdit.getParent() != parent) {
                ViewParent oldParent = mEdit.getParent();
                if (oldParent instanceof ViewGroup) {
                    ((ViewGroup) oldParent).removeView(mEdit);
                }
                parent.addView(mEdit, makeParams(parent, x, y, w, h));
            } else if (x >= 0 && w > 0) {
                // 仅显式提供区域时更新位置，避免启动器请求覆盖游戏设置的输入框
                mEdit.setLayoutParams(makeParams(parent, x, y, w, h));
            }
        }
        if ((inputType & InputType.TYPE_MASK_CLASS) == InputType.TYPE_NULL) {
            // 输入类型缺少类型位时输入法会当成 TYPE_NULL，键盘不弹、回车也不走编辑器动作
            inputType = InputType.TYPE_CLASS_TEXT
                    | InputType.TYPE_TEXT_VARIATION_NORMAL
                    | (inputType & ~InputType.TYPE_MASK_CLASS);
        }
        mEdit.setInputType(inputType);
        mEdit.setFocusable(true);
        mEdit.setFocusableInTouchMode(true);

        mEdit.setVisibility(View.VISIBLE);
        if (!mEdit.hasFocus()) {
            mEdit.requestFocus();
        }

        if (!autoShow) {
            Log.i(TAG, "IME: auto show suppressed by launcher setting");
            return;
        }

        if (mKeyboardShown && !isImeVisible(mEdit)) {
            mKeyboardShown = false;
        }
        mRestoreRetryCount = 0;
        scheduleShow(mEdit, source, 0);
    }

    /**
     * requestFocus 之后同帧调用 showSoftInput 在部分 ROM 上会被忽略，
     * 所以等到视图附加且窗口获得焦点后再请求，失败时短暂重试。
     */
    private static void scheduleShow(SDLDummyEdit edit, Source source, int attempt) {
        if (mEdit != edit) {
            return;
        }
        if (!isTextInputActive()) {
            return;
        }
        if (!edit.isAttachedToWindow() || !edit.hasWindowFocus()) {
            retryShow(edit, source, attempt);
            return;
        }
        if (!edit.hasFocus()) {
            edit.requestFocus();
        }
        InputMethodManager imm = (InputMethodManager) SDLActivity.getContext().getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm == null) {
            return;
        }
        imm.showSoftInput(edit, InputMethodManager.SHOW_IMPLICIT);
        // showSoftInput 的返回值在部分 ROM 上并不可靠（返回 true 但键盘不出来），
        // 一律以窗口实际上报的 IME 可见性为准；没看到键盘就持续重试
        if (isImeVisible(edit)) {
            if (!mKeyboardShown) {
                mKeyboardShown = true;
                Log.i(TAG, "IME: shown by " + source);
                SDLActivity.onNativeScreenKeyboardShown();
            }
            return;
        }
        // 低版本系统拿不到 IME insets 时，用 isAcceptingText 兜底确认
        if (Build.VERSION.SDK_INT < 30 && edit.hasFocus() && imm.isAcceptingText()) {
            if (!mKeyboardShown) {
                mKeyboardShown = true;
                Log.i(TAG, "IME: shown by " + source + " (legacy accept)");
                SDLActivity.onNativeScreenKeyboardShown();
            }
            return;
        }
        retryShow(edit, source, attempt);
    }

    private static boolean isImeVisible(View view) {
        if (view == null || !view.isAttachedToWindow()) {
            return false;
        }
        if (Build.VERSION.SDK_INT >= 30) {
            WindowInsets insets = view.getRootWindowInsets();
            return insets != null && insets.isVisible(WindowInsets.Type.ime());
        }
        Rect visibleFrame = new Rect();
        view.getWindowVisibleDisplayFrame(visibleFrame);
        int rootHeight = view.getRootView().getHeight();
        if (rootHeight <= 0) {
            return false;
        }
        return rootHeight - visibleFrame.bottom > rootHeight / 5;
    }

    private static void retryShow(SDLDummyEdit edit, Source source, int attempt) {
        if (attempt >= MAX_SHOW_RETRY) {
            Log.w(TAG, "IME: show retries exhausted by " + source);
            return;
        }
        SDLActivity.commandHandler.postDelayed(
                () -> scheduleShow(edit, source, attempt + 1),
                SHOW_RETRY_INTERVAL_MS
        );
    }

    private static ViewGroup.LayoutParams makeParams(ViewGroup parent, int x, int y, int w, int h) {
        if (x < 0 || w <= 0) {
            x = 0;
            y = 0;
            w = 1;
            h = 1;
        }
        if (h + HEIGHT_PADDING <= 0) {
            h = 1 - HEIGHT_PADDING;
        }
        if (parent instanceof FrameLayout) {
            FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(w, h + HEIGHT_PADDING);
            params.leftMargin = x;
            params.topMargin = y;
            return params;
        }
        return new ViewGroup.LayoutParams(w, h + HEIGHT_PADDING);
    }

    private static void doHide() {
        if (mEdit == null) {
            Log.i(TAG, "IME: no text edit available, hide ignored");
            SdlBridge.requestComposeFocus();
            return;
        }
        forceHideIme();
        if (mKeyboardShown) {
            mKeyboardShown = false;
            Log.i(TAG, "IME: hidden");
            SDLActivity.onNativeScreenKeyboardHidden();
        }

        if (!isTextInputActive()) {
            // 部分 IME 会在隐藏后延迟回弹，通道关闭时追加一次压制
            SDLActivity.commandHandler.postDelayed(SdlImeController::recheckHidden, 300);
        }
    }

    private static void forceHideIme() {
        if (mEdit != null) {
            InputMethodManager imm = (InputMethodManager) SDLActivity.getContext().getSystemService(Context.INPUT_METHOD_SERVICE);
            if (mEdit.getWindowToken() != null) {
                imm.hideSoftInputFromWindow(mEdit.getWindowToken(), 0);
            }
            ViewParent parent = mEdit.getParent();
            if (parent instanceof ViewGroup) {
                ((ViewGroup) parent).removeView(mEdit);
            }
            mEdit = null;
            Log.i(TAG, "IME: text edit removed from view tree");
        }
        ViewGroup layout = SDLActivity.mLayout;
        if (layout != null && layout.getWindowToken() != null) {
            //窗口级兜底：顽固 IME 无视移除强行回弹时按回
            InputMethodManager imm = (InputMethodManager) SDLActivity.getContext().getSystemService(Context.INPUT_METHOD_SERVICE);
            imm.hideSoftInputFromWindow(layout.getWindowToken(), 0);
        }
        SdlBridge.requestComposeFocus();
    }

    private static boolean isUnwantedImeVisible() {
        if (!SdlBridge.getSdlEnabled() || isTextInputActive()) {
            return false;
        }
        return mEdit != null && mEdit.hasFocus();
    }

    private static void recheckHidden() {
        if (isTextInputActive() || mKeyboardShown) {
            return;
        }
        if (!isUnwantedImeVisible()) {
            return;
        }
        Log.i(TAG, "IME: re-hide to suppress stubborn IME");
        forceHideIme();
    }
}