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
package com.movtery.zalithlauncher.ui.control.input;

import static android.content.Context.INPUT_METHOD_SERVICE;

import android.content.Context;
import android.graphics.Rect;
import android.os.Build;
import android.os.SystemClock;
import android.text.Editable;
import android.text.InputType;
import android.util.AttributeSet;
import android.view.KeyEvent;
import android.view.WindowInsets;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.view.inputmethod.InputConnectionWrapper;
import android.view.inputmethod.InputMethodManager;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.movtery.zalithlauncher.game.sdl.SdlBridge;

import org.libsdl.app.SDLActivity;

/**
 * [From PojavLauncher](https://github.com/PojavLauncherTeam/PojavLauncher/blob/v3_openjdk/app_pojavlauncher/src/main/java/net/kdt/pojavlaunch/customcontrols/keyboard/TouchCharInput.java)
 * This class is intended for sending characters used in chat via the virtual keyboard
 */
public class TouchCharInput extends androidx.appcompat.widget.AppCompatEditText {
    private static final int SHOW_RETRY_INTERVAL_MS = 50;
    private static final int MAX_SHOW_RETRY = 80;
    private static final long ENTER_DEBOUNCE_MS = 120L;

    public TouchCharInput(@NonNull Context context) {
        this(context, null);
    }
    public TouchCharInput(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, androidx.appcompat.R.attr.editTextStyle);
    }
    public TouchCharInput(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        setup();
    }


    private static TouchCharInput sActiveInput;
    private boolean mIsDoingInternalChanges = false;
    private InputListener mListener;
    /** 已经同步给游戏的文本，用于按差异发送字符 / 退格，避免输入法组合文本重复或漏发 */
    private String mSyncedText = "";
    private int mShowRetryCount = 0;
    private long mLastEnterTime = 0L;
    private final Runnable mShowKeyboardRunnable = this::showKeyboardIfPossible;

    public void enableKeyboard() {
        if (SdlBridge.getSdlEnabled()) {
            SDLActivity.enableSDLEditKeyboard();
            return;
        }
        clear();
        sActiveInput = this;
        enable();
        mShowRetryCount = 0;
        mLastEnterTime = 0L;
        removeCallbacks(mShowKeyboardRunnable);
        post(mShowKeyboardRunnable);
    }

    private void showKeyboardIfPossible() {
        if (sActiveInput != this) {
            return;
        }
        if (!isAttachedToWindow() || !hasWindowFocus()) {
            scheduleShowRetry();
            return;
        }
        requestFocus();
        InputMethodManager imm = getInputMethodManager();
        if (imm == null) {
            return;
        }
        imm.showSoftInput(this, InputMethodManager.SHOW_IMPLICIT);
        // showSoftInput 的返回值在部分 ROM 上不可靠（返回 true 但键盘不出来），
        // 以窗口实际的 IME 可见性为准，确认没弹出来就继续重试
        if (isImeVisible()) {
            return;
        }
        if (Build.VERSION.SDK_INT < 30 && hasFocus() && imm.isAcceptingText()) {
            return;
        }
        scheduleShowRetry();
    }

    private boolean isImeVisible() {
        if (!isAttachedToWindow()) {
            return false;
        }
        if (Build.VERSION.SDK_INT >= 30) {
            WindowInsets insets = getRootWindowInsets();
            return insets != null && insets.isVisible(WindowInsets.Type.ime());
        }
        Rect visibleFrame = new Rect();
        getWindowVisibleDisplayFrame(visibleFrame);
        int rootHeight = getRootView().getHeight();
        return rootHeight > 0 && rootHeight - visibleFrame.bottom > rootHeight / 5;
    }

    private void scheduleShowRetry() {
        if (mShowRetryCount >= MAX_SHOW_RETRY) {
            return;
        }
        mShowRetryCount++;
        removeCallbacks(mShowKeyboardRunnable);
        postDelayed(mShowKeyboardRunnable, SHOW_RETRY_INTERVAL_MS);
    }

    private InputMethodManager getInputMethodManager() {
        return (InputMethodManager) getContext().getSystemService(INPUT_METHOD_SERVICE);
    }

    public static void disableActiveInput() {
        TouchCharInput active = sActiveInput;
        if (active != null) {
            active.disableKeyboard();
        }
    }

    /**
     * 当前是否存在活跃的输入栏编辑器
     */
    public static boolean isActive() {
        return sActiveInput != null;
    }

    public void disableKeyboard() {
        removeCallbacks(mShowKeyboardRunnable);
        if (SdlBridge.getSdlEnabled()) {
            SDLActivity.disableSDLEditKeyboard();
            if (sActiveInput == this) {
                sActiveInput = null;
            }
            return;
        }
        InputMethodManager imm = getInputMethodManager();
        if (imm != null && getWindowToken() != null) {
            imm.hideSoftInputFromWindow(getWindowToken(), 0);
        }
        clearFocus();
        setVisibility(GONE);
        setEnabled(false);
        if (sActiveInput == this) {
            sActiveInput = null;
        }
        clear();
    }

    /**
     * Clear the EditText from any leftover inputs
     * It does not affect the in-game input
     */
    public void clear() {
        mIsDoingInternalChanges = true;
        try {
            setText("");
            setSelection(0);
        } catch (Exception ignored) {
            // 输入法会话可能已经断开，清空失败不影响游戏内输入
        } finally {
            mIsDoingInternalChanges = false;
        }
        mSyncedText = "";
    }

    /** Regain ability to exist, take focus and have some text being input */
    private void enable() {
        setEnabled(true);
        setFocusable(true);
        setFocusableInTouchMode(true);
        setVisibility(VISIBLE);
        requestFocus();
    }

    public void setListener(InputListener listener) {
        mListener = listener;
    }

    private void dispatchEnter() {
        long now = SystemClock.uptimeMillis();
        // 部分输入法会同时发 enter 确认键事件和换行文本，避免一次回车发出两条消息
        if (now - mLastEnterTime < ENTER_DEBOUNCE_MS) {
            return;
        }
        mLastEnterTime = now;
        InputListener listener = mListener;
        if (listener != null) {
            listener.onEnter();
        }
    }

    private void dispatchBackspace() {
        InputListener listener = mListener;
        if (listener != null) {
            listener.onBackspace();
        }
    }

    @Override
    public boolean onKeyPreIme(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_BACK && event.getAction() == KeyEvent.ACTION_UP) {
            if (sActiveInput == this) {
                disableKeyboard();
            }
        } else if (keyCode == KeyEvent.KEYCODE_ENTER || keyCode == KeyEvent.KEYCODE_NUMPAD_ENTER) {
            if (event.getAction() == KeyEvent.ACTION_DOWN) {
                dispatchEnter();
            }
            return true;
        }
        return super.onKeyPreIme(keyCode, event);
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_ENTER || keyCode == KeyEvent.KEYCODE_NUMPAD_ENTER) {
            dispatchEnter();
            return true;
        }
        if (keyCode == KeyEvent.KEYCODE_DEL) {
            if (canDeleteText()) {
                return super.onKeyDown(keyCode, event);
            }
            dispatchBackspace();
            return true;
        }
        if (keyCode == KeyEvent.KEYCODE_FORWARD_DEL) {
            if (canDeleteText()) {
                return super.onKeyDown(keyCode, event);
            }
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    @Override
    public boolean onKeyUp(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_ENTER || keyCode == KeyEvent.KEYCODE_NUMPAD_ENTER) {
            return true;
        }
        if (keyCode == KeyEvent.KEYCODE_DEL) {
            if (canDeleteText()) {
                return super.onKeyUp(keyCode, event);
            }
            return true;
        }
        return super.onKeyUp(keyCode, event);
    }

    @Override
    public void onWindowFocusChanged(boolean hasWindowFocus) {
        super.onWindowFocusChanged(hasWindowFocus);
        if (!hasWindowFocus && sActiveInput == this) {
            disableKeyboard();
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        removeCallbacks(mShowKeyboardRunnable);
        if (sActiveInput == this) {
            sActiveInput = null;
        }
        super.onDetachedFromWindow();
    }

    /** This function deals with anything that has to be executed when the constructor is called */
    private void setup() {
        setSingleLine(true);
        // 必须有 TYPE_CLASS_TEXT，否则输入法会当成 TYPE_NULL，键盘不弹出、回车也不走编辑器动作
        setInputType(InputType.TYPE_CLASS_TEXT
                | InputType.TYPE_TEXT_VARIATION_NORMAL
                | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        setImeOptions(EditorInfo.IME_ACTION_SEND
                | EditorInfo.IME_FLAG_NO_FULLSCREEN
                | EditorInfo.IME_FLAG_NO_EXTRACT_UI
                | EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING);

        setOnEditorActionListener((textView, actionId, keyEvent) -> {
            if (keyEvent != null && keyEvent.getKeyCode() == KeyEvent.KEYCODE_ENTER) {
                if (keyEvent.getAction() == KeyEvent.ACTION_UP) {
                    dispatchEnter();
                }
                return true;
            }
            if (actionId != EditorInfo.IME_NULL) {
                dispatchEnter();
                return true;
            }
            return true;
        });

        clear();
        setVisibility(GONE);
        setEnabled(false);
    }

    @Override
    public InputConnection onCreateInputConnection(EditorInfo outAttrs) {
        InputConnection base = super.onCreateInputConnection(outAttrs);
        if (outAttrs != null) {
            if ((outAttrs.inputType & InputType.TYPE_MASK_CLASS) == InputType.TYPE_NULL) {
                outAttrs.inputType = InputType.TYPE_CLASS_TEXT
                        | InputType.TYPE_TEXT_VARIATION_NORMAL
                        | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS;
            }
            outAttrs.imeOptions = (outAttrs.imeOptions & ~EditorInfo.IME_MASK_ACTION)
                    | EditorInfo.IME_ACTION_SEND
                    | EditorInfo.IME_FLAG_NO_FULLSCREEN
                    | EditorInfo.IME_FLAG_NO_EXTRACT_UI;
            outAttrs.initialSelStart = getSelectionStart();
            outAttrs.initialSelEnd = getSelectionEnd();
        }
        if (base == null) {
            return null;
        }
        return new InputConnectionWrapper(base, true) {
            @Override
            public boolean commitText(CharSequence text, int newCursorPosition) {
                if (text == null) {
                    return false;
                }
                String value = text.toString();
                int newline = indexOfNewline(value);
                if (newline < 0) {
                    return super.commitText(text, newCursorPosition);
                }
                boolean result = true;
                if (newline > 0) {
                    result = super.commitText(value.substring(0, newline), newCursorPosition);
                }
                dispatchEnter();
                return result;
            }

            @Override
            public boolean setComposingText(CharSequence text, int newCursorPosition) {
                if (text == null) {
                    return false;
                }
                return super.setComposingText(stripNewlines(text), newCursorPosition);
            }

            @Override
            public boolean sendKeyEvent(KeyEvent event) {
                if (event == null) {
                    return false;
                }
                int keyCode = event.getKeyCode();
                if (keyCode == KeyEvent.KEYCODE_ENTER || keyCode == KeyEvent.KEYCODE_NUMPAD_ENTER) {
                    if (event.getAction() == KeyEvent.ACTION_DOWN) {
                        dispatchEnter();
                    }
                    return true;
                }
                if (keyCode == KeyEvent.KEYCODE_DEL) {
                    if (canDeleteText()) {
                        return super.sendKeyEvent(event);
                    }
                    if (event.getAction() == KeyEvent.ACTION_DOWN) {
                        dispatchBackspace();
                    }
                    return true;
                }
                if (keyCode == KeyEvent.KEYCODE_FORWARD_DEL) {
                    if (canDeleteText()) {
                        return super.sendKeyEvent(event);
                    }
                    return true;
                }
                return super.sendKeyEvent(event);
            }

            @Override
            public boolean performEditorAction(int actionId) {
                dispatchEnter();
                return true;
            }

            @Override
            public boolean deleteSurroundingText(int beforeLength, int afterLength) {
                int availableBefore = charsAvailableBeforeCursor();
                boolean result = super.deleteSurroundingText(beforeLength, afterLength);
                int extraBefore = beforeLength - Math.min(beforeLength, availableBefore);
                for (int i = 0; i < extraBefore; i++) {
                    dispatchBackspace();
                }
                return result || beforeLength > 0 || afterLength > 0;
            }

            @Override
            public boolean deleteSurroundingTextInCodePoints(int beforeLength, int afterLength) {
                int availableBefore = codePointsAvailableBeforeCursor();
                boolean result = super.deleteSurroundingTextInCodePoints(beforeLength, afterLength);
                int extraBefore = beforeLength - Math.min(beforeLength, availableBefore);
                for (int i = 0; i < extraBefore; i++) {
                    dispatchBackspace();
                }
                return result || beforeLength > 0 || afterLength > 0;
            }
        };
    }

    private static int indexOfNewline(String value) {
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c == '\n' || c == '\r') {
                return i;
            }
        }
        return -1;
    }

    private static String stripNewlines(CharSequence text) {
        StringBuilder builder = new StringBuilder(text.length());
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c != '\n' && c != '\r') {
                builder.append(c);
            }
        }
        return builder.toString();
    }

    private boolean canDeleteText() {
        Editable text = getText();
        if (text == null || text.length() == 0) {
            return false;
        }
        int start = getSelectionStart();
        int end = getSelectionEnd();
        if (start < 0 || end < 0) {
            return true;
        }
        int selectionStart = Math.min(start, end);
        int selectionEnd = Math.max(start, end);
        return selectionStart != selectionEnd || selectionEnd > 0;
    }

    private int charsAvailableBeforeCursor() {
        Editable text = getText();
        if (text == null) {
            return 0;
        }
        int start = getSelectionStart();
        int end = getSelectionEnd();
        if (start < 0) {
            start = text.length();
        }
        if (end < 0) {
            end = start;
        }
        return Math.max(0, Math.min(start, end));
    }

    private int codePointsAvailableBeforeCursor() {
        Editable text = getText();
        if (text == null) {
            return 0;
        }
        int chars = charsAvailableBeforeCursor();
        if (chars <= 0) {
            return 0;
        }
        return Character.codePointCount(text, 0, Math.min(chars, text.length()));
    }

    /**
     * We take the new chars, and send them to the game.
     * If text was removed, send backspaces to the game.
     * 通过比较已同步文本与当前文本的差异来发送，能正确处理输入法组合文本（拼音预编辑、候选替换）。
     */
    @Override
    protected void onTextChanged(CharSequence text, int start, int lengthBefore, int lengthAfter) {
        super.onTextChanged(text, start, lengthBefore, lengthAfter);
        if (mIsDoingInternalChanges) {
            return;
        }
        syncTextToGame();
    }

    private void syncTextToGame() {
        InputListener listener = mListener;
        if (listener == null) {
            return;
        }
        CharSequence editable = getText();
        String current = editable == null ? "" : editable.toString();
        String previous = mSyncedText;
        if (previous.equals(current)) {
            return;
        }

        int prefix = 0;
        int maxPrefix = Math.min(previous.length(), current.length());
        while (prefix < maxPrefix && previous.charAt(prefix) == current.charAt(prefix)) {
            prefix++;
        }
        int suffix = 0;
        while (suffix < previous.length() - prefix
                && suffix < current.length() - prefix
                && previous.charAt(previous.length() - 1 - suffix)
                == current.charAt(current.length() - 1 - suffix)) {
            suffix++;
        }

        int removed = previous.length() - prefix - suffix;
        for (int i = 0; i < removed; i++) {
            listener.onBackspace();
        }

        int addedEnd = current.length() - suffix;
        mSyncedText = current;
        for (int i = prefix; i < addedEnd; i++) {
            char c = current.charAt(i);
            if (c == '\n' || c == '\r') {
                dispatchEnter();
            } else {
                listener.onSend(c);
            }
        }
    }
}
