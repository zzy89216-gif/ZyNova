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
 * This file is part of SDL3 android-project java code.
 * Licensed under the zlib license: https://www.libsdl.org/license.php
 */

package org.libsdl.app;

import androidx.annotation.Keep;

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
        } else SDLActivity.onNativeKeyUp(event.getKeyCode());
        return true;
    }

    @Override
    public boolean commitText(CharSequence text, int newCursorPosition) {
        if (!super.commitText(text, newCursorPosition)) {
            return false;
        }
        updateText();
        return true;
    }

    @Override
    public boolean setComposingText(CharSequence text, int newCursorPosition) {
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

