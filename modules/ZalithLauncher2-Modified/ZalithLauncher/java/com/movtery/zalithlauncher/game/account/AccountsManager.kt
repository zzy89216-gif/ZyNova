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

package com.movtery.zalithlauncher.game.account

import android.content.Context
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.coroutine.Task
import com.movtery.zalithlauncher.coroutine.TaskSystem
import com.movtery.zalithlauncher.database.AppDatabase
import com.movtery.zalithlauncher.game.account.auth_server.data.AuthServer
import com.movtery.zalithlauncher.game.account.auth_server.data.AuthServerDao
import com.movtery.zalithlauncher.path.PathManager
import com.movtery.zalithlauncher.security.FieldSecret
import com.movtery.zalithlauncher.setting.AllSettings
import com.movtery.zalithlauncher.ui.androidText
import com.movtery.zalithlauncher.utils.isInGreaterChina
import com.movtery.zalithlauncher.utils.logging.Logger
import com.movtery.zalithlauncher.utils.network.isNetworkAvailable
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.apache.commons.io.FileUtils
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList

private const val TAG = "AccountManager"

object AccountsManager {
    private val scope = CoroutineScope(Dispatchers.IO)

    //账号相关
    private val _accounts = CopyOnWriteArrayList<Account>()
    private val _accountsFlow = MutableStateFlow<List<Account>>(emptyList())
    val accountsFlow = _accountsFlow.asStateFlow()

    private val _currentAccountFlow = MutableStateFlow<Account?>(null)
    val currentAccountFlow = _currentAccountFlow.asStateFlow()

    //认证服务器
    private val _authServers = CopyOnWriteArrayList<AuthServer>()
    private val _authServersFlow = MutableStateFlow<List<AuthServer>>(emptyList())
    val authServersFlow = _authServersFlow.asStateFlow()

    private val _refreshWardrobe = MutableStateFlow(false)
    /** 控制刷新所有账号衣橱 */
    val refreshWardrobe = _refreshWardrobe.asStateFlow()

    private val _isOffline = MutableStateFlow(false)
    val isOffline = _isOffline

    //本次启动器会话内已通过服务端校验的账号
    private val sessionValidatedAccounts: MutableSet<String> = ConcurrentHashMap.newKeySet()

    private lateinit var database: AppDatabase
    private lateinit var accountDao: AccountDao
    private lateinit var authServerDao: AuthServerDao

    /**
     * 初始化整个账号系统
     */
    fun initialize(context: Context) {
        database = AppDatabase.getInstance(context)
        accountDao = database.accountDao()
        authServerDao = database.authServerDao()
    }

    /**
     * 刷新当前已登录的账号，已登录的账号保存在数据库中
     */
    fun reloadAccounts() {
        scope.launch {
            suspendReloadAccounts()
        }
    }

    /**
     * 刷新所有账号的衣橱
     */
    fun refreshWardrobe() {
        _refreshWardrobe.update { !it }
    }

    /**
     * 解密失败的账号字段（`uniqueUUID:字段名`）：库里是解不开的密文，
     * 内存里降级为哨兵值。保存时这类字段**保留库中密文原样**，
     * 直到用户重新登录写入新值——绝不能用哨兵把密文覆盖掉（M-24 保留策略）。
     */
    private val undecryptableFields: MutableSet<String> = ConcurrentHashMap.newKeySet()

    /**
     * 把账号的敏感字段从落盘形态解码为内存明文。
     * @return 是否含老明文（需要迁移写回加密形态）
     */
    private fun decodeAccountFields(account: Account): Boolean {
        var hasLegacyPlaintext = false
        fun decode(field: String, stored: String?, sentinel: String?): String? {
            val decoded = FieldSecret.decode(stored)
            if (decoded.wasLegacyPlaintext) hasLegacyPlaintext = true
            val mark = "${account.uniqueUUID}:$field"
            return if (decoded.failed) {
                undecryptableFields.add(mark)
                Logger.error(
                    TAG,
                    "Cannot decrypt account field $field for ${account.username}; " +
                        "ciphertext kept in database, re-login required"
                )
                sentinel
            } else {
                undecryptableFields.remove(mark)
                decoded.value
            }
        }
        account.accessToken = decode("accessToken", account.accessToken, "0") ?: "0"
        account.clientToken = decode("clientToken", account.clientToken, "0") ?: "0"
        account.refreshToken = decode("refreshToken", account.refreshToken, "0") ?: "0"
        account.otherPassword = decode("otherPassword", account.otherPassword, null)
        return hasLegacyPlaintext
    }

