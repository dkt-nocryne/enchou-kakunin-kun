package com.bix.bixcalculator.update

data class ReleaseAsset(val name: String, val downloadUrl: String)

data class Release(val tagName: String, val notes: String, val assets: List<ReleaseAsset>)

data class UpdateInfo(val versionName: String, val notes: String, val apkUrl: String)

/**
 * 最新リリースが現在のバージョンより新しく、APKが添付されていれば UpdateInfo を返す。
 */
fun findUpdate(currentVersionName: String, latest: Release): UpdateInfo? {
    val current = AppVersion.parse(currentVersionName) ?: return null
    val latestVersion = AppVersion.parse(latest.tagName) ?: return null
    if (latestVersion <= current) return null
    val apk = latest.assets.firstOrNull { it.name.endsWith(".apk", ignoreCase = true) } ?: return null
    return UpdateInfo(versionName = latest.tagName, notes = latest.notes, apkUrl = apk.downloadUrl)
}
