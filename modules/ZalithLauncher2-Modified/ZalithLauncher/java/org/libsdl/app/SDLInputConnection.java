/*
 * Provenance: ZalithLauncher2-Modified （上游修改）
 * Source: SDL upstream (bundled via ZalithLauncher2); ZyNova changes, if any, are in git history.
 * Copyright: upstream authors for upstream portions; ZyNova
 * contributors for ZyNova modifications.
 * License: zlib license (see original SDL header below). ZyNova Additional Terms do not apply to SDL portions.
 */
/*
 * This file is part of SDL3 android-project java code.
 * Licensed under the zlib license: https://www.libsdl.org/license.php
 */

package org.libsdl.app;

import androidx.annotation.Keep;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.text.Editable;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.BaseInputConnection;
import android.widget.EditText;

@Keep
class SDLInputConnection extends BaseInputConnection
{
    protected EditText mEditText;
    protected String mCommittedText = "";

    SDLInputConnection(View targetView, boolean fullEditor) {
        super(targetView, fullEditor);
        mEditText = new EditText(SDL.getContext());
    }

    @Override
    public Editable getEditable() {
        return mEditText.getEditableText();
    }

    @Override
    public boolean sendKeyEvent(KeyEvent event) {
        /*
         * This used to handle the keycodes from soft keyboard (and IME-translated input from hardkeyboard)
         * However, as of Ice Cream Sandwich and later, almost all soft keyboard doesn't generate key presses
         * and so we need to generate them ourselves in commitText.  To avoid duplicates on the handful of keys
         * that still do, we empty this out.
         */

        /*
         * Return DOES still generate a key event, however.  So rather than using it as the 'click a button' key
         * as we do with physical keyboards, let's just use it to hide the keyboard.
         */

//        if (event.getKeyCode() == KeyEvent.KEYCODE_ENTER) {
//            if (SDLActivity.onNativeSoftReturnKey()) {
//                return true;
//            }
//        }
//
//        return super.sendKeyEvent(event);
        if(KeyEvent.ACTION_DOWN == event.getAction()){
            SDLActivity.onNativeKeyDown(event.getKeyCode());
            // 部分输入法以按键事件而非 commitText 提交字符（如密码类输入）：
            // 只转发按键时游戏文本框不插入文字，须与实体键盘一样补文本事件，
            // 与 SDLActivity.handleKeyEvent 的处理保持一致。
            int unicode = event.getUnicodeChar();
            if (unicode > 0 && !Character.isISOControl(unicode) && !event.isCtrlPressed()) {
                nativeCommitText(String.valueOf((char) unicode), 1);
            }
        } else SDLActivity.onNativeKeyUp(event.getKeyCode());
        return true;
    }

    @Override
    public boolean commitText(CharSequence text, int newCursorPosition) {
        if (text == null) {
            return false;
        }
        String value = text.toString();
        if (value.indexOf('\n') >= 0 || value.indexOf('\r') >= 0) {
            // 粘贴多行文本时去掉换行整段提交，与非 SDL 输入栏一致；
            // 旧逻辑在 updateText 里把换行当回车，粘贴中途就把界面关掉、
            // 后半段变成游戏按键，表现为粘贴不进去。纯换行仍按回车处理。
            String stripped = value.replace("\n", "").replace("\r", "");
            if (stripped.isEmpty()) {
                SDLActivity.onNativeKeyDown(KeyEvent.KEYCODE_ENTER);
                SDLActivity.onNativeKeyUp(KeyEvent.KEYCODE_ENTER);
                return true;
            }
            text = stripped;
        }
        if (!super.commitText(text, newCursorPosition)) {
            return false;
        }
        updateText();
        return true;
    }

    @Override
    public boolean performContextMenuAction(int id) {
        // 输入法剪贴板面板的粘贴动作：基类没有可编辑视图承接、直接返回
        // false，粘贴被吞。自己读剪贴板并提交，与非 SDL 输入栏一致。
        if (id == android.R.id.paste) {
            String clipText = readClipboardText();
            if (clipText != null && !clipText.isEmpty()) {
                return commitText(clipText, 1);
            }
            return false;
        }
        return super.performContextMenuAction(id);
    }