    /**
     * 生成落盘形态的账号副本（内存对象保持明文不动）。
     * 解密失败且内存仍是哨兵的字段保留 [existing] 里的密文；
     * 任一字段加密失败返回 null，调用方放弃写入、绝不回退明文。
     */
    private fun encodeAccountForStorage(account: Account, existing: Account?): Account? {
        var encryptFailed = false
        fun encode(field: String, plain: String?, existingStored: String?): String? {
            val mark = "${account.uniqueUUID}:$field"
            if (mark in undecryptableFields &&
                (plain.isNullOrEmpty() || plain == "0" || plain == "None") &&
                FieldSecret.isEncrypted(existingStored)
            ) {
                return existingStored
            }
            val encrypted = FieldSecret.encryptOrNull(plain)
            if (encrypted == null && !plain.isNullOrEmpty()) encryptFailed = true
            return encrypted
        }
        val stored = account.copy(
            accessToken = encode("accessToken", account.accessToken, existing?.accessToken)
                ?: account.accessToken,
            clientToken = encode("clientToken", account.clientToken, existing?.clientToken)
                ?: account.clientToken,
            refreshToken = encode("refreshToken", account.refreshToken, existing?.refreshToken)
                ?: account.refreshToken,
            otherPassword = encode("otherPassword", account.otherPassword, existing?.otherPassword)
        )
        return if (encryptFailed) null else stored
    }

    private suspend fun suspendReloadAccounts() {
        val loadedAccounts = accountDao.getAllAccounts()
        //解码前留一份落盘形态快照：老明文迁移写回时，解密失败字段要靠它保留密文
        val storedByUuid = loadedAccounts.associate { it.uniqueUUID to it.copy() }
        val legacyAccounts = loadedAccounts.filter { decodeAccountFields(it) }
        _accounts.clear()
        _accounts.addAll(loadedAccounts)

        _accounts.sortWith(compareBy<Account>(
            { it.accountTypePriority() },
            { it.username },
        ))
        _accountsFlow.value = _accounts.toList()

        if (_accounts.isNotEmpty() && !isAccountExists(AllSettings.currentAccount.getValue())) {
            setCurrentAccountInternal(_accounts[0])
        }

        refreshCurrentAccountState()

        Logger.info(TAG, "Loaded ${_accounts.size} accounts")

        //M-24 老明文自动迁移：把含明文字段的账号以加密形态写回。
        //写回失败（Keystore 异常等）就保留库中明文、下次启动重试，
        //账号在内存里已是可用明文，不影响本次使用；不走 suspendSaveAccount，
        //避免递归 reload 与改动「当前账号」副作用。
        legacyAccounts.forEach { account ->
            val stored = encodeAccountForStorage(account, storedByUuid[account.uniqueUUID])
            if (stored == null) {
                Logger.warning(TAG, "Legacy plaintext migration deferred for ${account.username}: encryption unavailable")
            } else {
                runCatching { accountDao.saveAccount(stored) }
                    .onSuccess { Logger.info(TAG, "Migrated account secrets to encrypted storage: ${account.username}") }
                    .onFailure { e -> Logger.warning(TAG, "Legacy plaintext migration failed for ${account.username}, will retry next launch", e) }
            }
        }
    }

