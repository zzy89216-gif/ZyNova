/*
 * Provenance: original （原创新增）
 * Source: original ZyNova material, no upstream counterpart.
 * Copyright: ZyNova contributors.
 * License: GPL-3.0 with Additional Terms 1-6 under GPLv3 Section 7
 * (see LICENSE and NOTICE; trademark reserved, see TRADEMARK.md).
 */
/*
 * ZyNova Launcher
 * Copyright (C) 2026 zzy89216-gif and contributors
 *
 * ZyNova is licensed under GPL-3.0 with Additional Terms under Section 7 (see LICENSE): the
 * GPL-3.0 terms below apply together with the Additional Terms in the
 * LICENSE file and NOTICE (Additional Terms 1-6 under GPLv3
 * Section 7; trademark reserved, see TRADEMARK.md).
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
 */

package com.movtery.zalithlauncher.game.link.hongshi

import com.movtery.zalithlauncher.utils.logging.Logger
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.BufferedInputStream
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.net.InetSocketAddress
import java.net.Socket
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicLong

/**
 * 房主侧隧道会话状态。
 */
data class HongshiTunnelState(
    val phase: Phase = Phase.IDLE,
    val nodeName: String? = null,
    val nodeAddress: String? = null,
    val localPort: Int = 0,
    /** 建好隧道后有值，形如 `cd.hongshi.site:34575`，给访客直连用。 */
    val publicAddress: String? = null,
    /** 可读的错误/结束原因。 */
    val message: String? = null
) {
    enum class Phase {
        /** 没有任何会话。 */
        IDLE,
        /** 已选节点、正在握手 / 等 relay 分配端口。 */
        STARTING,
        /** 隧道已建立，公网地址可用。 */
        OPEN,
        /** 正常结束（relay 关隧道或用户停止）。 */
        CLOSED,
        /** 失败（节点不可用、协议不合、网络错误）。 */
        ERROR
    }
}

/**
 * 红石联机（Hongshi relay）房主会话管理器 —— **实验性 / 待真机验证**。
 *
 * 这是进程级单例：切换联机页签、关闭游戏内联机页都不会断掉隧道，
 * 只有用户点「停止」、游戏进程退出或 relay 主动关隧道时才会结束。
 *
 * 实现的是 hongshionline-core21 的房主侧流程（详见 [HongshiProtocol] 的 KDoc）：
 * 1. 连节点控制端口，发 uuid 首包 + `{"Hello":0}`；
 * 2. 收到 `{"Hello":<port>}` 后公网地址 = `<节点域名>:<port>`；
 * 3. 持续读控制连接：`Heartbeat` 忽略，`Connection(id)` 就另开数据连接认领并双向转发；
 * 4. 控制连接断开 = 隧道结束。
 *
 * 不做自动重连：relay 关隧道后地址就失效了，静默重建只会让用户拿着一个坏地址干等。
 */
object HongshiTunnelManager {
    private const val TAG = "HongshiTunnel"

    private const val CONNECT_TIMEOUT_MS = 8_000
    private const val HANDSHAKE_TIMEOUT_MS = 15_000
    private const val LOCAL_CONNECT_TIMEOUT_MS = 5_000
    private const val BUFFER_SIZE = 16 * 1024

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val generation = AtomicLong(0)

    private val _state = MutableStateFlow(HongshiTunnelState())
    val state: StateFlow<HongshiTunnelState> = _state.asStateFlow()

    private var sessionJob: Job? = null

    @Volatile
    private var controlSocket: Socket? = null

    /** 本次会话握手成功的控制端口；数据连接必须使用同一端口。 */
    @Volatile
    private var sessionControlPort: Int = HongshiProtocol.CONTROL_PORTS.first()

    private val openSockets: MutableSet<Socket> = ConcurrentHashMap.newKeySet()

