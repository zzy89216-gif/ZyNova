//! ZyNova 插件 Rust 示范：原生代码只在插件自己进程运行，
//! 经 JNI 把结果交给 Java/Kotlin 层，再走 Messenger 协议注册到宿主。
//! 宿主进程不加载本库，账号令牌/密钥 Rust 代码也拿不到。
//! 零第三方依赖：直接用 JNI 函数表，避免示例工程还要拉 crates。

use std::ffi::{c_char, c_void, CString};

/// JNI 函数表中 NewStringUTF 的下标（JNI 规范固定值）。
const NEW_STRING_UTF_INDEX: usize = 167;

type NewStringUtf = unsafe extern "C" fn(*mut c_void, *const c_char) -> *mut c_void;

/// 对应 Kotlin `RustBridge.engineInfo()`。
/// # Safety
/// 由 JVM 经 JNI 调用，`env` 为当前线程有效的 JNIEnv 指针。
#[no_mangle]
pub unsafe extern "C" fn Java_com_example_zynovaplugin_RustBridge_engineInfo(
    env: *mut c_void,
    _this: *mut c_void,
) -> *mut c_void {
    if env.is_null() {
        return std::ptr::null_mut();
    }
    // JNIEnv 是指向函数表指针的指针。
    let vtable = *(env as *const *const usize);
    if vtable.is_null() {
        return std::ptr::null_mut();
    }
    let new_string_utf: NewStringUtf =
        std::mem::transmute(*vtable.add(NEW_STRING_UTF_INDEX));
    let info = CString::new("Rust 原生引擎示范（插件进程内运行）")
        .expect("static string has no NUL");
    new_string_utf(env, info.as_ptr())
}