    /**
     * 刷新当前已保存的认证服务器，认证服务器保存在数据库中
     */
    fun reloadAuthServers() {
        scope.launch {
            val loadedServers = authServerDao.getAllServers()
            _authServers.clear()
            _authServers.addAll(loadedServers)

            _authServers.sortWith { o1, o2 -> o1.serverName.compareTo(o2.serverName) }
            _authServersFlow.value = _authServers.toList()

            Logger.info(TAG, "Loaded ${_authServers.size} auth servers")
        }
    }

    /**
     * 执行登陆操作
     */
    fun performLogin(
        context: Context,
        account: Account,
        onSuccess: suspend (Account, task: Task) -> Unit = { _, _ -> },
        onFailed: (th: Throwable) -> Unit = {}
    ) {
        val task = performLoginTask(context, account, onSuccess, onFailed)
        task?.let { TaskSystem.submitTask(it) }
    }

    /**
     * 获取登陆操作的任务对象
     */
    fun performLoginTask(
        context: Context,
        account: Account,
        onSuccess: suspend (Account, task: Task) -> Unit = { _, _ -> },
        onFailed: (th: Throwable) -> Unit = {},
        onFinally: () -> Unit = {}
    ): Task? =
        when {
            account.isNoLoginRequired() -> null
            account.isAuthServerAccount() -> {
                otherLogin(context = context, account = account, onSuccess = onSuccess, onFailed = onFailed, onFinally = onFinally)
            }
            account.isMicrosoftAccount() -> {
                microsoftRefresh(account = account, onSuccess = onSuccess, onFailed = onFailed, onFinally = onFinally)
            }
            else -> null
        }

    /**
     * 刷新账号
     */
    fun refreshAccount(
        context: Context,
        account: Account,
        onFailed: (th: Throwable) -> Unit = {},
    ) {
        if (isNetworkAvailable(context)) {
            performLogin(
                context = context,
                account = account,
                onSuccess = { account, task ->
                    task.updateMessage(androidText(R.string.account_logging_in_saving))
                    account.downloadYggdrasil()
                    markSessionValidated(account)
                    suspendSaveAccount(account)
                },
                onFailed = onFailed
            )
        }
    }

    /**
     * 该账号在本次会话中是否已通过服务端校验
     */
    fun isSessionValidated(account: Account): Boolean =
        sessionValidatedAccounts.contains(account.uniqueUUID)

    fun markSessionValidated(account: Account) {
        sessionValidatedAccounts.add(account.uniqueUUID)
    }

    /**
     * 是否需要执行启动前的账号校验
     */
    fun isLaunchCheckNeeded(account: Account): Boolean = when {
        account.isNoLoginRequired() -> false
        account.isMicrosoftAccount() -> !isSessionValidated(account) ||
                System.currentTimeMillis() > account.expiresAt - 5 * 60 * 1000
        else -> !isSessionValidated(account)
    }

    /**
     * 获取当前已登录的账号
     */
    private fun getCurrentAccount(): Account? {
        return _accounts.find {
            java.util.Objects.equals(it.uniqueUUID, runCatching { AllSettings.currentAccount.getValue() }.getOrNull())
        } ?: _accounts.firstOrNull()
    }

    /**
     * 设置并保存当前账号
     */
    fun setCurrentAccount(account: Account) {
        setCurrentAccountInternal(account)
        refreshCurrentAccountState()
    }

    private fun setCurrentAccountInternal(account: Account) {
        AllSettings.currentAccount.save(account.uniqueUUID)
    }

    /**
     * 刷新当前账号，同时刷新非中国大陆地区的正版状态
     */
    private fun refreshCurrentAccountState() {
        val currentAccount = getCurrentAccount()
        val isOffline = checkLimit()
        _currentAccountFlow.update {
            //若处于非正版状态，不允许使用账号
            if (isOffline) null else currentAccount
        }
        _isOffline.update { isOffline }
    }

    private fun checkLimit(): Boolean {
        val circumventLimit = File(PathManager.DIR_FILES_EXTERNAL, "circumventLimit")
        return !circumventLimit.exists() && !isInGreaterChina() && !hasMicrosoftAccount()
    }

