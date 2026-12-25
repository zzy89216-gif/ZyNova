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

package com.movtery.zalithlauncher.ui.control.gyroscope

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import kotlin.math.abs

/**
 * 检查陀螺仪是否可以使用，一些设备并不具备陀螺仪传感器
 */
fun isGyroscopeAvailable(context: Context): Boolean {
    val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    val gyroscopeSensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)
    return gyroscopeSensor != null
}

/**
 * 转角（弧度）到视角增量的换算系数，对齐旧实现按传感器满速率累计时的等效灵敏度
 * （同步上游 e3209b0c2）
 */
private const val RAD_TO_DELTA_SCALE = 500f

/**
 * 读取陀螺仪传感器数据
 *
 * @param xEvent x轴转动增量回调
 * @param yEvent y轴转动增量回调
 * @param zEvent z轴转动增量回调
 * @param sampleRate 采样间隔（毫秒）
 * @param smoothing 是否平滑数据
 * @param smoothingWindow 平滑窗口大小，越大越平滑
 * @param threshold 低通阈值（rad/s），过滤低于该值的角速度抖动
 * @param sensitivity 灵敏度倍数，控制放大倍数
 */
@Composable
fun GyroscopeReader(
    xEvent: (Float) -> Unit = {},
    yEvent: (Float) -> Unit = {},
    zEvent: (Float) -> Unit = {},
    sampleRate: Int = 16,
    smoothing: Boolean = true,
    smoothingWindow: Int = 4,
    threshold: Float = 0.02f,
    sensitivity: Float = 1f
) {
    key(
        xEvent, yEvent, zEvent,
        sampleRate, smoothing, smoothingWindow, threshold, sensitivity
    ) {
        GyroscopeReaderMain(
            xEvent = xEvent,
            yEvent = yEvent,
            zEvent = zEvent,
            sampleRate = sampleRate,
            smoothing = smoothing,
            smoothingWindow = smoothingWindow,
            threshold = threshold,
            sensitivity = sensitivity
        )
    }
}

@Composable
private fun GyroscopeReaderMain(
    xEvent: (Float) -> Unit = {},
    yEvent: (Float) -> Unit = {},
    zEvent: (Float) -> Unit = {},
    sampleRate: Int = 16,
    smoothing: Boolean = true,
    smoothingWindow: Int = 4,
    threshold: Float = 0.02f,
    sensitivity: Float = 1f
) {
    val context = LocalContext.current
    val sensorManager = remember {
        context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    }
    //陀螺仪传感器
    val gyroscopeSensor = remember {
        sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)
    }

    val angleBuffer = remember { Array(smoothingWindow) { FloatArray(3) } }
    var historyIndex = -1
    var xTotal = 0f
    var yTotal = 0f
    var zTotal = 0f
    var lastSensorTimestamp = 0L
    var hasLastTimestamp = false

    fun resetBuffer() {
        historyIndex = -1
        xTotal = 0f
        yTotal = 0f
        zTotal = 0f
        hasLastTimestamp = false
        angleBuffer.forEach { it.fill(0f) }
    }

    DisposableEffect(Unit) {
        resetBuffer()
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                //按 dT 积分转角：增量与采样率解耦（同步上游 b6273a4ac / e3209b0c2）
                if (!hasLastTimestamp) {
                    lastSensorTimestamp = event.timestamp
                    hasLastTimestamp = true
                    return
                }
                val rawDT = (event.timestamp - lastSensorTimestamp) * 1e-9f
                lastSensorTimestamp = event.timestamp
                if (rawDT <= 0f) return
                //传感器停顿（息屏/切后台）后首帧 dT 可能长达数秒，
                //不封顶会把视角一次性甩飞；正常采样间隔远小于此上限
                val dT = rawDT.coerceAtMost(0.1f)

                var x = event.values[0] * sensitivity
                var y = event.values[1] * sensitivity
                var z = event.values[2] * sensitivity

                if (smoothing) {
                    historyIndex++
                    if (historyIndex >= angleBuffer.size) historyIndex = 0

                    xTotal -= angleBuffer[historyIndex][0]
                    yTotal -= angleBuffer[historyIndex][1]
                    zTotal -= angleBuffer[historyIndex][2]

                    angleBuffer[historyIndex][0] = x
                    angleBuffer[historyIndex][1] = y
                    angleBuffer[historyIndex][2] = z

                    xTotal += x
                    yTotal += y
                    zTotal += z

                    x = xTotal / angleBuffer.size
                    y = yTotal / angleBuffer.size
                    z = zTotal / angleBuffer.size
                }

                //阈值过滤角速度，避免微小抖动；转角换算为视角增量
                if (abs(x) > threshold) xEvent(x * dT * RAD_TO_DELTA_SCALE)
                if (abs(y) > threshold) yEvent(y * dT * RAD_TO_DELTA_SCALE)
                if (abs(z) > threshold) zEvent(z * dT * RAD_TO_DELTA_SCALE)
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        //sampleRate 单位为毫秒，registerListener 接收微秒（同步上游 b6273a4ac）
        sensorManager.registerListener(listener, gyroscopeSensor, sampleRate * 1000)

        onDispose {
            sensorManager.unregisterListener(listener)
        }
    }
}