    /**
     * 以房主身份建房：把本地 Minecraft 局域网端口挂到节点上。
     *
     * @param node 已探测可用的节点。
     * @param localPort 本地游戏端口（Minecraft 默认 25565，开「对局域网开放」后以游戏内显示为准）。
     */
    @Synchronized
    fun startHost(node: HongshiNode, localPort: Int) {
        val sessionGeneration = generation.incrementAndGet()
        cancelSession()
        _state.value = HongshiTunnelState(
            phase = HongshiTunnelState.Phase.STARTING,
            nodeName = node.name,
            nodeAddress = node.address,
            localPort = localPort
        )
        val uuid = UUID.randomUUID().toString()
        Logger.info(TAG, "开始建房：节点=${node.address}，本地端口=$localPort")

        sessionJob = scope.launch {
            var control: Socket? = null
            try {
                //代理/VPN 常把域名解析成 198.18.x.x fake-IP，裸 TCP 会被 reset；
                //先用 HongshiDns 拿真实 IP，失败时给出可操作的提示，而不是只显示 Connection reset。
                val realIp = HongshiDns.resolveRealIp(node.address)
                if (realIp == null && HongshiDns.isFakeIp(node.address)) {
                    throw IOException(
                        "当前网络把 ${node.address} 解析到 198.18.x.x（代理/VPN 的 fake-IP），红石联机需要直连网络；请关闭代理或 VPN 后重试"
                    )
                }
                //端口不写死：core21 是 7835，旧版 hongshi21 是 9768；按顺序试到握手成功。
                //失败一个端口就关掉连接换下一个，全部失败时把最后一个错误抛给 UI。
                var publicPort = 0
                var lastError: Exception? = null
                var sessionInput: BufferedInputStream? = null
                for (port in HongshiProtocol.CONTROL_PORTS) {
                    var candidate: Socket? = null
                    try {
                        candidate = HongshiProtocol.openSocket(
                            realIp ?: node.address,
                            port,
                            CONNECT_TIMEOUT_MS
                        )
                        candidate.soTimeout = HANDSHAKE_TIMEOUT_MS
                        val input = BufferedInputStream(candidate.getInputStream(), BUFFER_SIZE)
                        val output = candidate.getOutputStream()
                        HongshiProtocol.writeFrame(output, HongshiProtocol.encodeConnHeader(uuid))
                        HongshiProtocol.writeFrame(output, HongshiProtocol.encodeHello())

                        val helloFrame = HongshiProtocol.readFrame(input)
                            ?: throw IOException("节点在握手后直接断开连接（端口 $port）")
                        publicPort = when (val message = HongshiProtocol.parseServerMessage(helloFrame)) {
                            is HongshiServerMessage.Hello -> message.port
                            is HongshiServerMessage.ServerError -> throw IOException("节点拒绝建房：${message.message}")
                            HongshiServerMessage.Challenge -> throw IOException("节点要求密钥鉴权，公共节点不支持")
                            else -> throw IOException("节点返回了无法识别的握手响应（端口 $port）")
                        }
                        //成功：固定本次会话的控制端口（数据连接必须同端口）
                        sessionControlPort = port
                        sessionInput = input
                        candidate.soTimeout = 0
                        controlSocket = candidate
                        openSockets.add(candidate)
                        control = candidate
                        Logger.info(TAG, "控制端口 $port 握手成功")
                        break
                    } catch (e: Exception) {
                        lastError = e
                        runCatching { candidate?.close() }
                        Logger.info(TAG, "控制端口 $port 握手失败：${e.message}")
                    }
                }
                val socket = control ?: throw IOException(
                    "节点所有控制端口都握手失败：${lastError?.message ?: "未知错误"}"
                )
                // 握完手后控制连接要长期保持，超时设为无限；停止时靠 close() 唤醒读线程。
                socket.soTimeout = 0
                val input = sessionInput ?: throw IOException("握手成功但没有可用的控制输入流")
                val publicAddress = "${node.address}:$publicPort"
                updateState(sessionGeneration) {
                    it.copy(
                        phase = HongshiTunnelState.Phase.OPEN,
                        publicAddress = publicAddress,
                        message = null
                    )
                }
                Logger.info(TAG, "隧道已建立：$publicAddress")

                while (isActive) {
                    val frame = HongshiProtocol.readFrame(input) ?: break
                    when (val message = HongshiProtocol.parseServerMessage(frame)) {
                        is HongshiServerMessage.Connection -> {
                            launchDataPipe(sessionGeneration, uuid, node.address, localPort, message.id)
                        }
                        is HongshiServerMessage.ServerError -> {
                            updateState(sessionGeneration) {
                                it.copy(
                                    phase = HongshiTunnelState.Phase.CLOSED,
                                    publicAddress = null,
                                    message = message.message
                                )
                            }
                            return@launch
                        }
                        else -> Unit
                    }
                }
                updateState(sessionGeneration) {
                    if (it.phase == HongshiTunnelState.Phase.OPEN) {
                        it.copy(
                            phase = HongshiTunnelState.Phase.CLOSED,
                            publicAddress = null,
                            message = null
                        )
                    } else {
                        it
                    }
                }
                Logger.info(TAG, "控制连接结束，隧道已关闭")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Logger.warning(TAG, "建房失败：${e.message}", e)
                updateState(sessionGeneration) {
                    it.copy(
                        phase = HongshiTunnelState.Phase.ERROR,
                        publicAddress = null,
                        message = e.message ?: "连接节点失败"
                    )
                }
            } finally {
                control?.let { openSockets.remove(it) }
                if (controlSocket === control) controlSocket = null
                runCatching { control?.close() }
            }
        }
    }

