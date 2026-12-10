package com.bix.bixcalculator.ui.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.bix.bixcalculator.BuildConfig
import com.bix.bixcalculator.update.ApkInstaller
import com.bix.bixcalculator.update.UpdateInfo
import com.bix.bixcalculator.update.UpdateRepository
import com.bix.bixcalculator.update.findUpdate
import com.bix.bixcalculator.ui.theme.LuxuryGold
import com.bix.bixcalculator.ui.theme.LuxuryMuted
import com.bix.bixcalculator.ui.theme.LuxurySurface
import com.bix.bixcalculator.ui.theme.LuxuryText
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

private sealed interface UpdateState {
    data object Idle : UpdateState
    data class Available(val info: UpdateInfo) : UpdateState
    data class Downloading(val info: UpdateInfo, val progress: Float?) : UpdateState
    data class ReadyToInstall(val info: UpdateInfo) : UpdateState
    data object Failed : UpdateState
}

/**
 * 起動時に最新版を確認し、新しいバージョンがあればダイアログでアップデートを促す。
 */
@Composable
fun UpdatePrompt() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val repository = remember { UpdateRepository(BuildConfig.UPDATE_REPO) }
    var state by remember { mutableStateOf<UpdateState>(UpdateState.Idle) }

    LaunchedEffect(Unit) {
        try {
            findUpdate(BuildConfig.VERSION_NAME, repository.fetchLatestRelease())
                ?.let { state = UpdateState.Available(it) }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // オフライン等で確認できない場合は何も表示しない
        }
    }

    fun startDownload(info: UpdateInfo) {
        state = UpdateState.Downloading(info, null)
        scope.launch {
            state = try {
                repository.downloadApk(info.apkUrl, ApkInstaller.apkFile(context)) { progress ->
                    state = UpdateState.Downloading(info, progress)
                }
                UpdateState.ReadyToInstall(info)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                UpdateState.Failed
            }
        }
    }

    when (val current = state) {
        UpdateState.Idle -> Unit
        is UpdateState.Available -> UpdateDialog(
            title = "アップデートがあります",
            body = {
                Text("${BuildConfig.VERSION_NAME} → ${current.info.versionName}", color = LuxuryText)
                if (current.info.notes.isNotBlank()) {
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = current.info.notes,
                        color = LuxuryMuted,
                        modifier = Modifier
                            .heightIn(max = 240.dp)
                            .verticalScroll(rememberScrollState())
                    )
                }
            },
            confirmLabel = "アップデート",
            onConfirm = { startDownload(current.info) },
            dismissLabel = "あとで",
            onDismiss = { state = UpdateState.Idle }
        )
        is UpdateState.Downloading -> UpdateDialog(
            title = "ダウンロード中…",
            body = {
                val progress = current.progress
                if (progress == null) {
                    LinearProgressIndicator(color = LuxuryGold, modifier = Modifier.fillMaxWidth())
                } else {
                    LinearProgressIndicator(
                        progress = { progress },
                        color = LuxuryGold,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        )
        is UpdateState.ReadyToInstall -> UpdateDialog(
            title = "インストール",
            body = {
                Text("${current.info.versionName} をインストールする", color = LuxuryText)
                if (!ApkInstaller.canInstall(context)) {
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "初回のみ、設定画面で「この提供元のアプリを許可」をオンにして戻り、もう一度「インストール」を押す",
                        color = LuxuryMuted
                    )
                }
            },
            confirmLabel = "インストール",
            onConfirm = {
                if (ApkInstaller.canInstall(context)) {
                    ApkInstaller.install(context, ApkInstaller.apkFile(context))
                } else {
                    ApkInstaller.openInstallPermissionSettings(context)
                }
            },
            dismissLabel = "あとで",
            onDismiss = { state = UpdateState.Idle }
        )
        UpdateState.Failed -> UpdateDialog(
            title = "ダウンロード失敗",
            body = { Text("通信環境を確認し、アプリを再起動してやり直す", color = LuxuryText) },
            confirmLabel = "閉じる",
            onConfirm = { state = UpdateState.Idle }
        )
    }
}

@Composable
private fun UpdateDialog(
    title: String,
    body: @Composable () -> Unit,
    confirmLabel: String? = null,
    onConfirm: () -> Unit = {},
    dismissLabel: String? = null,
    onDismiss: () -> Unit = {},
) {
    AlertDialog(
        // ダウンロード中・選択前に誤って閉じないよう、外側タップでは閉じない
        onDismissRequest = {},
        containerColor = LuxurySurface,
        titleContentColor = LuxuryGold,
        textContentColor = LuxuryText,
        title = { Text(title) },
        text = { Column { body() } },
        confirmButton = {
            if (confirmLabel != null) {
                TextButton(onClick = onConfirm) { Text(confirmLabel, color = LuxuryGold) }
            }
        },
        dismissButton = dismissLabel?.let {
            { TextButton(onClick = onDismiss) { Text(it, color = LuxuryMuted) } }
        }
    )
}