    /**
     * 保存账号到数据库
     */
    fun saveAccount(account: Account) {
        scope.launch {
            suspendSaveAccount(account)
        }
    }

    /**
     * 保存账号到数据库
     */
    suspend fun suspendSaveAccount(account: Account) {
        //M-24：落盘前字段级加密（副本落盘，内存对象保持明文）。
        //只有存在解密失败标记时才需要读旧行来保留密文，平时不多查一次库。
        val existing = if (undecryptableFields.any { it.startsWith("${account.uniqueUUID}:") }) {
            runCatching { accountDao.getAccount(account.uniqueUUID) }.getOrNull()
        } else null
        val stored = encodeAccountForStorage(account, existing)
        if (stored == null) {
            //加密不可用时绝不回退明文落盘；但也不能让刚登录的账号从列表里消失：
            //只进内存列表供本次会话使用，重启后需重新登录（日志已留痕）
            Logger.error(TAG, "Encryption unavailable, account kept in memory only: ${account.username}")
            _accounts.removeAll { java.util.Objects.equals(it.uniqueUUID, account.uniqueUUID) }
            _accounts.add(account)
            _accountsFlow.value = _accounts.toList()
            setCurrentAccountInternal(account)
            refreshCurrentAccountState()
            return
        }
        runCatching {
            accountDao.saveAccount(stored)
            Logger.info(TAG, "Saved account: ${account.username}")
            //重新登录写入了新值的字段，解密失败标记随之解除
            listOf(
                "accessToken" to account.accessToken,
                "clientToken" to account.clientToken,
                "refreshToken" to account.refreshToken,
                "otherPassword" to account.otherPassword
            ).forEach { (field, value) ->
                if (!value.isNullOrEmpty() && value != "0" && value != "None") {
                    undecryptableFields.remove("${account.uniqueUUID}:$field")
                }
            }
            //同时设置当前账号
            setCurrentAccountInternal(account)
        }.onFailure { e ->
            Logger.error(TAG, "Failed to save account: ${account.username}", e)
        }
        suspendReloadAccounts()
    }

    /**
     * 从数据库中删除账号，并刷新
     */
    fun deleteAccount(account: Account) {
        scope.launch {
            undecryptableFields.removeAll { it.startsWith("${account.uniqueUUID}:") }
            accountDao.deleteAccount(account)
            val skinFile = account.getSkinFile()
            FileUtils.deleteQuietly(skinFile)
            suspendReloadAccounts()
        }
    }

    /**
     * 保存认证服务器到数据库
     */
    suspend fun saveAuthServer(server: AuthServer) {
        runCatching {
            authServerDao.saveServer(server)
            Logger.info(TAG, "Saved auth server: ${server.serverName} -> ${server.baseUrl}")
        }.onFailure { e ->
            Logger.error(TAG, "Failed to save auth server: ${server.serverName}", e)
        }
        reloadAuthServers()
    }

    /**
     * 从数据库中删除认证服务器，并刷新
     */
    fun deleteAuthServer(server: AuthServer) {
        scope.launch {
            authServerDao.deleteServer(server)
            reloadAuthServers()
        }
    }

    /**
     * 是否已登录过微软账号
     */
    fun hasMicrosoftAccount(): Boolean = _accounts.any { it.isMicrosoftAccount() }

    /**
     * 通过账号的profileId读取账号
     */
    fun loadFromProfileID(
        profileId: String,
        accountType: String? = null
    ): Account? =
        _accounts.find { it.profileId == profileId && it.accountType == accountType }

    /**
     * 账号是否存在
     */
    fun isAccountExists(uniqueUUID: String): Boolean {
        return uniqueUUID.isNotEmpty() && _accounts.any { java.util.Objects.equals(it.uniqueUUID, uniqueUUID) }
    }

    /**
     * 认证服务器是否存在
     */
    fun isAuthServerExists(baseUrl: String): Boolean {
        return baseUrl.isNotEmpty() && _authServers.any { it.baseUrl == baseUrl }
    }
}