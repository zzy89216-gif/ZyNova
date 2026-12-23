package com.example.zynovaplugin

import android.app.Activity
import android.os.Bundle
import android.widget.TextView

/** 插件自己的全屏页面，想怎么画怎么画。 */
class PluginPageActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(TextView(this).apply {
            text = "这是示例插件的全屏页面。\n\n插件运行在自己的进程里，" +
                "碰不到启动器的账号令牌与 API 密钥。"
            textSize = 18f
            setPadding(48, 48, 48, 48)
        })
    }
}