    private String readClipboardText() {
        try {
            ClipboardManager clipboard = (ClipboardManager) SDL.getContext()
                    .getSystemService(Context.CLIPBOARD_SERVICE);
            if (clipboard == null) {
                return null;
            }
            ClipData clip = clipboard.getPrimaryClip();
            if (clip == null || clip.getItemCount() == 0) {
                return null;
            }
            CharSequence text = clip.getItemAt(0).coerceToText(SDL.getContext());
            return text == null ? null : text.toString();
        } catch (Exception ignored) {
            return null;
        }
    }

    @Override
    public boolean setComposingText(CharSequence text, int newCursorPosition) {
        if (text == null) {
            return false;
        }
        // 组合文本不带换行，避免 updateText 把换行误当回车
        text = text.toString().replace("\n", "").replace("\r", "");
        if (!super.setComposingText(text, newCursorPosition)) {
            return false;
        }
        updateText();
        return true;
    }

    @Override
    public boolean deleteSurroundingText(int beforeLength, int afterLength) {
        // Workaround to capture backspace key. Ref: http://stackoverflow.com/questions>/14560344/android-backspace-in-webview-baseinputconnection
        // and https://bugzilla.libsdl.org/show_bug.cgi?id=2265
        if (beforeLength > 0 && afterLength == 0) {
            // backspace(s)
            while (beforeLength-- > 0) {
                nativeGenerateScancodeForUnichar('\b');
            }
            return true;
       }

        if (!super.deleteSurroundingText(beforeLength, afterLength)) {
            return false;
        }
        updateText();
        return true;
    }

    @Override
    public boolean performEditorAction(int editorAction) {
        if (!SDLActivity.dispatchingKeyEvent()) {
            SDLActivity.onNativeKeyDown(KeyEvent.KEYCODE_ENTER);
            SDLActivity.onNativeKeyUp(KeyEvent.KEYCODE_ENTER);
        }
        return true;
    }

    protected void updateText() {
        final Editable content = getEditable();
        if (content == null) {
            return;
        }

        String text = content.toString();
        int compareLength = Math.min(text.length(), mCommittedText.length());
        int matchLength = 0;

        /* Backspace over characters that are no longer in the string */
        while (matchLength < compareLength) {
            int oldCodePoint = mCommittedText.codePointAt(matchLength);
            int newCodePoint = text.codePointAt(matchLength);
            if (oldCodePoint != newCodePoint) {
                break;
            }
            matchLength += Character.charCount(newCodePoint);
        }
        /* FIXME: This doesn't handle graphemes, like '🌬️' */
        for (int offset = matchLength; offset < mCommittedText.length(); ) {
            int codePoint = mCommittedText.codePointAt(offset);
            nativeGenerateScancodeForUnichar('\b');
            offset += Character.charCount(codePoint);
        }

        if (matchLength < text.length()) {
            String pendingText = text.substring(matchLength);
            StringBuilder committed = new StringBuilder(pendingText.length());
            boolean dispatching = SDLActivity.dispatchingKeyEvent();
            for (int offset = 0; offset < pendingText.length(); ) {
                int codePoint = pendingText.codePointAt(offset);
                int charCount = Character.charCount(codePoint);
                if (codePoint == '\r') {
                    offset += charCount;
                    continue;
                }
                if (codePoint == '\n') {
                    // 输入法回车：先提交换行前的文本，再把回车作为按键事件发给游戏
                    if (committed.length() > 0) {
                        SDLInputConnection.nativeCommitText(committed.toString(), 0);
                        committed.setLength(0);
                    }
                    if (!dispatching) {
                        SDLActivity.onNativeKeyDown(KeyEvent.KEYCODE_ENTER);
                        SDLActivity.onNativeKeyUp(KeyEvent.KEYCODE_ENTER);
                    }
                    offset += charCount;
                    continue;
                }
                /* Higher code points don't generate simulated scancodes */
                if (!dispatching && codePoint > 0 && codePoint < 128) {
                    nativeGenerateScancodeForUnichar((char)codePoint);
                }
                committed.appendCodePoint(codePoint);
                offset += charCount;
            }
            if (committed.length() > 0) {
                SDLInputConnection.nativeCommitText(committed.toString(), 0);
            }
        }
        mCommittedText = text;
    }

    public static native void nativeCommitText(String text, int newCursorPosition);

    public static native void nativeGenerateScancodeForUnichar(char c);
}

