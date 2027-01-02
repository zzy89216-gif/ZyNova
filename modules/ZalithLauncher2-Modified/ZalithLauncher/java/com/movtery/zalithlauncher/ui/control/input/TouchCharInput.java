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

import static android.content.Context.CLIPBOARD_SERVICE;
import static android.content.Context.INPUT_METHOD_SERVICE;

import android.content.ClipData;
import android.content.ClipboardManager;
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
    private static final int SHOW_RETRY_INTERVAL_MS = 150;
    private static final int MAX_SHOW_RETRY = 27;
    /** 窗口焦点短暂丢失（菜单 Dialog 关闭等）时延迟关闭，焦点回来就取消 */
    private static final int FOCUS_LOSS_DISABLE_DELAY_MS = 600;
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
    /** 本轮唤起中键盘已经出现过；之后再消失视为用户主动收起，不再强行重弹 */
    private boolean mImeWasVisible = false;
    private final Runnable mShowKeyboardRunnable = this::showKeyboardIfPossible;
    private final Runnable mFocusLossDisableRunnable = () -> {
        if (sActiveInput == this && !hasWindowFocus()) {
            disableKeyboard();
        }
    };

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
        mImeWasVisible = false;
        removeCallbacks(mShowKeyboardRunnable);
        removeCallbacks(mFocusLossDisableRunnable);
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
        // 先看键盘是否已经出来：出来过就停，用户随后主动收起也不再强弹。
        // 旧逻辑是先 show 再立刻查可见性，insets 还没更新必然查不到，
        // 于是每 50ms 重复 showSoftInput，部分输入法被反复打断、始终弹不稳。
        if (isImeVisible()) {
            mImeWasVisible = true;
            return;
        }
        if (mImeWasVisible) {
            return;
        }
        requestFocus();
        InputMethodManager imm = getInputMethodManager();
        if (imm == null) {
            return;
        }
        // 这里是用户点输入法按钮的显式唤起，不能用 SHOW_IMPLICIT：
        // 用户此前用返回键/下滑手势主动收起过键盘后，系统会压制
        // SHOW_IMPLICIT，键盘死活不弹、非得再点一次才出来。
        imm.showSoftInput(this, 0);
        if (Build.VERSION.SDK_INT < 30 && hasFocus() && imm.isAcceptingText()) {
            mImeWasVisible = true;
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
        removeCallbacks(mFocusLossDisableRunnable);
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
        if (sActiveInput != this) {
            return;
        }
        if (!hasWindowFocus) {
            // 不要一丢焦点就立刻关闭：从游戏菜单点输入法时，菜单窗口
            // 关闭会让本窗口短暂丢焦点，旧逻辑在此把刚唤起的输入框
            // 直接关掉且无人重新唤起，键盘就永远弹不出来。
            // 延迟关闭，焦点在延迟内回来则取消；真离开游戏仍会关。
            removeCallbacks(mFocusLossDisableRunnable);
            postDelayed(mFocusLossDisableRunnable, FOCUS_LOSS_DISABLE_DELAY_MS);
        } else {
            removeCallbacks(mFocusLossDisableRunnable);
            if (!mImeWasVisible) {
                mShowRetryCount = 0;
                removeCallbacks(mShowKeyboardRunnable);
                post(mShowKeyboardRunnable);
            }
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        removeCallbacks(mShowKeyboardRunnable);
        removeCallbacks(mFocusLossDisableRunnable);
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
                if (indexOfNewline(value) < 0) {
                    return super.commitText(text, newCursorPosition);
                }
                // 粘贴多行文本（命令、坐标等）时旧逻辑只提交第一行、
                // 直接回车并丢掉其余内容，看起来就是「粘贴不进去」。
                // 与游戏本体一致：去掉换行、整段粘进去，不触发回车；
                // 只有纯换行提交（部分输入法的回车键）才当回车处理。
                String stripped = stripNewlines(value);
                if (stripped.isEmpty()) {
                    dispatchEnter();
                    return true;
                }
                return super.commitText(stripped, newCursorPosition);
            }

            @Override
            public boolean performContextMenuAction(int id) {
                // 部分输入法的剪贴板面板走 context menu 的 paste 动作，
                // 基类处理失败时自己读剪贴板提交，避免粘贴被吞。
                if (id == android.R.id.paste && !super.performContextMenuAction(id)) {
                    String clipText = readClipboardText();
                    if (clipText != null && !clipText.isEmpty()) {
                        return commitText(clipText, 1);
                    }
                    return false;
                }
                return super.performContextMenuAction(id);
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

    /**
     * 读取系统剪贴板文本。很多应用复制的是 text/html 或 Uri 型 ClipData，
     * {@code getItemAt(0).getText()} 会拿到 null，必须 coerceToText 兜底。
     */
    private String readClipboardText() {
        try {
            ClipboardManager clipboard =
                    (ClipboardManager) getContext().getSystemService(CLIPBOARD_SERVICE);
            if (clipboard == null) {
                return null;
            }
            ClipData clip = clipboard.getPrimaryClip();
            if (clip == null || clip.getItemCount() == 0) {
                return null;
            }
            CharSequence text = clip.getItemAt(0).coerceToText(getContext());
            return text == null ? null : text.toString();
        } catch (Exception ignored) {
            return null;
        }
    }

    static int indexOfNewline(String value) {
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c == '\n' || c == '\r') {
                return i;
            }
        }
        return -1;
    }

    static String stripNewlines(CharSequence text) {
        StringBuilder builder = new StringBuilder(text.length());
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c != '\n' && c != '\r') {
                builder.append(c);
            }
        }
        return builder.toString();
    }

    /**
     * IME 提交字符对应的 GLFW 键码（无对应实体键返回 -1）。
     * 游戏内自定义文本框（模组/插件独立 UI）不少只监听 keyPressed、
     * 不监听 charTyped：IME 只发字符事件时键盘能唤出却打不进字。
     * 转发时按实体键盘补齐按键按下/抬起 + 字符，两种文本框都能收到，
     * 原版 EditBox 只在 charTyped 插入、不会重复。
     * GLFW 可打印键码与 ASCII 一致（字母取大写键码）。
     */
    public static int glfwKeycodeForChar(char c) {
        if (c >= 'a' && c <= 'z') return c - 'a' + 'A';
        if (c >= 'A' && c <= 'Z') return c;
        if (c >= '0' && c <= '9') return c;
        switch (c) {
            case ' ': return 32; // GLFW_KEY_SPACE
            case '\'': case '"': return 39; // GLFW_KEY_APOSTROPHE
            case ',': case '<': return 44; // GLFW_KEY_COMMA
            case '-': case '_': return 45; // GLFW_KEY_MINUS
            case '.': case '>': return 46; // GLFW_KEY_PERIOD
            case '/': case '?': return 47; // GLFW_KEY_SLASH
            case ';': case ':': return 59; // GLFW_KEY_SEMICOLON
            case '=': case '+': return 61; // GLFW_KEY_EQUAL
            case '[': case '{': return 91; // GLFW_KEY_LEFT_BRACKET
            case '\\': case '|': return 92; // GLFW_KEY_BACKSLASH
            case ']': case '}': return 93; // GLFW_KEY_RIGHT_BRACKET
            case '`': case '~': return 96; // GLFW_KEY_GRAVE_ACCENT
            case '!': return '1';
            case '@': return '2';
            case '#': return '3';
            case '$': return '4';
            case '%': return '5';
            case '^': return '6';
            case '&': return '7';
            case '*': return '8';
            case '(': return '9';
            case ')': return '0';
            default: return -1;
        }
    }

    /** 该字符在实体键盘上是否需要 Shift（大写字母与上档符号） */
    public static boolean needsShiftForChar(char c) {
        if (c >= 'A' && c <= 'Z') return true;
        return "!@#$%^&*()_+{}|:\"<>?~".indexOf(c) >= 0;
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
        // 整段新增里混有换行说明是粘贴：跳过换行整段发完，
        // 不能中途回车把聊天框关掉、让后半段变成游戏按键。
        // 只有单独一个换行字符才视为回车键。
        boolean singleNewline = addedEnd - prefix == 1
                && (current.charAt(prefix) == '\n' || current.charAt(prefix) == '\r');
        for (int i = prefix; i < addedEnd; i++) {
            char c = current.charAt(i);
            if (c == '\n' || c == '\r') {
                if (singleNewline) {
                    dispatchEnter();
                }
            } else {
                listener.onSend(c);
            }
        }
    }
}