    /** 停止会话：关闭控制连接与所有数据管道，回到空闲态。 */
    @Synchronized
    fun stop() {
        generation.incrementAndGet()
        cancelSession()
        _state.value = HongshiTunnelState()
    }

    /** 进程内是否已有会话（STARTING / OPEN）。 */
    fun isRunning(): Boolean = when (state.value.phase) {
        HongshiTunnelState.Phase.STARTING, HongshiTunnelState.Phase.OPEN -> true
        else -> false
    }

    // ------------------------------------------------------------------ 内部

    private fun cancelSession() {
        sessionJob?.cancel()
        sessionJob = null
        runCatching { controlSocket?.close() }
        controlSocket = null
        openSockets.forEach { runCatching { it.close() } }
        openSockets.clear()
    }

    private fun updateState(sessionGeneration: Long, transform: (HongshiTunnelState) -> HongshiTunnelState) {
        if (generation.get() == sessionGeneration) {
            _state.value = transform(_state.value)
        }
    }

    /**
     * 认领一条访客连接并把它和本地游戏端口对接。
     *
     * 每次都由 relay 推来 `Connection(id)`；这里必须重新连一次节点、重发 uuid 首包再 `Accept`，
     * 这条新连接之后就是原始字节管道。
     */
    private fun launchDataPipe(
        sessionGeneration: Long,
        uuid: String,
        nodeAddress: String,
        localPort: Int,
        connectionId: String
    ) {
        scope.launch {
            var remote: Socket? = null
            var local: Socket? = null
            var upstream: Job? = null
            var downstream: Job? = null
            try {
                if (generation.get() != sessionGeneration) return@launch

                val remoteSocket = HongshiProtocol.openSocket(nodeAddress, sessionControlPort, CONNECT_TIMEOUT_MS)
                remote = remoteSocket
                openSockets.add(remoteSocket)
                val remoteOutput = remoteSocket.getOutputStream()
                HongshiProtocol.writeFrame(remoteOutput, HongshiProtocol.encodeConnHeader(uuid))
                HongshiProtocol.writeFrame(remoteOutput, HongshiProtocol.encodeAccept(connectionId))

                val localSocket = Socket()
                local = localSocket
                localSocket.tcpNoDelay = true
                localSocket.connect(InetSocketAddress("127.0.0.1", localPort), LOCAL_CONNECT_TIMEOUT_MS)
                openSockets.add(localSocket)
                Logger.info(TAG, "访客 $connectionId 已接入本地端口 $localPort")

                val remoteInput = BufferedInputStream(remoteSocket.getInputStream(), BUFFER_SIZE)
                val localInput = BufferedInputStream(localSocket.getInputStream(), BUFFER_SIZE)
                val localOutput = localSocket.getOutputStream()

                // 两个方向独立泵；任意一侧结束就关掉两端，让另一侧解除阻塞。
                val firstFinished = CompletableDeferred<Unit>()
                upstream = launch {
                    try {
                        pump(remoteInput, localOutput)
                    } catch (e: Exception) {
                        Logger.info(TAG, "上行结束：${e.message}")
                    } finally {
                        firstFinished.complete(Unit)
                    }
                }
                downstream = launch {
                    try {
                        pump(localInput, remoteOutput)
                    } catch (e: Exception) {
                        Logger.info(TAG, "下行结束：${e.message}")
                    } finally {
                        firstFinished.complete(Unit)
                    }
                }
                firstFinished.await()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Logger.info(TAG, "访客连接处理失败：${e.message}")
            } finally {
                upstream?.cancel()
                downstream?.cancel()
                remote?.let { openSockets.remove(it) }
                local?.let { openSockets.remove(it) }
                runCatching { remote?.close() }
                runCatching { local?.close() }
            }
        }
    }

    /** 单向搬运字节；读到 EOF 时结束。 */
    private fun pump(input: InputStream, output: OutputStream) {
        val buffer = ByteArray(BUFFER_SIZE)
        while (true) {
            val read = input.read(buffer)
            if (read < 0) return
            output.write(buffer, 0, read)
            output.flush()
        }
    }
}
